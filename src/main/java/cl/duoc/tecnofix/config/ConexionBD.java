package cl.duoc.tecnofix.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los parámetros de conexión y la gestión del ciclo de vida de la conexión a MySQL (IE 3.2.2).
 * Configuración local estándar XAMPP (usuario root, sin contraseña).
 */
public final class ConexionBD {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/tecnofix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionBD() {
    }

    /**
     * Abre y retorna una conexión activa hacia la base de datos TecnoFix.
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC de MySQL: " + DRIVER, e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Cierra de forma segura una conexión abierta.
     */
    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión con MySQL: " + e.getMessage());
            }
        }
    }
}
