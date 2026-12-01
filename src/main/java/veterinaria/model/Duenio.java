package veterinaria.model;

/**
 * Modelo (MVC) de la tabla duenio: dueno de una o varias mascotas.
 */
public class Duenio {

    /** Id del dueno. */
    private int idDuenio;
    /** Nombre. */
    private String nombre;
    /** Telefono. */
    private String telefono;
    /** Correo electronico. */
    private String correo;
    /** Direccion. */
    private String direccion;
    /** Id de la zona. */
    private int idZona;

    /** Campo de apoyo para mostrar el nombre de la zona en la tabla (no se guarda). */
    private String zonaNombre;

    /**
     * Crea un objeto dueno vacio.
     */
    public Duenio() {
    }

    /**
     * Crea un objeto dueno con sus datos.
     *
     * @param nombre nombre
     * @param telefono telefono
     * @param correo correo electronico
     * @param direccion direccion
     * @param idZona id de la zona
     */
    public Duenio(String nombre, String telefono, String correo, String direccion, int idZona) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.idZona = idZona;
    }

    /**
     * Crea un objeto dueno con sus datos.
     *
     * @param idDuenio id del dueno
     * @param nombre nombre
     * @param telefono telefono
     * @param correo correo electronico
     * @param direccion direccion
     * @param idZona id de la zona
     */
    public Duenio(int idDuenio, String nombre, String telefono, String correo,
                  String direccion, int idZona) {
        this.idDuenio = idDuenio;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.idZona = idZona;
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
     * Devuelve telefono.
     *
     * @return telefono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Asigna telefono.
     *
     * @param telefono telefono
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Devuelve correo.
     *
     * @return correo
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Asigna correo.
     *
     * @param correo correo electronico
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Devuelve direccion.
     *
     * @return direccion
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Asigna direccion.
     *
     * @param direccion direccion
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Devuelve id zona.
     *
     * @return id zona
     */
    public int getIdZona() {
        return idZona;
    }

    /**
     * Asigna id zona.
     *
     * @param idZona id de la zona
     */
    public void setIdZona(int idZona) {
        this.idZona = idZona;
    }

    /**
     * Devuelve zona nombre.
     *
     * @return zona nombre
     */
    public String getZonaNombre() {
        return zonaNombre;
    }

    /**
     * Asigna zona nombre.
     *
     * @param zonaNombre nombre de la zona
     */
    public void setZonaNombre(String zonaNombre) {
        this.zonaNombre = zonaNombre;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return nombre;
    }
}
