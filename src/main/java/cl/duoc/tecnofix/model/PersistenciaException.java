package cl.duoc.tecnofix.model;

/**
 * Excepción verificada para encapsular errores de acceso o conectividad con la base de datos.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
