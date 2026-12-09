package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.config.ConexionBD;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.DanoPantalla;
import cl.duoc.tecnofix.model.DatosInvalidosException;
import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.EstadoOrden;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.PersistenciaException;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.model.TipoAlmacenamiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC para MySQL de DispositivoDAO con sentencias parametrizadas y transacciones.
 */
public class DispositivoDAOMySQL implements DispositivoDAO {

    private static final String SQL_INSERT_DISPOSITIVO =
            "INSERT INTO dispositivo (codigo, tipo_dispositivo, marca, modelo, anio, descripcion_falla, estado, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_NOTEBOOK =
            "INSERT INTO notebook (codigo_dispositivo, memoria_ram, tipo_almacenamiento) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_SMARTPHONE =
            "INSERT INTO smartphone (codigo_dispositivo, tamano_pantalla, dano_pantalla) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_DISPOSITIVO =
            "UPDATE dispositivo SET marca = ?, modelo = ?, anio = ?, descripcion_falla = ?, estado = ?, rut_cliente = ? "
                    + "WHERE codigo = ?";
    private static final String SQL_UPDATE_NOTEBOOK =
            "UPDATE notebook SET memoria_ram = ?, tipo_almacenamiento = ? WHERE codigo_dispositivo = ?";
    private static final String SQL_UPDATE_SMARTPHONE =
            "UPDATE smartphone SET tamano_pantalla = ?, dano_pantalla = ? WHERE codigo_dispositivo = ?";

    private static final String SQL_DELETE_DISPOSITIVO =
            "DELETE FROM dispositivo WHERE codigo = ?";

    private static final String SQL_SELECT_BASE =
            "SELECT d.codigo, d.tipo_dispositivo, d.marca, d.modelo, d.anio, d.descripcion_falla, d.estado, "
                    + "c.rut, c.nombre_completo, c.telefono, "
                    + "n.memoria_ram, n.tipo_almacenamiento, "
                    + "s.tamano_pantalla, s.dano_pantalla "
                    + "FROM dispositivo d "
                    + "INNER JOIN cliente c ON d.rut_cliente = c.rut "
                    + "LEFT JOIN notebook n ON d.codigo = n.codigo_dispositivo "
                    + "LEFT JOIN smartphone s ON d.codigo = s.codigo_dispositivo ";

    private static final String SQL_SELECT_ALL = SQL_SELECT_BASE + "ORDER BY d.codigo ASC";
    private static final String SQL_SELECT_BY_CODIGO = SQL_SELECT_BASE + "WHERE d.codigo = ?";
    private static final String SQL_COUNT_BY_CLIENTE =
            "SELECT COUNT(*) AS total FROM dispositivo WHERE rut_cliente = ?";

    @Override
    public void guardar(Dispositivo dispositivo) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            String tipoSql = (dispositivo instanceof Notebook) ? "NOTEBOOK" : "SMARTPHONE";

            try (PreparedStatement psDisp = conn.prepareStatement(SQL_INSERT_DISPOSITIVO)) {
                psDisp.setString(1, dispositivo.getCodigo());
                psDisp.setString(2, tipoSql);
                psDisp.setString(3, dispositivo.getMarca());
                psDisp.setString(4, dispositivo.getModelo());
                psDisp.setInt(5, dispositivo.getAnio());
                psDisp.setString(6, dispositivo.getDescripcionFalla());
                psDisp.setString(7, dispositivo.getEstado().name());
                psDisp.setString(8, dispositivo.getCliente().getRut());

                if (psDisp.executeUpdate() <= 0) {
                    throw new PersistenciaException("No se insertó el registro en la tabla dispositivo.");
                }
            }

