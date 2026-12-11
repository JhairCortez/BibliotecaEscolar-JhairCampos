package Presentacion;

import Logica.Devolucion;
import Logica.ICalculoMulta;
import Logica.Multa;
import Logica.MultaEstandar;
import Logica.MultaExonerada;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

/**
 * Módulo de Devoluciones y Multas con dos paneles independientes:
 * 1) Préstamos Activos (Registrar Devolución, Refrescar)
 * 2) Multas Registradas (Ver Comprobante, Exportar Comprobante TXT, Registrar Pago)
 * Incluye diálogo modal con selector polimórfico (MultaEstandar vs MultaExonerada) y previsualización.
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pDevolucionesMultas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final Runnable onSyncGlobal;

    private final DefaultTableModel modeloActivos;
    private final JTable tablaActivos;

    private final DefaultTableModel modeloMultas;
    private final JTable tablaMultas;

    public pDevolucionesMultas(SistemaBiblioteca sistema, Runnable onSyncGlobal) {
        this.sistema = sistema;
        this.onSyncGlobal = onSyncGlobal;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(pUtil.crearEncabezadoModulo(
                "Devoluciones y Multas",
                "Recepción de ejemplares con reposición de stock, cálculo polimórfico de multas y registro de pagos"
        ), BorderLayout.NORTH);

        // Panel superior: Préstamos Activos
        JPanel panelPrestamos = pUtil.crearTarjeta();
        panelPrestamos.setLayout(new BorderLayout(0, 10));

        JPanel cabeceraPrestamos = new JPanel(new BorderLayout());
        cabeceraPrestamos.setBackground(pUtil.COLOR_TARJETA);
        JLabel lblActivos = new JLabel("Préstamos Activos Pendientes de Devolución");
        lblActivos.setFont(pUtil.FUENTE_SUBTITULO);
        lblActivos.setForeground(pUtil.COLOR_SIDEBAR);

        JPanel btnsPrestamos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnsPrestamos.setBackground(pUtil.COLOR_TARJETA);
        JButton btnRegistrarDevolucion = pUtil.crearBotonExito("Registrar Devolución");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        btnRegistrarDevolucion.addActionListener(e -> abrirDialogoDevolucion());
        btnRefrescar.addActionListener(e -> refrescarDesdeBD());

        btnsPrestamos.add(btnRegistrarDevolucion);
        btnsPrestamos.add(btnRefrescar);
        cabeceraPrestamos.add(lblActivos, BorderLayout.WEST);
        cabeceraPrestamos.add(btnsPrestamos, BorderLayout.EAST);

        modeloActivos = pUtil.crearModeloNoEditable(
                new String[]{"N°", "Socio", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Retraso", "Estado"});
        tablaActivos = pUtil.crearTablaEstilizada(modeloActivos);
        pUtil.aplicarAnchosColumnas(tablaActivos, 55, 235, 120, 140, 90, 95, 130);
        panelPrestamos.add(cabeceraPrestamos, BorderLayout.NORTH);
        panelPrestamos.add(pUtil.envolverEnScroll(tablaActivos), BorderLayout.CENTER);

        // Panel inferior: Multas
        JPanel panelMultas = pUtil.crearTarjeta();
        panelMultas.setLayout(new BorderLayout(0, 10));

        JPanel cabeceraMultas = new JPanel(new BorderLayout());
        cabeceraMultas.setBackground(pUtil.COLOR_TARJETA);
        JLabel lblMultas = new JLabel("Registro de Multas (Estándar y Exoneradas)");
        lblMultas.setFont(pUtil.FUENTE_SUBTITULO);
        lblMultas.setForeground(pUtil.COLOR_SIDEBAR);

        JPanel btnsMultas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnsMultas.setBackground(pUtil.COLOR_TARJETA);
        JButton btnVerComprobante = pUtil.crearBotonPrimario("Ver Comprobante");
        JButton btnExportarComprobante = pUtil.crearBotonSecundario("Exportar Comprobante TXT");
        JButton btnRegistrarPago = pUtil.crearBotonExito("Registrar Pago");

        btnVerComprobante.addActionListener(e -> verComprobanteMulta());
        btnExportarComprobante.addActionListener(e -> exportarComprobanteMulta());
        btnRegistrarPago.addActionListener(e -> registrarPagoSeleccionado());

        btnsMultas.add(btnVerComprobante);
        btnsMultas.add(btnExportarComprobante);
        btnsMultas.add(btnRegistrarPago);
        cabeceraMultas.add(lblMultas, BorderLayout.WEST);
        cabeceraMultas.add(btnsMultas, BorderLayout.EAST);

        modeloMultas = pUtil.crearModeloNoEditable(
                new String[]{"N° Multa", "N° Préstamo", "Socio", "Días Retraso", "Estrategia Aplicada", "Monto (Bs.)", "Estado"});
        tablaMultas = pUtil.crearTablaEstilizada(modeloMultas);
        pUtil.aplicarAnchosColumnas(tablaMultas, 75, 95, 210, 95, 240, 100, 100);
        panelMultas.add(cabeceraMultas, BorderLayout.NORTH);
        panelMultas.add(pUtil.envolverEnScroll(tablaMultas), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelPrestamos, panelMultas);
        split.setResizeWeight(0.5);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setBackground(pUtil.COLOR_FONDO);

        add(split, BorderLayout.CENTER);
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
            pUtil.mostrarError(this, "Error al refrescar devoluciones y multas", ex.getMessage());
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        }
    }

    public void refrescarVista() {
        modeloActivos.setRowCount(0);
        for (Prestamo p : sistema.obtenerPrestamosActivos()) {
            modeloActivos.addRow(new Object[]{
                    p.getIdPrestamo(),
                    p.getSocio() != null ? p.getSocio().getNombreCompleto() : "-",
                    pUtil.formatearFecha(p.getFechaPrestamo()),
                    pUtil.formatearFecha(p.getFechaDevolucionPrevista()),
                    p.getTotalEjemplares(),
                    p.obtenerDiasRetrasoActual() + " día(s)",
                    p.obtenerEstadoVisual()
            });
        }

        modeloMultas.setRowCount(0);
        for (Multa m : sistema.obtenerListaMultas()) {
            modeloMultas.addRow(new Object[]{
                    m.getIdMulta(),
                    m.getIdPrestamo(),
                    m.getNombreSocio() != null ? m.getNombreSocio() : "-",
                    m.getDiasRetraso(),
                    m.getEstrategiaCalculo() != null ? m.getEstrategiaCalculo().toString() : "-",
                    pUtil.formatearMoneda(m.getMontoTotal()),
                    m.obtenerDescripcionEstado()
            });
        }
    }

    private Prestamo obtenerPrestamoActivoSeleccionado() {
        int fila = tablaActivos.getSelectedRow();
        if (fila < 0) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un préstamo activo para registrar su devolución.");
            return null;
        }
        int id = (int) modeloActivos.getValueAt(fila, 0);
        return sistema.buscarPrestamoPorId(id);
    }

    private Multa obtenerMultaSeleccionada() {
        int fila = tablaMultas.getSelectedRow();
        if (fila < 0) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione una multa de la tabla.");
            return null;
        }
        int id = (int) modeloMultas.getValueAt(fila, 0);
        return sistema.buscarMultaPorId(id);
    }

    private void abrirDialogoDevolucion() {
        Prestamo prestamo = obtenerPrestamoActivoSeleccionado();
        if (prestamo == null) {
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Registrar Devolución — Préstamo #" + prestamo.getIdPrestamo(), true);
        dialogo.setLayout(new BorderLayout(0, 10));
        dialogo.getContentPane().setBackground(pUtil.COLOR_TARJETA);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(pUtil.COLOR_TARJETA);
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblResumen = new JLabel(String.format(
                "Socio: %s | Fecha Préstamo: %s | Prevista: %s | Ejemplares: %d",
                prestamo.getSocio().getNombreCompleto(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucionPrevista(),
                prestamo.getTotalEjemplares()
        ));
        lblResumen.setFont(pUtil.FUENTE_NEGRITA);
        lblResumen.setForeground(pUtil.COLOR_SIDEBAR);

        JTextField txtFechaReal = pUtil.crearCampoTexto(14);
        txtFechaReal.setText(LocalDate.now().toString());
        JTextField txtObservaciones = pUtil.crearCampoTexto(28);

        JRadioButton rbEstandar = new JRadioButton("Multa Estándar (tarifa diaria en Bs.)", true);
        JRadioButton rbExonerada = new JRadioButton("Multa Exonerada (monto Bs. 0.00 con motivo)");
        rbEstandar.setBackground(pUtil.COLOR_TARJETA);
        rbExonerada.setBackground(pUtil.COLOR_TARJETA);
        rbEstandar.setFont(pUtil.FUENTE_NORMAL);
        rbExonerada.setFont(pUtil.FUENTE_NORMAL);

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbEstandar);
        grupo.add(rbExonerada);

        JTextField txtTarifa = pUtil.crearCampoTexto(10);
        txtTarifa.setText("2.50");
        JTextField txtMotivo = pUtil.crearCampoTexto(28);
        txtMotivo.setEnabled(false);

        rbEstandar.addActionListener(e -> {
            txtTarifa.setEnabled(true);
            txtMotivo.setEnabled(false);
        });
        rbExonerada.addActionListener(e -> {
            txtTarifa.setEnabled(false);
            txtMotivo.setEnabled(true);
        });

        JTextArea txtPreview = new JTextArea(6, 48);
        txtPreview.setFont(pUtil.FUENTE_MONO);
        txtPreview.setEditable(false);
        txtPreview.setBackground(pUtil.COLOR_FONDO);
        txtPreview.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        Runnable actualizarPreview = () -> {
            try {
                LocalDate fechaReal = pUtil.parsearFecha(txtFechaReal.getText(), "Fecha Real de Entrega");
                ICalculoMulta estrategia = construirEstrategia(rbEstandar.isSelected(), txtTarifa.getText(), txtMotivo.getText());
                txtPreview.setText(sistema.previsualizarDevolucion(prestamo.getIdPrestamo(), fechaReal, estrategia));
            } catch (Exception ex) {
                txtPreview.setText("Previsualización pendiente: " + ex.getMessage());
            }
        };

        JButton btnPrevisualizar = pUtil.crearBotonPrimario("Previsualizar Cálculo");
        btnPrevisualizar.addActionListener(e -> actualizarPreview.run());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(lblResumen, gbc);

        gbc.gridwidth = 1;
        agregarFila(form, gbc, 1, "Fecha Real de Entrega (AAAA-MM-DD):", txtFechaReal);
        agregarFila(form, gbc, 2, "Observaciones:", txtObservaciones);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(rbEstandar, gbc);
        gbc.gridwidth = 1;
        agregarFila(form, gbc, 4, "Tarifa Diaria (Bs.):", txtTarifa);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        form.add(rbExonerada, gbc);
        gbc.gridwidth = 1;
        agregarFila(form, gbc, 6, "Motivo de Exoneración:", txtMotivo);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JPanel filaPrevBtn = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        filaPrevBtn.setBackground(pUtil.COLOR_TARJETA);
        filaPrevBtn.add(btnPrevisualizar);
        form.add(filaPrevBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        form.add(pUtil.envolverEnScroll(txtPreview), gbc);

        actualizarPreview.run();

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(pUtil.COLOR_FONDO);
        JButton btnCancelar = pUtil.crearBotonSecundario("Cancelar");
        JButton btnConfirmar = pUtil.crearBotonExito("Confirmar Devolución");

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnConfirmar.addActionListener(e -> {
            try {
                LocalDate fechaReal = pUtil.parsearFecha(txtFechaReal.getText(), "Fecha Real de Entrega");
                ICalculoMulta estrategia = construirEstrategia(rbEstandar.isSelected(), txtTarifa.getText(), txtMotivo.getText());
                Devolucion dev = sistema.registrarDevolucion(
                        prestamo.getIdPrestamo(), fechaReal, txtObservaciones.getText(), estrategia);
                refrescarVista();
                if (onSyncGlobal != null) {
                    onSyncGlobal.run();
                }
                dialogo.dispose();
                String msg = "Devolución #" + dev.getIdDevolucion() + " registrada y stock repuesto correctamente.";
                if (dev.getMulta() != null) {
                    msg += "\nMulta generada: " + dev.getMulta().obtenerDescripcionEstado()
                            + " — " + pUtil.formatearMoneda(dev.getMulta().getMontoTotal());
                }
                pUtil.mostrarInfo(this, "Devolución registrada", msg);
            } catch (Exception ex) {
                pUtil.mostrarError(dialogo, "No se pudo registrar la devolución", ex.getMessage());
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        dialogo.add(form, BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private ICalculoMulta construirEstrategia(boolean esEstandar, String tarifaTxt, String motivoTxt) {
        if (esEstandar) {
            try {
                double tarifa = Double.parseDouble(tarifaTxt.trim().replace(",", "."));
                return new MultaEstandar(tarifa);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("La tarifa diaria debe ser un número válido (ej. 2.50).");
            }
        }
        return new MultaExonerada(motivoTxt);
    }

    private void verComprobanteMulta() {
        Multa m = obtenerMultaSeleccionada();
        if (m != null) {
            pUtil.mostrarTextoMonoespaciado(this, "Comprobante de Multa #" + m.getIdMulta(),
                    m.generarFormatoTexto());
        }
    }

    private void exportarComprobanteMulta() {
        Multa m = obtenerMultaSeleccionada();
        if (m == null) {
            return;
        }
        String ruta = pUtil.seleccionarArchivoGuardar(
                this,
                "Exportar Comprobante de Multa (UTF-8)",
                "comprobante_multa_" + m.getIdMulta() + ".txt",
                "Archivos de texto (*.txt)",
                "txt"
        );
        if (ruta == null) {
            return;
        }
        try {
            String guardada = sistema.exportarReporteTexto(m, ruta);
            pUtil.mostrarInfo(this, "Comprobante exportado", "Archivo guardado en UTF-8:\n" + guardada);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al exportar comprobante", ex.getMessage());
        }
    }

    private void registrarPagoSeleccionado() {
        Multa m = obtenerMultaSeleccionada();
        if (m == null) {
            return;
        }
        if (m.isPagada()) {
            pUtil.mostrarInfo(this, "Multa ya liquidada",
                    "La multa #" + m.getIdMulta() + " ya se encuentra en estado: " + m.obtenerDescripcionEstado() + ".");
            return;
        }
        if (!pUtil.confirmar(this, "Confirmar pago de multa",
                "¿Desea registrar el pago de la Multa #" + m.getIdMulta()
                        + " por " + pUtil.formatearMoneda(m.getMontoTotal())
                        + " del socio " + m.getNombreSocio() + "?")) {
            return;
        }
        try {
            sistema.registrarPagoMulta(m.getIdMulta());
            refrescarVista();
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
            pUtil.mostrarInfo(this, "Pago registrado",
                    "La multa #" + m.getIdMulta() + " fue marcada como PAGADA correctamente.");
        } catch (Exception ex) {
            pUtil.mostrarError(this, "No se pudo registrar el pago", ex.getMessage());
        }
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(pUtil.FUENTE_NEGRITA);
        lbl.setForeground(pUtil.COLOR_TEXTO);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(campo, gbc);
    }
}
