package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.ClienteDAO;
import cl.duoc.tecnofix.dao.DispositivoDAO;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.DatosInvalidosException;
import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.LimiteClienteException;
import cl.duoc.tecnofix.model.PersistenciaException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Capa Repository que centraliza las operaciones CRUD, la colección en memoria sincronizada
 * y la regla de negocio R2 (máximo 3 dispositivos por cliente).
 * Opera únicamente mediante las interfaces DAO sin conocer la implementación concreta.
 */
public class DispositivoRepository {

    public static final int MAX_DISPOSITIVOS_POR_CLIENTE = 3;

    private final DispositivoDAO dispositivoDAO;
    private final ClienteDAO clienteDAO;
    private final List<Dispositivo> dispositivos;

    public DispositivoRepository(DispositivoDAO dispositivoDAO, ClienteDAO clienteDAO) {
        this.dispositivoDAO = dispositivoDAO;
        this.clienteDAO = clienteDAO;
        this.dispositivos = new ArrayList<>();
    }

    /**
     * Carga todos los dispositivos desde la base de datos y sincroniza la colección tipada.
     */
    public List<Dispositivo> cargarTodos() throws PersistenciaException {
        List<Dispositivo> desdeBD = dispositivoDAO.listarTodos();
        dispositivos.clear();
        dispositivos.addAll(desdeBD);
        return Collections.unmodifiableList(dispositivos);
    }

    /**
     * Retorna la colección tipada actual en memoria.
     */
    public List<Dispositivo> obtenerListaActual() {
        return Collections.unmodifiableList(dispositivos);
    }

    /**
     * Registra un dispositivo nuevo validando unicidad de código y la regla R2 (máximo 3 por cliente).
     */
    public void registrarDispositivo(Dispositivo dispositivo, boolean registrarClienteNuevo)
            throws DatosInvalidosException, LimiteClienteException, PersistenciaException {

        if (dispositivoDAO.buscarPorCodigo(dispositivo.getCodigo()) != null) {
            throw new DatosInvalidosException(
                    "Ya existe un dispositivo registrado con el código " + dispositivo.getCodigo() + ".");
        }

        Cliente cliente = dispositivo.getCliente();
        if (registrarClienteNuevo) {
            Cliente existente = clienteDAO.buscarPorRut(cliente.getRut());
            if (existente != null) {
                throw new DatosInvalidosException(
                        "Ya existe un cliente registrado con el RUT " + cliente.getRut()
                                + ". Selecciónelo en la lista de clientes existentes.");
            }
            clienteDAO.guardar(cliente);
        } else {
            int cantidadActual = dispositivoDAO.contarPorCliente(cliente.getRut());
            if (cantidadActual >= MAX_DISPOSITIVOS_POR_CLIENTE) {
                throw new LimiteClienteException(
                        "El cliente " + cliente.getNombreCompleto() + " (" + cliente.getRut()
                                + ") ya alcanzó el máximo permitido de "
                                + MAX_DISPOSITIVOS_POR_CLIENTE + " dispositivos registrados.");
            }
        }

        dispositivoDAO.guardar(dispositivo);
        dispositivos.add(dispositivo);
    }

    /**
     * Actualiza un dispositivo existente, validando R2 si cambia de cliente asociado.
     */
    public void actualizarDispositivo(Dispositivo dispositivo, String rutClienteAnterior, boolean registrarClienteNuevo)
            throws DatosInvalidosException, LimiteClienteException, PersistenciaException {

        Cliente clienteNuevo = dispositivo.getCliente();
        if (registrarClienteNuevo) {
            Cliente existente = clienteDAO.buscarPorRut(clienteNuevo.getRut());
            if (existente != null) {
                throw new DatosInvalidosException(
                        "Ya existe un cliente registrado con el RUT " + clienteNuevo.getRut()
                                + ". Selecciónelo en la lista de clientes existentes.");
            }
            clienteDAO.guardar(clienteNuevo);
        } else if (rutClienteAnterior != null && !rutClienteAnterior.equals(clienteNuevo.getRut())) {
            int cantidadDestino = dispositivoDAO.contarPorCliente(clienteNuevo.getRut());
            if (cantidadDestino >= MAX_DISPOSITIVOS_POR_CLIENTE) {
                throw new LimiteClienteException(
                        "El cliente " + clienteNuevo.getNombreCompleto() + " (" + clienteNuevo.getRut()
                                + ") ya alcanzó el máximo de " + MAX_DISPOSITIVOS_POR_CLIENTE + " dispositivos.");
            }
        }

        dispositivoDAO.actualizar(dispositivo);
        dispositivos.removeIf(d -> d.getCodigo().equals(dispositivo.getCodigo()));
        dispositivos.add(dispositivo);
    }

    /**
     * Elimina un dispositivo por su código tanto en BD como en la colección en memoria.
     */
    public void eliminarDispositivo(String codigo) throws PersistenciaException {
        dispositivoDAO.eliminar(codigo);
        dispositivos.removeIf(d -> d.getCodigo().equals(codigo));
    }

    /**
     * Lista todos los clientes almacenados en la base de datos.
     */
    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    /**
     * Calcula la suma de los costos estimados invocando polimórficamente calcularCostoReparacion()
     * sobre la colección List<Dispositivo> (C2 + Indicador I4).
     */
    public int calcularTotalCostos() {
        int total = 0;
        for (Dispositivo d : dispositivos) {
            total += d.calcularCostoReparacion();
        }
        return total;
    }

    /**
     * Retorna la cantidad total de dispositivos registrados (Indicador I4).
     */
    public int contarTotalDispositivos() {
        return dispositivos.size();
    }
}
