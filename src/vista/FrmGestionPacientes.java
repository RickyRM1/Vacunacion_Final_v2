package vista;

// ¡FlatLaf para los estilos!
import com.formdev.flatlaf.FlatClientProperties; 
// ¡EL CALENDARIO! Esta es la librería externa
import com.toedter.calendar.JDateChooser; 

// Imports de Java Swing (awt y swing)
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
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

/**
 * VISTA (JFrame) para el CRUD de Pacientes (Gestionar Pacientes).
 * (VERSIÓN FINAL: Incluye el campo de correo electrónico)
 */
public class FrmGestionPacientes extends JFrame {

    // --- Componentes del Formulario ---
    private JTextField txtId;
    private JTextField txtDni;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JDateChooser dcFechaNacimiento; // ¡El componente de calendario!
    private JComboBox<String> cboSexo;
    private JTextField txtTelefono;
    private JTextField txtDireccion;
    private JTextField txtCorreo; // <-- ¡EL CAMPO AÑADIDO!

    // --- Componentes de la Tabla ---
    private JTable tablaPacientes;
    private DefaultTableModel modeloTabla;

    // --- Botones de Acción ---
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnEliminar;
    private JButton btnBuscar;

    /**
     * Constructor
     */
    public FrmGestionPacientes() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Gestión de Pacientes del Establecimiento");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setMinimumSize(new Dimension(1050, 600)); // Aumentamos un poco el tamaño

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Izquierdo (Formulario) ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new TitledBorder("Datos del Paciente"));
        panelFormulario.setPreferredSize(new Dimension(450, 0)); // Ancho fijo

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: ID (Oculto/Deshabilitado)
        gbc.gridx = 0; gbc.gridy = 0; 
        panelFormulario.add(new JLabel("ID:"), gbc);
        txtId = new JTextField(10);
        txtId.setEnabled(false); 
        gbc.gridx = 1; gbc.gridy = 0; 
        panelFormulario.add(txtId, gbc);

        // Fila 1: DNI
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("DNI:"), gbc);
        txtDni = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1;
        panelFormulario.add(txtDni, gbc);

        // Fila 2: Nombres
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Nombres:"), gbc);
        txtNombres = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        panelFormulario.add(txtNombres, gbc);

        // Fila 3: Apellidos
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Apellidos:"), gbc);
        txtApellidos = new JTextField();
        gbc.gridx = 1; gbc.gridy = 3;
        panelFormulario.add(txtApellidos, gbc);

        // Fila 4: Fecha de Nacimiento (JCalendar)
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Fecha Nac.:"), gbc);
        dcFechaNacimiento = new JDateChooser();
        dcFechaNacimiento.setDateFormatString("yyyy-MM-dd"); 
        gbc.gridx = 1; gbc.gridy = 4;
        panelFormulario.add(dcFechaNacimiento, gbc);

        // Fila 5: Sexo
        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulario.add(new JLabel("Sexo:"), gbc);
        cboSexo = new JComboBox<>(new String[]{"Masculino", "Femenino"});
        gbc.gridx = 1; gbc.gridy = 5;
        panelFormulario.add(cboSexo, gbc);

        // Fila 6: Teléfono
        gbc.gridx = 0; gbc.gridy = 6;
        panelFormulario.add(new JLabel("Teléfono:"), gbc);
        txtTelefono = new JTextField();
        gbc.gridx = 1; gbc.gridy = 6;
        panelFormulario.add(txtTelefono, gbc);

        // Fila 7: Dirección
        gbc.gridx = 0; gbc.gridy = 7;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        txtDireccion = new JTextField();
        gbc.gridx = 1; gbc.gridy = 7;
        panelFormulario.add(txtDireccion, gbc);
        
        // Fila 8: Correo (¡NUEVO!)
        gbc.gridx = 0; gbc.gridy = 8;
        panelFormulario.add(new JLabel("Correo:"), gbc);
        txtCorreo = new JTextField(); // <-- CAMPO NUEVO
        gbc.gridx = 1; gbc.gridy = 8;
        panelFormulario.add(txtCorreo, gbc);

        // Fila 9: Botones del Formulario (Guardar, Limpiar)
        JPanel panelBotonesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar");
        btnLimpiar = new JButton("Limpiar");
        panelBotonesForm.add(btnLimpiar);
        panelBotonesForm.add(btnGuardar);
        
        gbc.gridx = 0; gbc.gridy = 9;
        gbc.gridwidth = 2; // Ocupa las 2 columnas
        panelFormulario.add(panelBotonesForm, gbc);

        // --- 2. Panel Derecho (Tabla) ---
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10)); 
        panelTabla.setBorder(new TitledBorder("Lista de Pacientes de este Establecimiento"));

        // Columnas de la tabla 
        String[] columnas = {"ID", "DNI", "Nombres", "Apellidos", "Fec. Nac.", "Correo", "Teléfono"}; // Añadida columna Correo
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPacientes = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaPacientes);
        
        // Botones de la Tabla (Eliminar y Buscar)
        JPanel panelBotonesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBuscar = new JButton("Buscar por DNI");
        btnEliminar = new JButton("Eliminar Seleccionado");
        panelBotonesTabla.add(btnBuscar);
        panelBotonesTabla.add(btnEliminar);

        panelTabla.add(scrollPane, BorderLayout.CENTER); 
        panelTabla.add(panelBotonesTabla, BorderLayout.SOUTH); 

        // --- Añadir paneles al contenedor ---
        panelContenedor.add(panelFormulario, BorderLayout.WEST); 
        panelContenedor.add(panelTabla, BorderLayout.CENTER); 

        // --- Finalizar Ventana ---
        add(panelContenedor);
        setLocationRelativeTo(null); 
    }
    
    /**
     * Aplica los estilos modernos de FlatLaf.
     */
    private void aplicarEstilosFlatLaf() {
        txtDni.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "DNI (8 dígitos)");
        txtNombres.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nombres completos");
        txtApellidos.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Apellidos completos");
        txtTelefono.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 987654321");
        txtDireccion.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Av. Siempre Viva 123");
        txtCorreo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Correo electr\u00f3nico (Opcional)"); // <-- CAMPO NUEVO

        btnGuardar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnEliminar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "danger");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnLimpiar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnBuscar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        tablaPacientes.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    // ¡Asegúrate de que estos m\u00e9todos est\u00e9n presentes en tu clase!

    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtDni() { return txtDni; }
    public JTextField getTxtNombres() { return txtNombres; }
    public JTextField getTxtApellidos() { return txtApellidos; }
    public JDateChooser getDcFechaNacimiento() { return dcFechaNacimiento; } 
    public JComboBox<String> getCboSexo() { return cboSexo; }
    public JTextField getTxtTelefono() { return txtTelefono; }
    public JTextField getTxtDireccion() { return txtDireccion; }
    public JTextField getTxtCorreo() { return txtCorreo; } // <-- ¡EL GETTER AÑADIDO!
    public JTable getTablaPacientes() { return tablaPacientes; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnBuscar() { return btnBuscar; }
}