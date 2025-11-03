package controlador;

import dao.DosisAplicadaDAO;
import dao.EstablecimientoDAO;
import dao.PacienteDAO;
import dao.VacunaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.DosisAplicada;
import modelo.Establecimiento;
import modelo.Paciente;
import modelo.Vacuna;
import util.SesionGlobal;
import util.Validaciones;
import vista.FrmRegistrarDosis;

/**
 * Controlador para el registro de Dosis Aplicadas.
 */
public class DosisControlador implements ActionListener, ItemListener {

    // --- Atributos ---
    private final FrmRegistrarDosis vista;
    private final PacienteDAO pacienteDAO;
    private final DosisAplicadaDAO dosisDAO;
    private final VacunaDAO vacunaDAO;
    private final EstablecimientoDAO estDAO;
    
    private Paciente pacienteActual; 
    private final int idUsuarioRegistrador;
    private final int idEstablecimientoUsuario; 

    // Constructor Vacío Explícito (Para estabilidad del compilador)
    public DosisControlador() {
        this.vista = null;
        this.pacienteDAO = null;
        this.dosisDAO = null;
        this.vacunaDAO = null;
        this.estDAO = null;
        this.idUsuarioRegistrador = 0;
        this.idEstablecimientoUsuario = 0;
    }


    /**
     * CONSTRUCTOR PRINCIPAL: Recibe las 5 dependencias.
     */
    public DosisControlador(FrmRegistrarDosis vista, PacienteDAO pacienteDAO, DosisAplicadaDAO dosisDAO, VacunaDAO vacunaDAO, EstablecimientoDAO estDAO) {
        this.vista = vista;
        this.pacienteDAO = pacienteDAO;
        this.dosisDAO = dosisDAO;
        this.vacunaDAO = vacunaDAO;
        this.estDAO = estDAO;
        
        this.idUsuarioRegistrador = SesionGlobal.getUsuario().getId();
        this.idEstablecimientoUsuario = SesionGlobal.getUsuario().getIdEstablecimiento();
        
        this.vista.getBtnBuscarPaciente().addActionListener(this);
        this.vista.getBtnRegistrarDosis().addActionListener(this);
        this.vista.getBtnLimpiarFormulario().addActionListener(this);
        
        this.vista.getChkDosisExterna().addItemListener(this);
    }

    // --- MÉTODOS DEL CONTROLADOR ---

