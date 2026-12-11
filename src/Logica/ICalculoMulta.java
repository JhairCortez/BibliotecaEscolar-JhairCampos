package Logica;

/**
 * Estrategia polimórfica para el cálculo de multas por retraso en devoluciones.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public interface ICalculoMulta {

    /**
     * Calcula el monto de la multa en bolivianos (Bs.) a partir de los días de retraso.
     *
     * @param diasRetraso cantidad de días transcurridos después de la fecha prevista
     * @return monto total a cobrar en Bs.
     */
    double calcularMonto(int diasRetraso);
}
