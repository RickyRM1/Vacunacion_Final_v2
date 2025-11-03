package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Establecimiento;
import util.Conexion; 

/**
 * DAO para la entidad Establecimiento.
 * Única clase que habla con la tabla 'establecimientos'.
 * * (VERSION FINAL: Incluye constructor explícito y manejo de la columna 'ciudad')
 */
public class EstablecimientoDAO {

    // --- CONSTRUCTOR EXPLÍCITO ---
    // ESTE ES EL MÉTODO QUE ARREGLA TU ERROR en FrmPrincipalAdmin/Usuario.
    public EstablecimientoDAO() {
    }
    
    // --- MÉTODOS CRUD ---

    /**
     * Registra un nuevo establecimiento en la BD.
     * @param est El objeto Establecimiento con los datos (nombre, direccion, ciudad).
     * @return true si se registró, false si hubo error.
     */
    public boolean registrar(Establecimiento est) {
        // Asumo que tu modelo y tabla tienen 'ciudad' (según la corrección anterior)
        String sql = "INSERT INTO establecimientos (nombre, direccion, ciudad) VALUES (?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, est.getNombre());
            ps.setString(2, est.getDireccion());
            ps.setString(3, est.getCiudad());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al guardar establecimiento (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Obtiene todos los establecimientos de la BD.
     * @return Una lista de objetos Establecimiento.
     */
    public List<Establecimiento> listarTodos() {
        List<Establecimiento> lista = new ArrayList<>();
        String sql = "SELECT * FROM establecimientos";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Establecimiento est = new Establecimiento(); 
                est.setId(rs.getInt("id"));
                est.setNombre(rs.getString("nombre"));
                est.setDireccion(rs.getString("direccion"));
                est.setCiudad(rs.getString("ciudad")); 
                lista.add(est);
            }
            
        } catch (SQLException ex) {
            System.err.println("Error al listar establecimientos (DAO): " + ex.getMessage());
        }
        return lista;
    }

    /**
     * Busca un establecimiento por su ID.
     * @param id El ID del establecimiento a buscar.
     * @return Un objeto Establecimiento si se encuentra, null si no.
     */
    public Establecimiento buscarPorId(int id) {
        String sql = "SELECT * FROM establecimientos WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Establecimiento est = new Establecimiento();
                    est.setId(rs.getInt("id"));
                    est.setNombre(rs.getString("nombre"));
                    est.setDireccion(rs.getString("direccion"));
                    est.setCiudad(rs.getString("ciudad"));
                    return est;
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar establecimiento por ID (DAO): " + ex.getMessage());
        }
        return null; 
    }

    /**
     * Actualiza un establecimiento en la BD.
     * @param est El objeto Establecimiento con los datos a actualizar.
     * @return true si se actualizó, false si no.
     */
    public boolean actualizar(Establecimiento est) {
        String sql = "UPDATE establecimientos SET nombre = ?, direccion = ?, ciudad = ? WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, est.getNombre());
            ps.setString(2, est.getDireccion());
            ps.setString(3, est.getCiudad());
            ps.setInt(4, est.getId());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al actualizar establecimiento (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Elimina un establecimiento de la BD usando su ID.
     * @param id El ID a eliminar.
     * @return true si se eliminó, false si no.
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM establecimientos WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al eliminar establecimiento (DAO): " + ex.getMessage());
            return false;
        }
    }
}