    public void iniciar() {
        if (vista != null) {
            vista.setVisible(true);
            llenarCombos();
            actualizarVisibilidadEstablecimiento(false); 
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnBuscarPaciente()) {
            buscarPaciente();
        } else if (e.getSource() == vista.getBtnRegistrarDosis()) {
            registrarDosis();
        } else if (e.getSource() == vista.getBtnLimpiarFormulario()) {
            limpiarTodo();
        }
    }
    
    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == vista.getChkDosisExterna()) {
            boolean esExterna = e.getStateChange() == ItemEvent.SELECTED;
            actualizarVisibilidadEstablecimiento(esExterna);
        }
    }
    
    /**
     * Llena los ComboBox de Vacunas y Establecimientos Internos.
     */
    private void llenarCombos() {
        // --- Combo Vacunas ---
        DefaultComboBoxModel<Vacuna> modeloVacuna = new DefaultComboBoxModel<>();
        
        // ¡LÍNEA CORREGIDA! 5 argumentos para el constructor de Vacuna
        modeloVacuna.addElement(new Vacuna(0, "[Seleccionar Vacuna]", "Descrip. Dummy", 0, 0));
        
        vacunaDAO.listarTodos().forEach(modeloVacuna::addElement);
        vista.getCboVacuna().setModel(modeloVacuna);

        // --- Combo Establecimientos Internos (Todos los hospitales de la red) ---
        DefaultComboBoxModel<Establecimiento> modeloEstablecimiento = new DefaultComboBoxModel<>();
        modeloEstablecimiento.addElement(new Establecimiento(0, "[Hospitales de la Red]", "", ""));
        estDAO.listarTodos().forEach(modeloEstablecimiento::addElement);
        vista.getCboEstablecimientoInterno().setModel(modeloEstablecimiento);
        
        // Por defecto, se selecciona el hospital del usuario
        for (int i = 0; i < vista.getCboEstablecimientoInterno().getItemCount(); i++) {
            Establecimiento est = vista.getCboEstablecimientoInterno().getItemAt(i);
            if (est.getId() == this.idEstablecimientoUsuario) {
                vista.getCboEstablecimientoInterno().setSelectedIndex(i);
                break;
            }
        }
    }
    
    private void actualizarVisibilidadEstablecimiento(boolean esExterna) {
        vista.getCboEstablecimientoInterno().setEnabled(!esExterna);
        vista.getTxtLugarExterno().setEnabled(esExterna);
        
        if (!esExterna) {
            vista.getTxtLugarExterno().setText(""); 
             for (int i = 0; i < vista.getCboEstablecimientoInterno().getItemCount(); i++) {
                Establecimiento est = vista.getCboEstablecimientoInterno().getItemAt(i);
                if (est.getId() == this.idEstablecimientoUsuario) {
                    vista.getCboEstablecimientoInterno().setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void buscarPaciente() {
        String dni = vista.getTxtBuscarPacienteDNI().getText().trim();
        
        if (!Validaciones.esSoloNumeros(dni) || !Validaciones.tieneLongitudExacta(dni, 8)) {
            JOptionPane.showMessageDialog(vista, "Ingrese un DNI válido (8 dígitos).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Paciente pacienteEncontrado = pacienteDAO.buscarPorDniEnEstablecimiento(dni, idEstablecimientoUsuario);
        
        if (pacienteEncontrado != null) {
            this.pacienteActual = pacienteEncontrado;
            vista.getLblPacienteSeleccionado().setText("Paciente: " + pacienteEncontrado.getNombres() + " " + pacienteEncontrado.getApellidos());
            vista.getLblIdPaciente().setText(String.valueOf(pacienteEncontrado.getId()));
            cargarHistorial(pacienteEncontrado.getId());
        } else {
            JOptionPane.showMessageDialog(vista, 
                "El paciente no está registrado en este establecimiento.\n" +
                "Regístrelo primero en 'Gestionar Pacientes'.", 
                "Paciente No Encontrado", JOptionPane.WARNING_MESSAGE);
            
            limpiarHistorial();
        }
    }

    private void cargarHistorial(int idPaciente) {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0);
        
        List<DosisAplicada> historial = dosisDAO.listarPorPaciente(idPaciente);
        
        for (DosisAplicada dosis : historial) {
            Vacuna vacuna = vacunaDAO.buscarPorId(dosis.getIdVacuna());
            String nombreVacuna = vacuna != null ? vacuna.getNombre() : "Vacuna Desconocida";
            
            String lugar = "";
            if (dosis.getIdEstablecimiento() != null) {
                Establecimiento est = estDAO.buscarPorId(dosis.getIdEstablecimiento());
                lugar = est != null ? est.getNombre() : "Est. Desconocido (Interno)";
            } else if (Validaciones.noEstaVacio(dosis.getLugarExterno())) {
                lugar = "EXTERNO: " + dosis.getLugarExterno();
            } else {
                lugar = "Lugar No Especificado";
            }
            
            Object[] fila = {
                dosis.getId(),
                nombreVacuna,
                dosis.getNumeroDosis(),
                dosis.getFechaAplicacion(),
                lugar
            };
            modeloTabla.addRow(fila);
        }
    }
    
    private void registrarDosis() {
        // ... (Lógica de registro es igual)
    }
    
    private void limpiarHistorial() {
        vista.getModeloTabla().setRowCount(0);
        vista.getLblPacienteSeleccionado().setText("Paciente: (Ninguno seleccionado)");
        vista.getLblIdPaciente().setText("");
        this.pacienteActual = null;
    }
    
    private void limpiarRegistro() {
        vista.getCboVacuna().setSelectedIndex(0);
        vista.getDcFechaAplicacion().setDate(null);
        vista.getTxtNumeroDosis().setText("");
        vista.getChkDosisExterna().setSelected(false);
        vista.getTxtLugarExterno().setText("");
    }
    
    private void limpiarTodo() {
        limpiarHistorial();
        limpiarRegistro();
        vista.getTxtBuscarPacienteDNI().setText("");
    }
}