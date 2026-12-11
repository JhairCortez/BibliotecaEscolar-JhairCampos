package Logica;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Registro de devolución física de un préstamo, responsable del cálculo de
 * días de retraso y la generación polimórfica de multas.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class Devolucion implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idDevolucion;
    private LocalDate fechaEntregaReal;
    private String observaciones;

    // Relación de composición Devolucion *-- Multa del diagrama PlantUML
    private Multa multa;
    private int diasRetrasoCalculados;

    public Devolucion() {
        this.fechaEntregaReal = LocalDate.now();
        this.observaciones = "";
    }

    public Devolucion(int idDevolucion, LocalDate fechaEntregaReal, String observaciones) {
        this.idDevolucion = idDevolucion;
        setFechaEntregaReal(fechaEntregaReal);
        this.observaciones = observaciones != null ? observaciones.trim() : "";
    }

    public int getIdDevolucion() {
        return idDevolucion;
    }

    public void setIdDevolucion(int idDevolucion) {
        this.idDevolucion = idDevolucion;
    }

    public LocalDate getFechaEntregaReal() {
        return fechaEntregaReal;
    }

    public void setFechaEntregaReal(LocalDate fechaEntregaReal) {
        if (fechaEntregaReal == null) {
            throw new IllegalArgumentException("La fecha real de entrega es obligatoria.");
        }
        this.fechaEntregaReal = fechaEntregaReal;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones != null ? observaciones.trim() : "";
    }

    public Multa getMulta() {
        return multa;
    }

    public void setMulta(Multa multa) {
        this.multa = multa;
    }

    public int getDiasRetrasoCalculados() {
        return diasRetrasoCalculados;
    }

    /**
     * Calcula los días de retraso usando ChronoUnit.DAYS entre la fecha prevista
     * y la fecha real de entrega.
     *
     * @param fechaPrevista fecha límite de devolución del préstamo
     * @return número de días de retraso (>= 0)
     */
    public int calcularDiasRetraso(LocalDate fechaPrevista) {
        if (fechaPrevista == null) {
            throw new IllegalArgumentException("La fecha de devolución prevista no puede ser nula.");
        }
        long diferencia = ChronoUnit.DAYS.between(fechaPrevista, this.fechaEntregaReal);
        this.diasRetrasoCalculados = diferencia > 0 ? (int) diferencia : 0;
        return this.diasRetrasoCalculados;
    }

    /**
     * Genera la multa aplicando polimórficamente la estrategia ICalculoMulta recibida.
     *
     * @param estrategia estrategia de cálculo (MultaEstandar o MultaExonerada)
     * @return instancia de Multa generada y asociada a esta devolución
     */
    public Multa generarMulta(ICalculoMulta estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("Debe proporcionar una estrategia de cálculo de multa.");
        }
        double monto = estrategia.calcularMonto(this.diasRetrasoCalculados);
        boolean pagadaAutomatica = (monto <= 0.0) || (estrategia instanceof MultaExonerada);
        Multa nuevaMulta = new Multa(0, this.diasRetrasoCalculados, monto, pagadaAutomatica, estrategia);
        nuevaMulta.setIdDevolucion(this.idDevolucion);
        nuevaMulta.setFechaEmision(this.fechaEntregaReal);
        this.multa = nuevaMulta;
        return nuevaMulta;
    }
}
