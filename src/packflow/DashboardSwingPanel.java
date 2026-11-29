/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author lenovo
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import javax.swing.table.TableCellRenderer;

public class DashboardSwingPanel extends JPanel{
    private static final Color PRIMARIO   = Color.decode("#00695C");
    private static final Color SECUNDARIO = Color.decode("#4DB6AC");
    private static final Color FONDO      = Color.decode("#F6F3EA");
    private static final Color TEXTO      = Color.decode("#263238");
    private static final Color ACENTO     = Color.decode("#C9A227");
    private static final Color BORDE      = Color.decode("#D5D0C5");

    private final JTable tablaRutas;
    private final DefaultTableModel modelo;
    private final JLabel lblKpiSaturada = new JLabel("---");
    private final JLabel lblKpiPaquetes = new JLabel("0 paquetes");
    private final JLabel lblKpiActivas  = new JLabel("0 rutas");
    private BiConsumer<String, String> listenerSeleccionRuta;

    public DashboardSwingPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(FONDO);
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setPreferredSize(new Dimension(560, 360));

        JPanel pnlSuperior = new JPanel(new BorderLayout(0, 10));
        pnlSuperior.setBackground(FONDO);

        JLabel lblTitulo = new JLabel("Monitoreo de Demanda y Ocupación por Ruta");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(PRIMARIO);
        pnlSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlKPIs = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlKPIs.setBackground(FONDO);
        pnlKPIs.add(crearTarjetaKPI("RUTA MÁS SATURADA", lblKpiSaturada, ACENTO));
        pnlKPIs.add(crearTarjetaKPI("PAQUETES ASIGNADOS", lblKpiPaquetes, PRIMARIO));
        pnlKPIs.add(crearTarjetaKPI("UNIDADES ACTIVAS", lblKpiActivas, SECUNDARIO));
        pnlSuperior.add(pnlKPIs, BorderLayout.CENTER);

        add(pnlSuperior, BorderLayout.NORTH);

        String[] columnas = {"Folio Ruta", "Conductor", "Paquetes", "Carga (kg)", "Ocupación"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaRutas = new JTable(modelo);
        tablaRutas.setRowHeight(34);
        tablaRutas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaRutas.setForeground(TEXTO);
        tablaRutas.setBackground(Color.WHITE);
        tablaRutas.setSelectionBackground(Color.decode("#E0F2F1"));
        tablaRutas.setSelectionForeground(TEXTO);
        tablaRutas.setGridColor(BORDE);
        tablaRutas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaRutas.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARIO);
                lbl.setForeground(FONDO);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setHorizontalAlignment(column >= 2 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, Color.decode("#004D40")),
                        new EmptyBorder(6, 8, 6, 8)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        };
        tablaRutas.getTableHeader().setDefaultRenderer(headerRenderer);
        tablaRutas.getTableHeader().setPreferredSize(new Dimension(0, 34));

        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        tablaRutas.getColumnModel().getColumn(2).setCellRenderer(centro);
        tablaRutas.getColumnModel().getColumn(3).setCellRenderer(centro);

        tablaRutas.getColumnModel().getColumn(4).setCellRenderer(new BarraOcupacionRenderer());
        tablaRutas.getColumnModel().getColumn(4).setPreferredWidth(150);

        tablaRutas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaRutas.getSelectedRow() != -1 && listenerSeleccionRuta != null) {
                int fila = tablaRutas.getSelectedRow();
                String folio = modelo.getValueAt(fila, 0).toString();
                String conductor = modelo.getValueAt(fila, 1).toString();
                listenerSeleccionRuta.accept(folio, conductor);
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaRutas);
        scrollTabla.setBorder(BorderFactory.createLineBorder(BORDE, 1));
        scrollTabla.getViewport().setBackground(Color.WHITE);
        add(scrollTabla, BorderLayout.CENTER);

        JLabel lblLeyenda = new JLabel(
                "<html><b>Semáforo:</b> &nbsp;"
                + "<span style='color:#4DB6AC;'>&#9632;</span> Disponible (&lt;60%) &nbsp;&nbsp;"
                + "<span style='color:#00695C;'>&#9632;</span> Media (60%-85%) &nbsp;&nbsp;"
                + "<span style='color:#C9A227;'>&#9632;</span> Mayor Demanda (&gt;85%) &nbsp;&mdash;&nbsp; "
                + "<i>Haz clic en una ruta para consultarla</i></html>"
        );
        lblLeyenda.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblLeyenda.setForeground(TEXTO);
        add(lblLeyenda, BorderLayout.SOUTH);
    }

    private JPanel crearTarjetaKPI(String titulo, JLabel lblValor, Color colorBorde) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, colorBorde),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblT = new JLabel(titulo);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblT.setForeground(Color.decode("#546E7A"));

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblValor.setForeground(TEXTO);

        card.add(lblT, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public void actualizarDashboard() {
        List<Object[]> rutas = new GestorSelects().obtenerDatosDashboardRutas();
        modelo.setRowCount(0);

        int totalPaquetes = 0;
        for (Object[] fila : rutas) {
            modelo.addRow(fila);
            totalPaquetes += (Integer) fila[2];
        }

        if (rutas.isEmpty()) {
            lblKpiSaturada.setText("Sin rutas");
        } else {
            Object[] top = rutas.get(0);
            lblKpiSaturada.setText(top[0] + " (" + top[4] + "%)");
        }

        lblKpiPaquetes.setText(totalPaquetes + (totalPaquetes == 1 ? " paquete" : " paquetes"));
        lblKpiActivas.setText(rutas.size() + (rutas.size() == 1 ? " ruta" : " rutas"));
    }

    public void setOnRutaSeleccionada(BiConsumer<String, String> listener) {
        this.listenerSeleccionRuta = listener;
    }

    private static class BarraOcupacionRenderer extends JProgressBar implements TableCellRenderer {
        public BarraOcupacionRenderer() {
            super(0, 100);
            setUI(new BasicProgressBarUI() {
                @Override
                protected Color getSelectionBackground() {
                    return TEXTO;
                }

                @Override
                protected Color getSelectionForeground() {
                    return Color.WHITE;
                }
            });
            setStringPainted(true);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBackground(FONDO);
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            int pct = (value instanceof Integer) ? (Integer) value : 0;
            setValue(pct);
            setString(pct + "%");

            if (pct > 85) {
                setForeground(ACENTO);     // Mayor demanda (#C9A227)
            } else if (pct >= 60) {
                setForeground(PRIMARIO);   // Carga media (#00695C)
            } else {
                setForeground(SECUNDARIO); // Disponible (#4DB6AC)
            }
            return this;
        }
    }
}
