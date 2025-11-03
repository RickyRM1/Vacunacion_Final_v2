package controlador;

import dao.DosisAplicadaDAO;
import dao.EstablecimientoDAO;
import dao.PacienteDAO;
import dao.VacunaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.DosisAplicada;
import modelo.Establecimiento;
import modelo.Paciente;
import modelo.Vacuna;
import util.Validaciones;
import vista.FrmConsultaGlobal;

/**
 * Controlador para el módulo de Consulta Global de Historial de Vacunación.
 * (VERSIÓN FINAL: Usa el m\u00e9todo seguro PacienteDAO.buscarPorDniGlobal)
 */
public class ConsultaGlobalControlador implements ActionListener {

    // --- Atributos ---
    private final FrmConsultaGlobal vista;
    private final PacienteDAO pacienteDAO;
    private final DosisAplicadaDAO dosisDAO;
    private final VacunaDAO vacunaDAO;
    private final EstablecimientoDAO estDAO;
    
    // Constructor 1: Expl\u00edcito y vac\u00edo (para estabilidad, aunque no se use)
    public ConsultaGlobalControlador() {
        this.vista = null;
        this.pacienteDAO = null;
        this.dosisDAO = null;
        this.vacunaDAO = null;
        this.estDAO = null;
    }

    /**
     * Constructor Principal
     * @param vista
     * @param pacienteDAO
     * @param dosisDAO
     * @param vacunaDAO
     * @param estDAO
     */
    public ConsultaGlobalControlador(FrmConsultaGlobal vista, PacienteDAO pacienteDAO, DosisAplicadaDAO dosisDAO, VacunaDAO vacunaDAO, EstablecimientoDAO estDAO) {
        this.vista = vista;
        this.pacienteDAO = pacienteDAO;
        this.dosisDAO = dosisDAO;
        this.vacunaDAO = vacunaDAO;
        this.estDAO = estDAO;

        // --- Registrar Listeners ---
        this.vista.getBtnBuscar().addActionListener(this);
    }

    /**
     * Inicia la vista.
     */
    public void iniciar() {
        if (vista != null) {
            vista.setVisible(true);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnBuscar()) {
            buscarHistorialGlobal();
        }
    }

    /**
     * Ejecuta la búsqueda global del paciente y carga su historial completo.
     */
    private void buscarHistorialGlobal() {
        String dniBusqueda = vista.getTxtDniBusqueda().getText().trim();
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0); // Limpia la tabla anterior
        vista.getLblNombrePaciente().setText("Historial de: (Búsqueda pendiente)");
        
        if (!Validaciones.esSoloNumeros(dniBusqueda) || !Validaciones.tieneLongitudExacta(dniBusqueda, 8)) {
            JOptionPane.showMessageDialog(vista, "Ingrese un DNI válido (8 dígitos).", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Buscamos el objeto Paciente COMPLETO en TODA la red.
        // ESTO USA EL MÉTODO QUE AÑADIMOS AL DAO.
        Paciente pacienteEncontrado = pacienteDAO.buscarPorDniGlobal(dniBusqueda);

        if (pacienteEncontrado == null) {
             JOptionPane.showMessageDialog(vista, "El DNI no se encuentra registrado en ningún establecimiento de la red.", "No Encontrado", JOptionPane.WARNING_MESSAGE);
             vista.getLblNombrePaciente().setText("Historial de: DNI NO ENCONTRADO EN LA RED");
             return;
        }
        
        // 2. Actualizar etiqueta con el nombre encontrado
        vista.getLblNombrePaciente().setText("Historial de: " + pacienteEncontrado.getNombres() + " " + pacienteEncontrado.getApellidos() + " (DNI: " + pacienteEncontrado.getDni() + ")");
        
        // 3. Cargar Historial
        List<DosisAplicada> historial = dosisDAO.listarPorPaciente(pacienteEncontrado.getId());
        
        if (historial.isEmpty()) {
             JOptionPane.showMessageDialog(vista, "El paciente existe, pero no tiene dosis registradas.", "Historial Vacío", JOptionPane.INFORMATION_MESSAGE);
        }

        for (DosisAplicada dosis : historial) {
            // Buscamos los nombres legibles
            Vacuna vacuna = vacunaDAO.buscarPorId(dosis.getIdVacuna());
            String nombreVacuna = vacuna != null ? vacuna.getNombre() : "Desconocida";
            
            String lugar = "";
            if (dosis.getIdEstablecimiento() != null) {
                Establecimiento est = estDAO.buscarPorId(dosis.getIdEstablecimiento());
                lugar = est != null ? est.getNombre() : "Est. Interno Desconocido";
            } else {
                lugar = "EXTERNO: " + dosis.getLugarExterno();
            }
            
            Object[] fila = {
                dosis.getId(),
                nombreVacuna,
                dosis.getNumeroDosis(),
                dosis.getFechaAplicacion(),
                lugar,
                dosis.getIdUsuario() // ID del usuario que registr\u00f3
            };
            modeloTabla.addRow(fila);
        }
    }
}