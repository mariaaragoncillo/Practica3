package es.unican.ps.businessLayer;

import java.time.LocalDate;
import java.util.List;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;

public interface IConsultaHoteles {

    public Hotel consultarHotel(Long idHotel) throws HotelException, AccesoDatosException;

    public List<Hotel> buscarHotelPorNombre(String nombre) throws HotelException, AccesoDatosException;

    public List<Hotel> buscarHotelesPorLocalidad(Localidad localidad) throws HotelException, AccesoDatosException;

    public List<DisponibilidadTipo> consultarDisponibilidad(Long idHotel, LocalDate fechaEntrada, LocalDate fechaSalida) throws HotelException, AccesoDatosException;
}
