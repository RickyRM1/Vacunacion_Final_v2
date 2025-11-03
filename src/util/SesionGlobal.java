package util;

import modelo.Usuario; // <-- Importante

/**
 * Clase estática para manejar la sesión del usuario.
 * (VERSIÓN CORREGIDA: Guarda el objeto Usuario completo)
 */
public class SesionGlobal {

    private static Usuario usuarioLogueado; // <-- Guarda el objeto entero

    /**
     * Guarda el usuario que ha iniciado sesión.
     * @param usuario El objeto Usuario (traído desde el DAO).
     */
    public static void setUsuario(Usuario usuario) {
        usuarioLogueado = usuario;
    }

    /**
     * Obtiene el usuario que está actualmente en sesión.
     * ESTE ES EL MÉTODO QUE TE FALTABA.
     * @return El objeto Usuario, o null si nadie ha iniciado sesión.
     */
    public static Usuario getUsuario() {
        return usuarioLogueado;
    }

    /**
     * Cierra la sesión, borrando al usuario guardado.
     */
    public static void cerrarSesion() {
        usuarioLogueado = null;
    }
}