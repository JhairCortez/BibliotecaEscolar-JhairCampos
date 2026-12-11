package Datos;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administrador de conexión JDBC hacia MySQL en XAMPP (db_biblioteca_escolar).
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class dConexion {

    public static final String URL =
            "jdbc:mysql://localhost:3306/db_biblioteca_escolar?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/La_Paz&characterEncoding=UTF-8";
    public static final String USUARIO = "root";
    public static final String CONTRASENA = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            // Se reportará con detalle al intentar obtener la conexión o diagnosticar
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "No se encontró el driver JDBC de MySQL (mysql-connector-j-8.4.0.jar) en el classpath.", ex);
        }
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public static boolean probarConexion() {
        try (Connection conn = obtenerConexion()) {
            return conn != null && !conn.isClosed() && conn.isValid(3);
        } catch (SQLException ex) {
            return false;
        }
    }

    public static String diagnosticarConexion() {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            return "ERROR DE DRIVER JDBC: No se encontró " + DRIVER
                    + ".\nVerifique que adds/mysql-connector-j-8.4.0.jar esté incluido en el proyecto.";
        }

        try (Connection conn = obtenerConexion()) {
            if (conn != null && conn.isValid(3)) {
                DatabaseMetaData meta = conn.getMetaData();
                return String.format(
                        "CONEXIÓN EXITOSA A MYSQL%n"
                                + "Base de datos : db_biblioteca_escolar%n"
                                + "Servidor      : %s %s%n"
                                + "Driver JDBC   : %s (%s)%n"
                                + "Usuario       : %s",
                        meta.getDatabaseProductName(),
                        meta.getDatabaseProductVersion(),
                        meta.getDriverName(),
                        meta.getDriverVersion(),
                        USUARIO
                );
            }
            return "SIN CONEXIÓN: La conexión fue abierta pero no respondió a la verificación de validez.";
        } catch (SQLException ex) {
            return "SIN CONEXIÓN A MYSQL (" + ex.getSQLState() + " / Código " + ex.getErrorCode() + ")\n"
                    + "Detalle: " + ex.getMessage() + "\n\n"
                    + "Sugerencias:\n"
                    + "1. Verifique que el módulo MySQL esté iniciado en el Panel de Control de XAMPP.\n"
                    + "2. Confirme que exista la base de datos 'db_biblioteca_escolar' ejecutando sql/db_biblioteca_escolar.sql.\n"
                    + "3. Verifique que el puerto 3306 esté disponible para el usuario 'root'.";
        }
    }
}
