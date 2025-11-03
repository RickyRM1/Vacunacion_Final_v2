package main;

// El Look and Feel (Tema)
import com.formdev.flatlaf.FlatIntelliJLaf; 
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

// --- Importamos el MVC ---
import controlador.LoginControlador;
import dao.UsuarioDAO;
import vista.FrmLogin;

public class Main {

    public static void main(String[] args) {
        
        // --- 0. CORRECCIÓN DE ADVERTENCIAS (JVM) ---
        // Esto oculta las advertencias rojas sobre el acceso a m\u00e9todos internos de Java (el warning de la consola)
        System.setProperty("java.security.manager", "allow"); 
        
        // 1. Aplicamos el tema moderno FlatLaf
        try {
            // Usamos FlatIntelliJLaf (el m\u00e1s limpio)
            UIManager.setLookAndFeel(new FlatIntelliJLaf()); 
        } catch (UnsupportedLookAndFeelException ex) {
            System.err.println("Error al iniciar el Look and Feel: " + ex.getMessage());
        }
        
        // --- 2. Arrancamos el patr\u00f3n MVC para el Login ---
        
        // 2.1. Creamos el Modelo (DAO)
        UsuarioDAO modelo = new UsuarioDAO();
        
        // 2.2. Creamos la Vista (El formulario que dise\u00f1aste)
        FrmLogin vista = new FrmLogin();
        
        // 2.3. Creamos el Controlador (y le pasamos la Vista y el Modelo)
        LoginControlador controlador = new LoginControlador(vista, modelo);
        
        // 2.4. Le decimos al Controlador que inicie la aplicaci\u00f3n
        controlador.iniciar();
    }
}