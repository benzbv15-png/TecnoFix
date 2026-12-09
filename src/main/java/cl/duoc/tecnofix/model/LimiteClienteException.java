package cl.duoc.tecnofix.model;

/**
 * Excepción verificada lanzada cuando un cliente supera el límite de 3 dispositivos (Regla R2).
 */
public class LimiteClienteException extends Exception {

    public LimiteClienteException(String mensaje) {
        super(mensaje);
    }
}
