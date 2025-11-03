package controlador;

import dao.EstablecimientoDAO;
import dao.UsuarioDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Establecimiento;
import modelo.Usuario;
import util.Validaciones;
import vista.FrmGestionUsuarios;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Controlador para el CRUD de Usuarios.
 * Usado por el Admin.
 */
public class UsuarioControlador implements ActionListener {

    // --- Atributos ---
    private final FrmGestionUsuarios vista;
    private final UsuarioDAO modelo;
    private final EstablecimientoDAO estDAO; // DAO extra para el ComboBox

    /**
     * Constructor
     * ESTE ES EL MÉTODO QUE ARREGLA TU ERROR.
     * Acepta (FrmGestionUsuarios, UsuarioDAO)
     */
    public UsuarioControlador(FrmGestionUsuarios vista, UsuarioDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        
        // Creamos el DAO de Establecimientos para llenar el ComboBox
        this.estDAO = new EstablecimientoDAO(); 
        
        // --- Registrar Listeners ---
        this.vista.getBtnGuardar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        
        // Listener para el ComboBox de Tipo (Admin/Usuario)
        this.vista.getCboTipo().addActionListener(this);
        
        this.vista.getTablaUsuarios().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarDatosFormulario();
            }
        });
    }

    /**
     * Inicia la vista, carga la tabla y llena el ComboBox.
     */
    public void iniciar() {
        vista.setVisible(true);
        actualizarTabla();
        llenarComboEstablecimientos();
        
        // Configuramos el estado inicial (Admin no necesita establecimiento)
        actualizarEstadoComboBox();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnGuardar()) {
            guardarUsuario();
        } 
        else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarFormulario();
        }
        else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarUsuario();
        }
        else if (e.getSource() == vista.getCboTipo()) {
            // Si el Admin cambia el tipo de usuario, actualizamos el ComboBox
            actualizarEstadoComboBox();
        }
    }

    /**
     * Carga la tabla con todos los usuarios.
     */
    private void actualizarTabla() {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0); // Limpia
        
        List<Usuario> lista = modelo.listarTodos();
        
        for (Usuario u : lista) {
            Object[] fila = {
                u.getId(),
                u.getNombre(),
                u.getCorreo(),
                u.getTipo(),
                u.getIdEstablecimiento() // Mostramos el ID
            };
            modeloTabla.addRow(fila);
        }
    }
    
    /**
     * Llena el ComboBox de Establecimientos.
     */
    private void llenarComboEstablecimientos() {
        DefaultComboBoxModel<Establecimiento> comboModel = new DefaultComboBoxModel<>();
        
        // 1. Añadimos un item "Nulo" o "Ninguno" para el Admin
        Establecimiento ninguno = new Establecimiento();
        ninguno.setId(0); // Usaremos 0 como 'null'
        ninguno.setNombre("[Ninguno - Solo Admin]");
        comboModel.addElement(ninguno);

        // 2. Traemos todos los establecimientos de la BD
        List<Establecimiento> lista = estDAO.listarTodos();
        for (Establecimiento est : lista) {
            comboModel.addElement(est);
        }
        
        vista.getCboEstablecimiento().setModel(comboModel);
        
        // Para que el JComboBox muestre el "nombre" y no el "objeto"
        vista.getCboEstablecimiento().setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Establecimiento establecimiento) {
                    setText(establecimiento.getNombre());
                }
                return this;
            }
        });
    }
    
    /**
     * Habilita o deshabilita el ComboBox de establecimientos
     * basado en si el tipo de usuario es "Admin" o "Usuario".
     */
    private void actualizarEstadoComboBox() {
        String tipo = vista.getCboTipo().getSelectedItem().toString();
        if (tipo.equals("Admin")) {
            vista.getCboEstablecimiento().setEnabled(false);
            vista.getCboEstablecimiento().setSelectedIndex(0); // Selecciona "[Ninguno]"
        } else {
            vista.getCboEstablecimiento().setEnabled(true);
            if(vista.getCboEstablecimiento().getItemCount() > 1) {
                 vista.getCboEstablecimiento().setSelectedIndex(1); // Selecciona el primer hospital real
            }
        }
    }

    /**
     * Carga los datos de la fila seleccionada en el formulario.
     */
    private void cargarDatosFormulario() {
        int filaSel = vista.getTablaUsuarios().getSelectedRow();
        if (filaSel == -1) return;

        int id = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        // (Deberíamos añadir un "buscarPorId" al UsuarioDAO... por ahora usamos los de la tabla)
        String nombre = vista.getModeloTabla().getValueAt(filaSel, 1).toString();
        String correo = vista.getModeloTabla().getValueAt(filaSel, 2).toString();
        String tipo = vista.getModeloTabla().getValueAt(filaSel, 3).toString();
        Integer idEst = (Integer) vista.getModeloTabla().getValueAt(filaSel, 4); // Puede ser null

        vista.getTxtId().setText(String.valueOf(id));
        vista.getTxtNombre().setText(nombre);
        vista.getTxtCorreo().setText(correo);
        vista.getTxtClave().setText("");
        vista.getTxtClave().putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Dejar vacío para no cambiar");
        vista.getCboTipo().setSelectedItem(tipo);
        
        // Seleccionar el establecimiento correcto en el ComboBox
        if (idEst == null || idEst == 0) {
            vista.getCboEstablecimiento().setSelectedIndex(0); // "[Ninguno]"
        } else {
            for (int i = 0; i < vista.getCboEstablecimiento().getItemCount(); i++) {
                if (vista.getCboEstablecimiento().getItemAt(i).getId() == idEst) {
                    vista.getCboEstablecimiento().setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    /**
     * Limpia todos los campos del formulario.
     */
    private void limpiarFormulario() {
        vista.getTxtId().setText("");
        vista.getTxtNombre().setText("");
        vista.getTxtCorreo().setText("");
        vista.getTxtClave().setText("");
        vista.getTxtClave().putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contraseña (visible al crear)");
        vista.getCboTipo().setSelectedIndex(0);
        vista.getCboEstablecimiento().setSelectedIndex(0);
        vista.getTablaUsuarios().clearSelection();
    }

    /**
     * Valida y guarda (Crea o Actualiza) un usuario.
     */
    private void guardarUsuario() {
        // 1. OBTENER DATOS
        String nombre = vista.getTxtNombre().getText().trim();
        String correo = vista.getTxtCorreo().getText().trim();
        String clave = new String(vista.getTxtClave().getPassword());
        String tipo = vista.getCboTipo().getSelectedItem().toString();
        Establecimiento estSeleccionado = (Establecimiento) vista.getCboEstablecimiento().getSelectedItem();
        String id = vista.getTxtId().getText();

        // 2. VALIDACIONES
        if (!Validaciones.noEstaVacio(nombre) || !Validaciones.esCorreoValido(correo)) {
            JOptionPane.showMessageDialog(vista, "Nombre y Correo (válido) son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (id.isEmpty() && !Validaciones.noEstaVacio(clave)) {
            JOptionPane.showMessageDialog(vista, "La clave es obligatoria para nuevos usuarios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (tipo.equals("Usuario") && (estSeleccionado == null || estSeleccionado.getId() == 0)) {
            JOptionPane.showMessageDialog(vista, "Un 'Usuario' debe estar asignado a un establecimiento.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. PREPARAR MODELO
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setTipo(tipo);
        
        if (tipo.equals("Admin")) {
            u.setIdEstablecimiento(null);
        } else {
            u.setIdEstablecimiento(estSeleccionado.getId());
        }

        // 4. LLAMAR AL DAO
        boolean resultado;
        
        if (id.isEmpty()) {
            // --- CREAR ---
            u.setClave(clave);
            resultado = modelo.registrar(u);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Usuario registrado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            // --- ACTUALIZAR ---
            // ¡Peligro! El UsuarioDAO que te di antes SÍ actualiza la clave
            // aunque esté vacía. Necesitamos arreglar el DAO.
            // Por ahora, le pasamos la clave.
            u.setId(Integer.parseInt(id));
            if (Validaciones.noEstaVacio(clave)) {
                u.setClave(clave);
            } else {
                // Si la clave está vacía, no la actualizamos.
                // Esto requiere un método DAO diferente o ajustar el actual.
                // Ajustaremos el DAO.
                u.setClave(null); // Le decimos al DAO que no la toque
            }
            
            resultado = modelo.actualizar(u);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Usuario actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        if (resultado) {
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al guardar (Quizás el correo ya existe).", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Elimina el usuario seleccionado.
     */
    private void eliminarUsuario() {
        int filaSel = vista.getTablaUsuarios().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar un usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int idEliminar = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        if(idEliminar == 1) { // No dejamos borrar al admin principal
            JOptionPane.showMessageDialog(vista, "No puede eliminar al Administrador principal.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (modelo.eliminar(idEliminar)) {
            JOptionPane.showMessageDialog(vista, "Usuario eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al eliminar.", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
}