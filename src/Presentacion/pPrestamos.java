package Presentacion;

import Logica.DetallePrestamo;
import Logica.Docente;
import Logica.Libro;
import Logica.Prestamo;
import Logica.SistemaBiblioteca;
import Logica.Socio;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Módulo de gestión de préstamos con historial y carrito modal multi-ejemplar.
 * Botones 100% independientes: Nuevo, Ver Detalle, Exportar Comprobante TXT, Refrescar.
 * Diálogo modal: Agregar Libro, Quitar Libro, Vaciar Lista, Cancelar, Confirmar Préstamo.
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pPrestamos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final Runnable onSyncGlobal;

    private final DefaultTableModel modeloTabla;
    private final JTable tablaPrestamos;

    public pPrestamos(SistemaBiblioteca sistema, Runnable onSyncGlobal) {
        this.sistema = sistema;
        this.onSyncGlobal = onSyncGlobal;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(pUtil.crearEncabezadoModulo(
                "Gestión de Préstamos",
                "Historial completo y registro transaccional de préstamos con carrito de múltiples ejemplares"
        ), BorderLayout.NORTH);

        JPanel cuerpo = pUtil.crearTarjeta();
        cuerpo.setLayout(new BorderLayout(0, 12));

        JPanel barraBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barraBotones.setBackground(pUtil.COLOR_TARJETA);

        JButton btnNuevo = pUtil.crearBotonExito("Nuevo");
        JButton btnVerDetalle = pUtil.crearBotonPrimario("Ver Detalle");
        JButton btnExportar = pUtil.crearBotonSecundario("Exportar Comprobante TXT");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        btnNuevo.addActionListener(e -> abrirDialogoNuevoPrestamo());
        btnVerDetalle.addActionListener(e -> verDetalleSeleccionado());
        btnExportar.addActionListener(e -> exportarComprobanteSeleccionado());
        btnRefrescar.addActionListener(e -> refrescarDesdeBD());

        barraBotones.add(btnNuevo);
        barraBotones.add(btnVerDetalle);
        barraBotones.add(btnExportar);
        barraBotones.add(btnRefrescar);

        cuerpo.add(barraBotones, BorderLayout.NORTH);

        String[] columnas = {"N°", "Socio", "Tipo", "Fecha Préstamo", "Devolución Prevista", "Ejemplares", "Estado"};
        modeloTabla = pUtil.crearModeloNoEditable(columnas);
        tablaPrestamos = pUtil.crearTablaEstilizada(modeloTabla);
        pUtil.aplicarAnchosColumnas(tablaPrestamos, 55, 250, 100, 125, 145, 95, 135);
        cuerpo.add(pUtil.envolverEnScroll(tablaPrestamos), BorderLayout.CENTER);

        add(cuerpo, BorderLayout.CENTER);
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
            pUtil.mostrarError(this, "Error al refrescar préstamos", ex.getMessage());
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        }
    }

    public void refrescarVista() {
        modeloTabla.setRowCount(0);
        for (Prestamo p : sistema.getHistorialPrestamos()) {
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

    private Prestamo obtenerSeleccionado() {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila < 0) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un préstamo de la tabla.");
            return null;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        return sistema.buscarPrestamoPorId(id);
    }

    private void verDetalleSeleccionado() {
        Prestamo p = obtenerSeleccionado();
        if (p != null) {
            pUtil.mostrarTextoMonoespaciado(this, "Detalle del Préstamo #" + p.getIdPrestamo(),
                    p.generarComprobanteTexto());
        }
    }

    private void exportarComprobanteSeleccionado() {
        Prestamo p = obtenerSeleccionado();
        if (p == null) {
            return;
        }
        String ruta = pUtil.seleccionarArchivoGuardar(
                this,
                "Exportar Comprobante de Préstamo (UTF-8)",
                "comprobante_prestamo_" + p.getIdPrestamo() + ".txt",
                "Archivos de texto (*.txt)",
                "txt"
        );
        if (ruta == null) {
            return;
        }
        try {
            String guardada = sistema.exportarComprobantePrestamo(p, ruta);
            pUtil.mostrarInfo(this, "Comprobante exportado", "Archivo guardado en UTF-8:\n" + guardada);
        } catch (Exception ex) {
            pUtil.mostrarError(this, "Error al exportar comprobante", ex.getMessage());
        }
    }

    private void abrirDialogoNuevoPrestamo() {
        List<Socio> socios = sistema.getListaSocios();
        List<Libro> libros = sistema.getCatalogoLibros();
        if (socios.isEmpty() || libros.isEmpty()) {
            pUtil.mostrarAdvertencia(this, "Datos insuficientes",
                    "Debe contar con socios y libros registrados antes de emitir un préstamo.");
            return;
        }

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Registrar Nuevo Préstamo", true);
        dialogo.setLayout(new BorderLayout(0, 10));
        dialogo.getContentPane().setBackground(pUtil.COLOR_TARJETA);

        // Panel superior: datos de cabecera
        JPanel formCabecera = new JPanel(new GridBagLayout());
        formCabecera.setBackground(pUtil.COLOR_TARJETA);
        formCabecera.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<Socio> cmbSocio = new JComboBox<>(socios.toArray(new Socio[0]));
        cmbSocio.setFont(pUtil.FUENTE_NORMAL);
        JLabel lblEstadoSocio = new JLabel();
        lblEstadoSocio.setFont(pUtil.FUENTE_PEQUENA);

        Runnable actualizarInfoSocio = () -> {
            Socio sel = (Socio) cmbSocio.getSelectedItem();
            if (sel != null) {
                int activos = sistema.contarPrestamosActivosSocio(sel.getIdSocio());
                int multas = sistema.contarMultasPendientesSocio(sel.getIdSocio());
                String estado = sel.isEstadoActivo() ? "ACTIVO" : "INACTIVO";
                lblEstadoSocio.setText(String.format("Estado: %s | Préstamos activos: %d/%d | Multas pendientes: %d",
                        estado, activos, sel.obtenerLimitePrestamos(), multas));
                lblEstadoSocio.setForeground(
                        (!sel.isEstadoActivo() || multas > 0 || activos >= sel.obtenerLimitePrestamos())
                                ? pUtil.COLOR_PELIGRO : pUtil.COLOR_EXITO);
            }
        };
        cmbSocio.addActionListener(e -> actualizarInfoSocio.run());
        actualizarInfoSocio.run();

        JTextField txtFechaPrestamo = pUtil.crearCampoTexto(12);
        txtFechaPrestamo.setText(LocalDate.now().toString());
        JTextField txtFechaPrevista = pUtil.crearCampoTexto(12);
        txtFechaPrevista.setText(LocalDate.now().plusDays(7).toString());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formCabecera.add(etiqueta("Socio:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCabecera.add(cmbSocio, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3;
        formCabecera.add(lblEstadoSocio, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCabecera.add(etiqueta("Fecha Préstamo (AAAA-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        formCabecera.add(txtFechaPrestamo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCabecera.add(etiqueta("Devolución Prevista:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        formCabecera.add(txtFechaPrevista, gbc);

        // Panel central: selector de libros y carrito multi-ejemplar
        JPanel panelCarrito = new JPanel(new BorderLayout(0, 8));
        panelCarrito.setBackground(pUtil.COLOR_TARJETA);
        panelCarrito.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 18, 6, 18),
                BorderFactory.createTitledBorder("Carrito de Libros del Préstamo")
        ));

        JPanel barraLibro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        barraLibro.setBackground(pUtil.COLOR_TARJETA);

        JComboBox<Libro> cmbLibro = new JComboBox<>(libros.toArray(new Libro[0]));
        cmbLibro.setFont(pUtil.FUENTE_NORMAL);
        cmbLibro.setPreferredSize(new Dimension(340, 30));

        JSpinner spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        spCantidad.setFont(pUtil.FUENTE_NORMAL);

        JButton btnAgregarLibro = pUtil.crearBotonPrimario("Agregar Libro");
        JButton btnQuitarLibro = pUtil.crearBotonSecundario("Quitar Libro");
        JButton btnVaciarLista = pUtil.crearBotonPeligro("Vaciar Lista");

        barraLibro.add(etiqueta("Libro:"));
        barraLibro.add(cmbLibro);
        barraLibro.add(etiqueta("Cant.:"));
        barraLibro.add(spCantidad);
        barraLibro.add(btnAgregarLibro);
        barraLibro.add(btnQuitarLibro);
        barraLibro.add(btnVaciarLista);

        List<DetallePrestamo> itemsCarrito = new ArrayList<>();
        DefaultTableModel modeloCarrito = pUtil.crearModeloNoEditable(
                new String[]{"N°", "ISBN", "Título", "Stock Actual", "Cantidad"});
        JTable tablaCarrito = pUtil.crearTablaEstilizada(modeloCarrito);
        pUtil.aplicarAnchosColumnas(tablaCarrito, 50, 135, 310, 100, 90);

        Runnable refrescarCarrito = () -> {
            modeloCarrito.setRowCount(0);
            for (DetallePrestamo d : itemsCarrito) {
                modeloCarrito.addRow(new Object[]{
                        d.getLibro().getIdLibro(),
                        d.getLibro().getIsbn(),
                        d.getLibro().getTitulo(),
                        d.getLibro().getStockDisponible(),
                        d.getCantidad()
                });
            }
        };

        btnAgregarLibro.addActionListener(e -> {
            Libro sel = (Libro) cmbLibro.getSelectedItem();
            int cant = (Integer) spCantidad.getValue();
            if (sel == null) {
                return;
            }
            if (!sel.verificarDisponibilidad()) {
                pUtil.mostrarAdvertencia(dialogo, "Sin stock",
                        "El libro \"" + sel.getTitulo() + "\" no tiene ejemplares disponibles.");
                return;
            }
            // Verificar acumulado si ya está en el carrito
            for (DetallePrestamo existente : itemsCarrito) {
                if (existente.getLibro().equals(sel)) {
                    int total = existente.getCantidad() + cant;
                    if (total > sel.getStockDisponible()) {
                        pUtil.mostrarAdvertencia(dialogo, "Stock insuficiente",
                                "La cantidad acumulada (" + total + ") supera el stock disponible ("
                                        + sel.getStockDisponible() + ").");
                        return;
                    }
                    existente.setCantidad(total);
                    refrescarCarrito.run();
                    return;
                }
            }
            if (cant > sel.getStockDisponible()) {
                pUtil.mostrarAdvertencia(dialogo, "Stock insuficiente",
                        "Solicitado: " + cant + ", disponible: " + sel.getStockDisponible() + ".");
                return;
            }
            itemsCarrito.add(new DetallePrestamo(sel, cant));
            refrescarCarrito.run();
        });

        btnQuitarLibro.addActionListener(e -> {
            int fila = tablaCarrito.getSelectedRow();
            if (fila < 0) {
                pUtil.mostrarAdvertencia(dialogo, "Selección requerida", "Seleccione un libro del carrito para quitarlo.");
                return;
            }
            itemsCarrito.remove(fila);
            refrescarCarrito.run();
        });

        btnVaciarLista.addActionListener(e -> {
            itemsCarrito.clear();
            refrescarCarrito.run();
        });

        panelCarrito.add(barraLibro, BorderLayout.NORTH);
        JPanel wrapTabla = new JPanel(new BorderLayout());
        wrapTabla.setPreferredSize(new Dimension(760, 200));
        wrapTabla.add(pUtil.envolverEnScroll(tablaCarrito), BorderLayout.CENTER);
        panelCarrito.add(wrapTabla, BorderLayout.CENTER);

        // Panel inferior: Cancelar y Confirmar Préstamo
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(pUtil.COLOR_FONDO);
        JButton btnCancelar = pUtil.crearBotonSecundario("Cancelar");
        JButton btnConfirmar = pUtil.crearBotonExito("Confirmar Préstamo");

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnConfirmar.addActionListener(e -> {
            try {
                Socio socioSel = (Socio) cmbSocio.getSelectedItem();
                LocalDate fPrestamo = pUtil.parsearFecha(txtFechaPrestamo.getText(), "Fecha de Préstamo");
                LocalDate fPrevista = pUtil.parsearFecha(txtFechaPrevista.getText(), "Fecha de Devolución Prevista");

                if (itemsCarrito.isEmpty()) {
                    throw new IllegalArgumentException("Agregue al menos un libro al carrito antes de confirmar.");
                }

                Prestamo nuevo = new Prestamo(0, fPrestamo, fPrevista, Prestamo.ESTADO_ACTIVO, socioSel);
                for (DetallePrestamo d : itemsCarrito) {
                    nuevo.agregarDetalle(new DetallePrestamo(d.getLibro(), d.getCantidad()));
                }

                sistema.registrarPrestamo(nuevo);
                refrescarVista();
                if (onSyncGlobal != null) {
                    onSyncGlobal.run();
                }
                dialogo.dispose();
                pUtil.mostrarInfo(this, "Préstamo registrado",
                        "El préstamo #" + nuevo.getIdPrestamo() + " se registró exitosamente y el stock fue actualizado.");
            } catch (Exception ex) {
                pUtil.mostrarError(dialogo, "No se pudo registrar el préstamo", ex.getMessage());
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        dialogo.add(formCabecera, BorderLayout.NORTH);
        dialogo.add(panelCarrito, BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(pUtil.FUENTE_NEGRITA);
        lbl.setForeground(pUtil.COLOR_TEXTO);
        return lbl;
    }
}
