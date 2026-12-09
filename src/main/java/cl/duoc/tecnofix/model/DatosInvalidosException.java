package cl.duoc.tecnofix.model;

/**
 * Excepción verificada para señalar errores de validación en los datos ingresados (C5, C7).
 */
public class DatosInvalidosException extends Exception {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }

    public DatosInvalidosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
