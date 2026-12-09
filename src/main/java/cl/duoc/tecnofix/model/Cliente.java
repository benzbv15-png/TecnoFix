package cl.duoc.tecnofix.model;

import java.util.Objects;

/**
 * Entidad relacionada que representa a un cliente del servicio técnico TecnoFix (C4).
 */
public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) throws DatosInvalidosException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws DatosInvalidosException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new DatosInvalidosException("El RUT del cliente es obligatorio.");
        }
        String normalizado = rut.trim().replace(".", "").toUpperCase();
        if (!normalizado.matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new DatosInvalidosException("El RUT debe tener formato 12345678-9 (sin puntos y con guión).");
        }
        this.rut = normalizado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws DatosInvalidosException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new DatosInvalidosException("El nombre completo del cliente debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws DatosInvalidosException {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new DatosInvalidosException("El teléfono del cliente debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente other)) return false;
        return Objects.equals(rut, other.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
