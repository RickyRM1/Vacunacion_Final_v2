package vista;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * VISTA (JFrame) para la Consulta Global de Pacientes y Dosis.
 * Usada por el rol "Usuario" para ver historiales en toda la red.
 */
public class FrmConsultaGlobal extends JFrame {

    // --- Componentes ---
    private JTextField txtDniBusqueda;
    private JButton btnBuscar;
    private JLabel lblNombrePaciente;
    private JTable tablaHistorialGlobal;
    private DefaultTableModel modeloTabla;

    /**
     * Constructor
     */
    public FrmConsultaGlobal() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Consulta Global de Historial de Vacunación");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setMinimumSize(new Dimension(850, 550));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Superior (Búsqueda) ---
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusqueda.add(new JLabel("DNI del Paciente:"));
        txtDniBusqueda = new JTextField(15);
        btnBuscar = new JButton("Buscar Historial Global");
        
        lblNombrePaciente = new JLabel("Historial de: (Búsqueda pendiente)");
        lblNombrePaciente.setFont(new Font("Arial", Font.BOLD, 14));
        lblNombrePaciente.setHorizontalAlignment(SwingConstants.LEFT);
        
        panelBusqueda.add(txtDniBusqueda);
        panelBusqueda.add(btnBuscar);
        
        // Panel para el título y nombre del paciente
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.add(lblNombrePaciente, BorderLayout.NORTH);
        panelHeader.add(panelBusqueda, BorderLayout.SOUTH);

        // --- 2. Panel Central (Tabla de Historial) ---
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBorder(new TitledBorder("Dosis Aplicadas (Toda la Red)"));

        String[] columnas = {"ID Dosis", "Vacuna", "N° Dosis", "Fecha Aplicación", "Establecimiento / Lugar Externo", "Registrado Por (ID Usuario)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaHistorialGlobal = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaHistorialGlobal);
        
        panelTabla.add(scrollPane, BorderLayout.CENTER);

        // --- Añadir paneles al contenedor ---
        panelContenedor.add(panelHeader, BorderLayout.NORTH);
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
        txtDniBusqueda.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "DNI a buscar en toda la red");
        btnBuscar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnBuscar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        tablaHistorialGlobal.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---

    public JTextField getTxtDniBusqueda() { return txtDniBusqueda; }
    public JButton getBtnBuscar() { return btnBuscar; }
    public JLabel getLblNombrePaciente() { return lblNombrePaciente; }
    public JTable getTablaHistorialGlobal() { return tablaHistorialGlobal; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
}