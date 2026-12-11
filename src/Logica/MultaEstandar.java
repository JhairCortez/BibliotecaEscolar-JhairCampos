package Logica;

import java.io.Serializable;

/**
 * Estrategia de cálculo de multa estándar basada en una tarifa diaria configurable.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public class MultaEstandar implements ICalculoMulta, Serializable {

    private static final long serialVersionUID = 1L;
    public static final double TARIFA_DEFAULT = 2.50;

    private double tarifaPorDia;

    public MultaEstandar() {
        this(TARIFA_DEFAULT);
    }

    public MultaEstandar(double tarifaPorDia) {
        setTarifaPorDia(tarifaPorDia);
    }

    public double getTarifaPorDia() {
        return tarifaPorDia;
    }

    public void setTarifaPorDia(double tarifaPorDia) {
        if (tarifaPorDia < 0) {
            throw new IllegalArgumentException("La tarifa diaria no puede ser negativa.");
        }
        this.tarifaPorDia = tarifaPorDia;
    }

    @Override
    public double calcularMonto(int diasRetraso) {
        if (diasRetraso <= 0) {
            return 0.0;
        }
        return Math.round(diasRetraso * tarifaPorDia * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return String.format("Multa Estándar (Bs. %.2f/día)", tarifaPorDia);
    }
}
