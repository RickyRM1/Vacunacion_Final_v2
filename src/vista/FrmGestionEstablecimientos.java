package vista;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

/**
 * VISTA (JFrame) para el CRUD de Establecimientos.
 * Esta vista será usada por el rol "Admin".
 * Creado 100% por código (sin diseñador).
 */
public class FrmGestionEstablecimientos extends JFrame {

    // --- Componentes del Formulario ---
    private JTextField txtId;
    private JTextField txtNombre;
    private JTextField txtDireccion;
    private JTextField txtCiudad;

    // --- Componentes de la Tabla ---
    private JTable tablaEstablecimientos;
    private DefaultTableModel modeloTabla;

    // --- Botones de Acción ---
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnEliminar;

    /**
     * Constructor
     */
    public FrmGestionEstablecimientos() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Gestión de Establecimientos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana
        setMinimumSize(new Dimension(800, 400));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Izquierdo (Formulario) ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new TitledBorder("Datos del Establecimiento"));
        panelFormulario.setPreferredSize(new Dimension(350, 0)); // Ancho fijo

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

        // Fila 2: Dirección
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        txtDireccion = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        panelFormulario.add(txtDireccion, gbc);

        // Fila 3: Ciudad
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Ciudad:"), gbc);
        txtCiudad = new JTextField();
        gbc.gridx = 1; gbc.gridy = 3;
        panelFormulario.add(txtCiudad, gbc);

        // Fila 4: Botones del Formulario
        JPanel panelBotonesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar");
        btnLimpiar = new JButton("Limpiar");
        panelBotonesForm.add(btnLimpiar);
        panelBotonesForm.add(btnGuardar);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panelFormulario.add(panelBotonesForm, gbc);

        // --- 2. Panel Derecho (Tabla) ---
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBorder(new TitledBorder("Lista de Establecimientos"));

        // Columnas
        String[] columnas = {"ID", "Nombre", "Ciudad"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstablecimientos = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaEstablecimientos);
        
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
        txtNombre.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Hospital Central");
        txtDireccion.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Av. Siempre Viva 123");
        txtCiudad.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Lima");

        btnGuardar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnEliminar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "danger");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnLimpiar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        tablaEstablecimientos.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR ---

    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtDireccion() { return txtDireccion; }
    public JTextField getTxtCiudad() { return txtCiudad; }
    public JTable getTablaEstablecimientos() { return tablaEstablecimientos; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnEliminar() { return btnEliminar; }
}