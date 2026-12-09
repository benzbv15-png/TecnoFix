package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.PersistenciaException;

import java.util.List;

/**
 * Contrato de acceso a datos para la jerarquía Dispositivo (Notebook y Smartphone).
 */
public interface DispositivoDAO {

    void guardar(Dispositivo dispositivo) throws PersistenciaException;

    void actualizar(Dispositivo dispositivo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Dispositivo> listarTodos() throws PersistenciaException;

    Dispositivo buscarPorCodigo(String codigo) throws PersistenciaException;

    int contarPorCliente(String rutCliente) throws PersistenciaException;
}
