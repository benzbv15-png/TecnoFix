package cl.duoc.tecnofix.model;

/**
 * Contrato común para dispositivos que generan un resumen técnico de diagnóstico (C3).
 */
public interface Diagnosticable {

    String generarResumenDiagnostico();

    String getTipoDispositivo();
}
