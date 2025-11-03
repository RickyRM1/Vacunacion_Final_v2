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
 * (VERSIÓN FINAL: Implementa la verificación y consumo de inventario)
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

    // Constructor 1: Vacío Explícito (Para estabilidad)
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
        
        // La Vacuna Dummy necesita 6 argumentos: (0, nombre, descripcion, dosisReq, diasEntreDosis, idEstablecimiento, stockActual)
        modeloVacuna.addElement(new Vacuna(0, "[Seleccionar Vacuna]", "Descrip. Dummy", 0, 0, 0, 0));
        
        // CORRECCIÓN: Usamos listarPorEstablecimiento para que solo muestre las vacunas que tiene este hospital
        vacunaDAO.listarPorEstablecimiento(idEstablecimientoUsuario).forEach(modeloVacuna::addElement);
        vista.getCboVacuna().setModel(modeloVacuna);

        // --- Combo Establecimientos Internos ---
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
            JOptionPane.showMessageDialog(vista, "Ingrese un DNI v\u00e1lido (8 d\u00edgitos).", "Error", JOptionPane.ERROR_MESSAGE);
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
                "El paciente no est\u00e1 registrado en este establecimiento.\n" +
                "Reg\u00edstrelo primero en 'Gestionar Pacientes'.", 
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
    
    /**
     * Registra una nueva dosis en la base de datos y RESTA STOCK.
     */
    private void registrarDosis() {
        // 1. OBTENER DATOS DE LA VISTA
        String idPacienteStr = vista.getLblIdPaciente().getText();
        Vacuna vacunaSeleccionada = (Vacuna) vista.getCboVacuna().getSelectedItem();
        Date fechaUtil = vista.getDcFechaAplicacion().getDate();
        String numDosisStr = vista.getTxtNumeroDosis().getText().trim();
        boolean esExterna = vista.getChkDosisExterna().isSelected();
        Establecimiento estSeleccionado = (Establecimiento) vista.getCboEstablecimientoInterno().getSelectedItem();
        String lugarExterno = vista.getTxtLugarExterno().getText().trim();

        // 2. VALIDACIONES DE DATOS
        if (idPacienteStr.isEmpty()) { JOptionPane.showMessageDialog(vista, "Primero debe buscar y seleccionar un paciente.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (vacunaSeleccionada.getId() == 0) { JOptionPane.showMessageDialog(vista, "Debe seleccionar un tipo de vacuna.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (fechaUtil == null) { JOptionPane.showMessageDialog(vista, "Debe seleccionar la fecha de aplicaci\u00f3n.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (!Validaciones.esSoloNumeros(numDosisStr) || !Validaciones.noEstaVacio(numDosisStr)) { JOptionPane.showMessageDialog(vista, "N\u00famero de dosis inv\u00e1lido (debe ser un n\u00famero).", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (esExterna && !Validaciones.noEstaVacio(lugarExterno)) { JOptionPane.showMessageDialog(vista, "Debe especificar el lugar externo donde se aplic\u00f3 la dosis.", "Error", JOptionPane.ERROR_MESSAGE); return; }

        // --- VALIDACIÓN DE INVENTARIO (Solo si es dosis interna) ---
        if (!esExterna) {
            int stockActual = vacunaDAO.obtenerStockActual(vacunaSeleccionada.getId(), idEstablecimientoUsuario);
            
            if (stockActual < 1) {
                JOptionPane.showMessageDialog(vista, "Stock de " + vacunaSeleccionada.getNombre() + " agotado (Stock: 0). No se puede registrar la dosis.", "Error de Inventario", JOptionPane.ERROR_MESSAGE);
                return; // Detiene el registro
            }
        }
        // --------------------------------------------------------

        // 3. PREPARAR OBJETO MODELO
        DosisAplicada dosis = new DosisAplicada();
        dosis.setIdPaciente(Integer.parseInt(idPacienteStr));
        dosis.setIdUsuario(this.idUsuarioRegistrador); 
        dosis.setIdVacuna(vacunaSeleccionada.getId());
        dosis.setFechaAplicacion(new java.sql.Date(fechaUtil.getTime()));
        dosis.setNumeroDosis(Integer.parseInt(numDosisStr));
        
        // L\u00f3GICA DE ESTABLECIMIENTO
        if (esExterna) {
            dosis.setIdEstablecimiento(null); 
            dosis.setLugarExterno(lugarExterno);
        } else {
            dosis.setIdEstablecimiento(estSeleccionado.getId());
            dosis.setLugarExterno(null);
        }

        // 4. LLAMAR AL DAO
        if (dosisDAO.registrar(dosis)) {
            
            // --- INVENTARIO: RESTAR STOCK DESPUÉS DEL REGISTRO EXITOSO ---
            if (!esExterna) {
                // Llama al DAO para restar 1 al stock de la vacuna en ESTE ESTABLECIMIENTO
                boolean stockActualizado = vacunaDAO.actualizarStock(vacunaSeleccionada.getId(), idEstablecimientoUsuario, -1); // Restar 1
                
                if (stockActualizado) {
                    JOptionPane.showMessageDialog(vista, "Dosis registrada con éxito.\nStock actualizado: -1.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(vista, "Dosis registrada, PERO FALLÓ LA ACTUALIZACIÓN DEL STOCK.", "Advertencia de Inventario", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(vista, "Dosis externa registrada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
            // -----------------------------------------------------------
            
            cargarHistorial(dosis.getIdPaciente()); 
            limpiarRegistro();
            
        } else {
            JOptionPane.showMessageDialog(vista, "Error al registrar la dosis.", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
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