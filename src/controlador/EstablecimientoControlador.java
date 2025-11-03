package controlador;

import dao.EstablecimientoDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Establecimiento;
import util.Validaciones;
import vista.FrmGestionEstablecimientos;

/**
 * Controlador para el CRUD de Establecimientos.
 * Usado por el Admin.
 */
public class EstablecimientoControlador implements ActionListener {

    // --- Atributos ---
    private final FrmGestionEstablecimientos vista;
    private final EstablecimientoDAO modelo;

    /**
     * Constructor
     */
    public EstablecimientoControlador(FrmGestionEstablecimientos vista, EstablecimientoDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        
        // --- Registrar Listeners ---
        this.vista.getBtnGuardar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        
        this.vista.getTablaEstablecimientos().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarDatosFormulario();
            }
        });
    }

    /**
     * Inicia la vista y carga los datos.
     */
    public void iniciar() {
        vista.setVisible(true);
        actualizarTabla();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnGuardar()) {
            guardarEstablecimiento();
        } 
        else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarFormulario();
        }
        else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarEstablecimiento();
        }
    }

    /**
     * Carga la tabla con todos los establecimientos.
     */
    private void actualizarTabla() {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0); // Limpia
        
        List<Establecimiento> lista = modelo.listarTodos();
        
        for (Establecimiento est : lista) {
            Object[] fila = {
                est.getId(),
                est.getNombre(),
                est.getCiudad()
            };
            modeloTabla.addRow(fila);
        }
    }

    /**
     * Carga los datos de la fila seleccionada en el formulario.
     */
    private void cargarDatosFormulario() {
        int filaSel = vista.getTablaEstablecimientos().getSelectedRow();
        if (filaSel == -1) return;

        int id = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        // Necesitamos buscar el objeto completo para obtener la dirección
        Establecimiento est = modelo.buscarPorId(id);
        
        if (est != null) {
            vista.getTxtId().setText(String.valueOf(est.getId()));
            vista.getTxtNombre().setText(est.getNombre());
            vista.getTxtDireccion().setText(est.getDireccion());
            vista.getTxtCiudad().setText(est.getCiudad());
        }
    }
    
    /**
     * Limpia todos los campos del formulario.
     */
    private void limpiarFormulario() {
        vista.getTxtId().setText("");
        vista.getTxtNombre().setText("");
        vista.getTxtDireccion().setText("");
        vista.getTxtCiudad().setText("");
        vista.getTablaEstablecimientos().clearSelection();
    }

    /**
     * Valida y guarda (Crea o Actualiza) un establecimiento.
     */
    private void guardarEstablecimiento() {
        // 1. OBTENER DATOS
        String nombre = vista.getTxtNombre().getText().trim();
        String direccion = vista.getTxtDireccion().getText().trim();
        String ciudad = vista.getTxtCiudad().getText().trim();
        String id = vista.getTxtId().getText();

        // 2. VALIDACIONES
        if (!Validaciones.noEstaVacio(nombre)) {
            JOptionPane.showMessageDialog(vista, "El campo 'Nombre' es obligatorio.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. PREPARAR MODELO
        Establecimiento est = new Establecimiento();
        est.setNombre(nombre);
        est.setDireccion(direccion);
        est.setCiudad(ciudad);

        // 4. LLAMAR AL DAO
        boolean resultado;
        
        if (id.isEmpty()) {
            // --- CREAR ---
            resultado = modelo.registrar(est);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Establecimiento registrado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            // --- ACTUALIZAR ---
            est.setId(Integer.parseInt(id));
            resultado = modelo.actualizar(est);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Establecimiento actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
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
    
    /**
     * Elimina el establecimiento seleccionado.
     */
    private void eliminarEstablecimiento() {
        int filaSel = vista.getTablaEstablecimientos().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar un establecimiento.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Está seguro? Si un usuario pertenece a este establecimiento, no podrá ser eliminado.", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        int idEliminar = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        if (modelo.eliminar(idEliminar)) {
            JOptionPane.showMessageDialog(vista, "Establecimiento eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al eliminar. Asegúrese de que ningún usuario esté asignado a este establecimiento (Error de FK).", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
}