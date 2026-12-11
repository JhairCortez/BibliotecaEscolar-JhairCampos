package Datos;

import Logica.Libro;
import Logica.Prestamo;
import Logica.Socio;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio binario para serialización y deserialización de respaldos completos (.dat)
 * mediante ObjectOutputStream y ObjectInputStream.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class dRepositorioBinario {

    public static final String RUTA_DEFAULT = "datos_biblioteca/respaldo_biblioteca.dat";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Contenedor serializable interno con el estado íntegro del sistema.
     */
    private static class RespaldoBiblioteca implements Serializable {
        private static final long serialVersionUID = 1L;
        final String nombreBiblioteca;
        final LocalDateTime fechaRespaldo;
        final List<Libro> libros;
        final List<Socio> socios;
        final List<Prestamo> prestamos;

        RespaldoBiblioteca(String nombreBiblioteca, List<Libro> libros, List<Socio> socios, List<Prestamo> prestamos) {
            this.nombreBiblioteca = nombreBiblioteca;
            this.fechaRespaldo = LocalDateTime.now();
            this.libros = new ArrayList<>(libros);
            this.socios = new ArrayList<>(socios);
            this.prestamos = new ArrayList<>(prestamos);
        }
    }

    public String guardarRespaldo(String rutaArchivo, String nombreBiblioteca,
                                  List<Libro> libros, List<Socio> socios, List<Prestamo> prestamos) throws IOException {
        Path destino = Paths.get((rutaArchivo == null || rutaArchivo.trim().isEmpty()) ? RUTA_DEFAULT : rutaArchivo.trim());
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }

        RespaldoBiblioteca respaldo = new RespaldoBiblioteca(nombreBiblioteca, libros, socios, prestamos);
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(destino)))) {
            oos.writeObject(respaldo);
            oos.flush();
        }
        return destino.toAbsolutePath().toString();
    }

    public String leerRespaldoResumen(String rutaArchivo) throws IOException, ClassNotFoundException {
        Path origen = Paths.get((rutaArchivo == null || rutaArchivo.trim().isEmpty()) ? RUTA_DEFAULT : rutaArchivo.trim());
        if (!Files.exists(origen)) {
            throw new IOException("No existe el archivo de respaldo: " + origen.toAbsolutePath());
        }

        Object objeto;
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(origen)))) {
            objeto = ois.readObject();
        }

        if (!(objeto instanceof RespaldoBiblioteca)) {
            throw new IOException("El archivo seleccionado no corresponde a un respaldo válido del Sistema de Biblioteca.");
        }

        RespaldoBiblioteca r = (RespaldoBiblioteca) objeto;
        int multas = 0;
        int activos = 0;
        for (Prestamo p : r.prestamos) {
            if (p.estaActivo()) {
                activos++;
            }
            if (p.getDevolucion() != null && p.getDevolucion().getMulta() != null) {
                multas++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================================\n");
        sb.append("               LECTURA DE RESPALDO BINARIO (.dat) — VERIFICACIÓN\n");
        sb.append("=================================================================================\n");
        sb.append("Archivo           : ").append(origen.toAbsolutePath()).append("\n");
        sb.append("Biblioteca        : ").append(r.nombreBiblioteca).append("\n");
        sb.append("Fecha de respaldo : ").append(r.fechaRespaldo.format(FMT)).append("\n");
        sb.append("---------------------------------------------------------------------------------\n");
        sb.append("Total Libros      : ").append(r.libros.size()).append("\n");
        sb.append("Total Socios      : ").append(r.socios.size()).append("\n");
        sb.append("Total Préstamos   : ").append(r.prestamos.size()).append(" (Activos: ").append(activos).append(")\n");
        sb.append("Total Multas      : ").append(multas).append("\n");
        sb.append("---------------------------------------------------------------------------------\n");
        sb.append("MUESTRA DEL CATÁLOGO RESPALDADO:\n");
        int maxLibros = Math.min(8, r.libros.size());
        for (int i = 0; i < maxLibros; i++) {
            Libro l = r.libros.get(i);
            sb.append(String.format("  - [%s] %s (%s) | Stock: %d%n",
                    l.getIsbn(), l.getTitulo(), l.getAutor(), l.getStockDisponible()));
        }
        if (r.libros.size() > maxLibros) {
            sb.append("  ... y ").append(r.libros.size() - maxLibros).append(" libro(s) más.\n");
        }
        sb.append("---------------------------------------------------------------------------------\n");
        sb.append("SOCIOS RESPALDADOS:\n");
        for (Socio s : r.socios) {
            sb.append("  - ").append(s.obtenerDatosSocio()).append("\n");
        }
        sb.append("=================================================================================\n");
        sb.append("Respaldo deserializado íntegra y correctamente con ObjectInputStream.\n");
        return sb.toString();
    }
}
