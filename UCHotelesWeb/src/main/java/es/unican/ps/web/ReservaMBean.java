package es.unican.ps.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import es.unican.ps.businessLayer.*;
import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;
import es.unican.ps.exceptions.ReservaException;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import lombok.Getter;
import lombok.Setter;


@SuppressWarnings("serial")
@Getter @Setter
@Named
@SessionScoped
public class ReservaMBean implements Serializable {

    // Inyeccion del bean de la capa de negocio
    @EJB
    private IConsultaHotelesLocal consultaHoteles;
    @EJB
    private IGestionReservasLocal gestionReservas;

    // Valores vinculados a los facelets
    private String nombreHotel;
    private String localidad;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private List<Hotel> hoteles;
    private Hotel hotelSeleccionado;
    private List<SolicitudTipoHabitacion> disponibilidad;
    private Reserva reserva;

    private String nombre;
    private String dni;
    private String numTarjeta;

    private Long idReserva;

    private double importe;

    // Métodos de acción
    public String buscar() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        try {
            if (nombreHotel != null && !nombreHotel.isEmpty()) {
                hoteles = consultaHoteles.buscarHotelPorNombre(nombreHotel);
            } else {
                Localidad l = new Localidad();
                l.setNombre(localidad);
                hoteles = consultaHoteles.buscarHotelesPorLocalidad(l);
            }

            return "listaHoteles.xhtml";
        } catch (HotelException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        } catch (AccesoDatosException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        }
    }

    public String verDisponibilidad(Hotel hotel) {
        FacesContext ctx = FacesContext.getCurrentInstance();

        try {
            hotelSeleccionado = consultaHoteles.consultarHotel(hotel.getId());

            List<DisponibilidadTipo> disp = consultaHoteles.consultarDisponibilidad(hotel.getId(), fechaEntrada, fechaSalida);
            disponibilidad = new LinkedList<SolicitudTipoHabitacion>();
            for (DisponibilidadTipo d: disp) {
                disponibilidad.add(new SolicitudTipoHabitacion(d.getTipo(), d.getLibres(), d.getPrecioPorNoche()));
            }

            return "disponibilidadHabitaciones.xhtml";
        } catch (HotelException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        } catch (AccesoDatosException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        }
    }

    public String reservar() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        try {
            List<ReservaTipoHabitacion> habitacionesSolicitadas = new LinkedList<ReservaTipoHabitacion>();
            for (SolicitudTipoHabitacion solicitud: disponibilidad) {
                if (solicitud.getNumHabitaciones() != 0) {
                    for (Habitacion h : hotelSeleccionado.getHabitaciones()) {
                        if (h.getTipo() == solicitud.getTipo()) {
                            habitacionesSolicitadas.add(new ReservaTipoHabitacion(solicitud.getNumHabitaciones(), h));
                        }
                    }
                }
            }
            reserva = gestionReservas.bloqueaHabitaciones(new Reserva(fechaEntrada, fechaSalida, habitacionesSolicitadas, hotelSeleccionado));
            importe = reserva.getImporte();
            
            return "datosReserva.xhtml";
        } catch (ReservaException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        } catch (AccesoDatosException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        }
    }

    public String confirmarReserva() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        try {
            Cliente cliente = new Cliente(dni, nombre);
            DatosPago datosPago = new DatosPago(numTarjeta);
            idReserva = gestionReservas.creaReserva(reserva, cliente, datosPago).getId();

            return "confirmacionReserva.xhtml";
        } catch (ReservaException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        } catch (AccesoDatosException e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            return null;
        }
    }

    public String cerrar() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "centralReservas.xhtml?faces-redirect=true";
    }    

}
