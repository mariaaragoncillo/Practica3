package es.unican.ps;

import java.util.List;

import es.unican.ps.daoLayer.IClientesDAOLocal;
import es.unican.ps.daoLayer.IClientesDAORemote;
import es.unican.ps.entities.Cliente;
import es.unican.ps.exceptions.AccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

@Stateless
public class ClientesDAO implements IClientesDAOLocal, IClientesDAORemote {

    private static final String ERROR_ACCESO = "Error en acceso a datos";

    @PersistenceContext(unitName = "UCHotelesPU")
    private EntityManager em;

    @Override 
    public Cliente creaCliente(Cliente cliente) throws AccesoDatosException {
        try {
            // hacemos el cliente persistente
            em.persist(cliente);
            return cliente;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Cliente modificaCliente(Cliente cliente) throws AccesoDatosException {
        try {
            Cliente modificado = em.merge(cliente);
            return modificado;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Cliente eliminaCliente(Cliente cliente) throws AccesoDatosException {
        try {
            Cliente c = em.find(Cliente.class, cliente.getId());
            if (c == null) {
                throw new AccesoDatosException(ERROR_ACCESO);
            }
            em.remove(c);
            return c;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Cliente clientePorId(Long idCliente) throws AccesoDatosException {
        try {
            return em.find(Cliente.class, idCliente);
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public Cliente clientePorDni(String dni) throws AccesoDatosException {
        try {
            TypedQuery<Cliente> q = em.createQuery("SELECT c FROM Cliente c WHERE c.dni = :dni", Cliente.class);
            q.setParameter("dni", dni);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

    @Override 
    public List<Cliente> clientes() throws AccesoDatosException {
        try {
            TypedQuery<Cliente> q = em.createQuery("SELECT c FROM Cliente c", Cliente.class);
            return q.getResultList();
        } catch (PersistenceException e) {
            throw new AccesoDatosException(ERROR_ACCESO, e);
        }
    }

}
