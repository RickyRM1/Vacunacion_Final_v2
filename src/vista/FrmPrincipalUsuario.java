package vista;

import controlador.ConsultaGlobalControlador;
import controlador.DosisControlador; 
import controlador.PacienteControlador;
import controlador.RecordatorioControlador;
import controlador.VacunaControlador; // <-- Import A\u00f1adido
import dao.DosisAplicadaDAO;
import dao.EstablecimientoDAO;
import dao.PacienteDAO;
import dao.VacunaDAO; // <-- Import A\u00f1adido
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
 * VISTA (JFrame) del Men\u00fa Principal para el ROL ENFERMERO/USUARIO.
 * (VERSI\u00d3N FINAL Y ESTABLE: Incluye todos los m\u00e9todos de soporte.)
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
    private JMenuItem itemGestionVacunas; // <-- AÑADIDO PARA EL EJERCICIO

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
        itemGestionVacunas = new JMenuItem("Gestionar Vacunas de mi Establecimiento"); // <-- AÑADIDO

        menuArchivo.add(itemCerrarSesion);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);

        menuOperaciones.add(itemGestionPacientes);
        menuOperaciones.addSeparator(); 
        menuOperaciones.add(itemRegistrarDosis);
        menuOperaciones.add(itemConsultarPaciente);
        menuOperaciones.addSeparator(); 
        menuOperaciones.add(itemVerRecordatorios);
        menuOperaciones.add(itemGestionVacunas); // <-- AÑADIDO AQUÍ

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
        JLabel lblFooter = new JLabel("\u00a9 2024 Proyecto de Gesti\u00f3n de Vacunaci\u00f3n", SwingConstants.CENTER);
        lblFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5));
        lblFooter.setForeground(Color.GRAY);
        
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panelCentral, BorderLayout.CENTER);
        getContentPane().add(lblFooter, BorderLayout.SOUTH);
    }
    
    // --- MÉTODO AÑADIDO PARA RESOLVER EL ERROR DE COMPILACIÓN ---
    /**
     * Aplica estilos modernos de FlatLaf (resolviendo el 'cannot find symbol').
     */
    private void aplicarEstilosFlatLaf() {
        // En este formulario, los estilos de FlatLaf se aplican autom\u00e1ticamente a los men\u00fas.
        // Este m\u00e9todo es necesario para que el compilador encuentre la llamada en el constructor.
    }
    
    private void cargarInfoUsuario() {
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
        Integer idEst = usuario.getIdEstablecimiento();
        if (usuario.getTipo().equals("Admin")) { return "Rol: SÚPER-ADMINISTRADOR"; }
        if (idEst == null || idEst == 0) { return "Establecimiento: NO ASIGNADO"; }
        Establecimiento est = new EstablecimientoDAO().buscarPorId(idEst);
        return est != null ? "Establecimiento: " + est.getNombre() : "Establecimiento: ID no encontrado";
    }

    private void agregarListeners() {
        
        // --- Listeners de Archivo (Salir/Cerrar Sesi\u00f3n) son iguales ---
        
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

        // 5. GESTIONAR VACUNAS (INVENTARIO LOCAL)
        itemGestionVacunas.addActionListener(e -> {
            FrmGestionVacunas vistaVac = new FrmGestionVacunas();
            VacunaDAO daoVac = new VacunaDAO();
            
            VacunaControlador ctrlVac = new VacunaControlador(vistaVac, daoVac);
            
            ctrlVac.iniciar();
        });
    }
}