package veterinaria.dao;

import veterinaria.model.Veterinario;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de veterinario.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface VeterinarioDAO {

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param veterinario objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void insertar(Veterinario veterinario) throws SQLException;

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Veterinario buscarPorId(int id) throws SQLException;

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Veterinario> listar() throws SQLException;

    /**
     * Devuelve los veterinarios de una zona.
     *
     * @param idZona id de la zona
     * @return lista de veterinarios
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Veterinario> listarPorZona(int idZona) throws SQLException;

    /**
     * Devuelve los veterinarios que atienden especies exoticas.
     *
     * @return lista de veterinarios
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Veterinario> listarExoticos() throws SQLException;

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param veterinario objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean actualizar(Veterinario veterinario) throws SQLException;

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean eliminar(int id) throws SQLException;
}
