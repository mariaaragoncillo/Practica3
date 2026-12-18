package es.unican.ps.daoLayer;

import java.util.List;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;

public interface IHotelesDAO {

    public Hotel creaHotel(Hotel hotel) throws AccesoDatosException;

    public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException;

    public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException;

    public Hotel hotelPorId(Long id) throws AccesoDatosException;

    public Habitacion anhadeHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException;

    public Habitacion modificaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException;

    public Habitacion eliminaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException;

    public List<Hotel> hoteles() throws AccesoDatosException;

    public List<Hotel> hotelPorNombre(String nombre) throws AccesoDatosException;

    public List<Hotel> hotelesPorLocalidad(Localidad localidad) throws AccesoDatosException;

}
