package Presentacion;

import Logica.Libro;
import Logica.ReporteLibrosSolicitados;
import Logica.SistemaBiblioteca;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.Map;

/**
 * Módulo de Reportes, Bitácora UTF-8 y Respaldos Binarios (.dat).
 * Botones 100% independientes: Generar Ranking, Limpiar, Exportar Reporte TXT,
 * Ver Bitácora, Guardar Respaldo (.dat) y Leer Respaldo (.dat).
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pReportes extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final JTextField txtDesde;
    private final JTextField txtHasta;
    private final DefaultTableModel modeloRanking;
    private final JTextArea txtVistaPrevia;
    private ReporteLibrosSolicitados reporteActual;

    public pReportes(SistemaBiblioteca sistema) {
        this.sistema = sistema;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(pUtil.crearEncabezadoModulo(
                "Reportes, Bitácora y Respaldos Binarios",
                "Ranking de libros más solicitados por rango de fechas, exportación UTF-8 y serialización binaria (.dat)"
        ), BorderLayout.NORTH);

        JPanel cuerpo = pUtil.crearTarjeta();
        cuerpo.setLayout(new BorderLayout(0, 12));

        // Controles en dos filas independientes
        JPanel zonaControles = new JPanel(new BorderLayout(0, 8));
        zonaControles.setBackground(pUtil.COLOR_TARJETA);

        JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaFiltros.setBackground(pUtil.COLOR_TARJETA);
        JLabel lblDesde = new JLabel("Desde (AAAA-MM-DD):");
        lblDesde.setFont(pUtil.FUENTE_NEGRITA);
        txtDesde = pUtil.crearCampoTexto(11);
        txtDesde.setText(LocalDate.now().minusDays(30).toString());

        JLabel lblHasta = new JLabel("Hasta (AAAA-MM-DD):");
        lblHasta.setFont(pUtil.FUENTE_NEGRITA);
        txtHasta = pUtil.crearCampoTexto(11);
        txtHasta.setText(LocalDate.now().toString());

        JButton btnGenerar = pUtil.crearBotonPrimario("Generar Ranking");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnExportarTxt = pUtil.crearBotonSecundario("Exportar Reporte TXT");

        btnGenerar.addActionListener(e -> generarRanking());
        btnLimpiar.addActionListener(e -> limpiarFiltrosYVista());
        btnExportarTxt.addActionListener(e -> exportarReporteTxt());

        filaFiltros.add(lblDesde);
        filaFiltros.add(txtDesde);
        filaFiltros.add(lblHasta);
        filaFiltros.add(txtHasta);
        filaFiltros.add(btnGenerar);
        filaFiltros.add(btnLimpiar);
        filaFiltros.add(btnExportarTxt);

        JPanel filaRespaldos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaRespaldos.setBackground(pUtil.COLOR_TARJETA);
        JButton btnVerBitacora = pUtil.crearBotonSecundario("Ver Bitácora");
        JButton btnGuardarRespaldo = pUtil.crearBotonExito("Guardar Respaldo (.dat)");
        JButton btnLeerRespaldo = pUtil.crearBotonSecundario("Leer Respaldo (.dat)");

        btnVerBitacora.addActionListener(e -> mostrarBitacora());
        btnGuardarRespaldo.addActionListener(e -> guardarRespaldoDat());
        btnLeerRespaldo.addActionListener(e -> leerRespaldoDat());

        filaRespaldos.add(btnVerBitacora);
        filaRespaldos.add(btnGuardarRespaldo);
        filaRespaldos.add(btnLeerRespaldo);

        zonaControles.add(filaFiltros, BorderLayout.NORTH);
        zonaControles.add(filaRespaldos, BorderLayout.SOUTH);
        cuerpo.add(zonaControles, BorderLayout.NORTH);

        // Tabla de ranking + Vista previa monoespaciada (Consolas)
        modeloRanking = pUtil.crearModeloNoEditable(
                new String[]{"Pos.", "ISBN", "Título", "Autor", "Categoría", "Ejemplares Solicitados"});
        JTable tablaRanking = pUtil.crearTablaEstilizada(modeloRanking);
        pUtil.aplicarAnchosColumnas(tablaRanking, 55, 135, 260, 185, 150, 155);

        txtVistaPrevia = new JTextArea();
        txtVistaPrevia.setFont(pUtil.FUENTE_MONO);
        txtVistaPrevia.setEditable(false);
        txtVistaPrevia.setBackground(pUtil.COLOR_TARJETA);
        txtVistaPrevia.setForeground(pUtil.COLOR_TEXTO);
        txtVistaPrevia.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                pUtil.envolverEnScroll(tablaRanking),
                pUtil.envolverEnScroll(txtVistaPrevia)
        );
        split.setResizeWeight(0.45);
        split.setDividerSize(8);
        split.setBorder(null);
        cuerpo.add(split, BorderLayout.CENTER);

        add(cuerpo, BorderLayout.CENTER);
        refrescarVista();
    }

    public void refrescarVista() {
        generarRanking();
    }

    private void generarRanking() {
        try {
            LocalDate desde = pUtil.parsearFecha(txtDesde.getText(), "Desde");
            LocalDate hasta = pUtil.parsearFecha(txtHasta.getText(), "Hasta");
            reporteActual = sistema.generarReporteMasSolicitados(desde, hasta);

            modeloRanking.setRowCount(0);
            int pos = 1;
            for (Map.Entry<Libro, Integer> entry : reporteActual.getRankingOrdenado().entrySet()) {
                Libro l = entry.getKey();
                modeloRanking.addRow(new Object[]{
                        pos++,
                        l.getIsbn(),
                        l.getTitulo(),
                        l.getAutor(),
                        l.getCategoria(),
                        entry.getValue()
                });
            }
            txtVistaPrevia.setText(reporteActual.generarFormatoTexto());
            txtVistaPrevia.setCaretPosition(0);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al generar el ranking", ex.getMessage());
        }
    }

    private void limpiarFiltrosYVista() {
        txtDesde.setText(LocalDate.now().minusDays(30).toString());
        txtHasta.setText(LocalDate.now().toString());
        modeloRanking.setRowCount(0);
        txtVistaPrevia.setText("");
        reporteActual = null;
    }

    private void exportarReporteTxt() {
        if (reporteActual == null) {
            generarRanking();
            if (reporteActual == null) {
                return;
            }
        }
        String ruta = pUtil.seleccionarArchivoGuardar(
                this,
                "Exportar Reporte de Libros Más Solicitados (UTF-8)",
                "reporte_libros_solicitados_" + LocalDate.now() + ".txt",
                "Archivos de texto (*.txt)",
                "txt"
        );
        if (ruta == null) {
            return;
        }
        try {
            String guardada = sistema.exportarReporteTexto(reporteActual, ruta);
            pUtil.mostrarInfo(this, "Reporte exportado", "Reporte guardado en UTF-8:\n" + guardada);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al exportar reporte", ex.getMessage());
        }
    }

    private void mostrarBitacora() {
        try {
            String contenido = sistema.leerBitacora();
            txtVistaPrevia.setText(contenido);
            txtVistaPrevia.setCaretPosition(0);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al leer bitácora", ex.getMessage());
        }
    }

    private void guardarRespaldoDat() {
        String ruta = pUtil.seleccionarArchivoGuardar(
                this,
                "Guardar Respaldo Binario Completo (.dat)",
                "respaldo_biblioteca_" + LocalDate.now() + ".dat",
                "Archivos de respaldo binario (*.dat)",
                "dat"
        );
        if (ruta == null) {
            return;
        }
        try {
            String guardada = sistema.guardarRespaldoBinario(ruta);
            pUtil.mostrarInfo(this, "Respaldo guardado",
                    "Respaldo binario completo generado con ObjectOutputStream en:\n" + guardada);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al guardar respaldo", ex.getMessage());
        }
    }

    private void leerRespaldoDat() {
        String ruta = pUtil.seleccionarArchivoAbrir(
                this,
                "Leer Respaldo Binario (.dat)",
                "Archivos de respaldo binario (*.dat)",
                "dat"
        );
        if (ruta == null) {
            return;
        }
        try {
            String resumen = sistema.leerRespaldoBinario(ruta);
            txtVistaPrevia.setText(resumen);
            txtVistaPrevia.setCaretPosition(0);
            pUtil.mostrarInfo(this, "Respaldo leído correctamente",
                    "El contenido del archivo .dat fue deserializado y se muestra en la vista previa.");
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al leer respaldo binario", ex.getMessage());
        }
    }
}
