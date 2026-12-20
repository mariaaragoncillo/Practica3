package es.unican.ps;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import es.unican.ps.businessLayer.*;
import es.unican.ps.daoLayer.IClientesDAOLocal;
import es.unican.ps.daoLayer.IReservasDAOLocal;
import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;
import es.unican.ps.exceptions.ReservaException;
import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.Timeout;
import jakarta.ejb.Timer;
import jakarta.ejb.TimerConfig;
import jakarta.ejb.TimerService;

@Stateless 
@DeclareRoles({"USUARIO", "GERENTE"})
public class GestionReservas implements IGestionReservasLocal, IGestionReservasRemote, IConsultaReservasLocal, IConsultaReservasRemote {

    private static final long TIEMPO_BLOQUEO = 10 * 60 * 1000;

    @EJB 
    private IClientesDAOLocal clientesDAO;

    @EJB 
    private IReservasDAOLocal reservasDAO;

    @EJB
    private IConsultaHotelesLocal consultaHoteles;

    @Resource 
    private TimerService timerService;

    @Override
    @RolesAllowed({"USUARIO", "GERENTE"}) 
    public Reserva creaReserva(Reserva reserva, Cliente cliente, DatosPago datosPago) throws AccesoDatosException, ReservaException {

        // recuperamos la reserva bloqueada, si devuelve null es que han pasado mas de 10 min
        Reserva reservaBD = reservasDAO.reservaPorId(reserva.getId());
        if (reservaBD == null || reservaBD.getEstado() != EstadoReserva.BLOQUEADA) {
            throw new ReservaException("Su sesión de compra ha expirado (han transcurrido más de 10 minutos)");
        }

        // si el cliente no habia hecho ya alguna reserva anteriormente, lo registramos
        Cliente c = clientesDAO.clientePorDni(cliente.getDni());
        if (c == null) {
            c = clientesDAO.creaCliente(cliente);
        }

        // asignamos los datos de pago y del cliente a la reserva
        reservaBD.setCliente(c);
        reservaBD.setDatosPago(datosPago);
        // establecemos el estado de la reserva como confirmada
        reservaBD.setEstado(EstadoReserva.CONFIRMADA);

        return reservasDAO.modificaReserva(reservaBD);
    }

    @Override 
    @RolesAllowed({"USUARIO", "GERENTE"})
    public Reserva cancelarReserva(Long idReserva, String dni) throws ReservaException, AccesoDatosException {
        Reserva r = consultaReserva(idReserva, dni);
  
        // comprobamos que no queden menos de dos dias para la fecha de entrada
        if (ChronoUnit.DAYS.between(LocalDate.now(), r.getFechaEntrada()) < 2) {
            throw new ReservaException("Límite de cancelación de reserva sobrepasado");
        }

        // cancelamos la reserva
        return reservasDAO.eliminaReserva(r);
    }

    @Override 
    @RolesAllowed({"USUARIO", "GERENTE"})
    public Reserva bloqueaHabitaciones(Reserva reserva) throws ReservaException, AccesoDatosException {
    
        // comprobamos que el numero de habitaciones introducido es valido
        int total = 0;
        for (ReservaTipoHabitacion r : reserva.getReserva()) {
            if (r.getNumHabitaciones() < 0) {
                throw new ReservaException("Número de habitaciones no válido");
            }
            total += r.getNumHabitaciones();
        }
        if (total == 0) {
            throw new ReservaException("No se ha solicitado ninguna habitación");
        }

        // comprobamos que haya disponibilidad
        List<DisponibilidadTipo> disponibilidad;
        try {
            disponibilidad = consultaHoteles.consultarDisponibilidad(
                reserva.getHotel().getId(), reserva.getFechaEntrada(), reserva.getFechaSalida());
        } catch (HotelException e) {
            throw new ReservaException(e.getMessage(), e);
        }                                                                  

        for (ReservaTipoHabitacion r: reserva.getReserva()) {
            boolean disponible = false;
            for (DisponibilidadTipo d: disponibilidad) {
                if (r.getReservaPorTipo().getTipo().equals(d.getTipo())) {
                    if (d.getLibres() >= r.getNumHabitaciones()) {
                        disponible = true;
                    }
                    break;
                }
            }

            if (!disponible) {
                throw new ReservaException("Habitación de tipo " + r.getReservaPorTipo().getTipo() + " no disponible");
            }
        }

        // persistimos la reserva en estado bloqueado para bloquear las habitaciones durante los 10 min
        reserva.setEstado(EstadoReserva.BLOQUEADA);
        // establecemos tambien el importe de la reserva
        reserva.setImporte(reserva.importe());
        Reserva reservaBloqueada = reservasDAO.creaReserva(reserva);

        // programamos el temporizador de 10 min 
        timerService.createSingleActionTimer(TIEMPO_BLOQUEO, new TimerConfig(reservaBloqueada, false));

        return reservaBloqueada;
    }

    @Timeout
    public void caducaBloqueo(Timer timer) {
        Reserva reserva = (Reserva) timer.getInfo();

        // si al pasar los 10 min la reserva sigue en estado bloqueada (es decir nunca se llego a confirmar),
        // la eliminamos de la base de datos
        try {
            Reserva rBD = reservasDAO.reservaPorId(reserva.getId());
            if (rBD != null && rBD.getEstado() == EstadoReserva.BLOQUEADA) {
                reservasDAO.eliminaReserva(rBD);
            }
        } catch (AccesoDatosException e) {
            e.printStackTrace();
        }
    }

    @Override 
    @RolesAllowed({"USUARIO", "GERENTE"})
    public Reserva consultaReserva(Long idReserva, String dni) throws ReservaException, AccesoDatosException {
        // comprobamos que existe una reserva confirmada con ese id
        Reserva r = reservasDAO.reservaPorId(idReserva);
        if (r == null || r.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new ReservaException("No existe reserva");
        }

        // comprobamos que el id de la reserva introducido pertenece realmente al cliente
        if (r.getCliente() == null || !dni.equals(r.getCliente().getDni())) {
            throw new ReservaException("Reserva no accesible");
        }
        
        return r;
    }

    @Override
    @RolesAllowed("GERENTE") 
    public List<Reserva> consultaReservasHotel(Long idHotel) throws ReservaException, AccesoDatosException {

        // obtenemos todas las reservas (tanto confirmadas como bloqueadas)
        List<Reserva> todas = reservasDAO.reservasPorHotel(idHotel);
        if (todas.isEmpty()) {
            throw new ReservaException("No hay reservas");
        }

        // devolveremos tan solo las reservas que han sido confirmadas
        List<Reserva> confirmadas = new java.util.LinkedList<Reserva>();
        for (Reserva r: todas) {
            if (r.getEstado() == EstadoReserva.CONFIRMADA) {
                confirmadas.add(r);
            }
        }

        if (confirmadas.isEmpty()) {
            throw new ReservaException("No hay reservas");
        }

        // las ordenamos por fecha de entrada
        confirmadas.sort(Comparator.comparing(Reserva::getFechaEntrada));

        return confirmadas;
    }

}
