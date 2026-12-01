package veterinaria.model;

/**
 * Modelo (MVC) de la tabla zona: colonia, ciudad y estado.
 */
public class Zona {

    /** Id de la zona. */
    private int idZona;
    /** Nombre. */
    private String nombre;
    /** Ciudad. */
    private String ciudad;
    /** Funcion para mostrar mensajes en la barra de estado. */
    private String estado;

    /**
     * Crea un objeto zona vacio.
     */
    public Zona() {
    }

    /**
     * Crea un objeto zona con sus datos.
     *
     * @param nombre nombre
     * @param ciudad ciudad
     * @param estado estado de la cita
     */
    public Zona(String nombre, String ciudad, String estado) {
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.estado = estado;
    }

    /**
     * Crea un objeto zona con sus datos.
     *
     * @param idZona id de la zona
     * @param nombre nombre
     * @param ciudad ciudad
     * @param estado estado de la cita
     */
    public Zona(int idZona, String nombre, String ciudad, String estado) {
        this.idZona = idZona;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.estado = estado;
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
     * Devuelve ciudad.
     *
     * @return ciudad
     */
    public String getCiudad() {
        return ciudad;
    }

    /**
     * Asigna ciudad.
     *
     * @param ciudad ciudad
     */
    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    /**
     * Devuelve estado.
     *
     * @return estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     *
     * @param estado estado de la cita
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return nombre + " (" + ciudad + ")";
    }
}
