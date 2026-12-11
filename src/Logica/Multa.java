package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Representa una multa generada a partir de una devolución tardía.
 * Implementa IReportable para emitir comprobantes en texto plano UTF-8.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Multa implements IReportable, Serializable {

    private static final long serialVersionUID = 1L;

    private int idMulta;
    private int diasRetraso;
    private double montoTotal;
    private boolean pagada;

    // Relación de agregación Multa o-- ICalculoMulta del diagrama PlantUML
    private ICalculoMulta estrategiaCalculo;

    // Metadatos informativos para la vista de tabla y el comprobante
    private int idDevolucion;
    private int idPrestamo;
    private String nombreSocio;
    private String ciSocio;
    private LocalDate fechaEmision;

    public Multa() {
        this.fechaEmision = LocalDate.now();
    }

    public Multa(int idMulta, int diasRetraso, double montoTotal, boolean pagada) {
        this(idMulta, diasRetraso, montoTotal, pagada, new MultaEstandar());
    }

    public Multa(int idMulta, int diasRetraso, double montoTotal, boolean pagada, ICalculoMulta estrategiaCalculo) {
        this.idMulta = idMulta;
        setDiasRetraso(diasRetraso);
        setMontoTotal(montoTotal);
        this.pagada = pagada;
        this.estrategiaCalculo = estrategiaCalculo != null ? estrategiaCalculo : new MultaEstandar();
        this.fechaEmision = LocalDate.now();
    }

    public int getIdMulta() {
        return idMulta;
    }

    public void setIdMulta(int idMulta) {
        this.idMulta = idMulta;
    }

    public int getDiasRetraso() {
        return diasRetraso;
    }

    public void setDiasRetraso(int diasRetraso) {
        if (diasRetraso < 0) {
            throw new IllegalArgumentException("Los días de retraso no pueden ser negativos.");
        }
        this.diasRetraso = diasRetraso;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        if (montoTotal < 0) {
            throw new IllegalArgumentException("El monto total de la multa no puede ser negativo.");
        }
        this.montoTotal = Math.round(montoTotal * 100.0) / 100.0;
    }

    public boolean isPagada() {
        return pagada;
    }

    public void setPagada(boolean pagada) {
        this.pagada = pagada;
    }

    public ICalculoMulta getEstrategiaCalculo() {
        return estrategiaCalculo;
    }

    public void setEstrategiaCalculo(ICalculoMulta estrategiaCalculo) {
        this.estrategiaCalculo = estrategiaCalculo;
    }

    public int getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(int idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public String getNombreSocio() {
        return nombreSocio;
    }

    public void setNombreSocio(String nombreSocio) {
        this.nombreSocio = nombreSocio;
    }

    public String getCiSocio() {
        return ciSocio;
    }

    public void setCiSocio(String ciSocio) {
        this.ciSocio = ciSocio;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision != null ? fechaEmision : LocalDate.now();
    }

    public boolean esExonerada() {
        return estrategiaCalculo instanceof MultaExonerada;
    }

    public String obtenerDescripcionEstado() {
        if (esExonerada()) {
            return "EXONERADA";
        }
        return pagada ? "PAGADA" : "PENDIENTE";
    }

    public void registrarPago() {
        if (this.pagada) {
            throw new IllegalStateException("La multa #" + idMulta + " ya fue cancelada o exonerada.");
        }
        this.pagada = true;
    }

    @Override
    public String generarFormatoTexto() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fechaTexto = fechaEmision != null ? fechaEmision.format(fmt) : LocalDate.now().format(fmt);
        String detalleEstrategia;
        if (estrategiaCalculo instanceof MultaEstandar) {
            MultaEstandar est = (MultaEstandar) estrategiaCalculo;
            detalleEstrategia = String.format(Locale.US, "Multa Estándar (Tarifa: Bs. %.2f / día)", est.getTarifaPorDia());
        } else if (estrategiaCalculo instanceof MultaExonerada) {
            MultaExonerada exo = (MultaExonerada) estrategiaCalculo;
            detalleEstrategia = "Multa Exonerada — Motivo: " + exo.getMotivoJustificacion();
        } else {
            detalleEstrategia = "Cálculo personalizado";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("          SISTEMA DE GESTIÓN DE BIBLIOTECA ESCOLAR\n");
        sb.append("     Universidad Católica Boliviana \"San Pablo\" — Gestión 2026\n");
        sb.append("                   COMPROBANTE DE MULTA\n");
        sb.append("==================================================================\n");
        sb.append(String.format("Nro. Multa       : #%d%n", idMulta));
        sb.append(String.format("Nro. Préstamo    : %s%n", idPrestamo > 0 ? "#" + idPrestamo : "N/A"));
        sb.append(String.format("Nro. Devolución  : %s%n", idDevolucion > 0 ? "#" + idDevolucion : "N/A"));
        sb.append(String.format("Fecha Emisión    : %s%n", fechaTexto));
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("Socio            : %s%n", nombreSocio != null ? nombreSocio : "No especificado"));
        sb.append(String.format("CI               : %s%n", ciSocio != null ? ciSocio : "No especificado"));
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("Días de retraso  : %d día(s)%n", diasRetraso));
        sb.append(String.format("Estrategia       : %s%n", detalleEstrategia));
        sb.append(String.format(Locale.US, "Monto Total      : Bs. %.2f%n", montoTotal));
        sb.append(String.format("Estado           : %s%n", obtenerDescripcionEstado()));
        sb.append("==================================================================\n");
        sb.append("Autor del sistema: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)\n");
        return sb.toString();
    }
}
