package veterinaria.model;

/**
 * Modelo (MVC) de la tabla veterinario.
 */
public class Veterinario {

    /** Id del veterinario. */
    private int idVeterinario;
    /** Nombre. */
    private String nombre;
    /** Cedula profesional. */
    private String cedula;
    /** Telefono. */
    private String telefono;
    /** Correo electronico. */
    private String correo;
    /** Id de la zona. */
    private int idZona;
    /** True si atiende especies exoticas. */
    private boolean atiendeExoticos;

    /** Campos de apoyo para mostrar en la tabla (no se guardan). */
    private String zonaNombre;
    /** Categorias nombres. */
    private String categoriasNombres;

    /**
     * Crea un objeto veterinario vacio.
     */
    public Veterinario() {
    }

    /**
     * Crea un objeto veterinario con sus datos.
     *
     * @param nombre nombre
     * @param cedula cedula profesional
     * @param telefono telefono
     * @param correo correo electronico
     * @param idZona id de la zona
     * @param atiendeExoticos true si atiende especies exoticas
     */
    public Veterinario(String nombre, String cedula, String telefono, String correo,
                       int idZona, boolean atiendeExoticos) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.correo = correo;
        this.idZona = idZona;
        this.atiendeExoticos = atiendeExoticos;
    }

    /**
     * Crea un objeto veterinario con sus datos.
     *
     * @param idVeterinario id del veterinario
     * @param nombre nombre
     * @param cedula cedula profesional
     * @param telefono telefono
     * @param correo correo electronico
     * @param idZona id de la zona
     * @param atiendeExoticos true si atiende especies exoticas
     */
    public Veterinario(int idVeterinario, String nombre, String cedula, String telefono,
                       String correo, int idZona, boolean atiendeExoticos) {
        this.idVeterinario = idVeterinario;
        this.nombre = nombre;
        this.cedula = cedula;
        this.telefono = telefono;
        this.correo = correo;
        this.idZona = idZona;
        this.atiendeExoticos = atiendeExoticos;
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
     * Devuelve cedula.
     *
     * @return cedula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Asigna cedula.
     *
     * @param cedula cedula profesional
     */
    public void setCedula(String cedula) {
        this.cedula = cedula;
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
     * Indica si atiende exoticos.
     *
     * @return true si atiende exoticos
     */
    public boolean isAtiendeExoticos() {
        return atiendeExoticos;
    }

    /**
     * Asigna atiende exoticos.
     *
     * @param atiendeExoticos true si atiende especies exoticas
     */
    public void setAtiendeExoticos(boolean atiendeExoticos) {
        this.atiendeExoticos = atiendeExoticos;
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
     * Devuelve categorias nombres.
     *
     * @return categorias nombres
     */
    public String getCategoriasNombres() {
        return categoriasNombres;
    }

    /**
     * Asigna categorias nombres.
     *
     * @param categoriasNombres categorias nombres
     */
    public void setCategoriasNombres(String categoriasNombres) {
        this.categoriasNombres = categoriasNombres;
    }

    /**
     * Texto que se muestra en combos y listas.
     *
     * @return texto para mostrar
     */
    @Override
    public String toString() {
        return nombre + " (" + cedula + ")";
    }
}
