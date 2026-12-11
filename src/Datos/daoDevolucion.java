package Datos;

import Logica.DetallePrestamo;
import Logica.Devolucion;
import Logica.Multa;
import Logica.Prestamo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO JDBC transaccional para 'devoluciones'.
 * Repone el stock bloqueando filas con SELECT ... FOR UPDATE y persiste la multa asociada.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class daoDevolucion {

    private final daoMulta multaDAO = new daoMulta();

    public Map<Integer, Devolucion> listarPorPrestamo() throws SQLException {
        Map<Integer, Devolucion> mapa = new HashMap<>();
        String sql = "SELECT d.id_devolucion, d.id_prestamo, d.fecha_entrega_real, d.observaciones, "
                + "m.id_multa, m.dias_retraso, m.tipo_calculo, m.tarifa_diaria, "
                + "m.motivo_exoneracion, m.monto_total, m.pagada "
                + "FROM devoluciones d "
                + "LEFT JOIN multas m ON m.id_devolucion = d.id_devolucion";

        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idPrestamo = rs.getInt("id_prestamo");
                Devolucion dev = new Devolucion(
                        rs.getInt("id_devolucion"),
                        rs.getDate("fecha_entrega_real").toLocalDate(),
                        rs.getString("observaciones")
                );

                int idMulta = rs.getInt("id_multa");
                if (!rs.wasNull() && idMulta > 0) {
                    Multa multa = daoMulta.mapearMulta(rs);
                    multa.setIdPrestamo(idPrestamo);
                    multa.setFechaEmision(dev.getFechaEntregaReal());
                    dev.setMulta(multa);
                }
                mapa.put(idPrestamo, dev);
            }
        }
        return mapa;
    }

    /**
     * Registra la devolución, marca el préstamo como DEVUELTO, repone stock en libros
     * (bloqueando con SELECT ... FOR UPDATE) e inserta la multa si existe, todo en una
     * única transacción ACID.
     */
    public int registrarDevolucionTransaccional(Prestamo prestamo, Devolucion devolucion, Multa multa) throws SQLException {
        String sqlLockPrestamo = "SELECT estado FROM prestamos WHERE id_prestamo = ? FOR UPDATE";
        String sqlInsertDev = "INSERT INTO devoluciones (id_prestamo, fecha_entrega_real, observaciones) VALUES (?, ?, ?)";
        String sqlUpdatePrestamo = "UPDATE prestamos SET estado = 'DEVUELTO' WHERE id_prestamo = ?";
        String sqlLockLibro = "SELECT stock_disponible FROM libros WHERE id_libro = ? FOR UPDATE";
        String sqlReponerStock = "UPDATE libros SET stock_disponible = stock_disponible + ? WHERE id_libro = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = dConexion.obtenerConexion();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            // 1. Bloquear el préstamo y verificar que siga ACTIVO
            try (PreparedStatement psLock = conn.prepareStatement(sqlLockPrestamo)) {
                psLock.setInt(1, prestamo.getIdPrestamo());
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El préstamo #" + prestamo.getIdPrestamo() + " no existe en la base de datos.");
                    }
                    if (!"ACTIVO".equalsIgnoreCase(rs.getString("estado"))) {
                        throw new SQLException("El préstamo #" + prestamo.getIdPrestamo() + " ya fue marcado como DEVUELTO.");
                    }
                }
            }

            // 2. Insertar devolución
            int idDevGenerado;
            try (PreparedStatement psDev = conn.prepareStatement(sqlInsertDev, Statement.RETURN_GENERATED_KEYS)) {
                psDev.setInt(1, prestamo.getIdPrestamo());
                psDev.setDate(2, Date.valueOf(devolucion.getFechaEntregaReal()));
                psDev.setString(3, devolucion.getObservaciones());
                psDev.executeUpdate();
                try (ResultSet keys = psDev.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó el ID de la devolución.");
                    }
                    idDevGenerado = keys.getInt(1);
                }
            }

            // 3. Actualizar estado del préstamo
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdatePrestamo)) {
                psUpd.setInt(1, prestamo.getIdPrestamo());
                psUpd.executeUpdate();
            }

            // 4. Bloquear y reponer stock de todos los libros devueltos
            try (PreparedStatement psLockLibro = conn.prepareStatement(sqlLockLibro);
                 PreparedStatement psReponer = conn.prepareStatement(sqlReponerStock)) {
                for (DetallePrestamo det : prestamo.getDetalles()) {
                    psLockLibro.setInt(1, det.getLibro().getIdLibro());
                    try (ResultSet rs = psLockLibro.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No se encontró el libro #" + det.getLibro().getIdLibro() + " al reponer stock.");
                        }
                    }
                    psReponer.setInt(1, det.getCantidad());
                    psReponer.setInt(2, det.getLibro().getIdLibro());
                    psReponer.executeUpdate();
                }
            }

            // 5. Insertar multa si corresponde
            if (multa != null) {
                int idMulta = multaDAO.insertarEnConexion(conn, idDevGenerado, multa);
                multa.setIdMulta(idMulta);
                multa.setIdDevolucion(idDevGenerado);
            }

            conn.commit();
            return idDevGenerado;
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
