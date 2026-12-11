package Logica;

import java.io.Serializable;

/**
 * Estrategia de multa exonerada con motivo de justificación y monto igual a 0.0.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class MultaExonerada implements ICalculoMulta, Serializable {

    private static final long serialVersionUID = 1L;

    private String motivoJustificacion;

    public MultaExonerada() {
        this("Exoneración autorizada por Dirección");
    }

    public MultaExonerada(String motivoJustificacion) {
        setMotivoJustificacion(motivoJustificacion);
    }

    public String getMotivoJustificacion() {
        return motivoJustificacion;
    }

    public void setMotivoJustificacion(String motivoJustificacion) {
        if (motivoJustificacion == null || motivoJustificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe especificar un motivo de justificación para la exoneración.");
        }
        this.motivoJustificacion = motivoJustificacion.trim();
    }

    @Override
    public double calcularMonto(int diasRetraso) {
        return 0.0;
    }

    @Override
    public String toString() {
        return "Multa Exonerada (" + motivoJustificacion + ")";
    }
}
