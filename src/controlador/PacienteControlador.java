package controlador;

import dao.PacienteDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Paciente;
import util.SesionGlobal;
import util.Validaciones;
import vista.FrmGestionPacientes;

import java.util.Date; // <-- Solo importamos java.util.Date

/**
 * Controlador para el CRUD de Pacientes.
 * (VERSIÓN FINAL: Implementa el Aislamiento de Datos, campo 'correo', y corrige el conflicto de Date)
 */
public class PacienteControlador implements ActionListener {

    // --- Atributos ---
    private final FrmGestionPacientes vista;
    private final PacienteDAO modelo;
    private final int idEstablecimientoUsuario;

    public PacienteControlador(FrmGestionPacientes vista, PacienteDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        
        this.idEstablecimientoUsuario = util.SesionGlobal.getUsuario().getIdEstablecimiento();
        
        this.vista.getBtnGuardar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        this.vista.getBtnBuscar().addActionListener(this);
        
        this.vista.getTablaPacientes().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarDatosFormulario();
            }
        });
    }

    public void iniciar() {
        vista.setVisible(true);
        vista.setTitle(vista.getTitle() + " - [Establecimiento ID: " + idEstablecimientoUsuario + "]");
        actualizarTabla();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnGuardar()) {
            guardarPaciente();
        } 
        else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarFormulario();
        }
        else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarPaciente();
        }
        else if (e.getSource() == vista.getBtnBuscar()) {
            buscarPaciente();
        }
    }

    private void actualizarTabla() {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0);
        
        List<Paciente> lista = modelo.listarPorEstablecimiento(idEstablecimientoUsuario);
        
        for (Paciente p : lista) {
            Object[] fila = {
                p.getId(),
                p.getDni(),
                p.getNombres(),
                p.getApellidos(),
                p.getFechaNacimiento(),
                p.getSexo(),
                p.getTelefono()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void cargarDatosFormulario() {
        int filaSel = vista.getTablaPacientes().getSelectedRow();
        if (filaSel == -1) return; 

        DefaultTableModel modeloTabla = vista.getModeloTabla();
        String dni = modeloTabla.getValueAt(filaSel, 1).toString();
        
        // CORRECCIÓN: Usamos el nombre completo para java.sql.Date
        java.sql.Date fechaNac = (java.sql.Date) modeloTabla.getValueAt(filaSel, 4);

        Paciente pCompleto = modelo.buscarPorDniEnEstablecimiento(dni, idEstablecimientoUsuario);
        
        if (pCompleto == null) {
            JOptionPane.showMessageDialog(vista, "No se pudo cargar el paciente.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Llenamos el formulario
        vista.getTxtId().setText(String.valueOf(pCompleto.getId()));
        vista.getTxtDni().setText(pCompleto.getDni());
        vista.getTxtNombres().setText(pCompleto.getNombres());
        vista.getTxtApellidos().setText(pCompleto.getApellidos());
        vista.getDcFechaNacimiento().setDate(fechaNac);
        vista.getCboSexo().setSelectedItem(pCompleto.getSexo());
        vista.getTxtTelefono().setText(pCompleto.getTelefono());
        vista.getTxtDireccion().setText(pCompleto.getDireccion());
        vista.getTxtCorreo().setText(pCompleto.getCorreo());
    }
    
    private void limpiarFormulario() {
        vista.getTxtId().setText("");
        vista.getTxtDni().setText("");
        vista.getTxtNombres().setText("");
        vista.getTxtApellidos().setText("");
        vista.getDcFechaNacimiento().setDate(null);
        vista.getCboSexo().setSelectedIndex(0);
        vista.getTxtTelefono().setText("");
        vista.getTxtDireccion().setText("");
        vista.getTxtCorreo().setText("");
        vista.getTablaPacientes().clearSelection();
    }

    private void guardarPaciente() {
        // 1. OBTENER DATOS DE LA VISTA
        String dni = vista.getTxtDni().getText().trim();
        String nombres = vista.getTxtNombres().getText().trim();
        String apellidos = vista.getTxtApellidos().getText().trim();
        Date fechaNacUtil = vista.getDcFechaNacimiento().getDate();
        String sexo = vista.getCboSexo().getSelectedItem().toString();
        String telefono = vista.getTxtTelefono().getText().trim();
        String direccion = vista.getTxtDireccion().getText().trim();
        String correo = vista.getTxtCorreo().getText().trim();
        String id = vista.getTxtId().getText();

        // 2. VALIDACIONES
        if (!Validaciones.noEstaVacio(dni) || !Validaciones.noEstaVacio(nombres) || !Validaciones.noEstaVacio(apellidos)) {
            JOptionPane.showMessageDialog(vista, "DNI, Nombres y Apellidos son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!Validaciones.esSoloNumeros(dni) || !Validaciones.tieneLongitudExacta(dni, 8)) {
            JOptionPane.showMessageDialog(vista, "El DNI debe tener 8 dígitos numéricos.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (fechaNacUtil == null) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar la fecha de nacimiento.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (Validaciones.noEstaVacio(correo) && !Validaciones.esCorreoValido(correo)) {
            JOptionPane.showMessageDialog(vista, "El formato del correo es inválido.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }


        // 3. PREPARAR EL OBJETO MODELO
        // CORRECCIÓN: Usamos el nombre completo para java.sql.Date
        java.sql.Date fechaNacSql = new java.sql.Date(fechaNacUtil.getTime());
        
        Paciente p = new Paciente();
        p.setDni(dni);
        p.setNombres(nombres);
        p.setApellidos(apellidos);
        p.setFechaNacimiento(fechaNacSql);
        p.setSexo(sexo);
        p.setTelefono(telefono);
        p.setDireccion(direccion);
        p.setCorreo(correo);
        p.setIdEstablecimiento(idEstablecimientoUsuario); 

        // 4. LLAMAR AL DAO (Crear o Actualizar)
        boolean resultado;
        
        if (id.isEmpty()) {
            // --- CREAR (INSERT) ---
            if (modelo.existeDniGlobal(dni)) {
                JOptionPane.showMessageDialog(vista, "El DNI ingresado ya existe en la base de datos (posiblemente en otro establecimiento).", "Error de Duplicado", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            resultado = modelo.registrar(p);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Paciente registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            // --- ACTUALIZAR (UPDATE) ---
            p.setId(Integer.parseInt(id));
            resultado = modelo.actualizar(p, idEstablecimientoUsuario);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Paciente actualizado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // 5. ACTUALIZAR VISTA
        if (resultado) {
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Ocurrió un error al guardar.", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ... (El resto de métodos de eliminaci\u00f3n y b\u00fasqueda son correctos)
    private void eliminarPaciente() {
        int filaSel = vista.getTablaPacientes().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar un paciente de la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro? Esto eliminará al paciente.", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        int idEliminar = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        if (modelo.eliminar(idEliminar, idEstablecimientoUsuario)) {
            JOptionPane.showMessageDialog(vista, "Paciente eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al eliminar. El paciente puede tener dosis registradas.", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void buscarPaciente() {
        String dniBusqueda = JOptionPane.showInputDialog(vista, "Ingrese el DNI del paciente a buscar (en este establecimiento):", "Buscar Paciente", JOptionPane.PLAIN_MESSAGE);
        
        if (dniBusqueda != null && !dniBusqueda.trim().isEmpty()) {
            
            Paciente p = modelo.buscarPorDniEnEstablecimiento(dniBusqueda.trim(), idEstablecimientoUsuario);
            
            if (p != null) {
                cargarPacienteEnFormulario(p);
            } else {
                JOptionPane.showMessageDialog(vista, "No se encontró ningún paciente con ese DNI en este establecimiento.", "No Encontrado", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void cargarPacienteEnFormulario(Paciente p) {
        vista.getTxtId().setText(String.valueOf(p.getId()));
        vista.getTxtDni().setText(p.getDni());
        vista.getTxtNombres().setText(p.getNombres());
        vista.getTxtApellidos().setText(p.getApellidos());
        vista.getDcFechaNacimiento().setDate(p.getFechaNacimiento());
        vista.getCboSexo().setSelectedItem(p.getSexo());
        vista.getTxtTelefono().setText(p.getTelefono());
        vista.getTxtDireccion().setText(p.getDireccion());
        vista.getTxtCorreo().setText(p.getCorreo());
    }
}