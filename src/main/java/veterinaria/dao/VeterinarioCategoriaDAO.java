package veterinaria.dao;

import veterinaria.model.CategoriaEspecie;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de veterinario categoria.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface VeterinarioCategoriaDAO {

    /**
     * Asigna una categoria a un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @param idCategoria id de la categoria
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void asignar(int idVeterinario, int idCategoria) throws SQLException;

    /**
     * Quita una categoria a un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @param idCategoria id de la categoria
     * @return true si se quito
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean desasignar(int idVeterinario, int idCategoria) throws SQLException;

    /**
     * Devuelve los registros de un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @return lista de registros del veterinario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<CategoriaEspecie> listarPorVeterinario(int idVeterinario) throws SQLException;

    /**
     * Borra las asignaciones actuales y guarda la lista indicada en una sola transaccion.
     *
     * @param idVeterinario id del veterinario
     * @param idsCategorias ids de las categorias que atiende
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void reemplazar(int idVeterinario, List<Integer> idsCategorias) throws SQLException;
}
