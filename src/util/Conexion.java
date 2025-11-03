package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

   
    private static final String URL = "jdbc:mysql://localhost:3306/vacunacion_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = ""; 
    

    public static Connection getConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver de MySQL: " + e.getMessage());
            throw new SQLException("Driver de MySQL no encontrado", e);
        }
        
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}