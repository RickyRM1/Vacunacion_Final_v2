package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Vacuna;
import util.Conexion;

/**
 * DAO para la entidad Vacuna.
 * (VERSIÓN FINAL: Implementa Aislamiento de Datos e incluye GESTIÓN DE STOCK)
 */
public class VacunaDAO {
    
    public VacunaDAO() {
    }
    
    private Vacuna crearObjetoVacuna(ResultSet rs) throws SQLException {
        Vacuna v = new Vacuna();
        v.setId(rs.getInt("id"));
        v.setNombre(rs.getString("nombre"));
        v.setDescripcion(rs.getString("descripcion"));
        v.setDosisRequeridas(rs.getInt("dosis_requeridas"));
        v.setDiasEntreDosis(rs.getInt("dias_entre_dosis")); 
        v.setIdEstablecimiento(rs.getInt("id_establecimiento")); 
        v.setStockActual(rs.getInt("stock_actual")); // <-- LECTURA DEL STOCK
        return v;
    }

    /**
     * Registra un nuevo tipo de vacuna (ahora inserta stock).
     */
    public boolean registrar(Vacuna vacuna) {
        String sql = "INSERT INTO vacunas (nombre, descripcion, dosis_requeridas, dias_entre_dosis, id_establecimiento, stock_actual) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.setInt(3, vacuna.getDosisRequeridas());
            ps.setInt(4, vacuna.getDiasEntreDosis()); 
            ps.setInt(5, vacuna.getIdEstablecimiento());
            ps.setInt(6, vacuna.getStockActual()); // <-- REGISTRA STOCK INICIAL
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al registrar vacuna (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el stock actual de una vacuna en un establecimiento.
     */
    public int obtenerStockActual(int idVacuna, int idEstablecimiento) {
         String sql = "SELECT stock_actual FROM vacunas WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idVacuna);
            ps.setInt(2, idEstablecimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_actual");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener stock (DAO): " + ex.getMessage());
        }
        return 0; // Si hay error, asumimos stock cero
    }
    
    /**
     * Actualiza el stock de una vacuna (sumar o restar).
     * ESTE ES EL MÉTODO ESENCIAL PARA EL INVENTARIO Y CONSUMO AUTOMÁTICO.
     */
    public boolean actualizarStock(int idVacuna, int idEstablecimiento, int cambio) {
        // La consulta es segura y s\u00f3lo afecta al stock de ESE ESTABLECIMIENTO
        String sql = "UPDATE vacunas SET stock_actual = stock_actual + ? WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, cambio); // Puede ser positivo (sumar) o negativo (-1 para restar)
            ps.setInt(2, idVacuna);
            ps.setInt(3, idEstablecimiento);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al actualizar stock (DAO): " + ex.getMessage());
            return false;
        }
    }
    
    // --- MÉTODOS EXISTENTES NECESARIOS PARA EL CRUD ---

    /**
     * Obtiene todas las vacunas de la BD (sin filtro de establecimiento).
     */
    public List<Vacuna> listarTodos() {
        List<Vacuna> lista = new ArrayList<>();
        String sql = "SELECT * FROM vacunas";
        
        try (Connection cn = Conexion.getConexion();
             Statement st = cn.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) { 
            
            while (rs.next()) {
                lista.add(crearObjetoVacuna(rs));
            }
            
        } catch (SQLException ex) {
            System.err.println("Error al listar vacunas (DAO): " + ex.getMessage());
        }
        return lista;
    }

    /**
     * Busca una vacuna por su ID.
     */
    public Vacuna buscarPorId(int id) {
        String sql = "SELECT * FROM vacunas WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearObjetoVacuna(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar vacuna por ID (DAO): " + ex.getMessage());
        }
        return null; 
    }

    /**
     * Lista SOLO las vacunas de un establecimiento espec\u00edfico (Para el CRUD del Enfermero).
     */
    public List<Vacuna> listarPorEstablecimiento(int idEstablecimiento) {
        List<Vacuna> lista = new ArrayList<>();
        String sql = "SELECT * FROM vacunas WHERE id_establecimiento = ?"; 
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idEstablecimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearObjetoVacuna(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar vacunas por establecimiento (DAO): " + ex.getMessage());
        }
        return lista;
    }

    /**
     * Actualiza una vacuna (ahora incluye stock).
     */
    public boolean actualizar(Vacuna vacuna) {
        String sql = "UPDATE vacunas SET nombre = ?, descripcion = ?, dosis_requeridas = ?, dias_entre_dosis = ?, stock_actual = ? WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.setInt(3, vacuna.getDosisRequeridas());
            ps.setInt(4, vacuna.getDiasEntreDosis()); 
            ps.setInt(5, vacuna.getStockActual()); // <-- ACTUALIZA EL STOCK MANUALMENTE
            ps.setInt(6, vacuna.getId());
            ps.setInt(7, vacuna.getIdEstablecimiento()); 
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al actualizar vacuna (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Elimina una vacuna de la BD usando su ID (requiere el ID del establecimiento para seguridad).
     */
    public boolean eliminar(int id, int idEstablecimiento) {
        String sql = "DELETE FROM vacunas WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ps.setInt(2, idEstablecimiento); // <-- FILTRO DE SEGURIDAD
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al eliminar vacuna (DAO): " + ex.getMessage());
            return false;
        }
    }
}