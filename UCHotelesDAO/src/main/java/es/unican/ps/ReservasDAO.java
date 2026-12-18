package es.unican.ps;

import java.util.List;

import es.unican.ps.daoLayer.IReservasDAOLocal;
import es.unican.ps.daoLayer.IReservasDAORemote;
import es.unican.ps.entities.Reserva;
import es.unican.ps.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

@Stateless
public class ReservasDAO implements IReservasDAOLocal, IReservasDAORemote {

    private static final String ERROR_ACCESO = "Error en acceso a datos";

    @PersistenceContext(unitName = "UCHotelesPU")
    private EntityManager em;

    @Override 
    public Reserva creaReserva(Reserva reserva) throws AccesoDatosException {
        try {
            em.persist(reserva);
            return reserva;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Reserva modificaReserva(Reserva reserva) throws AccesoDatosException {
        try {
            Reserva modificada = em.merge(reserva);
            return modificada;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Reserva eliminaReserva(Reserva reserva) throws AccesoDatosException {
        try {
            Reserva r = em.find(Reserva.class, reserva.getId());
            if (r == null) {
                throw new AccesoDatosException("ERROR_ACCESO");
            }
            em.remove(r);
            return r;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Reserva reservaPorId(Long id) throws AccesoDatosException {
        try {
            return em.find(Reserva.class, id);
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Reserva> reservasPorHotel(Long idHotel) throws AccesoDatosException {
        try {
            TypedQuery<Reserva> q = em.createQuery("SELECT r FROM Reserva r WHERE r.hotel.id = :idHotel", Reserva.class);
            q.setParameter("idHotel", idHotel);
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Reserva> reservas() throws AccesoDatosException {
        try {
            TypedQuery<Reserva> q = em.createQuery("SELECT r FROM Reserva r", Reserva.class);
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

}
