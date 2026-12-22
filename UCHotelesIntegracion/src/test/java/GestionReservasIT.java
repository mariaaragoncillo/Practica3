import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.businessLayer.IGestionReservasRemote;
import es.unican.ps.daoLayer.IHotelesDAORemote;
import es.unican.ps.daoLayer.IReservasDAORemote;
import es.unican.ps.entities.*;
import es.unican.ps.exceptions.HotelException;
import es.unican.ps.exceptions.ReservaException;
import jakarta.ejb.embeddable.EJBContainer;

public class GestionReservasIT {

	private static EJBContainer ec;
	private static IGestionReservasRemote sut;
	private static IHotelesDAORemote hotelesDAO;
	private static IReservasDAORemote reservasDAO;

	private Hotel hotel;
	private Habitacion habDoble;
	private Habitacion habIndividual;

	@BeforeAll
	public static void initContainer() throws Exception {
		Map<String, Object> properties = new HashMap<String, Object>();
		properties.put("org.glassfish.ejb.embedded.glassfish.installation.root", System.getenv("GLASSFISH_HOME"));

		// Creación del EJBContainer con propiedades
		ec = EJBContainer.createEJBContainer(properties);

		// Buscamos los EJB que necesitamos a través de JNDI
		sut = (IGestionReservasRemote) ec.getContext().lookup("java:global/ejb-app/UCHotelesBusiness-1_0-SNAPSHOT/GestionReservas!es.unican.ps.businessLayer.IGestionReservasRemote");
		hotelesDAO = (IHotelesDAORemote) ec.getContext().lookup("java:global/ejb-app/UCHotelesDAO-1_0-SNAPSHOT/HotelesDAO!es.unican.ps.daoLayer.IHotelesDAORemote");
		reservasDAO = (IReservasDAORemote) ec.getContext().lookup("java:global/ejb-app/UCHotelesDAO-1_0-SNAPSHOT/ReservasDAO!es.unican.ps.daoLayer.IReservasDAORemote");
	}

	@AfterAll
	public static void closeContainer() throws Exception {
		// Cerramos el contenedor (Importante)
		if (ec != null) {
			ec.close();
		}
	}

	@BeforeEach
	public void setUp() throws Exception {

		Localidad santander = new Localidad();
		santander.setNombre("Santander");
		santander.setProvincia("Cantabria");
		santander.setCa("Cantabria");

		Hotel nuevo = new Hotel();
		nuevo.setNombre("Hotel Bahía");
		nuevo.setCategoria(Categoria.STAR_4);
		nuevo.setDireccion("C. Cádiz 22");		
		nuevo.setLocalidad(santander);
		nuevo.setHabitaciones(new LinkedList<Habitacion>());

		hotel = hotelesDAO.creaHotel(nuevo);
		habDoble = hotelesDAO.anhadeHabitacion(new Habitacion(5, TipoHabitacion.DOBLE, 100.0), hotel.getId());
		habIndividual = hotelesDAO.anhadeHabitacion(new Habitacion(5, TipoHabitacion.INDIVIDUAL, 50.0), hotel.getId());
	}

	@AfterEach
	public void tearDown() throws Exception {
		// Dejamos la BBDD de pruebas vacia para el siguiente test
		for (Reserva r : reservasDAO.reservas()) {
			reservasDAO.eliminaReserva(r);
		}
		hotelesDAO.eliminaHabitacion(habDoble, hotel.getId());
		hotelesDAO.eliminaHabitacion(habIndividual, hotel.getId());
		hotelesDAO.eliminaHotel(hotel);
	}

