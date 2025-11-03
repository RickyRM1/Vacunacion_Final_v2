package controlador;

import vista.FrmPrincipalAdmin;
import vista.FrmPrincipalUsuario;
import dao.UsuarioDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import modelo.Usuario;
import util.SesionGlobal;
import util.Validaciones;
import vista.FrmLogin;
// (Importa tus FrmPrincipalAdmin y FrmPrincipalUsuario cuando existan)
// import vista.FrmPrincipalAdmin;
// import vista.FrmPrincipalUsuario;

/**
 * Controlador para la vista FrmLogin.
 * Implementa ActionListener para escuchar los botones.
 */
public class LoginControlador implements ActionListener {

    // --- Atributos ---
    private final FrmLogin vista;     // La Vista (el formulario)
    private final UsuarioDAO modelo;  // El Modelo (el DAO)

    // --- Constructor ---
    public LoginControlador(FrmLogin vista, UsuarioDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        
        // --- IMPORTANTE: Registrar los "oyentes" (listeners) ---
        // Le decimos a los botones de la vista QUIÉN los va a escuchar.
        // Los va a escuchar ESTA CLASE (this).
        this.vista.getBtnIngresar().addActionListener(this);
        this.vista.getBtnCancelar().addActionListener(this);
    }

    /**
     * Método para arrancar la vista del login.
     */
    public void iniciar() {
        vista.setTitle("Inicio de Sesión - Sistema de Vacunación");
        vista.setLocationRelativeTo(null); // Centrar en pantalla
        vista.setVisible(true);
    }

    /**
     * Aquí ocurre la magia. Este método se dispara CADA VEZ que se
     * hace clic en un botón que estamos escuchando.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        
        // 1. ¿Qué botón se presionó?
        if (e.getSource() == vista.getBtnIngresar()) {
            
            // --- Validar y hacer Login ---
            procesarLogin();
            
        } else if (e.getSource() == vista.getBtnCancelar()) {
            
            // --- Salir de la aplicación ---
            System.exit(0);
        }
    }
    
    /**
     * Lógica encapsulada para procesar el intento de login.
     */
    private void procesarLogin() {
        // 1. Obtenemos los datos de la VISTA
        String correo = vista.getTxtCorreo().getText();
        String clave = new String(vista.getTxtClave().getPassword());
        String tipo = (String) vista.getCboTipo().getSelectedItem();

        // 2. VALIDAMOS (usando nuestra clase util.Validaciones)
        if (!Validaciones.noEstaVacio(correo) || !Validaciones.noEstaVacio(clave)) {
            JOptionPane.showMessageDialog(vista, "Correo y Clave son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return; // Detiene el proceso
        }
        
        if (!Validaciones.esCorreoValido(correo)) {
            JOptionPane.showMessageDialog(vista, "El formato del correo no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return; // Detiene el proceso
        }

        // 3. Hablamos con el MODELO (DAO)
        // El DAO nos devuelve un objeto Usuario si el login es correcto, o null si falla.
        Usuario usuario = modelo.login(correo, clave, tipo);

        // 4. Reaccionamos a la respuesta del Modelo
        if (usuario != null) {
            // ¡Login Exitoso!
            
            // 4.1. Guardamos al usuario en la Sesión Global
            SesionGlobal.setUsuario(usuario);
            
            // 4.2. Cerramos la ventana de login
            vista.dispose();
            
            // 4.3. Abrimos el panel principal correspondiente
            if (usuario.getTipo().equals("Admin")) {
                new FrmPrincipalAdmin();
            } 
            else {
                new FrmPrincipalUsuario(); 
}
            
        } else {
            // ¡Login Fallido!
            JOptionPane.showMessageDialog(vista, "Credenciales incorrectas o el tipo de usuario no coincide.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}