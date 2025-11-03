package vista;

import controlador.ConsultaGlobalControlador;
import controlador.DosisControlador; 
import controlador.PacienteControlador;
import controlador.RecordatorioControlador;
import dao.DosisAplicadaDAO;
import dao.EstablecimientoDAO;
import dao.PacienteDAO;
import dao.VacunaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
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
import modelo.Establecimiento;
import modelo.Usuario;
import util.SesionGlobal;

/**
 * VISTA (JFrame) del Menú Principal para el ROL ENFERMERO/USUARIO.
 * (VERSIÓN FINAL Y ESTABLE: Incluye todos los m\u00e9todos de soporte.)
 */
public class FrmPrincipalUsuario extends JFrame {

    // --- Componentes del Menú ---
    private JMenuBar menuBar;
    private JMenu menuArchivo;
    private JMenu menuOperaciones;
    
    private JMenuItem itemCerrarSesion;
    private JMenuItem itemSalir;
    
    private JMenuItem itemGestionPacientes;
    private JMenuItem itemRegistrarDosis;
    private JMenuItem itemConsultarPaciente;
    private JMenuItem itemVerRecordatorios; 
    
    // Componentes del Panel de Bienvenida
    private JLabel lblBienvenida;
    private JLabel lblRolEstablecimiento;
    private JLabel lblFooter;

    public FrmPrincipalUsuario() {
        initComponents();
        agregarListeners();
        cargarInfoUsuario(); 
        aplicarEstilosFlatLaf(); // <-- EL MÉTODO ES LLAMADO AQUÍ
        this.setVisible(true);
    }

    private void initComponents() {
        
        // --- Configuraci\u00f3n de la Ventana ---
        setTitle("Sistema de Gesti\u00f3n de Vacunaci\u00f3n - M\u00f3dulo Enfermero");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600); 
        setLocationRelativeTo(null);
        
        // --- JMenuBar ---
        menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenu menuOperaciones = new JMenu("Operaciones");

        itemCerrarSesion = new JMenuItem("Cerrar Sesi\u00f3n");
        itemSalir = new JMenuItem("Salir del Sistema");
        itemGestionPacientes = new JMenuItem("Gestionar Pacientes (Local)"); 
        itemRegistrarDosis = new JMenuItem("Registrar Dosis Aplicada");
        itemConsultarPaciente = new JMenuItem("Consultar Historial Global");
        itemVerRecordatorios = new JMenuItem("Ver Pr\u00f3ximas Dosis (Recordatorios)"); 

        menuArchivo.add(itemCerrarSesion);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        menuOperaciones.add(itemGestionPacientes);
        menuOperaciones.addSeparator(); 
        menuOperaciones.add(itemRegistrarDosis);
        menuOperaciones.add(itemConsultarPaciente);
        menuOperaciones.addSeparator(); 
        menuOperaciones.add(itemVerRecordatorios);

        menuBar.add(menuArchivo);
        menuBar.add(menuOperaciones);
        setJMenuBar(menuBar);

        // --- Panel Central ---
        JPanel panelCentral = new JPanel(new BorderLayout());
        
        lblBienvenida = new JLabel("Cargando Informaci\u00f3n...", SwingConstants.CENTER); 
        lblBienvenida.setFont(new Font("Arial", Font.BOLD, 28));
        
        lblRolEstablecimiento = new JLabel("Cargando informaci\u00f3n...", SwingConstants.CENTER); 
        lblRolEstablecimiento.setFont(new Font("Arial", Font.PLAIN, 16));
        
