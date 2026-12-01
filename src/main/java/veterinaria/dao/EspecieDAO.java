package veterinaria.dao;

import veterinaria.model.Especie;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de especie.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface EspecieDAO {

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param especie objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void insertar(Especie especie) throws SQLException;

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Especie buscarPorId(int id) throws SQLException;

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Especie> listar() throws SQLException;

    /**
     * Devuelve las especies de una categoria.
     *
     * @param idCategoria id de la categoria
     * @return lista de especies
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Especie> listarPorCategoria(int idCategoria) throws SQLException;

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param especie objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean actualizar(Especie especie) throws SQLException;

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean eliminar(int id) throws SQLException;
}
