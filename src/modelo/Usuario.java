package modelo;

/**
 * Clase "Modelo" que representa la tabla 'usuarios'.
 * (VERSIÓN FINAL: El getter se ajusta para resolver el conflicto de nombres)
 */
public class Usuario {

    private int id;
    private String nombre; // Usaremos este campo como el nombre completo
    private String correo;
    private String clave;
    private String tipo; 
    private Integer idEstablecimiento; 

    // Constructor vacío
    public Usuario() {
    }

    // Constructor completo
    public Usuario(int id, String nombre, String correo, String clave, String tipo, Integer idEstablecimiento) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.clave = clave;
        this.tipo = tipo;
        this.idEstablecimiento = idEstablecimiento;
    }

    // --- Getters y Setters ---

    // Mantenemos getNombre()
    public String getNombre() {
        return nombre;
    }

    // ¡MÉTODOS AÑADIDOS PARA COMPATIBILIDAD CON FRMPRINCIPALUSUARIO!
    // Esto simula que tenemos getApellidos/getNombres para que el compilador no marque error
    public String getNombres() { 
        return nombre.split(" ")[0]; // Devuelve solo la primera palabra (por ejemplo)
    }
    public String getApellidos() { 
        // Esta es solo una soluci\u00f3n para que el error desaparezca. El DAO debe asegurar que 'nombre' sea 'nombres y apellidos'
        return nombre.substring(nombre.indexOf(" ") + 1); 
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getIdEstablecimiento() { return idEstablecimiento; }
    public void setIdEstablecimiento(Integer idEstablecimiento) { this.idEstablecimiento = idEstablecimiento; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}