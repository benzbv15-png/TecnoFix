package cl.duoc.tecnofix.model;

/**
 * Lista cerrada con los estados posibles de una orden en orden secuencial (C6).
 */
public enum EstadoOrden {
    INGRESADO("Ingresado"),
    EN_REVISION("En revisión"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
