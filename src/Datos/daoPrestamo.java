package Datos;

import Logica.DetallePrestamo;
import Logica.Libro;
import Logica.Prestamo;
import Logica.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO JDBC transaccional para 'prestamos' y 'detalle_prestamo'.
 * Aplica bloqueo pesimista SELECT ... FOR UPDATE sobre libros.stock_disponible.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class daoPrestamo {

    public List<Prestamo> listarTodos(List<Socio> socios, List<Libro> libros) throws SQLException {
        Map<Integer, Socio> mapaSocios = new HashMap<>();
        for (Socio s : socios) {
            mapaSocios.put(s.getIdSocio(), s);
        }
        Map<Integer, Libro> mapaLibros = new HashMap<>();
        for (Libro l : libros) {
            mapaLibros.put(l.getIdLibro(), l);
        }

        List<Prestamo> prestamos = new ArrayList<>();
        Map<Integer, Prestamo> mapaPrestamos = new HashMap<>();

        String sqlPrestamos = "SELECT id_prestamo, id_socio, fecha_prestamo, fecha_devolucion_prevista, estado "
                + "FROM prestamos ORDER BY id_prestamo DESC";
        String sqlDetalles = "SELECT id_detalle, id_prestamo, id_libro, cantidad "
                + "FROM detalle_prestamo ORDER BY id_detalle ASC";

        try (Connection conn = dConexion.obtenerConexion()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlPrestamos);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPrestamo = rs.getInt("id_prestamo");
                    int idSocio = rs.getInt("id_socio");
                    Socio socio = mapaSocios.get(idSocio);
                    if (socio == null) {
                        continue;
                    }
                    Prestamo p = new Prestamo(
                            idPrestamo,
                            rs.getDate("fecha_prestamo").toLocalDate(),
                            rs.getDate("fecha_devolucion_prevista").toLocalDate(),
                            rs.getString("estado"),
                            socio
                    );
                    prestamos.add(p);
                    mapaPrestamos.put(idPrestamo, p);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlDetalles);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPrestamo = rs.getInt("id_prestamo");
                    int idLibro = rs.getInt("id_libro");
                    Prestamo p = mapaPrestamos.get(idPrestamo);
                    Libro libro = mapaLibros.get(idLibro);
                    if (p != null && libro != null) {
                        DetallePrestamo det = new DetallePrestamo(
                                rs.getInt("id_detalle"),
                                rs.getInt("cantidad"),
                                libro
                        );
                        p.agregarDetalle(det);
                    }
                }
            }
        }
        return prestamos;
    }

    /**
     * Registra un préstamo completo con sus detalles dentro de una transacción ACID,
     * bloqueando las filas afectadas de 'libros' mediante SELECT ... FOR UPDATE.
     */
    public int insertar(Prestamo prestamo) throws SQLException {
        String sqlLockStock = "SELECT titulo, stock_disponible FROM libros WHERE id_libro = ? FOR UPDATE";
        String sqlInsertPrestamo = "INSERT INTO prestamos (id_socio, fecha_prestamo, fecha_devolucion_prevista, estado) "
                + "VALUES (?, ?, ?, ?)";
        String sqlInsertDetalle = "INSERT INTO detalle_prestamo (id_prestamo, id_libro, cantidad) VALUES (?, ?, ?)";
        String sqlDescontarStock = "UPDATE libros SET stock_disponible = stock_disponible - ? WHERE id_libro = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = dConexion.obtenerConexion();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            // 1. Bloquear y verificar stock disponible para cada libro del préstamo
            try (PreparedStatement psLock = conn.prepareStatement(sqlLockStock)) {
                for (DetallePrestamo det : prestamo.getDetalles()) {
                    psLock.setInt(1, det.getLibro().getIdLibro());
                    try (ResultSet rs = psLock.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El libro #" + det.getLibro().getIdLibro() + " no existe en la base de datos.");
                        }
                        int stockBD = rs.getInt("stock_disponible");
                        String tituloBD = rs.getString("titulo");
                        if (stockBD < det.getCantidad()) {
                            throw new SQLException("Stock insuficiente en BD para \"" + tituloBD
                                    + "\". Disponible: " + stockBD + ", Solicitado: " + det.getCantidad());
                        }
                    }
                }
            }

            // 2. Insertar cabecera del préstamo
            int idPrestamoGenerado;
            try (PreparedStatement psPrest = conn.prepareStatement(sqlInsertPrestamo, Statement.RETURN_GENERATED_KEYS)) {
                psPrest.setInt(1, prestamo.getSocio().getIdSocio());
                psPrest.setDate(2, Date.valueOf(prestamo.getFechaPrestamo()));
                psPrest.setDate(3, Date.valueOf(prestamo.getFechaDevolucionPrevista()));
                psPrest.setString(4, prestamo.getEstado());
                psPrest.executeUpdate();
                try (ResultSet keys = psPrest.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó el ID del préstamo.");
                    }
                    idPrestamoGenerado = keys.getInt(1);
                }
            }

            // 3. Insertar detalles y descontar stock de forma atómica
            try (PreparedStatement psDet = conn.prepareStatement(sqlInsertDetalle, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psStock = conn.prepareStatement(sqlDescontarStock)) {
                for (DetallePrestamo det : prestamo.getDetalles()) {
                    psDet.setInt(1, idPrestamoGenerado);
                    psDet.setInt(2, det.getLibro().getIdLibro());
                    psDet.setInt(3, det.getCantidad());
                    psDet.executeUpdate();
                    try (ResultSet detKeys = psDet.getGeneratedKeys()) {
                        if (detKeys.next()) {
                            det.setIdDetalle(detKeys.getInt(1));
                        }
                    }

                    psStock.setInt(1, det.getCantidad());
                    psStock.setInt(2, det.getLibro().getIdLibro());
                    psStock.executeUpdate();
                }
            }

            conn.commit();
            return idPrestamoGenerado;
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(autoCommitOriginal);
                } catch (SQLException ignored) {
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
