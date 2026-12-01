package veterinaria.dao;

import veterinaria.model.Mascota;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de mascota.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface MascotaDAO {

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param mascota objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void insertar(Mascota mascota) throws SQLException;

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Mascota buscarPorId(int id) throws SQLException;

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Mascota> listar() throws SQLException;

    /**
     * Devuelve los registros que pertenecen a un dueno.
     *
     * @param idDuenio id del dueno
     * @return lista de registros del dueno
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Mascota> listarPorDuenio(int idDuenio) throws SQLException;

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param mascota objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean actualizar(Mascota mascota) throws SQLException;

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean eliminar(int id) throws SQLException;
}
