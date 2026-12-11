package Datos;

import Logica.IReportable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Gestión de archivos de texto UTF-8 para exportación de reportes/comprobantes
 * y registro automático de bitácora en datos_biblioteca/bitacora.txt.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class dArchivoTexto {

    public static final String DIR_DATOS = "datos_biblioteca";
    public static final String RUTA_BITACORA = DIR_DATOS + "/bitacora.txt";
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String exportarReporte(IReportable reportable, String rutaArchivo) throws IOException {
        if (reportable == null) {
            throw new IllegalArgumentException("El objeto reportable no puede ser nulo.");
        }
        return exportarTexto(reportable.generarFormatoTexto(), rutaArchivo);
    }

    public String exportarTexto(String contenido, String rutaArchivo) throws IOException {
        Path destino = resolverRuta(rutaArchivo, DIR_DATOS + "/reporte_biblioteca.txt");
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            writer.write(contenido != null ? contenido : "");
        }
        return destino.toAbsolutePath().toString();
    }

    public void registrarBitacora(String evento) {
        try {
            Path bitacora = Paths.get(RUTA_BITACORA);
            if (bitacora.getParent() != null) {
                Files.createDirectories(bitacora.getParent());
            }
            String linea = String.format("[%s] %s%n",
                    LocalDateTime.now().format(FMT_FECHA_HORA),
                    evento != null ? evento.replace("\r", " ").replace("\n", " ") : "");
            Files.writeString(bitacora, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // La bitácora nunca debe interrumpir la operación principal
        }
    }

    public String leerBitacora() throws IOException {
        Path bitacora = Paths.get(RUTA_BITACORA);
        if (!Files.exists(bitacora)) {
            return "La bitácora aún no registra eventos (" + bitacora.toAbsolutePath() + ").";
        }
        return Files.readString(bitacora, StandardCharsets.UTF_8);
    }

    private Path resolverRuta(String rutaArchivo, String fallback) {
        String ruta = (rutaArchivo == null || rutaArchivo.trim().isEmpty()) ? fallback : rutaArchivo.trim();
        return Paths.get(ruta);
    }
}
