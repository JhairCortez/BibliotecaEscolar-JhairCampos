package Presentacion;

import Logica.Libro;
import Logica.SistemaBiblioteca;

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
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Módulo de gestión de libros con búsqueda por Título, Autor o Categoría
 * y botones 100% independientes (Buscar, Limpiar, Refrescar, Nuevo, Editar, Eliminar).
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pLibros extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final Runnable onSyncGlobal;

    private final JComboBox<String> cmbCriterio;
    private final JTextField txtBusqueda;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaLibros;

    public pLibros(SistemaBiblioteca sistema, Runnable onSyncGlobal) {
        this.sistema = sistema;
        this.onSyncGlobal = onSyncGlobal;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(pUtil.crearEncabezadoModulo(
                "Gestión de Libros",
                "Catálogo bibliográfico con búsqueda por Título, Autor o Categoría y control de stock"
        ), BorderLayout.NORTH);

        JPanel cuerpo = pUtil.crearTarjeta();
        cuerpo.setLayout(new BorderLayout(0, 12));

        // Barra de búsqueda y acciones (botones 100% independientes)
        JPanel barraControles = new JPanel(new BorderLayout(8, 8));
        barraControles.setBackground(pUtil.COLOR_TARJETA);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBusqueda.setBackground(pUtil.COLOR_TARJETA);
        JLabel lblPor = new JLabel("Buscar por:");
        lblPor.setFont(pUtil.FUENTE_NEGRITA);
        cmbCriterio = new JComboBox<>(new String[]{"Título", "Autor", "Categoría"});
        cmbCriterio.setFont(pUtil.FUENTE_NORMAL);
        txtBusqueda = pUtil.crearCampoTexto(22);

        JButton btnBuscar = pUtil.crearBotonPrimario("Buscar");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        btnBuscar.addActionListener(e -> ejecutarBusqueda());
        btnLimpiar.addActionListener(e -> limpiarBusqueda());
        btnRefrescar.addActionListener(e -> refrescarDesdeBD());

        panelBusqueda.add(lblPor);
        panelBusqueda.add(cmbCriterio);
        panelBusqueda.add(txtBusqueda);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);
        panelBusqueda.add(btnRefrescar);

        JPanel panelCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelCrud.setBackground(pUtil.COLOR_TARJETA);
        JButton btnNuevo = pUtil.crearBotonExito("Nuevo");
        JButton btnEditar = pUtil.crearBotonSecundario("Editar");
        JButton btnEliminar = pUtil.crearBotonPeligro("Eliminar");

        btnNuevo.addActionListener(e -> abrirDialogoLibro(null));
        btnEditar.addActionListener(e -> editarLibroSeleccionado());
        btnEliminar.addActionListener(e -> eliminarLibroSeleccionado());

        panelCrud.add(btnNuevo);
        panelCrud.add(btnEditar);
        panelCrud.add(btnEliminar);

        barraControles.add(panelBusqueda, BorderLayout.WEST);
        barraControles.add(panelCrud, BorderLayout.EAST);
        cuerpo.add(barraControles, BorderLayout.NORTH);

        String[] columnas = {"N°", "ISBN", "Título", "Autor", "Categoría", "Stock", "Estado"};
        modeloTabla = pUtil.crearModeloNoEditable(columnas);
        tablaLibros = pUtil.crearTablaEstilizada(modeloTabla);
        pUtil.aplicarAnchosColumnas(tablaLibros, 50, 135, 260, 185, 150, 70, 105);
        cuerpo.add(pUtil.envolverEnScroll(tablaLibros), BorderLayout.CENTER);

        add(cuerpo, BorderLayout.CENTER);
        refrescarVista();
    }

    private void ejecutarBusqueda() {
        String criterio = (String) cmbCriterio.getSelectedItem();
        String texto = txtBusqueda.getText();
        List<Libro> resultados;
        if ("Autor".equals(criterio)) {
            resultados = sistema.buscarPorAutor(texto);
        } else if ("Categoría".equals(criterio)) {
            resultados = sistema.buscarPorCategoria(texto);
        } else {
            resultados = sistema.buscarPorTitulo(texto);
        }
        poblarTabla(resultados);
    }

    private void limpiarBusqueda() {
        txtBusqueda.setText("");
        cmbCriterio.setSelectedIndex(0);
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
            pUtil.mostrarError(this, "Error al refrescar libros", ex.getMessage());
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        }
    }

    public void refrescarVista() {
        poblarTabla(sistema.getCatalogoLibros());
    }

    private void poblarTabla(List<Libro> libros) {
        modeloTabla.setRowCount(0);
        for (Libro l : libros) {
            modeloTabla.addRow(new Object[]{
                    l.getIdLibro(),
                    l.getIsbn(),
                    l.getTitulo(),
                    l.getAutor(),
                    l.getCategoria(),
                    l.getStockDisponible(),
                    l.verificarDisponibilidad() ? "Disponible" : "Agotado"
            });
        }
    }

    private Libro obtenerSeleccionado() {
        int fila = tablaLibros.getSelectedRow();
        if (fila < 0) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un libro de la tabla.");
            return null;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        return sistema.buscarLibroPorId(id);
    }

    private void editarLibroSeleccionado() {
        Libro libro = obtenerSeleccionado();
        if (libro != null) {
            abrirDialogoLibro(libro);
        }
    }

    private void eliminarLibroSeleccionado() {
        Libro libro = obtenerSeleccionado();
        if (libro == null) {
            return;
        }
        if (!pUtil.confirmar(this, "Confirmar eliminación",
                "¿Desea eliminar el libro \"" + libro.getTitulo() + "\" (ISBN: " + libro.getIsbn() + ")?")) {
            return;
        }
        try {
            sistema.eliminarLibro(libro.getIdLibro());
            refrescarVista();
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
            pUtil.mostrarInfo(this, "Libro eliminado", "El libro fue eliminado correctamente.");
        } catch (Exception ex) {
            pUtil.mostrarError(this, "No se pudo eliminar el libro", ex.getMessage());
        }
    }

    private void abrirDialogoLibro(Libro libroEditar) {
        boolean esEdicion = (libroEditar != null);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, esEdicion ? "Editar Libro #" + libroEditar.getIdLibro() : "Nuevo Libro", true);
        dialogo.setLayout(new BorderLayout(0, 10));
        dialogo.getContentPane().setBackground(pUtil.COLOR_TARJETA);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(pUtil.COLOR_TARJETA);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtIsbn = pUtil.crearCampoTexto(24);
        JTextField txtTitulo = pUtil.crearCampoTexto(24);
        JTextField txtAutor = pUtil.crearCampoTexto(24);
        JTextField txtCategoria = pUtil.crearCampoTexto(24);
        JSpinner spStock = new JSpinner(new SpinnerNumberModel(1, 0, 999, 1));
        spStock.setFont(pUtil.FUENTE_NORMAL);

        if (esEdicion) {
            txtIsbn.setText(libroEditar.getIsbn());
            txtTitulo.setText(libroEditar.getTitulo());
            txtAutor.setText(libroEditar.getAutor());
            txtCategoria.setText(libroEditar.getCategoria());
            spStock.setValue(libroEditar.getStockDisponible());
        }

        agregarFilaForm(form, gbc, 0, "ISBN (10 o 13 dígitos):", txtIsbn);
        agregarFilaForm(form, gbc, 1, "Título:", txtTitulo);
        agregarFilaForm(form, gbc, 2, "Autor:", txtAutor);
        agregarFilaForm(form, gbc, 3, "Categoría:", txtCategoria);
        agregarFilaForm(form, gbc, 4, "Stock Disponible:", spStock);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(pUtil.COLOR_FONDO);
        JButton btnCancelar = pUtil.crearBotonSecundario("Cancelar");
        JButton btnGuardar = pUtil.crearBotonExito(esEdicion ? "Guardar Cambios" : "Registrar Libro");

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            try {
                int stock = (Integer) spStock.getValue();
                Libro modelo = new Libro(
                        esEdicion ? libroEditar.getIdLibro() : 0,
                        txtIsbn.getText(),
                        txtTitulo.getText(),
                        txtAutor.getText(),
                        txtCategoria.getText(),
                        stock
                );
                if (esEdicion) {
                    sistema.actualizarLibro(modelo);
                } else {
                    sistema.agregarLibro(modelo);
                }
                refrescarVista();
                if (onSyncGlobal != null) {
                    onSyncGlobal.run();
                }
                dialogo.dispose();
                pUtil.mostrarInfo(this, "Operación exitosa",
                        esEdicion ? "Libro actualizado correctamente." : "Libro registrado correctamente.");
            } catch (Exception ex) {
                pUtil.mostrarError(dialogo, "Error de validación / persistencia", ex.getMessage());
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        dialogo.add(form, BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void agregarFilaForm(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, java.awt.Component campo) {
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
