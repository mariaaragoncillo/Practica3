package es.unican.ps.daoLayer;

import java.util.List;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;

public interface IReservasDAO {

    public Reserva creaReserva(Reserva reserva) throws AccesoDatosException;

    public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException;

    public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException;

    public Reserva reservaPorId(Long id) throws AccesoDatosException;

    public List<Reserva> reservasPorHotel(Long idHotel) throws AccesoDatosException;

    public List<Reserva> reservas() throws AccesoDatosException;

}
