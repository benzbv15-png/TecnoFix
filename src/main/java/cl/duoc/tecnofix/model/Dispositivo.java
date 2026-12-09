package cl.duoc.tecnofix.model;

import java.time.Year;

/**
 * Clase abstracta base para los dispositivos recibidos en TecnoFix (EA1).
 * Mantiene colaboración directa con el objeto Cliente e implementa Diagnosticable.
 */
public abstract class Dispositivo implements Diagnosticable {

    public static final int ANIO_MINIMO = 2000;

    private String codigo;
    private String marca;
    private String modelo;
    private int anio;
    private String descripcionFalla;
    private EstadoOrden estado;
    private Cliente cliente;

    /**
     * Constructor sobrecargado 1: registra un dispositivo nuevo con estado inicial INGRESADO (C6).
     */
    public Dispositivo(String codigo, String marca, String modelo, int anio,
                       String descripcionFalla, Cliente cliente) throws DatosInvalidosException {
        this(codigo, marca, modelo, anio, descripcionFalla, EstadoOrden.INGRESADO, cliente);
    }

    /**
     * Constructor sobrecargado 2: reconstruye o edita un dispositivo con un estado específico.
     */
    public Dispositivo(String codigo, String marca, String modelo, int anio,
                       String descripcionFalla, EstadoOrden estado, Cliente cliente) throws DatosInvalidosException {
        setCodigo(codigo);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setDescripcionFalla(descripcionFalla);
        setEstado(estado);
        setCliente(cliente);
    }

    /**
     * Método abstracto sobrescrito polimórficamente por cada subtipo (C2).
     */
    public abstract int calcularCostoReparacion();

    /**
     * Método sobrecargado que permite incluir u omitir la información del cliente en el diagnóstico.
     */
    public String generarResumenDiagnostico(boolean incluirCliente) {
        String base = generarResumenDiagnostico();
        if (incluirCliente && cliente != null) {
            return base + "\nCliente: " + cliente.getNombreCompleto()
                    + " | RUT: " + cliente.getRut()
                    + " | Teléfono: " + cliente.getTelefono();
        }
        return base;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws DatosInvalidosException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatosInvalidosException("El código del dispositivo es obligatorio.");
        }
        String normalizado = codigo.trim().toUpperCase();
        if (!normalizado.matches("^TEC-[0-9]{4}$")) {
            throw new DatosInvalidosException("El código debe respetar el formato TEC-0001 (ej. TEC-0015).");
        }
        this.codigo = normalizado;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws DatosInvalidosException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new DatosInvalidosException("La marca del dispositivo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws DatosInvalidosException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new DatosInvalidosException("El modelo del dispositivo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) throws DatosInvalidosException {
        int anioActual = Year.now().getValue();
        if (anio < ANIO_MINIMO || anio > anioActual) {
            throw new DatosInvalidosException(
                    "El año debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anio = anio;
    }

    public String getDescripcionFalla() {
        return descripcionFalla;
    }

    public void setDescripcionFalla(String descripcionFalla) throws DatosInvalidosException {
        if (descripcionFalla == null || descripcionFalla.trim().isEmpty()) {
            throw new DatosInvalidosException("La descripción de la falla es obligatoria.");
        }
        this.descripcionFalla = descripcionFalla.trim();
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) throws DatosInvalidosException {
        if (estado == null) {
            throw new DatosInvalidosException("Debe seleccionar un estado de orden válido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws DatosInvalidosException {
        if (cliente == null) {
            throw new DatosInvalidosException("El dispositivo debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }
}
