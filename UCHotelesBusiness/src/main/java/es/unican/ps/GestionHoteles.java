package es.unican.ps;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import es.unican.ps.businessLayer.*;
import es.unican.ps.daoLayer.IHotelesDAOLocal;
import es.unican.ps.daoLayer.IReservasDAOLocal;
import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

@Stateless 
@DeclareRoles({"USUARIO", "GERENTE"})
public class GestionHoteles implements IConsultaHotelesLocal, IConsultaHotelesRemote, IGestionHotelesLocal, IGestionHotelesRemote {

    @EJB 
    private IHotelesDAOLocal hotelesDAO;

    @EJB 
    private IReservasDAOLocal reservasDAO;

    @Override
    @RolesAllowed({"USUARIO", "GERENTE"}) 
    public Hotel consultarHotel(Long idHotel) throws HotelException, AccesoDatosException {
        Hotel h = hotelesDAO.hotelPorId(idHotel);
        if (h == null ) {
            throw new HotelException("Hotel no encontrado");
        }
        return h;
    }

    @Override
    @RolesAllowed({"USUARIO", "GERENTE"})
    public List<Hotel> buscarHotelPorNombre(String nombre) throws HotelException, AccesoDatosException {
        List<Hotel> h = hotelesDAO.hotelPorNombre(nombre);
        if (h == null || h.isEmpty()) {
            throw new HotelException("Hotel no encontrado");
        }
        return h;
    }

    @Override 
    @RolesAllowed({"USUARIO", "GERENTE"})
    public List<Hotel> buscarHotelesPorLocalidad(Localidad localidad) throws HotelException, AccesoDatosException {
        List<Hotel> h = hotelesDAO.hotelesPorLocalidad(localidad);
        if (h == null || h.isEmpty()) {
            throw new HotelException("No existen hoteles para esa localidad");
        }
        return h;
    }

    @Override 
    @RolesAllowed({"USUARIO", "GERENTE"})
    public List<DisponibilidadTipo> consultarDisponibilidad(Long idHotel, LocalDate fechaEntrada, LocalDate fechaSalida) throws HotelException, AccesoDatosException {
      
        // comprobamos que las fechas introducidas son validas
        if (fechaEntrada.isBefore(LocalDate.now())) {
            throw new HotelException("La fecha de entrada no puede ser anterior a hoy");
        }
        if (!fechaSalida.isAfter(fechaEntrada)) {
            throw new HotelException("La fecha de salida debe ser posterior a la de entrada");
        }
        
        // obtenemos el hotel con el id indicado
        Hotel h = consultarHotel(idHotel);

        List<DisponibilidadTipo> disponibilidad = new LinkedList<DisponibilidadTipo>();
        // obtenemos todas las reservas del hotel
        List<Reserva> reservas = reservasDAO.reservasPorHotel(idHotel);

        for (Habitacion hab: h.getHabitaciones()) {

            // inicialmente, el numero de habitaciones disponibles de cada tipo sera igual al numero de habitaciones existentes 
            // de dicho tipo en todo el hotel
            int libres = hab.getDisponibles();
            
            // si existen reservas, comprobamos cuantas habitaciones hay realmente disponibles para la estancia deseada
            if (reservas != null) {
                for (Reserva r: reservas) {
                    
                    LocalDate entrada = r.getFechaEntrada();
                    LocalDate salida = r.getFechaSalida();

                    if (entrada.isBefore(fechaSalida) && salida.isAfter(fechaEntrada)) {
                        for (ReservaTipoHabitacion reserva: r.getReserva()) {
                            Long habitacionId = reserva.getReservaPorTipo().getId();
                            if (habitacionId.equals(hab.getId())) {
                                libres -= reserva.getNumHabitaciones();
                            }
                        }
                    }

                }
            }
            if (libres > 0) {
                disponibilidad.add(new DisponibilidadTipo(hab.getTipo(), libres, hab.getPrecioPorNoche()));
            }
            
        }

        if (disponibilidad.isEmpty()) {
            throw new HotelException("No hay disponibilidad, pruebe otras fechas");
        }

        return disponibilidad;
    }

    @Override
    @RolesAllowed("GERENTE")
    public Habitacion anhadeHabitacion(Habitacion habitacion, Long idHotel) throws HotelException, AccesoDatosException {
        
        // obtenemos el hotel con el id indicado
        Hotel h = consultarHotel(idHotel);

        // comprobamos que no exista ya una habitacion con ese tipo
        for (Habitacion habExistente : h.getHabitaciones()) {
            if (habExistente.getTipo() == habitacion.getTipo()) {
                throw new HotelException("Ya existe una habitación del tipo indicado");
            }
        }

        return hotelesDAO.anhadeHabitacion(habitacion, idHotel);
    }

    @Override 
    @RolesAllowed("GERENTE")
    public List<Habitacion> modificaHabitaciones(List<Habitacion> habitaciones, Long idHotel) throws HotelException, AccesoDatosException {

        for (Habitacion hab: habitaciones) {
            // comprobamos que los nuevos datos introducidos sean correctos
            if (hab.getDisponibles() < 0 || hab.getPrecioPorNoche() <= 0) {
                throw new HotelException("No se pueden modificar los datos");
            }
        }

        // una vez comprobado que todos los datos son correctos, modificamos las habitaciones
        List<Habitacion> modificadas = new LinkedList<Habitacion>();
        for (Habitacion hab : habitaciones) {
            modificadas.add(hotelesDAO.modificaHabitacion(hab, idHotel));
        }

        // devolvemos la lista con las habitaciones modificadas
        return modificadas;
    }

    @Override 
    @RolesAllowed("GERENTE")
    public Habitacion eliminaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException {
        // eliminamos la habitacion 
        return hotelesDAO.eliminaHabitacion(habitacion, idHotel);
    }

}