	// Tests de integracion para el metodo bloqueaHabitaciones
	@Test
	public void testBloqueaHabitaciones_I01() throws Exception {

		// Caso I-01: Bloqueo exitoso con un tipo de habitacion y disponibilidad suficiente 
		Reserva reserva = new Reserva(LocalDate.now().plusDays(5), LocalDate.now().plusDays(7),
				new LinkedList<ReservaTipoHabitacion>(List.of(new ReservaTipoHabitacion(2, habDoble))), hotel);

		Reserva result = sut.bloqueaHabitaciones(reserva);

		// Comprobamos que el resultado del metodo es correcto
		assertNotNull(result.getId());
		assertEquals(EstadoReserva.BLOQUEADA, result.getEstado());
		assertEquals(400.0, result.getImporte());

		// Y comprobamos que la reserva bloqueada persiste correctamente en la BBDD
		Reserva reservaBBDD = reservasDAO.reservaPorId(result.getId());
		assertEquals(EstadoReserva.BLOQUEADA, reservaBBDD.getEstado());
		assertEquals(400.0, reservaBBDD.getImporte());
		assertEquals(reserva.getFechaEntrada(), reservaBBDD.getFechaEntrada());
		assertEquals(reserva.getFechaSalida(), reservaBBDD.getFechaSalida());
		assertEquals(hotel.getId(), reservaBBDD.getHotel().getId());
		assertEquals(1, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I02() throws Exception {

		// Caso I-02: Bloqueo exitoso con varios tipos de habitacion y disponibilidad suficiente 
		List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
		r.add(new ReservaTipoHabitacion(1, habDoble));
		r.add(new ReservaTipoHabitacion(1, habIndividual));
		Reserva reserva = new Reserva(LocalDate.now().plusDays(5), LocalDate.now().plusDays(7), r, hotel);

		Reserva result = sut.bloqueaHabitaciones(reserva);

		// Comprobamos que el resultado del metodo es correcto
		assertNotNull(result.getId());
		assertEquals(EstadoReserva.BLOQUEADA, result.getEstado());
		assertEquals(300.0, result.getImporte());

		// Y comprobamos que la reserva bloqueada persiste correctamente en la BBDD
		Reserva reservaBBDD = reservasDAO.reservaPorId(result.getId());
		assertEquals(EstadoReserva.BLOQUEADA, reservaBBDD.getEstado());
		assertEquals(300.0, reservaBBDD.getImporte());
		assertEquals(1, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I03() throws Exception {

		// Caso I-03: Sin disponibilidad en el hotel
		LocalDate entrada = LocalDate.now().plusDays(5);
		LocalDate salida = LocalDate.now().plusDays(7);

		List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
		r.add(new ReservaTipoHabitacion(5, habDoble));
		r.add(new ReservaTipoHabitacion(5, habIndividual));
		Reserva existente = new Reserva(entrada, salida, r, hotel);
		existente.setEstado(EstadoReserva.CONFIRMADA);
		existente.setImporte(existente.importe());
		reservasDAO.creaReserva(existente);

		Reserva reserva = new Reserva(entrada, salida,
				new LinkedList<ReservaTipoHabitacion>(List.of(new ReservaTipoHabitacion(1, habDoble))), hotel);

		ReservaException e = assertThrows(ReservaException.class, () -> sut.bloqueaHabitaciones(reserva));

		// Comprobamos que el resultado del metodo es el esperado
		assertEquals("No hay disponibilidad, pruebe otras fechas", e.getMessage());
		assertInstanceOf(HotelException.class, e.getCause());

		// Comprobamos que no se ha creado ninguna reserva nueva (solo existe la inicial)
		assertEquals(1, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I04() throws Exception {

		// Caso I-04: Sin disponibilidad suficiente para el tipo solicitado
		LocalDate entrada = LocalDate.now().plusDays(5);
		LocalDate salida = LocalDate.now().plusDays(7);

		Reserva existente = new Reserva(entrada, salida,
				new LinkedList<ReservaTipoHabitacion>(List.of(new ReservaTipoHabitacion(4, habDoble))), hotel);
		existente.setEstado(EstadoReserva.CONFIRMADA);
		existente.setImporte(existente.importe());
		reservasDAO.creaReserva(existente);

		Reserva reserva = new Reserva(entrada, salida,
				new LinkedList<ReservaTipoHabitacion>(List.of(new ReservaTipoHabitacion(2, habDoble))), hotel);

		ReservaException e = assertThrows(ReservaException.class, () -> sut.bloqueaHabitaciones(reserva));

		// Comprobamos que el resultado del metodo es el esperado
		assertEquals("Habitación de tipo DOBLE no disponible", e.getMessage());

		// Comprobamos que no se ha creado ninguna reserva nueva (solo existe la inicial)
		assertEquals(1, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I05() throws Exception {

		// Caso I-05: Varios tipos solicitados y uno sin disponibilidad
		LocalDate entrada = LocalDate.now().plusDays(5);
		LocalDate salida = LocalDate.now().plusDays(7);

		Reserva existente = new Reserva(entrada, salida,
				new LinkedList<ReservaTipoHabitacion>(List.of(new ReservaTipoHabitacion(5, habIndividual))), hotel);
		existente.setEstado(EstadoReserva.CONFIRMADA);
		existente.setImporte(existente.importe());
		reservasDAO.creaReserva(existente);

		List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
		r.add(new ReservaTipoHabitacion(1, habDoble));
		r.add(new ReservaTipoHabitacion(1, habIndividual));
		Reserva reserva = new Reserva(entrada, salida, r, hotel);

		ReservaException e = assertThrows(ReservaException.class, () -> sut.bloqueaHabitaciones(reserva));

		// Comprobamos que el resultado del metodo es el esperado
		assertEquals("Habitación de tipo INDIVIDUAL no disponible", e.getMessage());

		// Comprobamos que no se ha creado ninguna reserva nueva (solo existe la inicial)
		assertEquals(1, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I06() throws Exception {

		// Caso I-06: El numero de habitaciones introducido de un tipo es negativo
		List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
		r.add(new ReservaTipoHabitacion(1, habDoble));
		r.add(new ReservaTipoHabitacion(-1, habIndividual));
		Reserva reserva = new Reserva(LocalDate.now().plusDays(5), LocalDate.now().plusDays(7), r, hotel);

		ReservaException e = assertThrows(ReservaException.class, () -> sut.bloqueaHabitaciones(reserva));

		// Comprobamos que el resultado del metodo es el esperado
		assertEquals("Número de habitaciones no válido", e.getMessage());

		// Comprobamos que no se ha guardado nada en la BBDD
		assertEquals(0, reservasDAO.reservas().size());
	}

	@Test
	public void testBloqueaHabitaciones_I07() throws Exception {

		// Caso I-07: No se solicita ninguna habitacion
		List<ReservaTipoHabitacion> r = new LinkedList<ReservaTipoHabitacion>();
		r.add(new ReservaTipoHabitacion(0, habDoble));
		r.add(new ReservaTipoHabitacion(0, habIndividual));
		Reserva reserva = new Reserva(LocalDate.now().plusDays(5), LocalDate.now().plusDays(7), r, hotel);

		ReservaException e = assertThrows(ReservaException.class, () -> sut.bloqueaHabitaciones(reserva));

		// Comprobamos que el resultado del metodo es el esperado
		assertEquals("No se ha solicitado ninguna habitación", e.getMessage());

		// Comprobamos que no se ha guardado nada en la BBDD
		assertEquals(0, reservasDAO.reservas().size());
	}

}
