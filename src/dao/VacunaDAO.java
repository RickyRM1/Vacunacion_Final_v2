package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Vacuna;
import util.Conexion;

/**
 * DAO para la entidad Vacuna.
 * (VERSIÓN FINAL: Implementa Aislamiento de Datos por Establecimiento)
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
        v.setIdEstablecimiento(rs.getInt("id_establecimiento")); // <-- LECTURA DE AISLAMIENTO
        return v;
    }

    /**
     * Registra un nuevo tipo de vacuna (requiere idEstablecimiento).
     */
    public boolean registrar(Vacuna vacuna) {
        String sql = "INSERT INTO vacunas (nombre, descripcion, dosis_requeridas, dias_entre_dosis, id_establecimiento) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.setInt(3, vacuna.getDosisRequeridas());
            ps.setInt(4, vacuna.getDiasEntreDosis()); 
            ps.setInt(5, vacuna.getIdEstablecimiento()); // <-- FILTRO DE SEGURIDAD
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al registrar vacuna (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Lista SOLO las vacunas de un establecimiento espec\u00edfico.
     */
    public List<Vacuna> listarPorEstablecimiento(int idEstablecimiento) {
        List<Vacuna> lista = new ArrayList<>();
        String sql = "SELECT * FROM vacunas WHERE id_establecimiento = ?"; // <-- FILTRO
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idEstablecimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearObjetoVacuna(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar vacunas (DAO): " + ex.getMessage());
        }
        return lista;
    }
    
    /**
     * Busca una vacuna por su ID (requiere el ID del establecimiento para seguridad).
     */
    public Vacuna buscarPorId(int id, int idEstablecimiento) {
        String sql = "SELECT * FROM vacunas WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ps.setInt(2, idEstablecimiento);
            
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
     * Actualiza una vacuna (requiere el ID del establecimiento para seguridad).
     */
    public boolean actualizar(Vacuna vacuna) {
        // Asume que la vacuna ya tiene su ID y idEstablecimiento asignados
        String sql = "UPDATE vacunas SET nombre = ?, descripcion = ?, dosis_requeridas = ?, dias_entre_dosis = ? WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, vacuna.getNombre());
            ps.setString(2, vacuna.getDescripcion());
            ps.setInt(3, vacuna.getDosisRequeridas());
            ps.setInt(4, vacuna.getDiasEntreDosis()); 
            ps.setInt(5, vacuna.getId());
            ps.setInt(6, vacuna.getIdEstablecimiento()); // <-- FILTRO DE SEGURIDAD
            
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