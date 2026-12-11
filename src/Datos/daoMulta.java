package Datos;

import Logica.ICalculoMulta;
import Logica.Multa;
import Logica.MultaEstandar;
import Logica.MultaExonerada;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC para la tabla 'multas' con soporte para estrategias polimórficas.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class daoMulta {

    public List<Multa> listarTodas() throws SQLException {
        List<Multa> multas = new ArrayList<>();
        String sql = "SELECT m.id_multa, m.id_devolucion, m.dias_retraso, m.tipo_calculo, "
                + "m.tarifa_diaria, m.motivo_exoneracion, m.monto_total, m.pagada, "
                + "d.id_prestamo, d.fecha_entrega_real, s.nombre_completo, s.ci "
                + "FROM multas m "
                + "INNER JOIN devoluciones d ON m.id_devolucion = d.id_devolucion "
                + "INNER JOIN prestamos p ON d.id_prestamo = p.id_prestamo "
                + "INNER JOIN socios s ON p.id_socio = s.id_socio "
                + "ORDER BY m.id_multa DESC";

        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Multa multa = mapearMulta(rs);
                multa.setIdPrestamo(rs.getInt("id_prestamo"));
                multa.setFechaEmision(rs.getDate("fecha_entrega_real").toLocalDate());
                multa.setNombreSocio(rs.getString("nombre_completo"));
                multa.setCiSocio(rs.getString("ci"));
                multas.add(multa);
            }
        }
        return multas;
    }

    public Multa buscarPorDevolucion(int idDevolucion) throws SQLException {
        String sql = "SELECT id_multa, id_devolucion, dias_retraso, tipo_calculo, "
                + "tarifa_diaria, motivo_exoneracion, monto_total, pagada "
                + "FROM multas WHERE id_devolucion = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDevolucion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMulta(rs);
                }
            }
        }
        return null;
    }

    public int insertar(int idDevolucion, Multa multa) throws SQLException {
        try (Connection conn = dConexion.obtenerConexion()) {
            return insertarEnConexion(conn, idDevolucion, multa);
        }
    }

    public int insertarEnConexion(Connection conn, int idDevolucion, Multa multa) throws SQLException {
        String sql = "INSERT INTO multas (id_devolucion, dias_retraso, tipo_calculo, tarifa_diaria, "
                + "motivo_exoneracion, monto_total, pagada) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idDevolucion);
            ps.setInt(2, multa.getDiasRetraso());

            ICalculoMulta estrategia = multa.getEstrategiaCalculo();
            if (estrategia instanceof MultaExonerada) {
                ps.setString(3, "EXONERADA");
                ps.setDouble(4, 0.0);
                ps.setString(5, ((MultaExonerada) estrategia).getMotivoJustificacion());
            } else {
                double tarifa = (estrategia instanceof MultaEstandar)
                        ? ((MultaEstandar) estrategia).getTarifaPorDia()
                        : MultaEstandar.TARIFA_DEFAULT;
                ps.setString(3, "ESTANDAR");
                ps.setDouble(4, tarifa);
                ps.setNull(5, Types.VARCHAR);
            }

            ps.setDouble(6, multa.getMontoTotal());
            ps.setBoolean(7, multa.isPagada());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado al insertar la multa.");
    }

    public void marcarComoPagada(int idMulta) throws SQLException {
        String sql = "UPDATE multas SET pagada = 1 WHERE id_multa = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMulta);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró la multa #" + idMulta + " para registrar su pago.");
            }
        }
    }

    public static Multa mapearMulta(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo_calculo");
        ICalculoMulta estrategia;
        if ("EXONERADA".equalsIgnoreCase(tipo)) {
            String motivo = rs.getString("motivo_exoneracion");
            estrategia = new MultaExonerada(motivo != null && !motivo.trim().isEmpty()
                    ? motivo
                    : "Exoneración registrada");
        } else {
            estrategia = new MultaEstandar(rs.getDouble("tarifa_diaria"));
        }

        Multa multa = new Multa(
                rs.getInt("id_multa"),
                rs.getInt("dias_retraso"),
                rs.getDouble("monto_total"),
                rs.getBoolean("pagada"),
                estrategia
        );
        multa.setIdDevolucion(rs.getInt("id_devolucion"));
        return multa;
    }
}
