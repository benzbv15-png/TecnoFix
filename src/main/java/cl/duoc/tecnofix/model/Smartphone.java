package cl.duoc.tecnofix.model;

/**
 * Subtipo concreto Smartphone que extiende Dispositivo (C1, C2).
 */
public class Smartphone extends Dispositivo {

    public static final double PANTALLA_MINIMA = 4.5;
    public static final double PANTALLA_MAXIMA = 7.5;

    private static final int COSTO_BASE = 25_000;
    private static final int RECARGO_PANTALLA_GRANDE = 5_000;

    private double tamanoPantalla;
    private DanoPantalla danoPantalla;

    public Smartphone(String codigo, String marca, String modelo, int anio,
                      String descripcionFalla, Cliente cliente,
                      double tamanoPantalla, DanoPantalla danoPantalla) throws DatosInvalidosException {
        super(codigo, marca, modelo, anio, descripcionFalla, cliente);
        setTamanoPantalla(tamanoPantalla);
        setDanoPantalla(danoPantalla);
    }

    public Smartphone(String codigo, String marca, String modelo, int anio,
                      String descripcionFalla, EstadoOrden estado, Cliente cliente,
                      double tamanoPantalla, DanoPantalla danoPantalla) throws DatosInvalidosException {
        super(codigo, marca, modelo, anio, descripcionFalla, estado, cliente);
        setTamanoPantalla(tamanoPantalla);
        setDanoPantalla(danoPantalla);
    }

    public double getTamanoPantalla() {
        return tamanoPantalla;
    }

    public void setTamanoPantalla(double tamanoPantalla) throws DatosInvalidosException {
        if (tamanoPantalla < PANTALLA_MINIMA || tamanoPantalla > PANTALLA_MAXIMA) {
            throw new DatosInvalidosException(
                    "El tamaño de pantalla debe estar entre " + PANTALLA_MINIMA + " y " + PANTALLA_MAXIMA + " pulgadas.");
        }
        this.tamanoPantalla = Math.round(tamanoPantalla * 10.0) / 10.0;
    }

    public DanoPantalla getDanoPantalla() {
        return danoPantalla;
    }

    public void setDanoPantalla(DanoPantalla danoPantalla) throws DatosInvalidosException {
        if (danoPantalla == null) {
            throw new DatosInvalidosException("Debe seleccionar un nivel de daño de pantalla válido.");
        }
        this.danoPantalla = danoPantalla;
    }

    @Override
    public int calcularCostoReparacion() {
        int recargoDano = switch (danoPantalla) {
            case SIN_DANO -> 0;
            case VIDRIO_TRIZADO -> 20_000;
            case PANTALLA_COMPLETA -> 45_000;
        };
        int recargoTamano = (tamanoPantalla >= 6.5) ? RECARGO_PANTALLA_GRANDE : 0;
        return COSTO_BASE + recargoDano + recargoTamano;
    }

    @Override
    public String generarResumenDiagnostico() {
        return String.format(
                "[%s] Smartphone %s %s (%d)%nEspecificaciones: Pantalla %.1f\" | Daño: %s%n"
                        + "Estado: %s%nFalla reportada: %s%nCosto estimado: $%,d",
                getCodigo(), getMarca(), getModelo(), getAnio(),
                tamanoPantalla, danoPantalla.getEtiqueta(),
                getEstado().getEtiqueta(), getDescripcionFalla(), calcularCostoReparacion());
    }

    @Override
    public String getTipoDispositivo() {
        return "Smartphone";
    }
}
