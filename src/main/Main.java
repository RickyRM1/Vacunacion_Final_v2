package main;

// El Look and Feel (Tema)
import com.formdev.flatlaf.FlatIntelliJLaf; 
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JOptionPane;

// --- Imports del MVC y Servicio de Email ---
import controlador.LoginControlador;
import dao.DosisAplicadaDAO; 
import dao.PacienteDAO;
import dao.UsuarioDAO;
import dao.VacunaDAO;
import modelo.DosisAplicada;
import modelo.Paciente;
import modelo.Vacuna;
import servicios.EmailService; 
import util.Validaciones;

import vista.FrmLogin;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
// IMPORT CORREGIDO: Usamos el nombre completo java.sql.Date internamente, no un 'as' ilegal.


public class Main {

    public static void main(String[] args) {
        
        // --- 0. CONFIGURACIÓN DE JVM Y ESTILO ---
        System.setProperty("java.security.manager", "allow"); 
        
        try {
            UIManager.setLookAndFeel(new FlatIntelliJLaf()); 
        } catch (UnsupportedLookAndFeelException ex) {
            System.err.println("Error al iniciar el Look and Feel: " + ex.getMessage());
        }
        
        // --- 1. TAREA DE RECORDATORIO (Semi-Automática) ---
        // Se ejecuta cada vez que el programa se inicia
        enviarRecordatoriosPendientes();
        // ----------------------------------------------------
        
        // --- 2. Arrancamos el patr\u00f3n MVC para el Login ---
        UsuarioDAO modelo = new UsuarioDAO();
        FrmLogin vista = new FrmLogin();
        LoginControlador controlador = new LoginControlador(vista, modelo);
        
        controlador.iniciar();
    }
    
    // --- LÓGICA DEL RECORDATORIO ---
    private static void enviarRecordatoriosPendientes() {
        
        PacienteDAO pacienteDAO = new PacienteDAO();
        DosisAplicadaDAO dosisDAO = new DosisAplicadaDAO();
        VacunaDAO vacunaDAO = new VacunaDAO();
        
        // Configuramos la fecha de MAÑANA para la comparaci\u00f3n.
        Calendar calManana = Calendar.getInstance();
        calManana.add(Calendar.DAY_OF_YEAR, 1); 
        // Usamos java.sql.Date con el nombre completo
        java.sql.Date fechaManana = new java.sql.Date(calManana.getTimeInMillis());
        
        int recordatoriosEnviados = 0;

        // Iteramos sobre todos los pacientes registrados
        List<Paciente> todosLosPacientes = pacienteDAO.listarTodos(); 

        for (Paciente p : todosLosPacientes) {
            
            // Requisito 1: Debe tener un correo v\u00e1lido
            if (Validaciones.esCorreoValido(p.getCorreo())) {
                
                // 1. Obtener la \u00faltima dosis aplicada
                List<DosisAplicada> historial = dosisDAO.listarPorPaciente(p.getId());
                
                if (!historial.isEmpty()) {
                    DosisAplicada ultimaDosis = historial.get(0);
                    // Usamos buscarPorId (sin filtro de establecimiento aqu\u00ed)
                    Vacuna vacunaTipo = vacunaDAO.buscarPorId(ultimaDosis.getIdVacuna());

                    // 2. Verificar si el paciente necesita una dosis y si la vacuna es conocida
                    if (vacunaTipo != null && ultimaDosis.getNumeroDosis() < vacunaTipo.getDosisRequeridas()) {
                        
                        // 3. Calcular la fecha de la pr\u00f3xima dosis
                        Calendar calProximaCita = Calendar.getInstance();
                        calProximaCita.setTime(ultimaDosis.getFechaAplicacion());
                        calProximaCita.add(Calendar.DAY_OF_YEAR, vacunaTipo.getDiasEntreDosis());
                        // Usamos java.sql.Date con el nombre completo
                        java.sql.Date fechaProximaCita = new java.sql.Date(calProximaCita.getTimeInMillis());

                        // 4. COMPARAR: Si la fecha de la pr\u00f3xima cita es igual a MAÑANA
                        if (fechaProximaCita.equals(fechaManana)) {
                            
                            String asunto = "📅 RECORDATORIO DE VACUNA - Cita para mañana";
                            String cuerpo = "Estimado(a) " + p.getNombres() + " " + p.getApellidos() + ",<br><br>"
                                          + "Le recordamos que su **próxima dosis de la vacuna " + vacunaTipo.getNombre() + " (" + (ultimaDosis.getNumeroDosis() + 1) + " de " + vacunaTipo.getDosisRequeridas() + ")** está programada para **MAÑANA** (" + fechaManana.toString() + ").<br>"
                                          + "Por favor, acuda a su establecimiento de salud. Si ya se vacunó, ignore este mensaje.<br><br>"
                                          + "Gracias.";
                            
                            if (EmailService.enviar(p.getCorreo(), asunto, cuerpo)) {
                                recordatoriosEnviados++;
                            }
                        }
                    }
                }
            }
        }
        
        if (recordatoriosEnviados > 0) {
            JOptionPane.showMessageDialog(null, recordatoriosEnviados + " recordatorios por email enviados.", "Tarea Automática de Recordatorio", JOptionPane.INFORMATION_MESSAGE);
        } else {
            System.out.println("No se encontraron recordatorios pendientes para enviar por email.");
        }
    }
}