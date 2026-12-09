package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.config.ConexionBD;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.DatosInvalidosException;
import cl.duoc.tecnofix.model.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para MySQL de ClienteDAO utilizando sentencias parametrizadas.
 */
public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_SELECT_BY_RUT =
            "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo ASC";

    @Override
    public void guardar(Cliente cliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            int filas = ps.executeUpdate();
            if (filas <= 0) {
                throw new PersistenciaException("No se pudo registrar el cliente en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());

            int filas = ps.executeUpdate();
            if (filas <= 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + cliente.getRut() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
            return null;
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al buscar cliente por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException, DatosInvalidosException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}
