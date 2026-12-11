package Logica;

import java.io.Serializable;

/**
 * Detalle individual de un libro y cantidad de ejemplares dentro de un préstamo.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class DetallePrestamo implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idDetalle;
    private int cantidad;
    private Libro libro;

    public DetallePrestamo() {
    }

    public DetallePrestamo(int idDetalle, int cantidad, Libro libro) {
        this.idDetalle = idDetalle;
        this.cantidad = cantidad;
        this.libro = libro;
    }

    public DetallePrestamo(Libro libro, int cantidad) {
        this(0, cantidad, libro);
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de ejemplares debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro del detalle no puede ser nulo.");
        }
        this.libro = libro;
    }

    public boolean validarCantidad() {
        return libro != null && cantidad > 0 && cantidad <= libro.getStockDisponible();
    }

    @Override
    public String toString() {
        String nombreLibro = libro != null ? libro.getTitulo() : "Sin libro";
        return nombreLibro + " x" + cantidad;
    }
}
