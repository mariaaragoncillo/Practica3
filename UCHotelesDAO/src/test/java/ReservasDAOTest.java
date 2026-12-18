import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import es.unican.ps.ReservasDAO;
import es.unican.ps.entities.*;
import es.unican.ps.exceptions.AccesoDatosException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

public class ReservasDAOTest {

    private static final String ERROR_ACCESO = "Error en acceso a datos";

    @Mock
    private EntityManager em;

    @InjectMocks
    private ReservasDAO sut;

    private Hotel hotelBahia;
    private Habitacion habDoble;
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

        hoy = LocalDate.now();
    }

    @Test
    public void testCreaReserva_D01() throws AccesoDatosException {

        // Caso D-01: Persistencia exitosa de una reserva válida
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);
        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaValida = new Reserva(entrada, salida, List.of(r), hotelBahia);
        reservaValida.setId(1L);
        reservaValida.setEstado(EstadoReserva.BLOQUEADA);
        reservaValida.setImporte(400.0);

        // invocamos el método a probar
        Reserva resultado = sut.creaReserva(reservaValida);

        // Comprobamos que el resultado es el esperado
        assertSame(reservaValida, resultado);
        assertEquals(EstadoReserva.BLOQUEADA, resultado.getEstado());
        assertEquals(400.0, resultado.getImporte());

        // Comprobamos que se llama al método esperado
        verify(em).persist(reservaValida);
        // Comprobamos que no se hace ninguna otra llamada
        verifyNoMoreInteractions(em);

    }

    @Test
    public void testCreaReserva_D02() throws AccesoDatosException {

        // Caso D-02: La reserva ya existe en la base de datos
        Reserva reservaDuplicada = new Reserva();
        reservaDuplicada.setId(10L);

        EntityExistsException causa = new EntityExistsException();
        doThrow(causa).when(em).persist(reservaDuplicada);

        // Comprobamos que el resultado es el esperado
        AccesoDatosException e = assertThrows(AccesoDatosException.class, () -> {sut.creaReserva(reservaDuplicada);});
        assertEquals(ERROR_ACCESO, e.getMessage());
        assertSame(causa, e.getCause());

        // Comprobamos que se llama al método esperado
        verify(em).persist(reservaDuplicada);
        // Comprobamos que no se hace ninguna otra llamada
        verifyNoMoreInteractions(em);
    }

    @Test
    public void testCreaReserva_D03() throws AccesoDatosException {

        // Caso D-03: Error de conexión o fallo de persistencia en EntityManager
        LocalDate entrada = hoy.plusDays(5);
        LocalDate salida = hoy.plusDays(7);
        ReservaTipoHabitacion r = new ReservaTipoHabitacion(2, habDoble);
        Reserva reservaValida = new Reserva(entrada, salida, List.of(r), hotelBahia);
        reservaValida.setId(1L);
        reservaValida.setEstado(EstadoReserva.BLOQUEADA);
        reservaValida.setImporte(400.0);

        PersistenceException causa = new PersistenceException();
        doThrow(causa).when(em).persist(reservaValida);

        // Comprobamos que el resultado es el esperado
        AccesoDatosException e = assertThrows(AccesoDatosException.class, () -> {sut.creaReserva(reservaValida);});
        assertEquals(ERROR_ACCESO, e.getMessage());
        assertSame(causa, e.getCause());

        // Comprobamos que se llama al método esperado
        verify(em).persist(reservaValida);
        // Comprobamos que no se hace ninguna otra llamada
        verifyNoMoreInteractions(em);
    }
}
