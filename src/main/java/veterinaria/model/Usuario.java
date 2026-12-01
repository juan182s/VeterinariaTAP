package veterinaria.model;

import java.time.LocalDateTime;

/**
 * Cuenta de acceso. Puede ser de un veterinario o de un dueno (ver {@link Rol}).
 * Si es de veterinario, idDuenio vale 0; si es de dueno, idVeterinario vale 0.
 */
public class Usuario {

    /** Id de la cuenta de usuario. */
    private int idUsuario;
    /** Tipo de cuenta. */
    private Rol rol = Rol.VETERINARIO;
    /** Id del veterinario. */
    private int idVeterinario;
    /** Id del dueno. */
    private int idDuenio;
    /** Nombre de usuario. */
    private String usuario;
    /** Hash SHA-256 de la contrasena. */
    private String passwordHash;
    /** True si la cuenta puede iniciar sesion. */
    private boolean activo;
    /** Fecha y hora del ultimo inicio de sesion. */
    private LocalDateTime ultimoAcceso;

    /** Campo de apoyo (no se guarda): nombre del veterinario o del dueno. */
    private String nombre;

    /**
     * Crea un objeto usuario vacio.
     */
    public Usuario() {
    }

    /**
     * Devuelve id usuario.
     *
     * @return id usuario
     */
    public int getIdUsuario() {
        return idUsuario;
    }

    /**
     * Asigna id usuario.
     *
     * @param idUsuario id de la cuenta de usuario
     */
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    /**
     * Devuelve rol.
     *
     * @return rol
     */
    public Rol getRol() {
        return rol;
    }

    /**
     * Asigna rol.
     *
     * @param rol tipo de cuenta
     */
    public void setRol(Rol rol) {
        this.rol = rol;
    }

    /**
     * Indica si la cuenta es de un dueno.
     *
     * @return true si el rol es DUENIO
     */
    public boolean esDuenio() {
        return rol == Rol.DUENIO;
    }

    /**
     * Devuelve id veterinario.
     *
     * @return id veterinario
     */
    public int getIdVeterinario() {
        return idVeterinario;
    }

    /**
     * Asigna id veterinario.
     *
     * @param idVeterinario id del veterinario
     */
    public void setIdVeterinario(int idVeterinario) {
        this.idVeterinario = idVeterinario;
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
     * Devuelve usuario.
     *
     * @return usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * Asigna usuario.
     *
     * @param usuario nombre de usuario
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * Devuelve password hash.
     *
     * @return password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Asigna password hash.
     *
     * @param passwordHash hash SHA-256 de la contrasena
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Indica si activo.
     *
     * @return true si activo
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Asigna activo.
     *
     * @param activo true si la cuenta puede iniciar sesion
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Devuelve ultimo acceso.
     *
     * @return ultimo acceso
     */
    public LocalDateTime getUltimoAcceso() {
        return ultimoAcceso;
    }

    /**
     * Asigna ultimo acceso.
     *
     * @param ultimoAcceso fecha y hora del ultimo inicio de sesion
     */
    public void setUltimoAcceso(LocalDateTime ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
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
     * Se conserva para no cambiar el codigo que ya lo usaba.
     *
     * @return el resultado
     */
    public String getVeterinarioNombre() {
        return nombre;
    }

    /**
     * Asigna veterinario nombre.
     *
     * @param nombre nombre
     */
    public void setVeterinarioNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return usuario + " - " + nombre;
    }
}
