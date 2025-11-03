package controlador;

import dao.DosisAplicadaDAO;
import dao.PacienteDAO;
import dao.VacunaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.DosisAplicada;
import modelo.Paciente;
import modelo.Vacuna;
import util.SesionGlobal;
import vista.FrmRecordatorios;

/**
 * Controlador para el m\u00f3dulo de Recordatorios.
 * Su funci\u00f3n es CALCULAR y mostrar qui\u00e9n necesita ser contactado.
 */
public class RecordatorioControlador implements ActionListener {

    // --- Atributos ---
    private final FrmRecordatorios vista;
    private final PacienteDAO pacienteDAO;
    private final DosisAplicadaDAO dosisDAO;
    private final VacunaDAO vacunaDAO;
    private final int idEstablecimientoUsuario;

    /**
     * Constructor
     * @param vista
     * @param pacienteDAO
     * @param dosisDAO
     * @param vacunaDAO
     */
    public RecordatorioControlador(FrmRecordatorios vista, PacienteDAO pacienteDAO, DosisAplicadaDAO dosisDAO, VacunaDAO vacunaDAO) {
        this.vista = vista;
        this.pacienteDAO = pacienteDAO;
        this.dosisDAO = dosisDAO;
        this.vacunaDAO = vacunaDAO;
        this.idEstablecimientoUsuario = SesionGlobal.getUsuario().getIdEstablecimiento();
        
        // --- Registrar Listeners ---
        this.vista.getBtnMarcarContactado().addActionListener(this);
    }

    /**
     * Inicia la vista y calcula los recordatorios.
     */
    public void iniciar() {
        vista.setVisible(true);
        calcularYMostrarRecordatorios();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnMarcarContactado()) {
            marcarContactadoManual();
        }
    }

    /**
     * L\u00f3gica principal que calcula las pr\u00f3ximas dosis.
     */
    private void calcularYMostrarRecordatorios() {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0);

        // 1. Obtener TODOS los pacientes del establecimiento del usuario
        List<Paciente> listaPacientes = pacienteDAO.listarPorEstablecimiento(idEstablecimientoUsuario);

        // 2. Iterar sobre cada paciente para calcular su pr\u00f3xima dosis
        for (Paciente paciente : listaPacientes) {
            
            // Traer todas las dosis aplicadas del paciente (ordenadas por fecha descendente)
            List<DosisAplicada> historial = dosisDAO.listarPorPaciente(paciente.getId());

            // 3. Si tiene historial, calcular la fecha
            if (!historial.isEmpty()) {
                
                DosisAplicada ultimaDosis = historial.get(0);
                Vacuna vacuna = vacunaDAO.buscarPorId(ultimaDosis.getIdVacuna());

                if (vacuna != null && ultimaDosis.getNumeroDosis() < vacuna.getDosisRequeridas()) {
                    
                    // --- C\u00c1LCULO DE LA PR\u00d3XIMA FECHA ---
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(ultimaDosis.getFechaAplicacion());
                    cal.add(Calendar.DAY_OF_YEAR, vacuna.getDiasEntreDosis());
                    Date fechaProximaDosis = cal.getTime();
                    // ------------------------------------

                    // --- C\u00c1LCULO DEL PERIODO DE AVISO (Pr\u00f3ximos 7 d\u00edas) ---
                    long diff = fechaProximaDosis.getTime() - new Date().getTime();
                    long diffDays = diff / (24 * 60 * 60 * 1000);

                    // 4. Si la fecha est\u00e1 en el rango de AVISO (hoy hasta 7 d\u00edas)
                    if (diffDays >= 0 && diffDays <= 7) { 
                        
                        Object[] fila = {
                            paciente.getId(),
                            paciente.getDni(),
                            paciente.getNombres() + " " + paciente.getApellidos(),
                            paciente.getTelefono(),
                            vacuna.getNombre(),
                            ultimaDosis.getNumeroDosis() + 1, // La dosis que le toca
                            new java.sql.Date(fechaProximaDosis.getTime()) // Fecha de la cita
                        };
                        modeloTabla.addRow(fila);
                    }
                }
            }
        }
    }
    
    /**
     * Simula la acci\u00f3n de que el enfermero contact\u00f3 manualmente al paciente.
     * (Aqu\u00ed podr\u00eda ir la l\u00f3gica de enviar Email o registrar la llamada)
     */
    private void marcarContactadoManual() {
        int filaSel = vista.getTablaRecordatorios().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar un paciente de la lista.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String nombre = vista.getModeloTabla().getValueAt(filaSel, 2).toString();
        
        // L\u00f3gica simulada: Aqu\u00ed podr\u00edas llamar a tu servicio de Email o insertar en la tabla recordatorios_enviados
        
        JOptionPane.showMessageDialog(vista, 
                "El recordatorio para " + nombre + " ha sido enviado (simulado).\n" +
                "En la versi\u00f3n final, esto registrar\u00eda la acci\u00f3n en la BD.", 
                "Recordatorio Marcado", JOptionPane.INFORMATION_MESSAGE);
        
        // Volvemos a calcular y mostrar para que el paciente desaparezca (o cambiamos el estado)
        calcularYMostrarRecordatorios();
    }
}