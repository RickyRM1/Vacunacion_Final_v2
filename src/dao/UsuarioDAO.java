package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Usuario;
import util.Conexion;

/**
 * DAO (Data Access Object) para la entidad Usuario.
 * Única clase que habla con la tabla 'usuarios' de la BD.
 *
 * (VERSIÓN CORREGIDA: Maneja el campo id_establecimiento)
 */
public class UsuarioDAO {

    /**
     * Valida las credenciales de un usuario.
     * Si son correctas, devuelve el objeto Usuario COMPLETO,
     * incluyendo el id_establecimiento al que pertenece.
     *
     * @return Un objeto Usuario si las credenciales son correctas, null si no.
     */
    public Usuario login(String correo, String clave, String tipo) {
        // SQL CORREGIDO: ahora también selecciona 'id_establecimiento'
        String sql = "SELECT id, nombre, correo, tipo, id_establecimiento FROM usuarios " +
                     "WHERE correo = ? AND clave = ? AND tipo = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, clave); // IMPORTANTE: En un proyecto real, ¡guarda las claves encriptadas (hash)!
            ps.setString(3, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Usuario encontrado. Creamos el objeto.
                    Usuario usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setNombre(rs.getString("nombre"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setTipo(rs.getString("tipo"));
                    
                    // --- LÓGICA CORREGIDA ---
                    // Obtenemos el id_establecimiento.
                    // Usamos getObject() porque puede ser NULL (para el Admin).
                    usuario.setIdEstablecimiento(rs.getObject("id_establecimiento", Integer.class)); 
                    
                    return usuario;
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error en el login (DAO): " + ex.getMessage());
        }
        return null; // Si no se encontró o hubo error
    }

    /**
     * Registra un nuevo usuario en la BD.
     * Usado por el Admin para crear nuevas cuentas.
     *
     * @param usuario El objeto Usuario con los datos a insertar.
     * @return true si se registró correctamente, false si hubo error.
     */
    public boolean registrar(Usuario usuario) {
        // SQL CORREGIDO: ahora también inserta 'id_establecimiento'
        String sql = "INSERT INTO usuarios (nombre, correo, clave, tipo, id_establecimiento) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getClave());
            ps.setString(4, usuario.getTipo());

            // --- LÓGICA CORREGIDA ---
            // Manejamos el caso de que el 'id_establecimiento' sea NULL
            if (usuario.getIdEstablecimiento() != null) {
                ps.setInt(5, usuario.getIdEstablecimiento());
            } else {
                ps.setNull(5, Types.INTEGER); // Esto es para el Admin
            }
            
            return ps.executeUpdate() > 0; // Retorna true si se insertó 1 o más filas
            
        } catch (SQLException ex) {
            System.err.println("Error al registrar usuario (DAO): " + ex.getMessage());
            return false;
        }
    }
    
    /**
     * Obtiene todos los usuarios de la BD.
     * Usado por el Admin en su panel de "Gestionar Usuarios".
     *
     * @return Una lista de objetos Usuario.
     */
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        // SQL CORREGIDO: también trae 'id_establecimiento'
        String sql = "SELECT id, nombre, correo, tipo, id_establecimiento FROM usuarios"; // No traemos la clave
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setTipo(rs.getString("tipo"));
                u.setIdEstablecimiento(rs.getObject("id_establecimiento", Integer.class));
                lista.add(u);
            }
            
        } catch (SQLException ex) {
            System.err.println("Error al listar usuarios (DAO): " + ex.getMessage());
        }
        return lista;
    }
    
    /**
     * Actualiza un usuario en la BD.
     * Usado por el Admin.
     *
     * @param usuario El objeto Usuario con los datos a actualizar.
     * @return true si se actualizó, false si no.
     */
    public boolean actualizar(Usuario usuario) {
        // SQL CORREGIDO: ahora también actualiza 'id_establecimiento'
        String sql = "UPDATE usuarios SET nombre = ?, correo = ?, clave = ?, tipo = ?, id_establecimiento = ? WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getClave());
            ps.setString(4, usuario.getTipo());
            
            if (usuario.getIdEstablecimiento() != null) {
                ps.setInt(5, usuario.getIdEstablecimiento());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            
            ps.setInt(6, usuario.getId());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al actualizar usuario (DAO): " + ex.getMessage());
            return false;
        }
    }
    
    /**
     * Elimina un usuario de la BD usando su ID.
     * (Esta función no cambia)
     *
     * @param id El ID del usuario a eliminar.
     * @return true si se eliminó, false si no.
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        
        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException ex) {
            System.err.println("Error al eliminar usuario (DAO): " + ex.getMessage());
            return false;
        }
    }
}