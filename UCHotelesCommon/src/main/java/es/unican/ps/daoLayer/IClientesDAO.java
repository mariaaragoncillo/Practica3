package es.unican.ps.daoLayer;

import java.util.List;

import es.unican.ps.entities.Cliente;
import es.unican.ps.exceptions.AccesoDatosException;

public interface IClientesDAO {

    public Cliente creaCliente(Cliente cliente) throws AccesoDatosException;

    public Cliente modificaCliente(Cliente cliente) throws AccesoDatosException;

    public Cliente eliminaCliente(Cliente cliente) throws AccesoDatosException;

    public Cliente clientePorId(Long idCliente) throws AccesoDatosException;

    public Cliente clientePorDni(String dni) throws AccesoDatosException;

    public List<Cliente> clientes() throws AccesoDatosException;

}
