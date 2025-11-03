package vista;

import com.formdev.flatlaf.FlatClientProperties;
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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import modelo.Establecimiento; // Importamos el modelo Establecimiento

/**
 * VISTA (JFrame) para el CRUD de Usuarios.
 * Usada por el rol "Admin" para crear/editar cuentas.
 * Creado 100% por código (sin diseñador).
 */
public class FrmGestionUsuarios extends JFrame {

    // --- Componentes del Formulario ---
    private JTextField txtId;
    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JPasswordField txtClave;
    private JComboBox<String> cboTipo;
    // JComboBox para listar los hospitales. Usará un <Objeto>
    private JComboBox<Establecimiento> cboEstablecimiento; 

    // --- Componentes de la Tabla ---
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    // --- Botones de Acción ---
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnEliminar;

    /**
     * Constructor
     */
    public FrmGestionUsuarios() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Gestión de Usuarios");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 500));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Izquierdo (Formulario) ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new TitledBorder("Datos del Usuario"));
        panelFormulario.setPreferredSize(new Dimension(380, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: ID (Oculto)
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("ID:"), gbc);
        txtId = new JTextField(10);
        txtId.setEnabled(false);
        gbc.gridx = 1; gbc.gridy = 0;
        panelFormulario.add(txtId, gbc);

        // Fila 1: Nombre
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField();
        gbc.gridx = 1; gbc.gridy = 1;
        panelFormulario.add(txtNombre, gbc);

        // Fila 2: Correo
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Correo:"), gbc);
        txtCorreo = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        panelFormulario.add(txtCorreo, gbc);

        // Fila 3: Clave
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Clave:"), gbc);
        txtClave = new JPasswordField();
        gbc.gridx = 1; gbc.gridy = 3;
        panelFormulario.add(txtClave, gbc);
        
        // Fila 4: Tipo
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("Tipo:"), gbc);
        cboTipo = new JComboBox<>(new String[]{"Admin", "Usuario"});
        gbc.gridx = 1; gbc.gridy = 4;
        panelFormulario.add(cboTipo, gbc);
        
        // Fila 5: Establecimiento
        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulario.add(new JLabel("Establecimiento:"), gbc);
        cboEstablecimiento = new JComboBox<>(); // El Controlador lo llenará
        gbc.gridx = 1; gbc.gridy = 5;
        panelFormulario.add(cboEstablecimiento, gbc);

        // Fila 6: Botones del Formulario
        JPanel panelBotonesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar");
        btnLimpiar = new JButton("Limpiar");
        panelBotonesForm.add(btnLimpiar);
        panelBotonesForm.add(btnGuardar);
        
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        panelFormulario.add(panelBotonesForm, gbc);

        // --- 2. Panel Derecho (Tabla) ---
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBorder(new TitledBorder("Lista de Usuarios"));

        // Columnas
        String[] columnas = {"ID", "Nombre", "Correo", "Tipo", "ID Estab."};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaUsuarios);
        
        // Botón de la Tabla (Eliminar)
        JPanel panelBotonesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEliminar = new JButton("Eliminar Seleccionado");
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
        txtNombre.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nombre completo del usuario");
        txtCorreo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "correo@ejemplo.com");
        txtClave.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contraseña (visible al crear)");

        btnGuardar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnEliminar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "danger");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnLimpiar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        tablaUsuarios.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---

    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtCorreo() { return txtCorreo; }
    public JPasswordField getTxtClave() { return txtClave; }
    public JComboBox<String> getCboTipo() { return cboTipo; }
    public JComboBox<Establecimiento> getCboEstablecimiento() { return cboEstablecimiento; }
    public JTable getTablaUsuarios() { return tablaUsuarios; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnEliminar() { return btnEliminar; }
}