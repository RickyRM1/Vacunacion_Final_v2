package vista;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * VISTA (JFrame) para el Módulo de Recordatorios.
 * Muestra una tabla con los pacientes que deben ser contactados.
 */
public class FrmRecordatorios extends JFrame {

    // --- Componentes ---
    private JTable tablaRecordatorios;
    private DefaultTableModel modeloTabla;
    private JButton btnMarcarContactado; // Para la lógica manual

    /**
     * Constructor
     */
    public FrmRecordatorios() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Recordatorios: Pacientes con Dosis Próxima");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 500));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel de Título ---
        JLabel lblTitulo = new JLabel("Lista de Contacto Prioritario");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        // --- 2. Panel Central (Tabla) ---
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBorder(new TitledBorder("Próximas Dosis (Próximos 7 días)"));

        String[] columnas = {"ID", "DNI", "Paciente", "Teléfono", "Última Vacuna", "N° Dosis", "Próxima Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaRecordatorios = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaRecordatorios);
        
        // Botón de la Tabla (Marcar Contactado - para la lógica manual)
        JPanel panelBotonesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnMarcarContactado = new JButton("Marcar como Contactado Manualmente");
        panelBotonesTabla.add(btnMarcarContactado);

        panelTabla.add(scrollPane, BorderLayout.CENTER);
        panelTabla.add(panelBotonesTabla, BorderLayout.SOUTH);

        // --- Añadir paneles al contenedor ---
        panelContenedor.add(lblTitulo, BorderLayout.NORTH);
        panelContenedor.add(panelTabla, BorderLayout.CENTER);

        // --- Finalizar Ventana ---
        add(panelContenedor);
        pack();
        setLocationRelativeTo(null);
    }
    
    /**
     * Aplica los estilos modernos de FlatLaf.
     */
    private void aplicarEstilosFlatLaf() {
        btnMarcarContactado.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnMarcarContactado.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        tablaRecordatorios.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---

    public JTable getTablaRecordatorios() { return tablaRecordatorios; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnMarcarContactado() { return btnMarcarContactado; }
}