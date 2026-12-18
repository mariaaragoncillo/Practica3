package es.unican.ps;

import java.util.List;

import es.unican.ps.daoLayer.IHotelesDAOLocal;
import es.unican.ps.daoLayer.IHotelesDAORemote;
import es.unican.ps.entities.Habitacion;
import es.unican.ps.entities.Hotel;
import es.unican.ps.entities.Localidad;
import es.unican.ps.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

@Stateless
public class HotelesDAO implements IHotelesDAOLocal, IHotelesDAORemote {

    private static final String ERROR_ACCESO = "Error en acceso a datos";

    @PersistenceContext(unitName = "UCHotelesPU")
    private EntityManager em;

    @Override 
    public Hotel creaHotel(Hotel hotel) throws AccesoDatosException {
        try {
            em.persist(hotel);
            return hotel;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Hotel modificaHotel(Hotel hotel) throws AccesoDatosException {
        try {
            Hotel modificado = em.merge(hotel);
            return modificado;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Hotel eliminaHotel(Hotel hotel) throws AccesoDatosException {
        try {
            Hotel h = em.find(Hotel.class, hotel.getId());
            if (h == null) {
                throw new AccesoDatosException(ERROR_ACCESO);
            }
            em.remove(h);
            return h;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Hotel hotelPorId(Long id) throws AccesoDatosException {
        try {
            return em.find(Hotel.class, id);
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Habitacion anhadeHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException {
        try {
            Hotel h = em.find(Hotel.class, idHotel);
            if (h == null) {
                return null;
            }
            em.persist(habitacion);
            h.getHabitaciones().add(habitacion);
            return habitacion;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Habitacion modificaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException {
        try {
            // la habitacion debe pertenecer al hotel indicado
            Hotel h = em.find(Hotel.class, idHotel);
            if (h == null || h.habitacionPorId(habitacion.getId()) == null) {
                throw new AccesoDatosException(ERROR_ACCESO);
            }
            Habitacion modificada = em.merge(habitacion);
            return modificada;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Habitacion eliminaHabitacion(Habitacion habitacion, Long idHotel) throws AccesoDatosException {
        try {
            // la habitacion debe pertenecer al hotel indicado
            Hotel h = em.find(Hotel.class, idHotel);
            if (h == null) {
                throw new AccesoDatosException(ERROR_ACCESO);
            }
            Habitacion existente = h.habitacionPorId(habitacion.getId());
            if (existente == null) {
                throw new AccesoDatosException(ERROR_ACCESO);
            }
            h.getHabitaciones().remove(existente);
            em.remove(existente);
            return existente;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Hotel> hoteles() throws AccesoDatosException {
        try {
            TypedQuery<Hotel> q = em.createQuery("SELECT h FROM Hotel h", Hotel.class);
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Hotel> hotelPorNombre(String nombre) throws AccesoDatosException {
        try {
            TypedQuery<Hotel> q = em.createQuery("SELECT h FROM Hotel h WHERE h.nombre = :nombre", Hotel.class);
            q.setParameter("nombre", nombre);
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Hotel> hotelesPorLocalidad(Localidad localidad) throws AccesoDatosException {
        try {
            TypedQuery<Hotel> q = em.createQuery("SELECT h FROM Hotel h WHERE h.localidad.nombre = :localidad", Hotel.class);
            q.setParameter("localidad", localidad.getNombre());
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

}
