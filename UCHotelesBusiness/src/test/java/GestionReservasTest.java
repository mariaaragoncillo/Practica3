
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


import es.unican.ps.GestionReservas;
import es.unican.ps.businessLayer.IConsultaHotelesLocal;
import es.unican.ps.daoLayer.IClientesDAOLocal;
import es.unican.ps.daoLayer.IReservasDAOLocal;
import es.unican.ps.entities.Categoria;
import es.unican.ps.entities.DisponibilidadTipo;
import es.unican.ps.entities.EstadoReserva;
import es.unican.ps.entities.Habitacion;
import es.unican.ps.entities.Hotel;
import es.unican.ps.entities.Localidad;
import es.unican.ps.entities.Reserva;
import es.unican.ps.entities.ReservaTipoHabitacion;
import es.unican.ps.entities.TipoHabitacion;
import es.unican.ps.exceptions.AccesoDatosException;
import es.unican.ps.exceptions.HotelException;
import es.unican.ps.exceptions.ReservaException;
import jakarta.ejb.TimerConfig;
import jakarta.ejb.TimerService;

public class GestionReservasTest {

    @Mock 
    private IClientesDAOLocal clientesDAO;
    @Mock 
    private IReservasDAOLocal reservasDAO;
    @Mock 
    private IConsultaHotelesLocal consultaHoteles;
    @Mock
    private TimerService timerService;

    @InjectMocks 
    private GestionReservas sut;

    private Hotel hotelBahia;
    private Habitacion habDoble;
    private Habitacion habIndividual;
    private Localidad santander;
    private LocalDate hoy;

    @BeforeEach
    public void inicializa() {
        MockitoAnnotations.openMocks(this);

        santander = new Localidad();
        santander.setNombre("Santander");
        santander.setProvincia("Cantabria");
        santander.setCa("Cantabria");

        hotelBahia = new Hotel();
        hotelBahia.setId(1L);
        hotelBahia.setNombre("Hotel Bahía");
        hotelBahia.setCategoria(Categoria.STAR_4);
        hotelBahia.setLocalidad(santander);
        hotelBahia.setDireccion("Calderón de la Barca");

        habDoble = new Habitacion();
        habDoble.setId(1L);
        habDoble.setTipo(TipoHabitacion.DOBLE);
        habDoble.setDisponibles(5);;
        habDoble.setPrecioPorNoche(100.0);

        habIndividual = new Habitacion();
        habIndividual.setId(2L);
        habIndividual.setTipo(TipoHabitacion.INDIVIDUAL);
        habIndividual.setDisponibles(5);
        habIndividual.setPrecioPorNoche(50.0);

        hoy = LocalDate.now();
        
    }

    // Tests del metodo bloqueaHabitaciones
    @Test 
    public void testBloqueaHabitaciones_U01() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-01: bloqueo exitoso con un tipo de habitación y disponibilidad suficiente
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaValida = new Reserva(entrada, salida, List.of(r), hotelBahia); 
        reservaValida.setId(1L);
        DisponibilidadTipo dispDoble = new DisponibilidadTipo(TipoHabitacion.DOBLE, 5, 100.0);

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenReturn(List.of(dispDoble));
        when(reservasDAO.creaReserva(reservaValida)).thenReturn(reservaValida);

        // invocamos el metodo a probar
        Reserva resultado = sut.bloqueaHabitaciones(reservaValida);

