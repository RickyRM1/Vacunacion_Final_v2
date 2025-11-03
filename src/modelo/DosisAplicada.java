package modelo;

import java.sql.Date;

/**
 * Modelo (Entidad) que representa la tabla 'dosis_aplicadas'.
 * Es el corazón del sistema.
 */
public class DosisAplicada {

    private int id;
    private int idPaciente;
    private int idUsuario;      // El ID del enfermero/doctor que la registró
    private int idVacuna;
    private Integer idEstablecimiento; // ¡IMPORTANTE! Usamos Integer (objeto) para que pueda ser NULL
    private Date fechaAplicacion;
    private int numeroDosis;      // 1ra, 2da, 3ra dosis
    private String lugarExterno;  // Aquí va el nombre del lugar, si idEstablecimiento es NULL

    // Constructor vacío
    public DosisAplicada() {
    }

    // --- Getters y Setters ---
    // (Generados automáticamente en NetBeans)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdVacuna() {
        return idVacuna;
    }

    public void setIdVacuna(int idVacuna) {
        this.idVacuna = idVacuna;
    }

    public Integer getIdEstablecimiento() {
        return idEstablecimiento;
    }

    public void setIdEstablecimiento(Integer idEstablecimiento) {
        this.idEstablecimiento = idEstablecimiento;
    }

    public Date getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(Date fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public int getNumeroDosis() {
        return numeroDosis;
    }

    public void setNumeroDosis(int numeroDosis) {
        this.numeroDosis = numeroDosis;
    }

    public String getLugarExterno() {
        return lugarExterno;
    }

    public void setLugarExterno(String lugarExterno) {
        this.lugarExterno = lugarExterno;
    }
}