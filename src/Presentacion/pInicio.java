package Presentacion;

import Logica.SistemaBiblioteca;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ventana principal del Sistema de Gestión de Biblioteca Escolar.
 * Implementa navegación lateral mediante CardLayout, indicador en vivo de MySQL,
 * botón independiente 'Probar Conexión BD', botón 'Salir' y pie de página institucional.
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public class pInicio extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_LIBROS = "LIBROS";
    private static final String CARD_SOCIOS = "SOCIOS";
    private static final String CARD_PRESTAMOS = "PRESTAMOS";
    private static final String CARD_DEVOLUCIONES = "DEVOLUCIONES";
    private static final String CARD_REPORTES = "REPORTES";

    private final SistemaBiblioteca sistema;
    private final CardLayout cardLayout;
    private final JPanel panelContenido;
    private final JLabel lblEstadoBD;
    private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();
    private String moduloActivo = CARD_DASHBOARD;

    private final pDashboard panelDashboard;
    private final pLibros panelLibros;
    private final pSocios panelSocios;
    private final pPrestamos panelPrestamos;
    private final pDevolucionesMultas panelDevoluciones;
    private final pReportes panelReportes;

    public pInicio() {
        super("Sistema de Gestión de Biblioteca Escolar — CORTEZ PEÑA JHAIR ANDERSON (UCB, Gestión 2026)");
        this.sistema = new SistemaBiblioteca("Biblioteca Escolar — UCB San Pablo");

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmarSalida();
            }
        });

        setMinimumSize(new Dimension(1180, 720));
        setPreferredSize(new Dimension(1280, 780));
        setLayout(new BorderLayout());
        getContentPane().setBackground(pUtil.COLOR_FONDO);

        // Indicador en vivo de estado MySQL
        lblEstadoBD = new JLabel("", SwingConstants.CENTER);
        lblEstadoBD.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEstadoBD.setOpaque(true);
        lblEstadoBD.setForeground(Color.WHITE);
        lblEstadoBD.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        lblEstadoBD.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        lblEstadoBD.setAlignmentX(Component.CENTER_ALIGNMENT);

        Runnable syncGlobal = this::sincronizarTodasLasVistas;

        // Instanciar los 6 módulos funcionales
        panelDashboard = new pDashboard(sistema, syncGlobal);
        panelLibros = new pLibros(sistema, syncGlobal);
        panelSocios = new pSocios(sistema, syncGlobal);
        panelPrestamos = new pPrestamos(sistema, syncGlobal);
        panelDevoluciones = new pDevolucionesMultas(sistema, syncGlobal);
        panelReportes = new pReportes(sistema);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(pUtil.COLOR_FONDO);
        panelContenido.add(panelDashboard, CARD_DASHBOARD);
        panelContenido.add(panelLibros, CARD_LIBROS);
        panelContenido.add(panelSocios, CARD_SOCIOS);
        panelContenido.add(panelPrestamos, CARD_PRESTAMOS);
        panelContenido.add(panelDevoluciones, CARD_DEVOLUCIONES);
        panelContenido.add(panelReportes, CARD_REPORTES);

        // Menú lateral institucional
        add(construirSidebar(), BorderLayout.WEST);

        // Área central + pie de página con autoría de Jhair
        JPanel areaDerecha = new JPanel(new BorderLayout());
        areaDerecha.setBackground(pUtil.COLOR_FONDO);
        areaDerecha.add(panelContenido, BorderLayout.CENTER);
        areaDerecha.add(construirFooter(), BorderLayout.SOUTH);
        add(areaDerecha, BorderLayout.CENTER);

        actualizarIndicadorBD();
        seleccionarModulo(CARD_DASHBOARD);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel construirSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(pUtil.COLOR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 720));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));

        JLabel lblMarca = new JLabel("BIBLIOTECA ESCOLAR");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubmarca = new JLabel("UCB \"San Pablo\" — Gestión 2026");
        lblSubmarca.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubmarca.setForeground(Color.decode("#CBD5E1"));
        lblSubmarca.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblMarca);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblSubmarca);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(lblEstadoBD);
        sidebar.add(Box.createVerticalStrut(18));

        // 6 botones de módulos
        agregarBotonMenu(sidebar, CARD_DASHBOARD, "Dashboard");
        agregarBotonMenu(sidebar, CARD_LIBROS, "Libros");
        agregarBotonMenu(sidebar, CARD_SOCIOS, "Socios");
        agregarBotonMenu(sidebar, CARD_PRESTAMOS, "Préstamos");
        agregarBotonMenu(sidebar, CARD_DEVOLUCIONES, "Devoluciones y Multas");
        agregarBotonMenu(sidebar, CARD_REPORTES, "Reportes y Respaldos");

        sidebar.add(Box.createVerticalGlue());

        // Botón independiente: Probar Conexión BD
        JButton btnProbarBD = pUtil.crearBotonEstilizado("Probar Conexión BD", pUtil.COLOR_ACENTO, pUtil.COLOR_HOVER, Color.WHITE);
        btnProbarBD.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnProbarBD.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProbarBD.addActionListener(e -> probarConexionBD());

        sidebar.add(btnProbarBD);
        sidebar.add(Box.createVerticalStrut(10));

        // Botón independiente: Salir
        JButton btnSalir = pUtil.crearBotonEstilizado("Salir", pUtil.COLOR_PELIGRO, pUtil.COLOR_PELIGRO.darker(), Color.WHITE);
        btnSalir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnSalir.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalir.addActionListener(e -> confirmarSalida());

        sidebar.add(btnSalir);
        return sidebar;
    }

    private void agregarBotonMenu(JPanel sidebar, String claveCard, String etiqueta) {
        JButton btn = new JButton(etiqueta);
        btn.setUI(new BasicButtonUI());
        btn.setFont(pUtil.FUENTE_NEGRITA);
        btn.setForeground(Color.WHITE);
        btn.setBackground(pUtil.COLOR_SIDEBAR);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!claveCard.equals(moduloActivo)) {
                    btn.setBackground(pUtil.COLOR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!claveCard.equals(moduloActivo)) {
                    btn.setBackground(pUtil.COLOR_SIDEBAR);
                }
            }
        });
        btn.addActionListener(e -> seleccionarModulo(claveCard));

        botonesMenu.put(claveCard, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JPanel construirFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(pUtil.COLOR_TARJETA);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, pUtil.COLOR_BORDE),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)
        ));

        JLabel lblAutor = new JLabel("CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)");
        lblAutor.setFont(pUtil.FUENTE_NEGRITA);
        lblAutor.setForeground(pUtil.COLOR_SIDEBAR);

        JLabel lblArq = new JLabel("Arquitectura de 3 Capas | Java 21 + Swing + MySQL (XAMPP)");
        lblArq.setFont(pUtil.FUENTE_PEQUENA);
        lblArq.setForeground(pUtil.COLOR_TEXTO_SUAVE);

        footer.add(lblAutor, BorderLayout.WEST);
        footer.add(lblArq, BorderLayout.EAST);
        return footer;
    }

    private void seleccionarModulo(String claveCard) {
        moduloActivo = claveCard;
        for (Map.Entry<String, JButton> entry : botonesMenu.entrySet()) {
            boolean activo = entry.getKey().equals(claveCard);
            entry.getValue().setBackground(activo ? pUtil.COLOR_ACENTO : pUtil.COLOR_SIDEBAR);
        }
        cardLayout.show(panelContenido, claveCard);
        refrescarModuloActivo();
    }

    private void refrescarModuloActivo() {
        if (CARD_DASHBOARD.equals(moduloActivo)) {
            panelDashboard.refrescarVista();
        } else if (CARD_LIBROS.equals(moduloActivo)) {
            panelLibros.refrescarVista();
        } else if (CARD_SOCIOS.equals(moduloActivo)) {
            panelSocios.refrescarVista();
        } else if (CARD_PRESTAMOS.equals(moduloActivo)) {
            panelPrestamos.refrescarVista();
        } else if (CARD_DEVOLUCIONES.equals(moduloActivo)) {
            panelDevoluciones.refrescarVista();
        } else if (CARD_REPORTES.equals(moduloActivo)) {
            panelReportes.refrescarVista();
        }
    }

    private void sincronizarTodasLasVistas() {
        actualizarIndicadorBD();
        panelDashboard.refrescarVista();
        panelLibros.refrescarVista();
        panelSocios.refrescarVista();
        panelPrestamos.refrescarVista();
        panelDevoluciones.refrescarVista();
    }

    private void actualizarIndicadorBD() {
        if (sistema.estaConectadoBD()) {
            lblEstadoBD.setText("MySQL: Conectado");
            lblEstadoBD.setBackground(pUtil.COLOR_EXITO);
        } else {
            lblEstadoBD.setText("MySQL: Sin conexión");
            lblEstadoBD.setBackground(pUtil.COLOR_PELIGRO);
        }
    }

    private void probarConexionBD() {
        String diagnostico = sistema.probarConexionBD();
        sincronizarTodasLasVistas();
        if (sistema.estaConectadoBD()) {
            pUtil.mostrarInfo(this, "Diagnóstico de Conexión MySQL", diagnostico);
        } else {
            pUtil.mostrarError(this, "Diagnóstico de Conexión MySQL", diagnostico);
        }
    }

    private void confirmarSalida() {
        if (pUtil.confirmar(this, "Salir del sistema",
                "¿Está seguro que desea cerrar el Sistema de Gestión de Biblioteca Escolar?")) {
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            pInicio ventana = new pInicio();
            ventana.setVisible(true);
        });
    }
}
