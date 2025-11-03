package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Paciente;
import util.Conexion; 
import util.Validaciones; // Necesario para verificar si el campo correo est\u00e1 vac\u00edo

/**
 * DAO para la entidad Paciente.
 * (VERSI\u00d3N FINAL: Incluye campo 'correo' y seguridad de establecimiento)
 */
public class PacienteDAO {

    public PacienteDAO() {
    }
    
    // --- MÉTODOS CRUD CON SEGURIDAD ---
    
    /**
     * Crea un objeto Paciente a partir de un ResultSet.
     * (Añadida compatibilidad con el campo 'correo')
     */
    private Paciente crearObjetoPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setId(rs.getInt("id"));
        p.setDni(rs.getString("dni"));
        p.setNombres(rs.getString("nombres"));
        p.setApellidos(rs.getString("apellidos"));
        p.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
        p.setSexo(rs.getString("sexo"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        p.setCorreo(rs.getString("correo")); // <-- CAMPO AÑADIDO
        p.setIdEstablecimiento(rs.getInt("id_establecimiento"));
        return p;
    }

    /**
     * Registra un nuevo paciente en la BD.
     */
    public boolean registrar(Paciente p) {
        // SQL CORREGIDO: A\u00f1adido 'correo'
        String sql = "INSERT INTO pacientes (dni, nombres, apellidos, fecha_nacimiento, sexo, telefono, direccion, correo, id_establecimiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, p.getDni());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellidos());
            // Nota: Se asume que getFechaNacimiento() devuelve java.sql.Date
            ps.setDate(4, (java.sql.Date) p.getFechaNacimiento()); 
            ps.setString(5, p.getSexo());
            ps.setString(6, p.getTelefono());
            ps.setString(7, p.getDireccion());
            // Manejamos el correo: si est\u00e1 vac\u00edo, se guarda NULL en la BD
            ps.setString(8, Validaciones.noEstaVacio(p.getCorreo()) ? p.getCorreo() : null); 
            ps.setInt(9, p.getIdEstablecimiento());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al registrar paciente (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Obtiene TODOS los pacientes PERO S\u00d3LO del establecimiento del usuario (LISTADO SEGURO).
     */
    public List<Paciente> listarPorEstablecimiento(int idEstablecimiento) {
        List<Paciente> lista = new ArrayList<>();
        String sql = "SELECT * FROM pacientes WHERE id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idEstablecimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearObjetoPaciente(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar pacientes (DAO): " + ex.getMessage());
        }
        return lista;
    }

    /**
     * Busca un paciente por DNI dentro de un establecimiento espec\u00edfico (B\u00daSQUEDA LOCAL SEGURA).
     */
    public Paciente buscarPorDniEnEstablecimiento(String dni, int idEstablecimiento) {
        String sql = "SELECT * FROM pacientes WHERE dni = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, dni);
            ps.setInt(2, idEstablecimiento);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearObjetoPaciente(rs);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar paciente por DNI local (DAO): " + ex.getMessage());
        }
        return null;
    }
    
    /**
     * Busca un paciente por DNI en CUALQUIER establecimiento de la red (B\u00daSQUEDA GLOBAL).
     */
    public Paciente buscarPorDniGlobal(String dni) {
        String sql = "SELECT * FROM pacientes WHERE dni = ?"; 
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, dni); 
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearObjetoPaciente(rs); 
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar paciente global (DAO): " + ex.getMessage());
        }
        return null; 
    }

    /**
     * Elimina un paciente (con filtro de seguridad).
     */
    public boolean eliminar(int id, int idEstablecimiento) { 
        String sql = "DELETE FROM pacientes WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ps.setInt(2, idEstablecimiento); 
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al eliminar paciente (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Actualiza un paciente (para incluir el correo).
     */
    public boolean actualizar(Paciente paciente, int idEstablecimiento) {
        // SQL CORREGIDO: A\u00f1adido 'correo' al UPDATE
        String sql = "UPDATE pacientes SET dni = ?, nombres = ?, apellidos = ?, fecha_nacimiento = ?, sexo = ?, telefono = ?, direccion = ?, correo = ? WHERE id = ? AND id_establecimiento = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, paciente.getDni());
            ps.setString(2, paciente.getNombres());
            ps.setString(3, paciente.getApellidos());
            ps.setDate(4, (java.sql.Date) paciente.getFechaNacimiento());
            ps.setString(5, paciente.getSexo());
            ps.setString(6, paciente.getTelefono());
            ps.setString(7, paciente.getDireccion());
            // Manejamos el correo
            ps.setString(8, Validaciones.noEstaVacio(paciente.getCorreo()) ? paciente.getCorreo() : null); 
            ps.setInt(9, paciente.getId());
            ps.setInt(10, idEstablecimiento); 
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al actualizar paciente (DAO): " + ex.getMessage());
            return false;
        }
    }
    
    // --- MÉTODOS AUXILIARES ---
    public boolean existeDniLocal(String dni, int idEstablecimiento) {
        return buscarPorDniEnEstablecimiento(dni, idEstablecimiento) != null;
    }
    
    public boolean existeDniGlobal(String dni) {
        return buscarPorDniGlobal(dni) != null;
    }
}