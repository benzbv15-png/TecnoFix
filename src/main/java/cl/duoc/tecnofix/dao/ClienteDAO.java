package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.PersistenciaException;

import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Cliente.
 */
public interface ClienteDAO {

    void guardar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    List<Cliente> listarTodos() throws PersistenciaException;
}
