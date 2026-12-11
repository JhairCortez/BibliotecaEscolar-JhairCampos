package Presentacion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Utilidades visuales y estilos institucionales para la interfaz Swing pura.
 * Garantiza encabezados de tabla nítidos (texto blanco sobre azul marino #1B365D),
 * filas cebra legibles y botones coherentes en todos los Look & Feel (incluido Windows).
 * Autor: CORTEZ PEÑA JHAIR ANDERSON — Programación II (UCB, Gestión 2026)
 */
public final class pUtil {

    // Paleta azul institucional
    public static final Color COLOR_SIDEBAR = Color.decode("#1B365D");
    public static final Color COLOR_HOVER = Color.decode("#2C5282");
    public static final Color COLOR_ACENTO = Color.decode("#3182CE");
    public static final Color COLOR_FONDO = Color.decode("#F4F6F9");
    public static final Color COLOR_TARJETA = Color.decode("#FFFFFF");
    public static final Color COLOR_EXITO = Color.decode("#1F7A5C");
    public static final Color COLOR_EXITO_HOVER = Color.decode("#165B44");
    public static final Color COLOR_PELIGRO = Color.decode("#B91C1C");
    public static final Color COLOR_PELIGRO_HOVER = Color.decode("#991B1B");
    public static final Color COLOR_ADVERTENCIA = Color.decode("#B45309");
    public static final Color COLOR_TEXTO = Color.decode("#1E293B");
    public static final Color COLOR_TEXTO_SUAVE = Color.decode("#64748B");
    public static final Color COLOR_BORDE = Color.decode("#CBD5E1");
    public static final Color COLOR_HEADER_BORDE = Color.decode("#2C5282");
    public static final Color COLOR_CEBRA = Color.decode("#F8FAFC");
    public static final Color COLOR_SELECCION = Color.decode("#DBEAFE");
    public static final Color COLOR_SECUNDARIO_BG = Color.decode("#EEF2F7");
    public static final Color COLOR_SECUNDARIO_HOVER = Color.decode("#DCE4EE");

    // Tipografías institucionales
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_HEADER_TABLA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_KPI_VALOR = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FUENTE_MONO = new Font("Consolas", Font.PLAIN, 12);

    public static final DateTimeFormatter FMT_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FMT_VISIBLE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private pUtil() {
    }

    public static JPanel crearEncabezadoModulo(String titulo, String subtitulo) {
        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setBackground(COLOR_FONDO);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FUENTE_TITULO);
        lblTitulo.setForeground(COLOR_SIDEBAR);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(FUENTE_PEQUENA);
        lblSub.setForeground(COLOR_TEXTO_SUAVE);

        header.add(lblTitulo, BorderLayout.NORTH);
        header.add(lblSub, BorderLayout.SOUTH);
        return header;
    }

    public static JPanel crearTarjeta() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_TARJETA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }

    public static JPanel crearTarjetaKPI(String etiqueta, JLabel lblValor, String detalle, Color colorBarra) {
        JPanel card = new JPanel(new BorderLayout(6, 4));
        card.setBackground(COLOR_TARJETA);
        Border bordeIzq = BorderFactory.createMatteBorder(0, 4, 0, 0, colorBarra);
        Border bordeExt = BorderFactory.createLineBorder(COLOR_BORDE, 1);
        card.setBorder(BorderFactory.createCompoundBorder(
                bordeExt,
                BorderFactory.createCompoundBorder(bordeIzq, BorderFactory.createEmptyBorder(12, 14, 12, 14))
        ));

        JLabel lblEtiqueta = new JLabel(etiqueta);
        lblEtiqueta.setFont(FUENTE_PEQUENA);
        lblEtiqueta.setForeground(COLOR_TEXTO_SUAVE);

        lblValor.setFont(FUENTE_KPI_VALOR);
        lblValor.setForeground(COLOR_TEXTO);

        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDetalle.setForeground(COLOR_TEXTO_SUAVE);

        card.add(lblEtiqueta, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblDetalle, BorderLayout.SOUTH);
        return card;
    }

    public static JButton crearBotonPrimario(String texto) {
        return crearBotonEstilizado(texto, COLOR_ACENTO, COLOR_HOVER, Color.WHITE, null);
    }

    public static JButton crearBotonInstitucional(String texto) {
        return crearBotonEstilizado(texto, COLOR_SIDEBAR, COLOR_HOVER, Color.WHITE, null);
    }

    public static JButton crearBotonExito(String texto) {
        return crearBotonEstilizado(texto, COLOR_EXITO, COLOR_EXITO_HOVER, Color.WHITE, null);
    }

    public static JButton crearBotonPeligro(String texto) {
        return crearBotonEstilizado(texto, COLOR_PELIGRO, COLOR_PELIGRO_HOVER, Color.WHITE, null);
    }

    public static JButton crearBotonSecundario(String texto) {
        return crearBotonEstilizado(texto, COLOR_SECUNDARIO_BG, COLOR_SECUNDARIO_HOVER, COLOR_TEXTO, COLOR_BORDE);
    }

    public static JButton crearBotonEstilizado(String texto, Color fondo, Color hover, Color textoColor) {
        return crearBotonEstilizado(texto, fondo, hover, textoColor, null);
    }

    public static JButton crearBotonEstilizado(String texto, Color fondo, Color hover, Color textoColor, Color colorBorde) {
        JButton btn = new JButton(texto);
        // BasicButtonUI evita que WindowsLookAndFeel ignore el color de fondo configurado
        btn.setUI(new BasicButtonUI());
        btn.setFont(FUENTE_NEGRITA);
        btn.setForeground(textoColor);
        btn.setBackground(fondo);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (colorBorde != null) {
            btn.setBorderPainted(true);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(colorBorde, 1),
                    BorderFactory.createEmptyBorder(7, 13, 7, 13)
            ));
        } else {
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(fondo);
            }
        });
        return btn;
    }

    public static JTextField crearCampoTexto(int columnas) {
        JTextField txt = new JTextField(columnas);
        txt.setFont(FUENTE_NORMAL);
        txt.setForeground(COLOR_TEXTO);
        txt.setBackground(COLOR_TARJETA);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return txt;
    }

    public static DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Crea una JTable institucional con encabezado explícito blanco sobre azul marino (#1B365D)
     * resistente a sobrescrituras de WindowsLookAndFeel, filas cebra (#FFFFFF / #F8FAFC)
     * y selección celeste (#DBEAFE).
     */
    public static JTable crearTablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(FUENTE_NORMAL);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setBackground(COLOR_TARJETA);
        tabla.setRowHeight(28);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(Color.decode("#E2E8F0"));
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(COLOR_SELECCION);
        tabla.setSelectionForeground(COLOR_SIDEBAR);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setFont(FUENTE_HEADER_TABLA);
        header.setBackground(COLOR_SIDEBAR);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));

        // Renderizador dedicado para JTableHeader: garantiza texto BLANCO nítido sobre #1B365D
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(COLOR_SIDEBAR);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FUENTE_HEADER_TABLA);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setText(value != null ? value.toString() : "");
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, COLOR_HEADER_BORDE),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        // Renderizador de celdas de datos con filas cebra y colores semánticos
        DefaultTableCellRenderer cebra = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                if (isSelected) {
                    c.setBackground(COLOR_SELECCION);
                    c.setForeground(COLOR_SIDEBAR);
                } else {
                    c.setBackground(row % 2 == 0 ? COLOR_TARJETA : COLOR_CEBRA);
                    c.setForeground(COLOR_TEXTO);
                }
                String txt = value != null ? value.toString() : "";
                if (txt.startsWith("VENCIDO") || "INACTIVO".equalsIgnoreCase(txt)
                        || "PENDIENTE".equalsIgnoreCase(txt) || "Agotado".equalsIgnoreCase(txt)) {
                    c.setForeground(COLOR_PELIGRO);
                } else if ("ACTIVO".equalsIgnoreCase(txt) || "PAGADA".equalsIgnoreCase(txt)
                        || "Disponible".equalsIgnoreCase(txt) || "EXONERADA".equalsIgnoreCase(txt)) {
                    c.setForeground(COLOR_EXITO);
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, cebra);
        return tabla;
    }

    /**
     * Configura anchos preferidos y mínimos en las columnas de una JTable
     * para evitar que nombres, códigos o fechas queden comprimidos.
     */
    public static void aplicarAnchosColumnas(JTable tabla, int... anchos) {
        if (tabla == null || anchos == null) {
            return;
        }
        int totalCols = Math.min(tabla.getColumnModel().getColumnCount(), anchos.length);
        for (int i = 0; i < totalCols; i++) {
            TableColumn col = tabla.getColumnModel().getColumn(i);
            int ancho = anchos[i];
            col.setPreferredWidth(ancho);
            col.setMinWidth(Math.min(ancho, 45));
        }
    }

    public static JScrollPane envolverEnScroll(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        if (comp instanceof JTable) {
            JPanel esquina = new JPanel();
            esquina.setBackground(COLOR_SIDEBAR);
            scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);
        }
        return scroll;
    }

    public static void mostrarInfo(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarAdvertencia(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void mostrarError(Component parent, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component parent, String titulo, String mensaje) {
        int resp = JOptionPane.showConfirmDialog(parent, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resp == JOptionPane.YES_OPTION;
    }

    public static void mostrarTextoMonoespaciado(Component parent, String titulo, String contenido) {
        JTextArea area = new JTextArea(contenido, 22, 74);
        area.setFont(FUENTE_MONO);
        area.setEditable(false);
        area.setCaretPosition(0);
        area.setBackground(COLOR_TARJETA);
        area.setForeground(COLOR_TEXTO);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane scroll = envolverEnScroll(area);
        JOptionPane.showMessageDialog(parent, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    public static String seleccionarArchivoGuardar(Component parent, String titulo,
                                                   String nombreSugerido, String descripcionFiltro, String extension) {
        File dirBase = new File("datos_biblioteca");
        if (!dirBase.exists()) {
            dirBase.mkdirs();
        }
        JFileChooser chooser = new JFileChooser(dirBase);
        chooser.setDialogTitle(titulo);
        chooser.setSelectedFile(new File(dirBase, nombreSugerido));
        chooser.setFileFilter(new FileNameExtensionFilter(descripcionFiltro, extension));
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.toLowerCase(Locale.ROOT).endsWith("." + extension.toLowerCase(Locale.ROOT))) {
                ruta += "." + extension;
            }
            return ruta;
        }
        return null;
    }

    public static String seleccionarArchivoAbrir(Component parent, String titulo,
                                                 String descripcionFiltro, String extension) {
        File dirBase = new File("datos_biblioteca");
        if (!dirBase.exists()) {
            dirBase.mkdirs();
        }
        JFileChooser chooser = new JFileChooser(dirBase);
        chooser.setDialogTitle(titulo);
        chooser.setFileFilter(new FileNameExtensionFilter(descripcionFiltro, extension));
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    public static LocalDate parsearFecha(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio (formato AAAA-MM-DD).");
        }
        try {
            return LocalDate.parse(texto.trim(), FMT_ISO);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Formato de fecha inválido en '" + nombreCampo + "'. Utilice AAAA-MM-DD (ej. " + LocalDate.now() + ").");
        }
    }

    public static String formatearFecha(LocalDate fecha) {
        return fecha != null ? fecha.format(FMT_VISIBLE) : "-";
    }

    public static String formatearMoneda(double monto) {
        return String.format(Locale.US, "Bs. %.2f", monto);
    }
}
