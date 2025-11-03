package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.DosisAplicada;
import util.Conexion;

/**
 * DAO para la entidad DosisAplicada.
 * Única clase que habla con la tabla 'dosis_aplicadas'.
 */
public class DosisAplicadaDAO {
public DosisAplicadaDAO() { // <--- AÑADE ESTO
    }
    /**
     * Registra una nueva dosis aplicada en la BD.
     * Maneja la lógica de establecimiento interno vs. externo.
     * @param dosis El objeto DosisAplicada con los datos.
     * @return true si se registró, false si no.
     */
    public boolean registrar(DosisAplicada dosis) {
        String sql = "INSERT INTO dosis_aplicadas (id_paciente, id_usuario, id_vacuna, id_establecimiento, fecha_aplicacion, numero_dosis, lugar_externo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, dosis.getIdPaciente());
            ps.setInt(2, dosis.getIdUsuario());
            ps.setInt(3, dosis.getIdVacuna());
            
            // --- Lógica para el establecimiento opcional ---
            if (dosis.getIdEstablecimiento() != null) {
                ps.setInt(4, dosis.getIdEstablecimiento());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER); // Se inserta un NULL
            }
            // ----------------------------------------------
            
            ps.setDate(5, dosis.getFechaAplicacion());
            ps.setInt(6, dosis.getNumeroDosis());
            ps.setString(7, dosis.getLugarExterno()); // Si es interno, este será null o vacío
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al registrar dosis (DAO): " + ex.getMessage());
            return false;
        }
    }

    /**
     * Lista TODAS las dosis aplicadas de un paciente específico.
     * @param idPaciente El ID del paciente a consultar.
     * @return Una lista de objetos DosisAplicada.
     */
    public List<DosisAplicada> listarPorPaciente(int idPaciente) {
        List<DosisAplicada> lista = new ArrayList<>();
        String sql = "SELECT * FROM dosis_aplicadas WHERE id_paciente = ? ORDER BY fecha_aplicacion DESC";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idPaciente);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DosisAplicada d = new DosisAplicada();
                    d.setId(rs.getInt("id"));
                    d.setIdPaciente(rs.getInt("id_paciente"));
                    d.setIdUsuario(rs.getInt("id_usuario"));
                    d.setIdVacuna(rs.getInt("id_vacuna"));
                    
                    // --- Leemos el Integer opcional de forma segura ---
                    d.setIdEstablecimiento(rs.getObject("id_establecimiento", Integer.class));
                    
                    d.setFechaAplicacion(rs.getDate("fecha_aplicacion"));
                    d.setNumeroDosis(rs.getInt("numero_dosis"));
                    d.setLugarExterno(rs.getString("lugar_externo"));
                    
                    lista.add(d);
                }
            }
            
        } catch (SQLException ex) {
            System.err.println("Error al listar dosis por paciente (DAO): " + ex.getMessage());
        }
        return lista;
    }
    
    /**
     * Elimina una dosis aplicada (por si se cometió un error).
     * @param idDosis El ID de la dosis a eliminar.
     * @return true si se eliminó, false si no.
     */
    public boolean eliminar(int idDosis) {
        String sql = "DELETE FROM dosis_aplicadas WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, idDosis);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al eliminar dosis (DAO): " + ex.getMessage());
            return false;
        }
    }
    
    // (Se podría añadir un método 'actualizar' si fuera necesario, 
    // pero usualmente los registros de dosis no se editan, se eliminan y crean de nuevo)
}