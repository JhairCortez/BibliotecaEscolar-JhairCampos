package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reporte analítico de libros más solicitados en un periodo de fechas.
 * Implementa IReportable para vista previa monoespaciada y exportación UTF-8.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class ReporteLibrosSolicitados implements IReportable, Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int totalPrestamosPeriodo;

    // Ranking ordenado descendentemente por total de ejemplares solicitados
    private Map<Libro, Integer> rankingOrdenado;
    private int totalEjemplaresPeriodo;

    public ReporteLibrosSolicitados() {
        this(LocalDate.now().minusDays(30), LocalDate.now());
    }

    public ReporteLibrosSolicitados(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha 'Hasta' no puede ser anterior a la fecha 'Desde'.");
        }
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.totalPrestamosPeriodo = 0;
        this.totalEjemplaresPeriodo = 0;
        this.rankingOrdenado = new LinkedHashMap<>();
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getTotalPrestamosPeriodo() {
        return totalPrestamosPeriodo;
    }

    public int getTotalEjemplaresPeriodo() {
        return totalEjemplaresPeriodo;
    }

    public Map<Libro, Integer> getRankingOrdenado() {
        return Collections.unmodifiableMap(rankingOrdenado);
    }

    public void procesarRanking(List<Prestamo> prestamos) {
        this.totalPrestamosPeriodo = 0;
        this.totalEjemplaresPeriodo = 0;
        Map<Libro, Integer> conteo = new LinkedHashMap<>();

        if (prestamos != null) {
            for (Prestamo p : prestamos) {
                if (p == null || p.getFechaPrestamo() == null) {
                    continue;
                }
                LocalDate fp = p.getFechaPrestamo();
                boolean cumpleInicio = (fechaInicio == null) || !fp.isBefore(fechaInicio);
                boolean cumpleFin = (fechaFin == null) || !fp.isAfter(fechaFin);
                if (!cumpleInicio || !cumpleFin) {
                    continue;
                }
                this.totalPrestamosPeriodo++;
                for (DetallePrestamo d : p.getDetalles()) {
                    if (d != null && d.getLibro() != null && d.getCantidad() > 0) {
                        Libro libro = d.getLibro();
                        conteo.put(libro, conteo.getOrDefault(libro, 0) + d.getCantidad());
                        this.totalEjemplaresPeriodo += d.getCantidad();
                    }
                }
            }
        }

        List<Map.Entry<Libro, Integer>> entradas = new ArrayList<>(conteo.entrySet());
        entradas.sort(Comparator
                .comparing(Map.Entry<Libro, Integer>::getValue, Comparator.reverseOrder())
                .thenComparing(e -> e.getKey().getTitulo(), String.CASE_INSENSITIVE_ORDER));

        this.rankingOrdenado = new LinkedHashMap<>();
        for (Map.Entry<Libro, Integer> entry : entradas) {
            this.rankingOrdenado.put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public String generarFormatoTexto() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String desde = fechaInicio != null ? fechaInicio.format(fmt) : "Inicio histórico";
        String hasta = fechaFin != null ? fechaFin.format(fmt) : "Hoy";

        StringBuilder sb = new StringBuilder();
        sb.append("=====================================================================================\n");
        sb.append("                   SISTEMA DE GESTIÓN DE BIBLIOTECA ESCOLAR\n");
        sb.append("          Universidad Católica Boliviana \"San Pablo\" — Gestión 2026\n");
        sb.append("                   REPORTE DE LIBROS MÁS SOLICITADOS\n");
        sb.append("=====================================================================================\n");
        sb.append(String.format("Periodo consultado          : %s al %s%n", desde, hasta));
        sb.append(String.format("Total préstamos en periodo  : %d%n", totalPrestamosPeriodo));
        sb.append(String.format("Total ejemplares prestados  : %d%n", totalEjemplaresPeriodo));
        sb.append(String.format("Títulos distintos solicit.  : %d%n", rankingOrdenado.size()));
        sb.append("-------------------------------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-15s %-30s %-20s %s%n", "POS", "ISBN", "TÍTULO", "AUTOR", "SOLICIT."));
        sb.append("-------------------------------------------------------------------------------------\n");

        if (rankingOrdenado.isEmpty()) {
            sb.append("  No se registraron préstamos dentro del rango de fechas seleccionado.\n");
        } else {
            int pos = 1;
            for (Map.Entry<Libro, Integer> entry : rankingOrdenado.entrySet()) {
                Libro l = entry.getKey();
                String titulo = recortar(l.getTitulo(), 29);
                String autor = recortar(l.getAutor(), 19);
                sb.append(String.format("%-4d %-15s %-30s %-20s %d%n",
                        pos++, l.getIsbn(), titulo, autor, entry.getValue()));
            }
        }

        sb.append("=====================================================================================\n");
        sb.append("Generado el: ").append(LocalDate.now().format(fmt)).append("\n");
        sb.append("Autor del sistema: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)\n");
        return sb.toString();
    }

    private String recortar(String texto, int max) {
        if (texto == null) return "";
        if (texto.length() <= max) return texto;
        return texto.substring(0, max - 3) + "...";
    }
}
