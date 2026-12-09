package cl.duoc.tecnofix.model;

/**
 * Lista cerrada con los tipos de almacenamiento admitidos para Notebook (C1, C6).
 */
public enum TipoAlmacenamiento {
    HDD("HDD"),
    SSD("SSD"),
    NVME("NVMe");

    private final String etiqueta;

    TipoAlmacenamiento(String etiqueta) {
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
