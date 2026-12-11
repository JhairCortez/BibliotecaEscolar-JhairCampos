package Logica;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad abstracta base para los socios de la biblioteca escolar.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public abstract class Socio implements Serializable {

    private static final long serialVersionUID = 1L;

    protected int idSocio;
    protected String ci;
    protected String nombreCompleto;
    protected String telefono;
    protected boolean estadoActivo;

    public Socio() {
        this.estadoActivo = true;
    }

    public Socio(int idSocio, String ci, String nombreCompleto, String telefono, boolean estadoActivo) {
        this.idSocio = idSocio;
        setCi(ci);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        this.estadoActivo = estadoActivo;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        if (idSocio < 0) {
            throw new IllegalArgumentException("El ID de socio no puede ser negativo.");
        }
        this.idSocio = idSocio;
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        if (ci == null || ci.trim().isEmpty()) {
            throw new IllegalArgumentException("El CI del socio es obligatorio.");
        }
        String limpio = ci.trim();
        if (!limpio.matches("^[A-Za-z0-9\\-\\.\\s]{4,25}$")) {
            throw new IllegalArgumentException("El CI debe tener entre 4 y 25 caracteres válidos.");
        }
        this.ci = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del socio es obligatorio.");
        }
        String limpio = nombreCompleto.trim();
        // Validación tolerante: acepta letras Unicode (acentos, ñ), puntos, guiones, apóstrofes y espacios
        if (!limpio.matches("^[\\p{L}0-9\\s\\.\\-'/]{2,150}$")) {
            throw new IllegalArgumentException("El nombre completo contiene caracteres no permitidos.");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del socio es obligatorio.");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("^[0-9\\+\\-\\s\\(\\)]{5,30}$")) {
            throw new IllegalArgumentException("El teléfono ingresado no tiene un formato válido.");
        }
        this.telefono = limpio;
    }

    public boolean isEstadoActivo() {
        return estadoActivo;
    }

    public void setEstadoActivo(boolean estadoActivo) {
        this.estadoActivo = estadoActivo;
    }

    public String obtenerDatosSocio() {
        return String.format(
                "ID: %d | CI: %s | Nombre: %s | Teléfono: %s | Estado: %s | Límite préstamos: %d",
                idSocio,
                ci,
                nombreCompleto,
                telefono,
                estadoActivo ? "Activo" : "Inactivo",
                obtenerLimitePrestamos()
        );
    }

    public abstract int obtenerLimitePrestamos();

    @Override
    public String toString() {
        return nombreCompleto + " (CI: " + ci + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Socio)) return false;
        Socio socio = (Socio) o;
        if (this.idSocio > 0 && socio.idSocio > 0) {
            return this.idSocio == socio.idSocio;
        }
        return Objects.equals(this.ci, socio.ci);
    }

    @Override
    public int hashCode() {
        return idSocio > 0 ? Integer.hashCode(idSocio) : Objects.hashCode(ci);
    }
}
