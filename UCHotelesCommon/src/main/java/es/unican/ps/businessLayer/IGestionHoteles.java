package es.unican.ps.businessLayer;

import java.util.List;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;

public interface IGestionHoteles {

    public Habitacion anhadeHabitacion(Habitacion habitacion, Long idHotel) throws HotelException, AccesoDatosException;

    public List<Habitacion> modificaHabitaciones(List<Habitacion> habitaciones, Long idHotel) throws HotelException, AccesoDatosException;

    public Habitacion eliminaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException;

}
