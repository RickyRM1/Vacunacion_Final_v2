package controlador;

import dao.VacunaDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Vacuna;
import util.SesionGlobal;
import util.Validaciones;
import vista.FrmGestionVacunas;

/**
 * Controlador para el CRUD de Tipos de Vacuna.
 * (VERSIÓN FINAL: Maneja la gestión manual de stock_actual por establecimiento)
 */
public class VacunaControlador implements ActionListener {

    private final FrmGestionVacunas vista;
    private final VacunaDAO modelo;
    private final int idEstablecimientoUsuario; 

    public VacunaControlador(FrmGestionVacunas vista, VacunaDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        
        this.idEstablecimientoUsuario = SesionGlobal.getUsuario().getIdEstablecimiento();
        
        this.vista.getBtnGuardar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        this.vista.getBtnAjustarStock().addActionListener(this); 
        
        this.vista.getTablaVacunas().addMouseListener(new MouseAdapter() {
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
            guardarVacuna();
        } 
        else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarFormulario();
        }
        else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarVacuna();
        }
        else if (e.getSource() == vista.getBtnAjustarStock()) {
            ajustarStock();
        }
    }

    private void actualizarTabla() {
        DefaultTableModel modeloTabla = vista.getModeloTabla();
        modeloTabla.setRowCount(0); 
        
        List<Vacuna> lista = modelo.listarPorEstablecimiento(idEstablecimientoUsuario);
        
        for (Vacuna v : lista) {
            Object[] fila = {
                v.getId(),
                v.getNombre(),
                v.getDosisRequeridas(),
                v.getDiasEntreDosis(),
                v.getStockActual() 
            };
            modeloTabla.addRow(fila);
        }
    }

    private void cargarDatosFormulario() {
        int filaSel = vista.getTablaVacunas().getSelectedRow();
        if (filaSel == -1) return;

        int id = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        Vacuna v = modelo.buscarPorId(id);
        
        if (v != null) {
            vista.getTxtId().setText(String.valueOf(v.getId()));
            vista.getTxtNombre().setText(v.getNombre());
            vista.getTxtDescripcion().setText(v.getDescripcion());
            vista.getTxtDosisRequeridas().setText(String.valueOf(v.getDosisRequeridas()));
            vista.getTxtDiasEntreDosis().setText(String.valueOf(v.getDiasEntreDosis()));
            vista.getTxtStockActual().setText(String.valueOf(v.getStockActual())); 
        }
    }
    
    private void limpiarFormulario() {
        vista.getTxtId().setText("");
        vista.getTxtNombre().setText("");
        vista.getTxtDescripcion().setText("");
        vista.getTxtDosisRequeridas().setText("");
        vista.getTxtDiasEntreDosis().setText("");
        vista.getTxtStockActual().setText("");
        vista.getTablaVacunas().clearSelection();
    }

    /**
     * Valida y guarda (Crea o Actualiza) una vacuna.
     */
    private void guardarVacuna() {
        // 1. OBTENER DATOS
        String nombre = vista.getTxtNombre().getText().trim();
        String descripcion = vista.getTxtDescripcion().getText().trim();
        String dosisReqStr = vista.getTxtDosisRequeridas().getText().trim();
        String diasEntreStr = vista.getTxtDiasEntreDosis().getText().trim();
        String stockStr = vista.getTxtStockActual().getText().trim(); 
        String id = vista.getTxtId().getText();

        // 2. VALIDACIONES
        if (!Validaciones.noEstaVacio(nombre) || !Validaciones.esSoloNumeros(dosisReqStr) || !Validaciones.esSoloNumeros(diasEntreStr) || !Validaciones.esSoloNumeros(stockStr)) {
            JOptionPane.showMessageDialog(vista, "Todos los campos de n\u00famero deben ser v\u00e1lidos y obligatorios.", "Error de Validaci\u00f3n", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. PREPARAR MODELO
        Vacuna v = new Vacuna();
        v.setNombre(nombre);
        v.setDescripcion(descripcion);
        v.setDosisRequeridas(Integer.parseInt(dosisReqStr));
        v.setDiasEntreDosis(Integer.parseInt(diasEntreStr));
        v.setStockActual(Integer.parseInt(stockStr)); 
        v.setIdEstablecimiento(idEstablecimientoUsuario); // <-- FILTRO DE SEGURIDAD

        // 4. LLAMAR AL DAO
        boolean resultado;
        
        if (id.isEmpty()) {
            // --- CREAR ---
            resultado = modelo.registrar(v);
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Vacuna registrada.", "\u00c9xito", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            // --- ACTUALIZAR ---
            v.setId(Integer.parseInt(id));
            resultado = modelo.actualizar(v); 
            if (resultado) {
                JOptionPane.showMessageDialog(vista, "Vacuna actualizada.", "\u00c9xito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // 5. ACTUALIZAR VISTA
        if (resultado) {
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Ocurri\u00f3 un error al guardar (Quiz\u00e1s el nombre ya existe).", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Permite al usuario sumar stock r\u00e1pidamente sin editar todos los campos.
     */
    private void ajustarStock() {
        int filaSel = vista.getTablaVacunas().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar la vacuna a ajustar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int idVacuna = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        String nombreVacuna = vista.getModeloTabla().getValueAt(filaSel, 1).toString();
        
        String ajusteStr = JOptionPane.showInputDialog(vista, "Ingrese la cantidad a AÑADIR a " + nombreVacuna + ":", "Ajuste de Inventario", JOptionPane.PLAIN_MESSAGE);

        if (ajusteStr != null && Validaciones.esSoloNumeros(ajusteStr) && !ajusteStr.trim().isEmpty()) {
            int ajuste = Integer.parseInt(ajusteStr);
            
            if (ajuste <= 0) {
                JOptionPane.showMessageDialog(vista, "La cantidad debe ser positiva para a\u00f1adir stock.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Llamamos al DAO para sumar el stock
            if (modelo.actualizarStock(idVacuna, idEstablecimientoUsuario, ajuste)) {
                JOptionPane.showMessageDialog(vista, ajuste + " dosis a\u00f1adidas a " + nombreVacuna, "\u00c9xito", JOptionPane.INFORMATION_MESSAGE);
                actualizarTabla();
            } else {
                JOptionPane.showMessageDialog(vista, "Fallo al actualizar el stock.", "Error de BD", JOptionPane.ERROR_MESSAGE);
            }
        } else if (ajusteStr != null && !ajusteStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Entrada inv\u00e1lida. Debe ser un n\u00famero entero.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Elimina la vacuna seleccionada (con filtro de seguridad).
     */
    private void eliminarVacuna() {
        int filaSel = vista.getTablaVacunas().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Debe seleccionar una vacuna.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(vista, "\u00bfEst\u00e1 seguro? Esto eliminar\u00e1 la vacuna de la lista.", "Confirmar Eliminaci\u00f3n", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        int idEliminar = (int) vista.getModeloTabla().getValueAt(filaSel, 0);
        
        if (modelo.eliminar(idEliminar, idEstablecimientoUsuario)) {
            JOptionPane.showMessageDialog(vista, "Vacuna eliminada.", "\u00c9xito", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(vista, "Error al eliminar. Aseg\u00farese de que ninguna dosis registrada use esta vacuna.", "Error de BD", JOptionPane.ERROR_MESSAGE);
        }
    }
}