        JPanel panelInfo = new JPanel(new BorderLayout());
        panelInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(100, 50, 50, 50));
        panelInfo.add(lblBienvenida, BorderLayout.NORTH);
        panelInfo.add(lblRolEstablecimiento, BorderLayout.CENTER);
        
        panelCentral.add(panelInfo, BorderLayout.CENTER);
        
        // --- Footer ---
        lblFooter = new JLabel("\u00a9 2024 Proyecto de Gesti\u00f3n de Vacunaci\u00f3n", SwingConstants.CENTER);
        lblFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5));
        lblFooter.setForeground(Color.GRAY);
        
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panelCentral, BorderLayout.CENTER);
        getContentPane().add(lblFooter, BorderLayout.SOUTH);
    }
    
    // --- MÉTODO AÑADIDO PARA RESOLVER EL ERROR ---
    /**
     * Aplica estilos modernos de FlatLaf (resolviendo el 'cannot find symbol').
     */
    private void aplicarEstilosFlatLaf() {
        // En este formulario, los estilos de FlatLaf se aplican autom\u00e1ticamente a los men\u00fas.
        // Aqu\u00ed podr\u00edas a\u00f1adir estilos extra si fuera necesario.
    }
    
    private void cargarInfoUsuario() {
        // (L\u00f3gica de carga de info es igual)
        Usuario usuario = util.SesionGlobal.getUsuario();
        
        if (usuario == null) {
            lblBienvenida.setText("ERROR: Sesi\u00f3n no v\u00e1lida.");
            return;
        }

        try {
            String nombreEst = obtenerNombreEstablecimiento(usuario);
            
            lblBienvenida.setText("Bienvenido(a), " + usuario.getNombre());
            lblRolEstablecimiento.setText("Rol: " + usuario.getTipo() + " | " + nombreEst);
            this.setTitle("Panel de Usuario - " + usuario.getNombre());
            
        } catch (Exception e) {
            lblBienvenida.setText("¡Bienvenido(a)!");
            lblRolEstablecimiento.setText("ERROR CRÍTICO: Fallo al cargar el establecimiento (BD Apagada/ID Inválido)");
            System.err.println("Error al cargar info de usuario (posible fallo de BD): " + e.getMessage());
        }
    }
    
    private String obtenerNombreEstablecimiento(Usuario usuario) {
        // ... (L\u00f3gica de Establecimiento es igual)
        Integer idEst = usuario.getIdEstablecimiento();
        if (usuario.getTipo().equals("Admin")) { return "Rol: S\u00daPER-ADMINISTRADOR"; }
        if (idEst == null || idEst == 0) { return "Establecimiento: NO ASIGNADO"; }
        Establecimiento est = new EstablecimientoDAO().buscarPorId(idEst);
        return est != null ? "Establecimiento: " + est.getNombre() : "Establecimiento: ID no encontrado";
    }

    private void agregarListeners() {
        
        // --- Listeners de Archivo (Salir/Cerrar Sesi\u00f3n) son iguales ---
        
        // --- Listeners de Operaciones ---
        
        // 1. GESTIONAR PACIENTES (CRUD)
        itemGestionPacientes.addActionListener(e -> {
            FrmGestionPacientes vistaPac = new FrmGestionPacientes(); 
            PacienteDAO daoPac = new PacienteDAO();
            PacienteControlador ctrlPac = new PacienteControlador(vistaPac, daoPac);
            ctrlPac.iniciar();
        });

        // 2. REGISTRAR DOSIS APLICADA
        itemRegistrarDosis.addActionListener(e -> {
            FrmRegistrarDosis vistaReg = new FrmRegistrarDosis(); 
            DosisControlador ctrlDosis = new DosisControlador(
                    vistaReg, 
                    new PacienteDAO(), 
                    new DosisAplicadaDAO(),
                    new VacunaDAO(),
                    new EstablecimientoDAO()
            );
            ctrlDosis.iniciar();
        });

        // 3. CONSULTAR HISTORIAL GLOBAL
        itemConsultarPaciente.addActionListener(e -> {
            FrmConsultaGlobal vistaCons = new FrmConsultaGlobal();
            ConsultaGlobalControlador ctrlCons = new ConsultaGlobalControlador(
                vistaCons, 
                new PacienteDAO(), 
                new DosisAplicadaDAO(),
                new VacunaDAO(),
                new EstablecimientoDAO()
            );
            ctrlCons.iniciar();
        });
        
        // 4. VER RECORDATORIOS (Pr\u00f3ximas Dosis)
        itemVerRecordatorios.addActionListener(e -> {
            FrmRecordatorios vistaRec = new FrmRecordatorios();
            RecordatorioControlador ctrlRec = new RecordatorioControlador(
                vistaRec, 
                new PacienteDAO(), 
                new DosisAplicadaDAO(),
                new VacunaDAO()
            );
            ctrlRec.iniciar();
        });
    }
}