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
 * VISTA (JFrame) para el CRUD de Tipos de Vacuna.
 * (VERSIÓN FINAL: Incluye campo de stock actual para gestión simplificada)
 */
public class FrmGestionVacunas extends JFrame {

    // --- Componentes del Formulario ---
    private JTextField txtId;
    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtDosisRequeridas;
    private JTextField txtDiasEntreDosis; 
    private JTextField txtStockActual; // <-- CAMPO AÑADIDO Y NECESARIO

    // --- Componentes de la Tabla ---
    private JTable tablaVacunas;
    private DefaultTableModel modeloTabla;

    // --- Botones de Acción ---
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnEliminar;
    private JButton btnAjustarStock;

    public FrmGestionVacunas() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuraci\u00f3n de la Ventana ---
        setTitle("Gesti\u00f3n de Vacunas de mi Establecimiento");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 500));

        // --- Panel Contenedor Principal (BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout(10, 10));
        panelContenedor.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- 1. Panel Izquierdo (Formulario) ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new TitledBorder("Datos de la Vacuna"));
        panelFormulario.setPreferredSize(new Dimension(380, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Fila 0: ID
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

        // Fila 2: Descripci\u00f3n
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(new JLabel("Descripci\u00f3n:"), gbc);
        txtDescripcion = new JTextField();
        gbc.gridx = 1; gbc.gridy = 2;
        panelFormulario.add(txtDescripcion, gbc);

        // Fila 3: Dosis Requeridas
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(new JLabel("Dosis Req.:"), gbc);
        txtDosisRequeridas = new JTextField();
        gbc.gridx = 1; gbc.gridy = 3;
        panelFormulario.add(txtDosisRequeridas, gbc);
        
        // Fila 4: D\u00edas entre Dosis (Para Recordatorio)
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(new JLabel("D\u00edas entre Dosis:"), gbc);
        txtDiasEntreDosis = new JTextField();
        gbc.gridx = 1; gbc.gridy = 4;
        panelFormulario.add(txtDiasEntreDosis, gbc);
        
        // Fila 5: Stock Actual (Inventario)
        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulario.add(new JLabel("Stock Actual:"), gbc);
        txtStockActual = new JTextField(); 
        gbc.gridx = 1; gbc.gridy = 5;
        panelFormulario.add(txtStockActual, gbc);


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
        panelTabla.setBorder(new TitledBorder("Tipos de Vacuna Disponibles en mi Establecimiento"));

        // Columnas
        String[] columnas = {"ID", "Nombre", "Dosis Req.", "D\u00edas Entre Dosis", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVacunas = new JTable(modeloTabla);
        
        JScrollPane scrollPane = new JScrollPane(tablaVacunas);
        
        // Bot\u00f3n de la Tabla (Eliminar y Ajuste R\u00e1pido)
        JPanel panelBotonesTabla = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnAjustarStock = new JButton("Ajustar Stock (Lote Entrante)");
        btnEliminar = new JButton("Eliminar Seleccionado");
        panelBotonesTabla.add(btnAjustarStock);
        panelBotonesTabla.add(btnEliminar);

        panelTabla.add(scrollPane, BorderLayout.CENTER);
        panelTabla.add(panelBotonesTabla, BorderLayout.SOUTH);

        // --- A\u00f1adir paneles al contenedor ---
        panelContenedor.add(panelFormulario, BorderLayout.WEST);
        panelContenedor.add(panelTabla, BorderLayout.CENTER);

        // --- Finalizar Ventana ---
        add(panelContenedor);
        setLocationRelativeTo(null);
    }
    
    private void aplicarEstilosFlatLaf() {
        // ... (Estilos son iguales)
        txtStockActual.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cantidad actual en inventario"); 

        btnGuardar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary");
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnEliminar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "danger");
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        btnLimpiar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        btnAjustarStock.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        
        tablaVacunas.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold");
    }

    // --- GETTERS PARA EL CONTROLADOR (EL MÉTODO CRÍTICO) ---

    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtDescripcion() { return txtDescripcion; }
    public JTextField getTxtDosisRequeridas() { return txtDosisRequeridas; }
    public JTextField getTxtDiasEntreDosis() { return txtDiasEntreDosis; }
    public JTextField getTxtStockActual() { return txtStockActual; } // <-- ¡ESTE MÉTODO ES NECESARIO!
    public JTable getTablaVacunas() { return tablaVacunas; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnAjustarStock() { return btnAjustarStock; }
}