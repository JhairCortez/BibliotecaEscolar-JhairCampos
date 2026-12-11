package Datos;

import Logica.Libro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC para la tabla 'libros' con PreparedStatement.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class daoLibro {

    public List<Libro> listarTodos() throws SQLException {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT id_libro, isbn, titulo, autor, categoria, stock_disponible FROM libros ORDER BY id_libro ASC";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                libros.add(mapearLibro(rs));
            }
        }
        return libros;
    }

    public Libro buscarPorId(int idLibro) throws SQLException {
        String sql = "SELECT id_libro, isbn, titulo, autor, categoria, stock_disponible FROM libros WHERE id_libro = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearLibro(rs);
                }
            }
        }
        return null;
    }

    public Libro buscarPorIsbn(String isbn) throws SQLException {
        String sql = "SELECT id_libro, isbn, titulo, autor, categoria, stock_disponible FROM libros WHERE isbn = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearLibro(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Libro libro) throws SQLException {
        String sql = "INSERT INTO libros (isbn, titulo, autor, categoria, stock_disponible) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getStockDisponible());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado al insertar el libro.");
    }

    public void actualizar(Libro libro) throws SQLException {
        String sql = "UPDATE libros SET isbn = ?, titulo = ?, autor = ?, categoria = ?, stock_disponible = ? WHERE id_libro = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getStockDisponible());
            ps.setInt(6, libro.getIdLibro());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el libro #" + libro.getIdLibro() + " para actualizar.");
            }
        }
    }

    public void eliminar(int idLibro) throws SQLException {
        String sql = "DELETE FROM libros WHERE id_libro = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el libro #" + idLibro + " para eliminar.");
            }
        }
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        return new Libro(
                rs.getInt("id_libro"),
                rs.getString("isbn"),
                rs.getString("titulo"),
                rs.getString("autor"),
                rs.getString("categoria"),
                rs.getInt("stock_disponible")
        );
    }
}
