package Logica;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad que representa un libro registrado en el catálogo escolar.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Libro implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLibro;
    private String isbn;
    private String titulo;
    private String autor;
    private String categoria;
    private int stockDisponible;

    public Libro() {
    }

    public Libro(int idLibro, String isbn, String titulo, String autor, String categoria, int stockDisponible) {
        setIdLibro(idLibro);
        setIsbn(isbn);
        setTitulo(titulo);
        setAutor(autor);
        setCategoria(categoria);
        setStockDisponible(stockDisponible);
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        if (idLibro < 0) {
            throw new IllegalArgumentException("El ID del libro no puede ser negativo.");
        }
        this.idLibro = idLibro;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("El ISBN del libro es obligatorio.");
        }
        String limpio = isbn.trim();
        String soloDigitos = limpio.replaceAll("[\\-\\s]", "");
        // Acepta ISBN-10 (10 dígitos o 9 dígitos + X) e ISBN-13 (13 dígitos reales)
        boolean esIsbn10 = soloDigitos.matches("^[0-9]{9}[0-9Xx]$");
        boolean esIsbn13 = soloDigitos.matches("^[0-9]{13}$");
        if (!esIsbn10 && !esIsbn13) {
            throw new IllegalArgumentException(
                    "El ISBN debe ser un código ISBN-10 (10 dígitos) o ISBN-13 (13 dígitos). Valor recibido: " + limpio);
        }
        this.isbn = limpio;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro es obligatorio.");
        }
        String limpio = titulo.trim();
        if (limpio.length() > 200) {
            throw new IllegalArgumentException("El título no puede superar los 200 caracteres.");
        }
        this.titulo = limpio;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor del libro es obligatorio.");
        }
        String limpio = autor.trim();
        if (!limpio.matches("^[\\p{L}0-9\\s\\.\\-,&'()/]{2,150}$")) {
            throw new IllegalArgumentException("El nombre del autor contiene caracteres no permitidos.");
        }
        this.autor = limpio;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría del libro es obligatoria.");
        }
        String limpio = categoria.trim();
        if (limpio.length() > 100) {
            throw new IllegalArgumentException("La categoría no puede superar los 100 caracteres.");
        }
        this.categoria = limpio;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        if (stockDisponible < 0) {
            throw new IllegalArgumentException("El stock disponible no puede ser negativo.");
        }
        this.stockDisponible = stockDisponible;
    }

    public boolean verificarDisponibilidad() {
        return this.stockDisponible > 0;
    }

    /**
     * Actualiza el stock sumando la cantidad indicada (negativa para préstamos,
     * positiva para devoluciones o reposiciones).
     *
     * @param cantidad variación de ejemplares
     */
    public void actualizarStock(int cantidad) {
        int nuevoStock = this.stockDisponible + cantidad;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para el libro \"" + titulo + "\". Disponible: " + stockDisponible);
        }
        this.stockDisponible = nuevoStock;
    }

    @Override
    public String toString() {
        return titulo + " — " + autor + " (Stock: " + stockDisponible + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Libro)) return false;
        Libro libro = (Libro) o;
        if (this.idLibro > 0 && libro.idLibro > 0) {
            return this.idLibro == libro.idLibro;
        }
        return Objects.equals(this.isbn, libro.isbn);
    }

    @Override
    public int hashCode() {
        return idLibro > 0 ? Integer.hashCode(idLibro) : Objects.hashCode(isbn);
    }
}
