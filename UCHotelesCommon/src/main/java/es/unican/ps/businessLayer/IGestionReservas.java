package es.unican.ps.businessLayer;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.ReservaException;

public interface IGestionReservas {

    public Reserva creaReserva(Reserva reserva, Cliente cliente, DatosPago datosPago) throws ReservaException, AccesoDatosException;

    public Reserva cancelarReserva(Long idReserva, String dni) throws ReservaException, AccesoDatosException;

    public Reserva bloqueaHabitaciones(Reserva reserva) throws ReservaException, AccesoDatosException;

}
