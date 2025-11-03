package vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import modelo.Establecimiento; 
import modelo.Vacuna; 

/**
 * VISTA (JFrame) para Registrar Dosis Aplicadas.
 * Creado 100% por código (sin diseñador).
 */
public class FrmRegistrarDosis extends JFrame {

    // --- Panel de Búsqueda de Paciente ---
    private JTextField txtBuscarPacienteDNI;
    private JButton btnBuscarPaciente;
    private JLabel lblPacienteSeleccionado; // Muestra el paciente encontrado
    private JLabel lblIdPaciente; // Campo oculto para guardar el ID
    
    // --- Panel de Registro de Dosis ---
    private JComboBox<Vacuna> cboVacuna;
    private JDateChooser dcFechaAplicacion;
    private JTextField txtNumeroDosis;
    
    // Checkbox para tu lógica de "Dosis Externa"
    private JCheckBox chkDosisExterna;
    private JComboBox<Establecimiento> cboEstablecimientoInterno; // Combo de hospitales (si es dosis interna)
    private JTextField txtLugarExterno; // Para el carnet (si es dosis externa)

    private JButton btnRegistrarDosis;
    private JButton btnLimpiarFormulario;

    // --- Panel de Historial del Paciente ---
    private JTable tablaHistorialDosis;
    private DefaultTableModel modeloTabla;

    /**
     * Constructor
     */
    public FrmRegistrarDosis() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Registro de Dosis Aplicadas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Superior (Búsqueda de Paciente) ---
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelBusqueda.setBorder(new TitledBorder("1. Buscar Paciente"));
        
        // Campo oculto para guardar el ID del paciente encontrado
        lblIdPaciente = new JLabel();
        lblIdPaciente.setVisible(false);
        
        panelBusqueda.add(new JLabel("DNI Paciente:"));
        txtBuscarPacienteDNI = new JTextField(15);
        btnBuscarPaciente = new JButton("Buscar");
        lblPacienteSeleccionado = new JLabel("Paciente: (Ninguno seleccionado)");
        
        panelBusqueda.add(lblIdPaciente); // Añadir el ID oculto
        panelBusqueda.add(txtBuscarPacienteDNI);
        panelBusqueda.add(btnBuscarPaciente);
        panelBusqueda.add(lblPacienteSeleccionado);
        
        // --- 2. Panel Central (Registro y Historial) ---
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        
        // --- 2.1. Panel de Registro (Izquierda) ---
        JPanel panelRegistro = new JPanel(new GridBagLayout());
        panelRegistro.setBorder(new TitledBorder("2. Registrar Nueva Dosis"));
        panelRegistro.setPreferredSize(new Dimension(450, 0)); // Ancho fijo para el formulario

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: Vacuna
        gbc.gridx = 0; gbc.gridy = 0;
        panelRegistro.add(new JLabel("Vacuna:"), gbc);
        cboVacuna = new JComboBox<>();
        gbc.gridx = 1; gbc.gridy = 0;
        panelRegistro.add(cboVacuna, gbc);

        // Fila 1: Fecha Aplicación
        gbc.gridx = 0; gbc.gridy = 1;
        panelRegistro.add(new JLabel("Fecha Aplic.:"), gbc);
        dcFechaAplicacion = new JDateChooser();
        dcFechaAplicacion.setDateFormatString("yyyy-MM-dd");
        gbc.gridx = 1; gbc.gridy = 1;
        panelRegistro.add(dcFechaAplicacion, gbc);

        // Fila 2: Número de Dosis
        gbc.gridx = 0; gbc.gridy = 2;
        panelRegistro.add(new JLabel("Número Dosis:"), gbc);
        txtNumeroDosis = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        panelRegistro.add(txtNumeroDosis, gbc);

        // Fila 3: Checkbox Dosis Externa
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        chkDosisExterna = new JCheckBox("Dosis aplicada en otro establecimiento");
        panelRegistro.add(chkDosisExterna, gbc);
        
