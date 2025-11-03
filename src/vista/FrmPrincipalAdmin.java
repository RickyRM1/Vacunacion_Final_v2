package vista;

// Imports para los componentes de Swing
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

// Import para la sesión
import util.SesionGlobal;

// --- IMPORTS PARA ABRIR LOS MÓDULOS ---
import controlador.EstablecimientoControlador;
import controlador.UsuarioControlador;
import dao.EstablecimientoDAO;
import dao.UsuarioDAO;

/**
 * VISTA (JFrame) del panel principal del Administrador.
 *
 * (VERSIÓN FINAL CORREGIDA: Solo muestra los menús de gestión de Usuarios
 * y Establecimientos, y ya sabe cómo abrirlos).
 */
public class FrmPrincipalAdmin extends JFrame {

    // --- Componentes del Menú ---
    private JMenuBar menuBar;
    private JMenu menuArchivo;
    private JMenu menuAdministracion; // Renombrado de "Gestion" a "Administracion"
    
    // Items del Menú Archivo
    private JMenuItem itemCerrarSesion;
    private JMenuItem itemSalir;
    
    // Items del Menú Administración (los CRUDs del Admin)
    private JMenuItem itemGestionUsuarios;
    private JMenuItem itemGestionEstablecimientos;

    /**
     * Constructor
     */
    public FrmPrincipalAdmin() {
        initComponents();
        agregarListeners(); // Conectamos los botones a sus acciones
    }

    private void initComponents() {
        
        // --- Configuración de la Ventana ---
        setTitle("Panel de Súper-Administrador - " + SesionGlobal.getUsuario().getNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600)); // Un tamaño inicial
        
        // --- 1. Creación de la Barra de Menú (JMenuBar) ---
        menuBar = new JMenuBar();

        // --- 2. Menú "Archivo" ---
        menuArchivo = new JMenu("Archivo");
        itemCerrarSesion = new JMenuItem("Cerrar Sesión");
        itemSalir = new JMenuItem("Salir de la Aplicación");
        
        menuArchivo.add(itemCerrarSesion);
        menuArchivo.addSeparator(); // Línea divisoria
        menuArchivo.add(itemSalir);

        // --- 3. Menú "Administración" (CORREGIDO) ---
        menuAdministracion = new JMenu("Administración");
        itemGestionUsuarios = new JMenuItem("Gestionar Usuarios");
        itemGestionEstablecimientos = new JMenuItem("Gestionar Establecimientos");
        
        menuAdministracion.add(itemGestionUsuarios);
        menuAdministracion.add(itemGestionEstablecimientos);

        // --- 4. Añadir los menús a la barra ---
        menuBar.add(menuArchivo);
        menuBar.add(menuAdministracion);

        // --- 5. Asignar la Barra de Menú a la Ventana ---
        setJMenuBar(menuBar);

        // --- Panel de Bienvenida (Contenido temporal) ---
        JPanel panelBienvenida = new JPanel(new BorderLayout());
        panelBienvenida.setBorder(new EmptyBorder(50, 50, 50, 50));
        
        JLabel lblMensaje = new JLabel("Bienvenido al Panel de Administración");
        lblMensaje.setFont(new Font("Arial", Font.BOLD, 28));
        lblMensaje.setHorizontalAlignment(SwingConstants.CENTER);
        
        panelBienvenida.add(lblMensaje, BorderLayout.CENTER);
        
        // Añadimos el panel de bienvenida al contenido de la ventana
        add(panelBienvenida, BorderLayout.CENTER);

        // --- Finalizar Ventana ---
        setLocationRelativeTo(null); // Centrar
        setVisible(true); // Mostrar la ventana
    }

    /**
     * Conecta los clics de los menús a sus acciones.
     */
    private void agregarListeners() {
        
        // --- Acción Salir ---
        itemSalir.addActionListener((ActionEvent e) -> {
            System.exit(0);
        });

        // --- Acción Cerrar Sesión ---
        itemCerrarSesion.addActionListener((ActionEvent e) -> {
            SesionGlobal.cerrarSesion();
            dispose();
            main.Main.main(null); // Reinicia la app y vuelve al Login
        });
        
        // --- Acciones de Administración (CORREGIDO Y COMPLETO) ---
        
        itemGestionUsuarios.addActionListener((ActionEvent e) -> {
            // 1. Creamos la Vista
            FrmGestionUsuarios vistaUsr = new FrmGestionUsuarios();
            
            // 2. Creamos el Modelo (DAO)
            UsuarioDAO daoUsr = new UsuarioDAO();
            
            // 3. Creamos el Controlador y los unimos
            UsuarioControlador ctrlUsr = new UsuarioControlador(vistaUsr, daoUsr);
            
            // 4. Iniciamos el módulo
            ctrlUsr.iniciar();
        });
        
        itemGestionEstablecimientos.addActionListener((ActionEvent e) -> {
            // 1. Creamos la Vista
            FrmGestionEstablecimientos vistaEst = new FrmGestionEstablecimientos();
            
            // 2. Creamos el Modelo (DAO)
            EstablecimientoDAO daoEst = new EstablecimientoDAO();
            
            // 3. Creamos el Controlador y los unimos
            EstablecimientoControlador ctrlEst = new EstablecimientoControlador(vistaEst, daoEst);
            
            // 4. Iniciamos el módulo
            ctrlEst.iniciar();
        });
    }
}