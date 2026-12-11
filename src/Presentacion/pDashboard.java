package Presentacion;

import Logica.Docente;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Módulo Dashboard: 6 tarjetas KPI y tabla de préstamos activos/vencidos.
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pDashboard extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final Runnable onSyncGlobal;

    private final JLabel lblKpiTitulos = new JLabel("0");
    private final JLabel lblKpiEjemplares = new JLabel("0");
    private final JLabel lblKpiSocios = new JLabel("0");
    private final JLabel lblKpiActivos = new JLabel("0");
    private final JLabel lblKpiVencidos = new JLabel("0");
    private final JLabel lblKpiMultas = new JLabel("Bs. 0.00");

    private final DefaultTableModel modeloTabla;

    public pDashboard(SistemaBiblioteca sistema, Runnable onSyncGlobal) {
        this.sistema = sistema;
        this.onSyncGlobal = onSyncGlobal;
        setLayout(new BorderLayout(0, 14));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Encabezado + botón independiente Refrescar
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(pUtil.COLOR_FONDO);
        barraSuperior.add(pUtil.crearEncabezadoModulo(
                "Dashboard General",
                "Resumen en vivo del catálogo, socios, préstamos vigentes/vencidos y multas pendientes"
        ), BorderLayout.WEST);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        panelBtn.setBackground(pUtil.COLOR_FONDO);
        JButton btnRefrescar = pUtil.crearBotonPrimario("Refrescar");
        btnRefrescar.addActionListener(e -> refrescarDesdeBD());
        panelBtn.add(btnRefrescar);
        barraSuperior.add(panelBtn, BorderLayout.EAST);

        // 6 Tarjetas KPI (2 filas x 3 columnas)
        JPanel gridKpi = new JPanel(new GridLayout(2, 3, 14, 14));
        gridKpi.setBackground(pUtil.COLOR_FONDO);
        gridKpi.add(pUtil.crearTarjetaKPI("TÍTULOS EN CATÁLOGO", lblKpiTitulos, "Registros únicos por ISBN", pUtil.COLOR_SIDEBAR));
        gridKpi.add(pUtil.crearTarjetaKPI("EJEMPLARES DISPONIBLES", lblKpiEjemplares, "Stock físico actual en estantería", pUtil.COLOR_ACENTO));
        gridKpi.add(pUtil.crearTarjetaKPI("SOCIOS ACTIVOS", lblKpiSocios, "Estudiantes (lím. 3) y Docentes (lím. 5)", pUtil.COLOR_EXITO));
        gridKpi.add(pUtil.crearTarjetaKPI("PRÉSTAMOS ACTIVOS", lblKpiActivos, "Préstamos pendientes de devolución", pUtil.COLOR_HOVER));
        gridKpi.add(pUtil.crearTarjetaKPI("PRÉSTAMOS VENCIDOS", lblKpiVencidos, "Superaron la fecha prevista", pUtil.COLOR_PELIGRO));
        gridKpi.add(pUtil.crearTarjetaKPI("MULTAS PENDIENTES", lblKpiMultas, "Monto acumulado por cobrar", pUtil.COLOR_ADVERTENCIA));

        JPanel zonaSuperior = new JPanel(new BorderLayout(0, 10));
        zonaSuperior.setBackground(pUtil.COLOR_FONDO);
        zonaSuperior.add(barraSuperior, BorderLayout.NORTH);
        zonaSuperior.add(gridKpi, BorderLayout.CENTER);
        add(zonaSuperior, BorderLayout.NORTH);

        // Tabla de préstamos activos y vencidos
        JPanel tarjetaTabla = pUtil.crearTarjeta();
        JLabel lblSeccion = new JLabel("Préstamos Activos y Vencidos");
        lblSeccion.setFont(pUtil.FUENTE_SUBTITULO);
        lblSeccion.setForeground(pUtil.COLOR_SIDEBAR);
        lblSeccion.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        tarjetaTabla.add(lblSeccion, BorderLayout.NORTH);

        String[] columnas = {"N°", "Socio", "Tipo", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Estado"};
        modeloTabla = pUtil.crearModeloNoEditable(columnas);
        JTable tabla = pUtil.crearTablaEstilizada(modeloTabla);
        pUtil.aplicarAnchosColumnas(tabla, 55, 250, 100, 125, 145, 95, 135);
        tarjetaTabla.add(pUtil.envolverEnScroll(tabla), BorderLayout.CENTER);

        add(tarjetaTabla, BorderLayout.CENTER);
        refrescarVista();
    }

    private void refrescarDesdeBD() {
        try {
            sistema.sincronizarDesdeBD();
            refrescarVista();
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al refrescar Dashboard", ex.getMessage());
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        }
    }

    public void refrescarVista() {
        lblKpiTitulos.setText(String.valueOf(sistema.getTotalTitulos()));
        lblKpiEjemplares.setText(String.valueOf(sistema.getTotalEjemplaresDisponibles()));
        lblKpiSocios.setText(String.valueOf(sistema.getTotalSociosActivos()));
        lblKpiActivos.setText(String.valueOf(sistema.getTotalPrestamosActivos()));
        lblKpiVencidos.setText(String.valueOf(sistema.getTotalPrestamosVencidos()));
        lblKpiMultas.setText(String.format("%s (%d)",
                pUtil.formatearMoneda(sistema.getMontoMultasPendientes()),
                sistema.getTotalMultasPendientes()));

        modeloTabla.setRowCount(0);
        List<Prestamo> activos = sistema.obtenerPrestamosActivos();
        for (Prestamo p : activos) {
            String tipo = p.getSocio() instanceof Docente ? "Docente" : "Estudiante";
            modeloTabla.addRow(new Object[]{
                    p.getIdPrestamo(),
                    p.getSocio() != null ? p.getSocio().getNombreCompleto() : "-",
                    tipo,
                    pUtil.formatearFecha(p.getFechaPrestamo()),
                    pUtil.formatearFecha(p.getFechaDevolucionPrevista()),
                    p.getTotalEjemplares(),
                    p.obtenerEstadoVisual()
            });
        }
    }
}
