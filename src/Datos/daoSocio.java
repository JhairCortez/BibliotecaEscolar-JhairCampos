package Datos;

import Logica.Docente;
import Logica.Estudiante;
import Logica.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO JDBC para la tabla 'socios' con soporte polimórfico para Estudiante y Docente.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class daoSocio {

    public List<Socio> listarTodos() throws SQLException {
        List<Socio> socios = new ArrayList<>();
        String sql = "SELECT id_socio, ci, nombre_completo, telefono, estado_activo, tipo_socio, "
                + "rude, curso, paralelo, item, especialidad FROM socios ORDER BY id_socio ASC";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                socios.add(mapearSocio(rs));
            }
        }
        return socios;
    }

    public Socio buscarPorId(int idSocio) throws SQLException {
        String sql = "SELECT id_socio, ci, nombre_completo, telefono, estado_activo, tipo_socio, "
                + "rude, curso, paralelo, item, especialidad FROM socios WHERE id_socio = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSocio(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socios (ci, nombre_completo, telefono, estado_activo, tipo_socio, "
                + "rude, curso, paralelo, item, especialidad) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, socio);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado al insertar el socio.");
    }

    public void actualizar(Socio socio) throws SQLException {
        String sql = "UPDATE socios SET ci = ?, nombre_completo = ?, telefono = ?, estado_activo = ?, "
                + "tipo_socio = ?, rude = ?, curso = ?, paralelo = ?, item = ?, especialidad = ? "
                + "WHERE id_socio = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            cargarParametros(ps, socio);
            ps.setInt(11, socio.getIdSocio());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el socio #" + socio.getIdSocio() + " para actualizar.");
            }
        }
    }

    public void actualizarEstado(int idSocio, boolean estadoActivo) throws SQLException {
        String sql = "UPDATE socios SET estado_activo = ? WHERE id_socio = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, estadoActivo);
            ps.setInt(2, idSocio);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el socio #" + idSocio + " para actualizar su estado.");
            }
        }
    }

    public void eliminar(int idSocio) throws SQLException {
        String sql = "DELETE FROM socios WHERE id_socio = ?";
        try (Connection conn = dConexion.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSocio);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el socio #" + idSocio + " para eliminar.");
            }
        }
    }

    private void cargarParametros(PreparedStatement ps, Socio socio) throws SQLException {
        ps.setString(1, socio.getCi());
        ps.setString(2, socio.getNombreCompleto());
        ps.setString(3, socio.getTelefono());
        ps.setBoolean(4, socio.isEstadoActivo());

        if (socio instanceof Estudiante) {
            Estudiante est = (Estudiante) socio;
            ps.setString(5, "ESTUDIANTE");
            ps.setString(6, est.getRude());
            ps.setString(7, est.getCurso());
            ps.setString(8, est.getParalelo());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
        } else if (socio instanceof Docente) {
            Docente doc = (Docente) socio;
            ps.setString(5, "DOCENTE");
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, doc.getItem());
            ps.setString(10, doc.getEspecialidad());
        } else {
            throw new SQLException("Tipo de socio no soportado: " + socio.getClass().getName());
        }
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_socio");
        String ci = rs.getString("ci");
        String nombre = rs.getString("nombre_completo");
        String telefono = rs.getString("telefono");
        boolean activo = rs.getBoolean("estado_activo");
        String tipo = rs.getString("tipo_socio");

        if ("DOCENTE".equalsIgnoreCase(tipo)) {
            return new Docente(
                    id, ci, nombre, telefono, activo,
                    rs.getString("item"),
                    rs.getString("especialidad")
            );
        }
        return new Estudiante(
                id, ci, nombre, telefono, activo,
                rs.getString("rude"),
                rs.getString("curso"),
                rs.getString("paralelo")
        );
    }
}
