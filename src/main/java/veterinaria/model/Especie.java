package veterinaria.model;

/**
 * Modelo (MVC) de la tabla especie: especie concreta (Perro, Ajolote...).
 */
public class Especie {

    /** Id de la especie. */
    private int idEspecie;
    /** Id de la categoria. */
    private int idCategoria;
    /** Nombre. */
    private String nombre;
    /** Nombre cientifico. */
    private String nombreCientifico;
    /** Esperanza de vida. */
    private String esperanzaVida;
    /** Descripcion. */
    private String descripcion;

    /** Campo de apoyo para mostrar el nombre de la categoria en la tabla (no se guarda). */
    private String categoriaNombre;

    /**
     * Crea un objeto especie vacio.
     */
    public Especie() {
    }

    /**
     * Crea un objeto especie con sus datos.
     *
     * @param idCategoria id de la categoria
     * @param nombre nombre
     * @param nombreCientifico nombre cientifico
     * @param esperanzaVida esperanza de vida
     * @param descripcion descripcion
     */
    public Especie(int idCategoria, String nombre, String nombreCientifico,
                   String esperanzaVida, String descripcion) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.nombreCientifico = nombreCientifico;
        this.esperanzaVida = esperanzaVida;
        this.descripcion = descripcion;
    }

    /**
     * Crea un objeto especie con sus datos.
     *
     * @param idEspecie id de la especie
     * @param idCategoria id de la categoria
     * @param nombre nombre
     * @param nombreCientifico nombre cientifico
     * @param esperanzaVida esperanza de vida
     * @param descripcion descripcion
     */
    public Especie(int idEspecie, int idCategoria, String nombre, String nombreCientifico,
                   String esperanzaVida, String descripcion) {
        this.idEspecie = idEspecie;
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.nombreCientifico = nombreCientifico;
        this.esperanzaVida = esperanzaVida;
        this.descripcion = descripcion;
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
     * Devuelve id categoria.
     *
     * @return id categoria
     */
    public int getIdCategoria() {
        return idCategoria;
    }

    /**
     * Asigna id categoria.
     *
     * @param idCategoria id de la categoria
     */
    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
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
     * Devuelve nombre cientifico.
     *
     * @return nombre cientifico
     */
    public String getNombreCientifico() {
        return nombreCientifico;
    }

    /**
     * Asigna nombre cientifico.
     *
     * @param nombreCientifico nombre cientifico
     */
    public void setNombreCientifico(String nombreCientifico) {
        this.nombreCientifico = nombreCientifico;
    }

    /**
     * Devuelve esperanza vida.
     *
     * @return esperanza vida
     */
    public String getEsperanzaVida() {
        return esperanzaVida;
    }

    /**
     * Asigna esperanza vida.
     *
     * @param esperanzaVida esperanza de vida
     */
    public void setEsperanzaVida(String esperanzaVida) {
        this.esperanzaVida = esperanzaVida;
    }

    /**
     * Devuelve descripcion.
     *
     * @return descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Asigna descripcion.
     *
     * @param descripcion descripcion
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Devuelve categoria nombre.
     *
     * @return categoria nombre
     */
    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    /**
     * Asigna categoria nombre.
     *
     * @param categoriaNombre nombre de la categoria
     */
    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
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