        // Comprobamos que el resultado es el esperado
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(EstadoReserva.BLOQUEADA, resultado.getEstado());
        assertEquals(400.0, resultado.getImporte());
        // Comprobamos que se han realizado las llamadas a los metodos esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        verify(reservasDAO).creaReserva(reservaValida);
        verify(timerService).createSingleActionTimer(eq(600000L), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U02() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-02: bloqueo exitoso con varios tipos de habitación y disponibilidad suficiente
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
        r.add(new ReservaTipoHabitacion(1, habDoble));
        r.add(new ReservaTipoHabitacion(1, habIndividual));
        Reserva reservaValida = new Reserva(entrada, salida, r, hotelBahia); 
        reservaValida.setId(1L);

        List<DisponibilidadTipo> disponibilidad = new LinkedList<DisponibilidadTipo>();
        disponibilidad.add(new DisponibilidadTipo(habDoble.getTipo(), habDoble.getDisponibles(), habDoble.getPrecioPorNoche()));
        disponibilidad.add(new DisponibilidadTipo(habIndividual.getTipo(), habIndividual.getDisponibles(), habIndividual.getPrecioPorNoche()));

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenReturn(disponibilidad);
        when(reservasDAO.creaReserva(reservaValida)).thenReturn(reservaValida);

        // invocamos el metodo a probar
        Reserva resultado = sut.bloqueaHabitaciones(reservaValida);

        // Comprobamos que el resultado es el esperado
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(EstadoReserva.BLOQUEADA, resultado.getEstado());
        assertEquals(300.0, resultado.getImporte());
        // Comprobamos que se han realizado las llamadas a los metodos esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        verify(reservasDAO).creaReserva(reservaValida);
        verify(timerService).createSingleActionTimer(eq(600000L), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U03() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-03: sin disponibilidad suficiente en el hotel
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaSinDisponibilidad = new Reserva(entrada, salida, List.of(r), hotelBahia); 
        reservaSinDisponibilidad.setId(1L);

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenThrow(new HotelException("No hay disponibilidad, pruebe otras fechas"));

        // Comprobamos que el resultado es el esperado
        ReservaException e = assertThrows(ReservaException.class, () -> {sut.bloqueaHabitaciones(reservaSinDisponibilidad);});
        assertEquals("No hay disponibilidad, pruebe otras fechas", e.getMessage());
        // Comprobamos que se han realizado las llamadas esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U04() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-04: sin disponibilidad suficiente para el tipo solicitado
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaExcedePlazas = new Reserva(entrada, salida, List.of(r), hotelBahia); 
        reservaExcedePlazas.setId(1L);
        DisponibilidadTipo dispDoble = new DisponibilidadTipo(TipoHabitacion.DOBLE, 1, 100.0);

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenReturn(List.of(dispDoble));

        // Comprobamos que el resultado es el esperado
        ReservaException e = assertThrows(ReservaException.class, () -> {sut.bloqueaHabitaciones(reservaExcedePlazas);});
        assertEquals("Habitación de tipo DOBLE no disponible", e.getMessage());
        // Comprobamos que se han realizado las llamadas esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }
    
    @Test 
    public void testBloqueaHabitaciones_U05() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-05: varios tipos solicitados y uno sin disponibilidad
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
        r.add(new ReservaTipoHabitacion(1, habDoble));
        r.add(new ReservaTipoHabitacion(1, habIndividual));
        Reserva reservaVariosTipos = new Reserva(entrada, salida, r, hotelBahia); 
        reservaVariosTipos.setId(1L);

        DisponibilidadTipo dispDoble = new DisponibilidadTipo(TipoHabitacion.DOBLE, 5, 100.0);

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenReturn(List.of(dispDoble));

        // Comprobamos que el resultado es el esperado
        ReservaException e = assertThrows(ReservaException.class, () -> {sut.bloqueaHabitaciones(reservaVariosTipos);});
        assertEquals("Habitación de tipo INDIVIDUAL no disponible", e.getMessage());
        // Comprobamos que se han realizado las llamadas a los metodos esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U06() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-06: número de habitaciones introducido de un tipo es negativo
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
        r.add(new ReservaTipoHabitacion(1, habDoble));
        r.add(new ReservaTipoHabitacion(-1, habIndividual));
        Reserva reservaNegativa = new Reserva(entrada, salida, r, hotelBahia); 
        reservaNegativa.setId(1L);

        // Comprobamos que el resultado es el esperado
        ReservaException e = assertThrows(ReservaException.class, () -> {sut.bloqueaHabitaciones(reservaNegativa);});
        assertEquals("Número de habitaciones no válido", e.getMessage());
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(consultaHoteles, never()).consultarDisponibilidad(anyLong(), any(), any());
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U07() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-07: no se solicita ninguna habitación
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
        r.add(new ReservaTipoHabitacion(0, habDoble));
        r.add(new ReservaTipoHabitacion(0, habIndividual));
        Reserva reservaVacia = new Reserva(entrada, salida, r, hotelBahia); 
        reservaVacia.setId(1L);

        // Comprobamos que el resultado es el esperado
        ReservaException e = assertThrows(ReservaException.class, () -> {sut.bloqueaHabitaciones(reservaVacia);});
        assertEquals("No se ha solicitado ninguna habitación", e.getMessage());
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(consultaHoteles, never()).consultarDisponibilidad(anyLong(), any(), any());
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U08() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-08: error de acceso a datos al consultar la disponibilidad
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaValida = new Reserva(entrada, salida, List.of(r), hotelBahia); 
        reservaValida.setId(1L);

        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenThrow(new AccesoDatosException("Error en acceso a datos"));

        // Comprobamos que el resultado es el esperado
        AccesoDatosException e = assertThrows(AccesoDatosException.class, () -> {sut.bloqueaHabitaciones(reservaValida);});
        assertEquals("Error en acceso a datos", e.getMessage());
        // Comprobamos que se han realizado las llamadas esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(reservasDAO, never()).creaReserva(any());
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }

    @Test 
    public void testBloqueaHabitaciones_U09() throws ReservaException, HotelException, AccesoDatosException {

        // Caso U-09: error de acceso a datos al persistir en la DAO
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);

        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaValida = new Reserva(entrada, salida, List.of(r), hotelBahia); 
        reservaValida.setId(1L);
        DisponibilidadTipo dispDoble = new DisponibilidadTipo(TipoHabitacion.DOBLE, 5, 100.0);


        when(consultaHoteles.consultarDisponibilidad(1L, entrada, salida)).thenReturn(List.of(dispDoble));
        when(reservasDAO.creaReserva(reservaValida)).thenThrow(new AccesoDatosException("Error en acceso a datos"));

        // Comprobamos que el resultado es el esperado
        AccesoDatosException e = assertThrows(AccesoDatosException.class, () -> {sut.bloqueaHabitaciones(reservaValida);});
        assertEquals("Error en acceso a datos", e.getMessage());
        // Comprobamos que se han realizado las llamadas esperadas
        verify(consultaHoteles).consultarDisponibilidad(1L, entrada, salida);
        verify(reservasDAO).creaReserva(reservaValida);
        // Comprobamos que no se hayan realizado las llamadas especificadas en el plan
        verify(timerService, never()).createSingleActionTimer(anyLong(), any(TimerConfig.class));
    }


}
