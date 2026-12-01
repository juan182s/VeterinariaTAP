package veterinaria.dao;

import veterinaria.model.CategoriaEspecie;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de categoria especie.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface CategoriaEspecieDAO {

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param categoria objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void insertar(CategoriaEspecie categoria) throws SQLException;

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    CategoriaEspecie buscarPorId(int id) throws SQLException;

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<CategoriaEspecie> listar() throws SQLException;

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param categoria objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean actualizar(CategoriaEspecie categoria) throws SQLException;

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean eliminar(int id) throws SQLException;
}
