package util;

/**
 * Clase de Utilidad (Herramienta) para centralizar todas las validaciones
 * de entrada de datos del proyecto.
 */
public class Validaciones {

    /**
     * Verifica si un texto contiene únicamente dígitos numéricos.
     */
    public static boolean esSoloNumeros(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        return texto.matches("^[0-9]+$");
    }
    
    /**
     * Verifica si un texto contiene únicamente letras y espacios.
     */
    public static boolean esSoloLetras(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        return texto.matches("^[a-zA-Z\\s]+$");
    }

    /**
     * Verifica si un texto tiene una longitud exacta.
     */
    public static boolean tieneLongitudExacta(String texto, int longitud) {
        if (texto == null) {
            return false;
        }
        return texto.length() == longitud;
    }

    /**
     * Verifica si un texto NO está vacío.
     */
    public static boolean noEstaVacio(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        return true;
    }

    /**
     * Verifica si un correo tiene un formato básico válido.
     */
    public static boolean esCorreoValido(String correo) {
        if (correo == null || correo.isEmpty()) {
            return false;
        }
        return correo.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    }
}