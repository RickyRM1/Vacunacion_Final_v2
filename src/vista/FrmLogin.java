package vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * VISTA (JFrame) para el Inicio de Sesión.
 * Diseño avanzado de 2 paneles (Imagen + Formulario)
 * Creado 100% por código, sin el diseñador de NetBeans.
 */
public class FrmLogin extends JFrame {

    // --- Componentes ---
    private JTextField txtCorreo;
    private JPasswordField txtClave;
    private JComboBox<String> cboTipo;
    private JButton btnIngresar;
    private JButton btnCancelar;

    // --- Paneles de Diseño ---
    private JPanel panelImagen;
    private JPanel panelFormulario;

    public FrmLogin() {
        initComponents();
        aplicarEstilosFlatLaf();
    }

    private void initComponents() {

        // --- Configuración de la Ventana ---
        setTitle("Sistema de Gestión de Vacunación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false); // Evitar que se redimensione

        // --- Panel Contenedor Principal (con BorderLayout) ---
        JPanel panelContenedor = new JPanel(new BorderLayout());
        
        // --- 1. Panel Izquierdo (Imagen y Título) ---
        panelImagen = new JPanel(new BorderLayout());
        panelImagen.setPreferredSize(new Dimension(350, 500));
        panelImagen.setBackground(new Color(54, 88, 155)); // Un color azul corporativo
        
        // Título en el panel de imagen
        JLabel lblTituloApp = new JLabel("Vacunación App");
        lblTituloApp.setForeground(Color.WHITE);
        lblTituloApp.setFont(new Font("Arial", Font.BOLD, 28));
        lblTituloApp.setHorizontalAlignment(SwingConstants.CENTER);
        lblTituloApp.setBorder(new EmptyBorder(30, 0, 0, 0)); // Padding superior
        
        // Imagen/Logo (Cargada desde la carpeta 'recursos')
        JLabel lblLogo = new JLabel();
        try {
            URL imgUrl = getClass().getResource("/recursos/login_logo.png");
            if (imgUrl != null) {
                // Le damos un tamaño de 200x200
                ImageIcon logoIcon = new ImageIcon(new ImageIcon(imgUrl).getImage().getScaledInstance(200, 200, java.awt.Image.SCALE_SMOOTH));
                lblLogo.setIcon(logoIcon);
            } else {
                lblLogo.setText("Logo no encontrado");
                lblLogo.setForeground(Color.YELLOW);
            }
        } catch (Exception e) {
            lblLogo.setText("Error al cargar logo");
        }
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        
        panelImagen.add(lblTituloApp, BorderLayout.NORTH);
        panelImagen.add(lblLogo, BorderLayout.CENTER);

        
        // --- 2. Panel Derecho (Formulario de Login) ---
        panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(new EmptyBorder(40, 50, 40, 50)); // Padding
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); // Espacio entre componentes
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título "Iniciar Sesión"
        JLabel lblTituloLogin = new JLabel("INICIAR SESIÓN");
        lblTituloLogin.setFont(new Font("Arial", Font.BOLD, 24));
        lblTituloLogin.setForeground(new Color(54, 88, 155));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Ocupa 2 columnas
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 5, 30, 5); // Padding inferior
        panelFormulario.add(lblTituloLogin, gbc);

        // Resetear insets y gridwidth
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST; // Alinear etiquetas a la izquierda

        // --- Fila Correo ---
        JLabel lblCorreo = new JLabel("Correo:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulario.add(lblCorreo, gbc);

        txtCorreo = new JTextField(25);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panelFormulario.add(txtCorreo, gbc);

        // --- Fila Clave ---
        JLabel lblClave = new JLabel("Contraseña:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panelFormulario.add(lblClave, gbc);

        txtClave = new JPasswordField(25);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panelFormulario.add(txtClave, gbc);

        // --- Fila Tipo ---
        JLabel lblTipo = new JLabel("Tipo de Usuario:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        panelFormulario.add(lblTipo, gbc);

        cboTipo = new JComboBox<>(new String[]{"Admin", "Usuario"});
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        panelFormulario.add(cboTipo, gbc);

        // --- Fila Botones ---
        btnIngresar = new JButton("Ingresar");
        btnCancelar = new JButton("Cancelar");
        
        // Panel para alinear botones
        JPanel panelBotones = new JPanel(new GridBagLayout());
        GridBagConstraints gbcBotones = new GridBagConstraints();
        gbcBotones.insets = new Insets(0, 5, 0, 5); // Espacio entre botones
        
        panelBotones.add(btnCancelar, gbcBotones);
        panelBotones.add(btnIngresar, gbcBotones);
        
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER; // Centrar los botones
        gbc.insets = new Insets(25, 5, 0, 5); // Padding superior
        panelFormulario.add(panelBotones, gbc);

        
        // --- Añadir paneles al contenedor ---
        panelContenedor.add(panelImagen, BorderLayout.WEST);
        panelContenedor.add(panelFormulario, BorderLayout.CENTER);

        // --- Finalizar Ventana ---
        add(panelContenedor);
        pack(); // Ajustar tamaño
        setLocationRelativeTo(null); // Centrar
    }

    /**
     * Aplica los estilos modernos de FlatLaf.
     */
    private void aplicarEstilosFlatLaf() {
        
        // --- Estilos para Campos de Texto (Placeholders e Íconos) ---
        txtCorreo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ejemplo@correo.com");
        txtClave.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "••••••••••");

        // Añadimos íconos (si los pusiste en 'recursos')
        try {
            URL userIconUrl = getClass().getResource("/recursos/user_icon.png");
            URL lockIconUrl = getClass().getResource("/recursos/lock_icon.png");
            
            if (userIconUrl != null) {
                txtCorreo.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new ImageIcon(userIconUrl));
            }
            if (lockIconUrl != null) {
                txtClave.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new ImageIcon(lockIconUrl));
            }
        } catch (Exception e) {
            System.err.println("No se pudieron cargar los íconos: " + e.getMessage());
        }
        
        // --- Estilos de Botones ---
        
        // Botón "Ingresar" como primario (color azul del tema)
        // --- Estilos de Botones ---D
        

// Botón "Ingresar" como primario (esto lo vuelve azul, con texto blanco y negrita)
// Usamos el String "primary" en lugar de la constante que no existe.
btnIngresar.putClientProperty(FlatClientProperties.BUTTON_TYPE, "primary"); // <--- LÍNEA CORREGIDA
        
// Aplicamos bordes redondeados a AMBOS botones
btnIngresar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
btnCancelar.putClientProperty(FlatClientProperties.STYLE, "arc: 8");            // Solo bordes redondeados
    }

    // --- GETTERS PARA EL CONTROLADOR ---
    // (Igual que antes, para que el Controlador funcione)

    public JTextField getTxtCorreo() {
        return txtCorreo;
    }

    public JPasswordField getTxtClave() {
        return txtClave;
    }

    public JComboBox<String> getCboTipo() {
        return cboTipo;
    }

    public JButton getBtnIngresar() {
        return btnIngresar;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}