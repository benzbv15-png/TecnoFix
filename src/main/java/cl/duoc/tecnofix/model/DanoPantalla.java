package cl.duoc.tecnofix.model;

/**
 * Lista cerrada con los niveles de daño de pantalla para Smartphone (C1, C6).
 */
public enum DanoPantalla {
    SIN_DANO("Sin daño"),
    VIDRIO_TRIZADO("Vidrio trizado"),
    PANTALLA_COMPLETA("Pantalla completa");

    private final String etiqueta;

    DanoPantalla(String etiqueta) {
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
