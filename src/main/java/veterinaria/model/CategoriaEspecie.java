package veterinaria.model;

/**
 * Modelo (MVC) de la tabla categoria_especie: grupo de especies (Perros, Reptiles...).
 */
public class CategoriaEspecie {

    /** Id de la categoria. */
    private int idCategoria;
    /** Nombre. */
    private String nombre;
    /** Tipo. */
    private TipoCategoria tipo;

    /**
     * Crea un objeto categoria especie vacio.
     */
    public CategoriaEspecie() {
    }

    /**
     * Crea un objeto categoria especie con sus datos.
     *
     * @param nombre nombre
     * @param tipo tipo
     */
    public CategoriaEspecie(String nombre, TipoCategoria tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    /**
     * Crea un objeto categoria especie con sus datos.
     *
     * @param idCategoria id de la categoria
     * @param nombre nombre
     * @param tipo tipo
     */
    public CategoriaEspecie(int idCategoria, String nombre, TipoCategoria tipo) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.tipo = tipo;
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
     * Devuelve tipo.
     *
     * @return tipo
     */
    public TipoCategoria getTipo() {
        return tipo;
    }

    /**
     * Asigna tipo.
     *
     * @param tipo tipo
     */
    public void setTipo(TipoCategoria tipo) {
        this.tipo = tipo;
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
