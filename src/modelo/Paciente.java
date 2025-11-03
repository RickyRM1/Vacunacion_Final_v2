package modelo;

import java.sql.Date; 

/**
 * Modelo (Entidad) que representa la tabla 'pacientes'.
 *
 * (VERSIÓN FINAL: Incluye el campo 'correo' para recordatorios)
 */
public class Paciente {

    private int id;
    private String dni;
    private String nombres;
    private String apellidos;
    private Date fechaNacimiento; 
    private String sexo;
    private String telefono;
    private String direccion;
    
    // --- CAMPO AÑADIDO (para recordatorios por email) ---
    private String correo;
    
    private int idEstablecimiento;

    // Constructor vacío
    public Paciente() {
    }

    // Constructor para insertar (sin ID)
    public Paciente(String dni, String nombres, String apellidos, Date fechaNacimiento, String sexo, String telefono, String direccion, String correo, int idEstablecimiento) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.correo = correo; // <-- NUEVO CAMPO
        this.idEstablecimiento = idEstablecimiento;
    }

    // Constructor completo (para leer)
    public Paciente(int id, String dni, String nombres, String apellidos, Date fechaNacimiento, String sexo, String telefono, String direccion, String correo, int idEstablecimiento) {
        this.id = id;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.correo = correo; // <-- NUEVO CAMPO
        this.idEstablecimiento = idEstablecimiento;
    }

    // --- Getters y Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public Date getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(Date fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    
    // --- GETTER Y SETTER PARA EL CORREO ---
    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
    
    // --- GETTER Y SETTER DE ESTABLECIMIENTO ---
    public int getIdEstablecimiento() { return idEstablecimiento; }
    public void setIdEstablecimiento(int idEstablecimiento) { this.idEstablecimiento = idEstablecimiento; }
}