        // Reiniciar gridwidth
        gbc.gridwidth = 1;

        // Fila 4: Establecimiento (Interno) - Visible por defecto
        gbc.gridx = 0; gbc.gridy = 4;
        panelRegistro.add(new JLabel("Est. Interno:"), gbc);
        cboEstablecimientoInterno = new JComboBox<>();
        gbc.gridx = 1; gbc.gridy = 4;
        panelRegistro.add(cboEstablecimientoInterno, gbc);

        // Fila 5: Lugar (Externo) - Inicialmente Oculto
        gbc.gridx = 0; gbc.gridy = 5;
        panelRegistro.add(new JLabel("Lugar Externo:"), gbc);
        txtLugarExterno = new JTextField();
        txtLugarExterno.setEnabled(false); // Deshabilitado por defecto
        gbc.gridx = 1; gbc.gridy = 5;
        panelRegistro.add(txtLugarExterno, gbc);

        // Fila 6: Botones
        JPanel panelBotonesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRegistrarDosis = new JButton("Registrar Dosis");
        btnLimpiarFormulario = new JButton("Limpiar");
        panelBotonesForm.add(btnLimpiarFormulario);
        panelBotonesForm.add(btnRegistrarDosis);
        
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panelRegistro.add(panelBotonesForm, gbc);
        
        // --- 2.2. Panel de Historial (Derecha) ---
        JPanel panelHistorial = new JPanel(new BorderLayout(0, 10));
        panelHistorial.setBorder(new TitledBorder("3. Historial de Dosis del Paciente"));

        String[] columnas = {"ID", "Vacuna", "N° Dosis", "Fecha", "Establecimiento/Lugar Externo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaHistorialDosis = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaHistorialDosis);

        panelHistorial.add(scrollPane, BorderLayout.CENTER);

        // --- Añadir paneles ---
        panelCentral.add(panelRegistro, BorderLayout.WEST);
        panelCentral.add(panelHistorial, BorderLayout.CENTER);
        
        // Añadir paneles al contenedor principal
        panelContenedor.add(panelBusqueda, BorderLayout.NORTH);
        panelContenedor.add(panelCentral, BorderLayout.CENTER);

        // --- Finalizar Ventana ---
        add(panelContenedor);
        pack();
        setLocationRelativeTo(null);
    }
    
    /**
     * Aplica los estilos modernos de FlatLaf.
     */
    private void aplicarEstilosFlatLaf() {
        txtBuscarPacienteDNI.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "DNI para buscar paciente");
        txtLugarExterno.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Hospital de la Solidaridad");
        txtNumeroDosis.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 1, 2, 3...");
        
        // Estilos de Botones
        btnRegistrarDosis.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnRegistrarDosis.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnBuscarPaciente.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnLimpiarFormulario.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        // Estilo de tabla
        tablaHistorialDosis.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---

    public JTextField getTxtBuscarPacienteDNI() { return txtBuscarPacienteDNI; }
    public JButton getBtnBuscarPaciente() { return btnBuscarPaciente; }
    public JLabel getLblPacienteSeleccionado() { return lblPacienteSeleccionado; }
    public JLabel getLblIdPaciente() { return lblIdPaciente; }

    public JComboBox<Vacuna> getCboVacuna() { return cboVacuna; }
    public JDateChooser getDcFechaAplicacion() { return dcFechaAplicacion; }
    public JTextField getTxtNumeroDosis() { return txtNumeroDosis; }
    
    public JCheckBox getChkDosisExterna() { return chkDosisExterna; }
    public JComboBox<Establecimiento> getCboEstablecimientoInterno() { return cboEstablecimientoInterno; }
    public JTextField getTxtLugarExterno() { return txtLugarExterno; }
    
    public JButton getBtnRegistrarDosis() { return btnRegistrarDosis; }
    public JButton getBtnLimpiarFormulario() { return btnLimpiarFormulario; }
    
    public JTable getTablaHistorialDosis() { return tablaHistorialDosis; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
}