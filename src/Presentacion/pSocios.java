package Presentacion;

import Logica.Docente;
import Logica.Estudiante;
import Logica.SistemaBiblioteca;
import Logica.Socio;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Módulo de gestión de socios (Estudiantes con límite 3 y Docentes con límite 5).
 * Botones 100% independientes: Buscar, Limpiar, Refrescar, Nuevo, Editar,
 * Ver Ficha, Activar, Desactivar y Eliminar.
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pSocios extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SistemaBiblioteca sistema;
    private final Runnable onSyncGlobal;

    private final JTextField txtBusqueda;
    private final DefaultTableModel modeloTabla;
    private final JTable tablaSocios;

    public pSocios(SistemaBiblioteca sistema, Runnable onSyncGlobal) {
        this.sistema = sistema;
        this.onSyncGlobal = onSyncGlobal;

        setLayout(new BorderLayout(0, 12));
        setBackground(pUtil.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(pUtil.crearEncabezadoModulo(
                "Gestión de Socios",
                "Estudiantes (límite 3 préstamos) y Docentes (límite 5 préstamos) con control de estado y ficha individual"
        ), BorderLayout.NORTH);

        JPanel cuerpo = pUtil.crearTarjeta();
        cuerpo.setLayout(new BorderLayout(0, 12));

        // Controles divididos en dos filas claras para evitar saturación
        JPanel zonaControles = new JPanel(new BorderLayout(0, 8));
        zonaControles.setBackground(pUtil.COLOR_TARJETA);

        JPanel filaBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaBusqueda.setBackground(pUtil.COLOR_TARJETA);
        JLabel lblBuscar = new JLabel("Filtro (CI / Nombre / RUDE / Ítem / Tipo):");
        lblBuscar.setFont(pUtil.FUENTE_NEGRITA);
        txtBusqueda = pUtil.crearCampoTexto(24);
        JButton btnBuscar = pUtil.crearBotonPrimario("Buscar");
        JButton btnLimpiar = pUtil.crearBotonSecundario("Limpiar");
        JButton btnRefrescar = pUtil.crearBotonSecundario("Refrescar");

        btnBuscar.addActionListener(e -> poblarTabla(sistema.buscarSocios(txtBusqueda.getText())));
        btnLimpiar.addActionListener(e -> {
            txtBusqueda.setText("");
            refrescarVista();
        });
        btnRefrescar.addActionListener(e -> refrescarDesdeBD());

        filaBusqueda.add(lblBuscar);
        filaBusqueda.add(txtBusqueda);
        filaBusqueda.add(btnBuscar);
        filaBusqueda.add(btnLimpiar);
        filaBusqueda.add(btnRefrescar);

        JPanel filaAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaAcciones.setBackground(pUtil.COLOR_TARJETA);
        JButton btnNuevo = pUtil.crearBotonExito("Nuevo");
        JButton btnEditar = pUtil.crearBotonSecundario("Editar");
        JButton btnVerFicha = pUtil.crearBotonSecundario("Ver Ficha");
        JButton btnActivar = pUtil.crearBotonPrimario("Activar");
        JButton btnDesactivar = pUtil.crearBotonSecundario("Desactivar");
        JButton btnEliminar = pUtil.crearBotonPeligro("Eliminar");

        btnNuevo.addActionListener(e -> abrirDialogoSocio(null));
        btnEditar.addActionListener(e -> editarSocioSeleccionado());
        btnVerFicha.addActionListener(e -> verFichaSeleccionado());
        btnActivar.addActionListener(e -> cambiarEstadoSeleccionado(true));
        btnDesactivar.addActionListener(e -> cambiarEstadoSeleccionado(false));
        btnEliminar.addActionListener(e -> eliminarSocioSeleccionado());

        filaAcciones.add(btnNuevo);
        filaAcciones.add(btnEditar);
        filaAcciones.add(btnVerFicha);
        filaAcciones.add(btnActivar);
        filaAcciones.add(btnDesactivar);
        filaAcciones.add(btnEliminar);

        zonaControles.add(filaBusqueda, BorderLayout.NORTH);
        zonaControles.add(filaAcciones, BorderLayout.SOUTH);
        cuerpo.add(zonaControles, BorderLayout.NORTH);

        String[] columnas = {"N°", "Tipo", "CI", "Nombre Completo", "Teléfono", "RUDE / Ítem", "Curso / Especialidad", "Límite", "Activos", "Estado"};
        modeloTabla = pUtil.crearModeloNoEditable(columnas);
        tablaSocios = pUtil.crearTablaEstilizada(modeloTabla);
        pUtil.aplicarAnchosColumnas(tablaSocios, 45, 90, 90, 215, 95, 135, 165, 65, 65, 90);
        cuerpo.add(pUtil.envolverEnScroll(tablaSocios), BorderLayout.CENTER);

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
            pUtil.mostrarError(this, "Error al refrescar socios", ex.getMessage());
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
        }
    }

    public void refrescarVista() {
        poblarTabla(sistema.getListaSocios());
    }

    private void poblarTabla(List<Socio> socios) {
        modeloTabla.setRowCount(0);
        for (Socio s : socios) {
            String tipo;
            String codigo;
            String detalle;
            if (s instanceof Estudiante) {
                Estudiante e = (Estudiante) s;
                tipo = "Estudiante";
                codigo = e.getRude();
                detalle = e.getCurso() + " - " + e.getParalelo();
            } else {
                Docente d = (Docente) s;
                tipo = "Docente";
                codigo = d.getItem();
                detalle = d.getEspecialidad();
            }
            modeloTabla.addRow(new Object[]{
                    s.getIdSocio(),
                    tipo,
                    s.getCi(),
                    s.getNombreCompleto(),
                    s.getTelefono(),
                    codigo,
                    detalle,
                    s.obtenerLimitePrestamos(),
                    sistema.contarPrestamosActivosSocio(s.getIdSocio()),
                    s.isEstadoActivo() ? "ACTIVO" : "INACTIVO"
            });
        }
    }

    private Socio obtenerSeleccionado() {
        int fila = tablaSocios.getSelectedRow();
        if (fila < 0) {
            pUtil.mostrarAdvertencia(this, "Selección requerida", "Seleccione un socio de la tabla.");
            return null;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        return sistema.buscarSocioPorId(id);
    }

    private void editarSocioSeleccionado() {
        Socio socio = obtenerSeleccionado();
        if (socio != null) {
            abrirDialogoSocio(socio);
        }
    }

    private void verFichaSeleccionado() {
        Socio s = obtenerSeleccionado();
        if (s == null) {
            return;
        }
        int activos = sistema.contarPrestamosActivosSocio(s.getIdSocio());
        int multasPend = sistema.contarMultasPendientesSocio(s.getIdSocio());
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("                    FICHA INDIVIDUAL DEL SOCIO\n");
        sb.append("==================================================================\n");
        sb.append(s.obtenerDatosSocio()).append("\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append("Préstamos activos actuales : ").append(activos).append(" / ").append(s.obtenerLimitePrestamos()).append("\n");
        sb.append("Multas pendientes de pago  : ").append(multasPend).append("\n");
        sb.append("Habilitado para préstamo   : ").append(
                (s.isEstadoActivo() && multasPend == 0 && activos < s.obtenerLimitePrestamos()) ? "SÍ" : "NO"
        ).append("\n");
        sb.append("==================================================================\n");
        pUtil.mostrarTextoMonoespaciado(this, "Ficha del Socio #" + s.getIdSocio(), sb.toString());
    }

    private void cambiarEstadoSeleccionado(boolean activar) {
        Socio s = obtenerSeleccionado();
        if (s == null) {
            return;
        }
        try {
            sistema.cambiarEstadoSocio(s.getIdSocio(), activar);
            refrescarVista();
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
            pUtil.mostrarInfo(this, "Estado actualizado",
                    "El socio \"" + s.getNombreCompleto() + "\" ahora está " + (activar ? "ACTIVO." : "INACTIVO."));
        } catch (Exception ex) {
            pUtil.mostrarError(this, "No se pudo cambiar el estado", ex.getMessage());
        }
    }

    private void eliminarSocioSeleccionado() {
        Socio s = obtenerSeleccionado();
        if (s == null) {
            return;
        }
        if (!pUtil.confirmar(this, "Confirmar eliminación",
                "¿Desea eliminar al socio \"" + s.getNombreCompleto() + "\" (CI: " + s.getCi() + ")?")) {
            return;
        }
        try {
            sistema.eliminarSocio(s.getIdSocio());
            refrescarVista();
            if (onSyncGlobal != null) {
                onSyncGlobal.run();
            }
            pUtil.mostrarInfo(this, "Socio eliminado", "El socio fue eliminado correctamente.");
        } catch (Exception ex) {
            pUtil.mostrarError(this, "No se pudo eliminar el socio", ex.getMessage());
        }
    }

    private void abrirDialogoSocio(Socio socioEditar) {
        boolean esEdicion = (socioEditar != null);
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, esEdicion ? "Editar Socio #" + socioEditar.getIdSocio() : "Nuevo Socio", true);
        dialogo.setLayout(new BorderLayout(0, 10));
        dialogo.getContentPane().setBackground(pUtil.COLOR_TARJETA);

        JPanel contenedor = new JPanel(new BorderLayout(0, 8));
        contenedor.setBackground(pUtil.COLOR_TARJETA);
        contenedor.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        // Campos comunes
        JPanel formComun = new JPanel(new GridBagLayout());
        formComun.setBackground(pUtil.COLOR_TARJETA);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"ESTUDIANTE", "DOCENTE"});
        cmbTipo.setFont(pUtil.FUENTE_NORMAL);
        JTextField txtCi = pUtil.crearCampoTexto(22);
        JTextField txtNombre = pUtil.crearCampoTexto(22);
        JTextField txtTelefono = pUtil.crearCampoTexto(22);

        agregarFila(formComun, gbc, 0, "Tipo de Socio:", cmbTipo);
        agregarFila(formComun, gbc, 1, "Cédula de Identidad (CI):", txtCi);
        agregarFila(formComun, gbc, 2, "Nombre Completo:", txtNombre);
        agregarFila(formComun, gbc, 3, "Teléfono:", txtTelefono);

        // Panel dinámico según tipo de socio (CardLayout)
        CardLayout cardDinamico = new CardLayout();
        JPanel panelDinamico = new JPanel(cardDinamico);
        panelDinamico.setBackground(pUtil.COLOR_TARJETA);

        // Campos Estudiante
        JPanel panelEst = new JPanel(new GridBagLayout());
        panelEst.setBackground(pUtil.COLOR_TARJETA);
        panelEst.setBorder(BorderFactory.createTitledBorder("Datos de Estudiante (Límite: 3 préstamos)"));
        JTextField txtRude = pUtil.crearCampoTexto(22);
        JTextField txtCurso = pUtil.crearCampoTexto(22);
        JTextField txtParalelo = pUtil.crearCampoTexto(22);
        GridBagConstraints gbcE = new GridBagConstraints();
        gbcE.insets = new Insets(5, 5, 5, 5);
        gbcE.fill = GridBagConstraints.HORIZONTAL;
        agregarFila(panelEst, gbcE, 0, "Código RUDE:", txtRude);
        agregarFila(panelEst, gbcE, 1, "Curso:", txtCurso);
        agregarFila(panelEst, gbcE, 2, "Paralelo:", txtParalelo);

        // Campos Docente
        JPanel panelDoc = new JPanel(new GridBagLayout());
        panelDoc.setBackground(pUtil.COLOR_TARJETA);
        panelDoc.setBorder(BorderFactory.createTitledBorder("Datos de Docente (Límite: 5 préstamos)"));
        JTextField txtItem = pUtil.crearCampoTexto(22);
        JTextField txtEspecialidad = pUtil.crearCampoTexto(22);
        GridBagConstraints gbcD = new GridBagConstraints();
        gbcD.insets = new Insets(5, 5, 5, 5);
        gbcD.fill = GridBagConstraints.HORIZONTAL;
        agregarFila(panelDoc, gbcD, 0, "Número de Ítem:", txtItem);
        agregarFila(panelDoc, gbcD, 1, "Especialidad:", txtEspecialidad);

        panelDinamico.add(panelEst, "ESTUDIANTE");
        panelDinamico.add(panelDoc, "DOCENTE");

        cmbTipo.addActionListener(e -> cardDinamico.show(panelDinamico, (String) cmbTipo.getSelectedItem()));

        if (esEdicion) {
            txtCi.setText(socioEditar.getCi());
            txtNombre.setText(socioEditar.getNombreCompleto());
            txtTelefono.setText(socioEditar.getTelefono());
            if (socioEditar instanceof Docente) {
                Docente d = (Docente) socioEditar;
                cmbTipo.setSelectedItem("DOCENTE");
                cardDinamico.show(panelDinamico, "DOCENTE");
                txtItem.setText(d.getItem());
                txtEspecialidad.setText(d.getEspecialidad());
            } else {
                Estudiante est = (Estudiante) socioEditar;
                cmbTipo.setSelectedItem("ESTUDIANTE");
                cardDinamico.show(panelDinamico, "ESTUDIANTE");
                txtRude.setText(est.getRude());
                txtCurso.setText(est.getCurso());
                txtParalelo.setText(est.getParalelo());
            }
        }

        contenedor.add(formComun, BorderLayout.NORTH);
        contenedor.add(panelDinamico, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        panelBotones.setBackground(pUtil.COLOR_FONDO);
        JButton btnCancelar = pUtil.crearBotonSecundario("Cancelar");
        JButton btnGuardar = pUtil.crearBotonExito(esEdicion ? "Guardar Cambios" : "Registrar Socio");

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            try {
                int id = esEdicion ? socioEditar.getIdSocio() : 0;
                boolean activo = !esEdicion || socioEditar.isEstadoActivo();
                Socio modelo;
                if ("DOCENTE".equals(cmbTipo.getSelectedItem())) {
                    modelo = new Docente(id, txtCi.getText(), txtNombre.getText(), txtTelefono.getText(),
                            activo, txtItem.getText(), txtEspecialidad.getText());
                } else {
                    modelo = new Estudiante(id, txtCi.getText(), txtNombre.getText(), txtTelefono.getText(),
                            activo, txtRude.getText(), txtCurso.getText(), txtParalelo.getText());
                }

                if (esEdicion) {
                    sistema.actualizarSocio(modelo);
                } else {
                    sistema.agregarSocio(modelo);
                }
                refrescarVista();
                if (onSyncGlobal != null) {
                    onSyncGlobal.run();
                }
                dialogo.dispose();
                pUtil.mostrarInfo(this, "Operación exitosa",
                        esEdicion ? "Socio actualizado correctamente." : "Socio registrado correctamente.");
            } catch (Exception ex) {
                pUtil.mostrarError(dialogo, "Error de validación / persistencia", ex.getMessage());
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        dialogo.add(contenedor, BorderLayout.CENTER);
        dialogo.add(panelBotones, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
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
