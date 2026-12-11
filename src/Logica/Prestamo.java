package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un préstamo bibliotecario realizado a un socio con uno o más detalles.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Prestamo implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String ESTADO_ACTIVO = "ACTIVO";
    public static final String ESTADO_DEVUELTO = "DEVUELTO";

    private int idPrestamo;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucionPrevista;
    private String estado;
    private Socio socio;
    private List<DetallePrestamo> detalles;

    // Relación de composición Prestamo *-- Devolucion del diagrama PlantUML
    private Devolucion devolucion;

    public Prestamo() {
        this.fechaPrestamo = LocalDate.now();
        this.fechaDevolucionPrevista = LocalDate.now().plusDays(7);
        this.estado = ESTADO_ACTIVO;
        this.detalles = new ArrayList<>();
    }

    public Prestamo(int idPrestamo, LocalDate fechaPrestamo, LocalDate fechaDevolucionPrevista,
                    String estado, Socio socio) {
        this.idPrestamo = idPrestamo;
        setFechaPrestamo(fechaPrestamo);
        setFechaDevolucionPrevista(fechaDevolucionPrevista);
        setEstado(estado);
        setSocio(socio);
        this.detalles = new ArrayList<>();
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        if (fechaPrestamo == null) {
            throw new IllegalArgumentException("La fecha de préstamo es obligatoria.");
        }
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucionPrevista() {
        return fechaDevolucionPrevista;
    }

    public void setFechaDevolucionPrevista(LocalDate fechaDevolucionPrevista) {
        if (fechaDevolucionPrevista == null) {
            throw new IllegalArgumentException("La fecha de devolución prevista es obligatoria.");
        }
        if (this.fechaPrestamo != null && fechaDevolucionPrevista.isBefore(this.fechaPrestamo)) {
            throw new IllegalArgumentException("La fecha prevista de devolución no puede ser anterior a la fecha de préstamo.");
        }
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            this.estado = ESTADO_ACTIVO;
        } else {
            this.estado = estado.trim().toUpperCase();
        }
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("El socio del préstamo es obligatorio.");
        }
        this.socio = socio;
    }

    public List<DetallePrestamo> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public void setDetalles(List<DetallePrestamo> detalles) {
        this.detalles = detalles != null ? new ArrayList<>(detalles) : new ArrayList<>();
    }

    public Devolucion getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(Devolucion devolucion) {
        this.devolucion = devolucion;
    }

    public boolean estaActivo() {
        return ESTADO_ACTIVO.equalsIgnoreCase(this.estado);
    }

    public boolean estaVencido() {
        return estaActivo() && fechaDevolucionPrevista != null && fechaDevolucionPrevista.isBefore(LocalDate.now());
    }

    public int obtenerDiasRetrasoActual() {
        if (!estaVencido()) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(fechaDevolucionPrevista, LocalDate.now());
    }

    public String obtenerEstadoVisual() {
        if (estaVencido()) {
            return "VENCIDO (" + obtenerDiasRetrasoActual() + " d)";
        }
        return estado;
    }

    public int getTotalEjemplares() {
        int total = 0;
        for (DetallePrestamo d : detalles) {
            total += d.getCantidad();
        }
        return total;
    }

    public void agregarDetalle(DetallePrestamo detalle) {
        if (detalle == null || detalle.getLibro() == null) {
            throw new IllegalArgumentException("El detalle del préstamo y su libro son obligatorios.");
        }
        if (detalle.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad solicitada debe ser mayor a cero.");
        }
        // Si el libro ya está en la lista, acumula la cantidad
        for (DetallePrestamo existente : detalles) {
            if (existente.getLibro() != null && existente.getLibro().equals(detalle.getLibro())) {
                existente.setCantidad(existente.getCantidad() + detalle.getCantidad());
                return;
            }
        }
        detalles.add(detalle);
    }

    public Devolucion registrarDevolucion(LocalDate fechaReal) {
        if (!estaActivo()) {
            throw new IllegalStateException("El préstamo #" + idPrestamo + " ya se encuentra devuelto.");
        }
        LocalDate fechaEntrega = fechaReal != null ? fechaReal : LocalDate.now();
        Devolucion nuevaDevolucion = new Devolucion(0, fechaEntrega, "");
        nuevaDevolucion.calcularDiasRetraso(this.fechaDevolucionPrevista);
        this.devolucion = nuevaDevolucion;
        this.estado = ESTADO_DEVUELTO;
        return nuevaDevolucion;
    }

    public String generarComprobanteTexto() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("          SISTEMA DE GESTIÓN DE BIBLIOTECA ESCOLAR\n");
        sb.append("     Universidad Católica Boliviana \"San Pablo\" — Gestión 2026\n");
        sb.append("                  COMPROBANTE DE PRÉSTAMO\n");
        sb.append("==================================================================\n");
        sb.append(String.format("Nro. Préstamo         : #%d%n", idPrestamo));
        sb.append(String.format("Estado                : %s%n", obtenerEstadoVisual()));
        sb.append(String.format("Fecha de Préstamo     : %s%n", fechaPrestamo.format(fmt)));
        sb.append(String.format("Devolución Prevista   : %s%n", fechaDevolucionPrevista.format(fmt)));
        sb.append("------------------------------------------------------------------\n");
        if (socio != null) {
            sb.append(String.format("Socio                 : %s%n", socio.getNombreCompleto()));
            sb.append(String.format("CI                    : %s%n", socio.getCi()));
            sb.append(String.format("Tipo de Socio         : %s (Límite: %d)%n",
                    socio instanceof Docente ? "Docente" : "Estudiante", socio.obtenerLimitePrestamos()));
        }
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-15s %-32s %s%n", "#", "ISBN", "TÍTULO", "CANT."));
        sb.append("------------------------------------------------------------------\n");
        int idx = 1;
        for (DetallePrestamo d : detalles) {
            String isbn = d.getLibro() != null ? d.getLibro().getIsbn() : "-";
            String titulo = d.getLibro() != null ? d.getLibro().getTitulo() : "-";
            if (titulo.length() > 31) {
                titulo = titulo.substring(0, 28) + "...";
            }
            sb.append(String.format("%-4d %-15s %-32s %d%n", idx++, isbn, titulo, d.getCantidad()));
        }
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("Total de ejemplares   : %d%n", getTotalEjemplares()));
        if (devolucion != null) {
            sb.append("------------------------------------------------------------------\n");
            sb.append(String.format("Fecha Entrega Real    : %s%n", devolucion.getFechaEntregaReal().format(fmt)));
            sb.append(String.format("Observaciones         : %s%n",
                    devolucion.getObservaciones().isEmpty() ? "Sin observaciones" : devolucion.getObservaciones()));
            if (devolucion.getMulta() != null) {
                sb.append(String.format("Multa Asociada        : #%d (%s — Bs. %.2f)%n",
                        devolucion.getMulta().getIdMulta(),
                        devolucion.getMulta().obtenerDescripcionEstado(),
                        devolucion.getMulta().getMontoTotal()));
            }
        }
        sb.append("==================================================================\n");
        sb.append("Autor del sistema: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)\n");
        return sb.toString();
    }
}
