package Logica;

/**
 * Contrato para entidades capaces de generar una representación textual
 * estructurada para vista previa y exportación UTF-8.
 * Autor: Jhair — Programación II (UCB, Gestión 2026)
 */
public interface IReportable {

    /**
     * Genera el contenido formateado en texto plano UTF-8.
     *
     * @return representación textual del reporte o comprobante
     */
    String generarFormatoTexto();
}
