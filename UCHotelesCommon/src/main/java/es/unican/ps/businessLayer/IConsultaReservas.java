package es.unican.ps.businessLayer;

import java.util.List;

import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.ReservaException;

public interface IConsultaReservas {

    public Reserva consultaReserva(Long idReserva, String dni) throws ReservaException, AccesoDatosException;

    public List<Reserva> consultaReservasHotel(Long idHotel) throws ReservaException, AccesoDatosException;

}
