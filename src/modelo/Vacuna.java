package modelo;

/**
 * Modelo (Entidad) que representa la tabla 'vacunas'.
 * (VERSIÓN FINAL: Incluye aislamiento por establecimiento y días para recordatorios)
 */
public class Vacuna {

    private int id;
    private String nombre;
    private String descripcion;
    private int dosisRequeridas; 
    private int diasEntreDosis; 
    
    // --- CAMPO DE AISLAMIENTO ---
    private int idEstablecimiento; 

    // Constructor vacío
    public Vacuna() {
    }

    // Constructor completo para inserción/lectura
    public Vacuna(int id, String nombre, String descripcion, int dosisRequeridas, int diasEntreDosis, int idEstablecimiento) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.dosisRequeridas = dosisRequeridas;
        this.diasEntreDosis = diasEntreDosis;
        this.idEstablecimiento = idEstablecimiento;
    }

    // --- Getters y Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getDosisRequeridas() { return dosisRequeridas; }
    public void setDosisRequeridas(int dosisRequeridas) { this.dosisRequeridas = dosisRequeridas; }
    public int getDiasEntreDosis() { return diasEntreDosis; }
    public void setDiasEntreDosis(int diasEntreDosis) { this.diasEntreDosis = diasEntreDosis; }
    
    // --- GETTER Y SETTER DE AISLAMIENTO ---
    public int getIdEstablecimiento() {
        return idEstablecimiento;
    }

    public void setIdEstablecimiento(int idEstablecimiento) {
        this.idEstablecimiento = idEstablecimiento;
    }
    
    @Override
    public String toString() {
        return this.nombre;
    }
}