            if (dispositivo instanceof Notebook notebook) {
                try (PreparedStatement psNb = conn.prepareStatement(SQL_INSERT_NOTEBOOK)) {
                    psNb.setString(1, notebook.getCodigo());
                    psNb.setInt(2, notebook.getMemoriaRam());
                    psNb.setString(3, notebook.getTipoAlmacenamiento().name());
                    if (psNb.executeUpdate() <= 0) {
                        throw new PersistenciaException("No se insertó el detalle en la tabla notebook.");
                    }
                }
            } else if (dispositivo instanceof Smartphone smartphone) {
                try (PreparedStatement psSp = conn.prepareStatement(SQL_INSERT_SMARTPHONE)) {
                    psSp.setString(1, smartphone.getCodigo());
                    psSp.setDouble(2, smartphone.getTamanoPantalla());
                    psSp.setString(3, smartphone.getDanoPantalla().name());
                    if (psSp.executeUpdate() <= 0) {
                        throw new PersistenciaException("No se insertó el detalle en la tabla smartphone.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al guardar el dispositivo en MySQL: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void actualizar(Dispositivo dispositivo) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psDisp = conn.prepareStatement(SQL_UPDATE_DISPOSITIVO)) {
                psDisp.setString(1, dispositivo.getMarca());
                psDisp.setString(2, dispositivo.getModelo());
                psDisp.setInt(3, dispositivo.getAnio());
                psDisp.setString(4, dispositivo.getDescripcionFalla());
                psDisp.setString(5, dispositivo.getEstado().name());
                psDisp.setString(6, dispositivo.getCliente().getRut());
                psDisp.setString(7, dispositivo.getCodigo());

                if (psDisp.executeUpdate() <= 0) {
                    throw new PersistenciaException(
                            "No se encontró el dispositivo " + dispositivo.getCodigo() + " para actualizar.");
                }
            }

            if (dispositivo instanceof Notebook notebook) {
                try (PreparedStatement psNb = conn.prepareStatement(SQL_UPDATE_NOTEBOOK)) {
                    psNb.setInt(1, notebook.getMemoriaRam());
                    psNb.setString(2, notebook.getTipoAlmacenamiento().name());
                    psNb.setString(3, notebook.getCodigo());
                    if (psNb.executeUpdate() <= 0) {
                        throw new PersistenciaException("No se actualizó el detalle del notebook.");
                    }
                }
            } else if (dispositivo instanceof Smartphone smartphone) {
                try (PreparedStatement psSp = conn.prepareStatement(SQL_UPDATE_SMARTPHONE)) {
                    psSp.setDouble(1, smartphone.getTamanoPantalla());
                    psSp.setString(2, smartphone.getDanoPantalla().name());
                    psSp.setString(3, smartphone.getCodigo());
                    if (psSp.executeUpdate() <= 0) {
                        throw new PersistenciaException("No se actualizó el detalle del smartphone.");
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al actualizar el dispositivo en MySQL: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_DISPOSITIVO)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas <= 0) {
                throw new PersistenciaException("No se encontró el dispositivo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dispositivo> listarTodos() throws PersistenciaException {
        List<Dispositivo> dispositivos = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dispositivos.add(mapearDispositivo(rs));
            }
            return dispositivos;
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al listar dispositivos desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Dispositivo buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_CODIGO)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDispositivo(rs);
                }
            }
            return null;
        } catch (SQLException | DatosInvalidosException e) {
            throw new PersistenciaException("Error al buscar dispositivo por código: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorCliente(String rutCliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_BY_CLIENTE)) {

            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar dispositivos por cliente: " + e.getMessage(), e);
        }
    }

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException, DatosInvalidosException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_dispositivo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        String falla = rs.getString("descripcion_falla");
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));

        if ("NOTEBOOK".equals(tipo)) {
            int ram = rs.getInt("memoria_ram");
            TipoAlmacenamiento almacenamiento = TipoAlmacenamiento.valueOf(rs.getString("tipo_almacenamiento"));
            return new Notebook(codigo, marca, modelo, anio, falla, estado, cliente, ram, almacenamiento);
        } else {
            double pantalla = rs.getDouble("tamano_pantalla");
            DanoPantalla dano = DanoPantalla.valueOf(rs.getString("dano_pantalla"));
            return new Smartphone(codigo, marca, modelo, anio, falla, estado, cliente, pantalla, dano);
        }
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error al revertir transacción: " + ex.getMessage());
            }
        }
    }

    private void restaurarYCerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.err.println("Error al restaurar autoCommit: " + ex.getMessage());
            }
            ConexionBD.cerrarConexion(conn);
        }
    }
}
