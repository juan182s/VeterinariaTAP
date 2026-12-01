package veterinaria.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo (MVC) de la tabla mascota.
 */
public class Mascota {

    /** Id de la mascota. */
    private int idMascota;
    /** Id del dueno. */
    private int idDuenio;
    /** Id de la especie. */
    private int idEspecie;
    /** Nombre. */
    private String nombre;
    /** Raza. */
    private String raza;
    /** Sexo. */
    private Sexo sexo;
    /** Fecha de nacimiento. */
    private LocalDate fechaNacimiento;
    /** Peso en kilogramos. */
    private BigDecimal pesoKg;

    /** Campos de apoyo para mostrar nombres en la tabla (no se guardan). */
    private String duenioNombre;
    /** Nombre de la especie. */
    private String especieNombre;

    /**
     * Crea un objeto mascota vacio.
     */
    public Mascota() {
    }

    /**
     * Crea un objeto mascota con sus datos.
     *
     * @param idDuenio id del dueno
     * @param idEspecie id de la especie
     * @param nombre nombre
     * @param raza raza
     * @param sexo sexo
     * @param fechaNacimiento fecha de nacimiento
     * @param pesoKg peso en kilogramos
     */
    public Mascota(int idDuenio, int idEspecie, String nombre, String raza, Sexo sexo,
                   LocalDate fechaNacimiento, BigDecimal pesoKg) {
        this.idDuenio = idDuenio;
        this.idEspecie = idEspecie;
        this.nombre = nombre;
        this.raza = raza;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.pesoKg = pesoKg;
    }

    /**
     * Crea un objeto mascota con sus datos.
     *
     * @param idMascota id de la mascota
     * @param idDuenio id del dueno
     * @param idEspecie id de la especie
     * @param nombre nombre
     * @param raza raza
     * @param sexo sexo
     * @param fechaNacimiento fecha de nacimiento
     * @param pesoKg peso en kilogramos
     */
    public Mascota(int idMascota, int idDuenio, int idEspecie, String nombre, String raza,
                   Sexo sexo, LocalDate fechaNacimiento, BigDecimal pesoKg) {
        this.idMascota = idMascota;
        this.idDuenio = idDuenio;
        this.idEspecie = idEspecie;
        this.nombre = nombre;
        this.raza = raza;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.pesoKg = pesoKg;
    }

    /**
     * Devuelve id mascota.
     *
     * @return id mascota
     */
    public int getIdMascota() {
        return idMascota;
    }

    /**
     * Asigna id mascota.
     *
     * @param idMascota id de la mascota
     */
    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    /**
     * Devuelve id dueno.
     *
     * @return id dueno
     */
    public int getIdDuenio() {
        return idDuenio;
    }

    /**
     * Asigna id dueno.
     *
     * @param idDuenio id del dueno
     */
    public void setIdDuenio(int idDuenio) {
        this.idDuenio = idDuenio;
    }

    /**
     * Devuelve id especie.
     *
     * @return id especie
     */
    public int getIdEspecie() {
        return idEspecie;
    }

    /**
     * Asigna id especie.
     *
     * @param idEspecie id de la especie
     */
    public void setIdEspecie(int idEspecie) {
        this.idEspecie = idEspecie;
    }

    /**
     * Devuelve nombre.
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Asigna nombre.
     *
     * @param nombre nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve raza.
     *
     * @return raza
     */
    public String getRaza() {
        return raza;
    }

    /**
     * Asigna raza.
     *
     * @param raza raza
     */
    public void setRaza(String raza) {
        this.raza = raza;
    }

    /**
     * Devuelve sexo.
     *
     * @return sexo
     */
    public Sexo getSexo() {
        return sexo;
    }

    /**
     * Asigna sexo.
     *
     * @param sexo sexo
     */
    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    /**
     * Devuelve fecha nacimiento.
     *
     * @return fecha nacimiento
     */
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    /**
     * Asigna fecha nacimiento.
     *
     * @param fechaNacimiento fecha de nacimiento
     */
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    /**
     * Devuelve peso kg.
     *
     * @return peso kg
     */
    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    /**
     * Asigna peso kg.
     *
     * @param pesoKg peso en kilogramos
     */
    public void setPesoKg(BigDecimal pesoKg) {
        this.pesoKg = pesoKg;
    }

    /**
     * Devuelve dueno nombre.
     *
     * @return dueno nombre
     */
    public String getDuenioNombre() {
        return duenioNombre;
    }

    /**
     * Asigna dueno nombre.
     *
     * @param duenioNombre nombre del dueno
     */
    public void setDuenioNombre(String duenioNombre) {
        this.duenioNombre = duenioNombre;
    }

    /**
     * Devuelve especie nombre.
     *
     * @return especie nombre
     */
    public String getEspecieNombre() {
        return especieNombre;
    }

    /**
     * Asigna especie nombre.
     *
     * @param especieNombre nombre de la especie
     */
    public void setEspecieNombre(String especieNombre) {
        this.especieNombre = especieNombre;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return nombre + (especieNombre == null ? "" : " (" + especieNombre + ")");
    }
}
