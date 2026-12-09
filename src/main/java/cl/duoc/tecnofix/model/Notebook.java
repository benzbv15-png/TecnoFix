package cl.duoc.tecnofix.model;

/**
 * Subtipo concreto Notebook que extiende Dispositivo (C1, C2).
 */
public class Notebook extends Dispositivo {

    public static final int RAM_MINIMA = 4;
    public static final int RAM_MAXIMA = 128;

    private static final int COSTO_BASE = 35_000;
    private static final int RECARGO_RAM_ALTA = 8_000;

    private int memoriaRam;
    private TipoAlmacenamiento tipoAlmacenamiento;

    public Notebook(String codigo, String marca, String modelo, int anio,
                    String descripcionFalla, Cliente cliente,
                    int memoriaRam, TipoAlmacenamiento tipoAlmacenamiento) throws DatosInvalidosException {
        super(codigo, marca, modelo, anio, descripcionFalla, cliente);
        setMemoriaRam(memoriaRam);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    public Notebook(String codigo, String marca, String modelo, int anio,
                    String descripcionFalla, EstadoOrden estado, Cliente cliente,
                    int memoriaRam, TipoAlmacenamiento tipoAlmacenamiento) throws DatosInvalidosException {
        super(codigo, marca, modelo, anio, descripcionFalla, estado, cliente);
        setMemoriaRam(memoriaRam);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    public int getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(int memoriaRam) throws DatosInvalidosException {
        if (memoriaRam < RAM_MINIMA || memoriaRam > RAM_MAXIMA) {
            throw new DatosInvalidosException(
                    "La memoria RAM debe estar entre " + RAM_MINIMA + " y " + RAM_MAXIMA + " GB.");
        }
        this.memoriaRam = memoriaRam;
    }

    public TipoAlmacenamiento getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public void setTipoAlmacenamiento(TipoAlmacenamiento tipoAlmacenamiento) throws DatosInvalidosException {
        if (tipoAlmacenamiento == null) {
            throw new DatosInvalidosException("Debe seleccionar un tipo de almacenamiento (HDD, SSD o NVMe).");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }

    @Override
    public int calcularCostoReparacion() {
        int recargoAlmacenamiento = switch (tipoAlmacenamiento) {
            case HDD -> 5_000;
            case SSD -> 10_000;
            case NVME -> 15_000;
        };
        int recargoRam = (memoriaRam >= 16) ? RECARGO_RAM_ALTA : 0;
        return COSTO_BASE + recargoAlmacenamiento + recargoRam;
    }

    @Override
    public String generarResumenDiagnostico() {
        return String.format(
                "[%s] Notebook %s %s (%d)%nEspecificaciones: %d GB RAM | Almacenamiento %s%n"
                        + "Estado: %s%nFalla reportada: %s%nCosto estimado: $%,d",
                getCodigo(), getMarca(), getModelo(), getAnio(),
                memoriaRam, tipoAlmacenamiento.getEtiqueta(),
                getEstado().getEtiqueta(), getDescripcionFalla(), calcularCostoReparacion());
    }

    @Override
    public String getTipoDispositivo() {
        return "Notebook";
    }
}
