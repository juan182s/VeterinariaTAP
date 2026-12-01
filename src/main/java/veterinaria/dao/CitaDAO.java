package veterinaria.dao;

import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de cita.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface CitaDAO {

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param cita objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void insertar(Cita cita) throws SQLException;

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Cita buscarPorId(int id) throws SQLException;

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Cita> listar() throws SQLException;

    /**
     * Devuelve los registros de un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @return lista de registros del veterinario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Cita> listarPorVeterinario(int idVeterinario) throws SQLException;

    /**
     * Devuelve las citas de un dia.
     *
     * @param fecha fecha
     * @return lista de citas de ese dia
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Cita> listarPorFecha(LocalDate fecha) throws SQLException;

    /**
     * Citas entre dos fechas (inclusive). Si idVeterinario es null trae las
     * de todos los veterinarios; si no, solo las de ese veterinario.
     */
    /**
     * Todas las citas de las mascotas de un dueno (la mas reciente primero).
     *
     * @param idDuenio id del dueno
     * @return el resultado
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Cita> listarPorDuenio(int idDuenio) throws SQLException;

    /**
     * Devuelve las citas entre dos fechas. Si idVeterinario es null trae las de todos.
     *
     * @param desde fecha inicial (inclusive)
     * @param hasta fecha final (inclusive)
     * @param idVeterinario id del veterinario, o null para todos
     * @return lista de citas ordenadas por fecha y hora
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    List<Cita> listarPorRango(LocalDate desde, LocalDate hasta, Integer idVeterinario)
            throws SQLException;

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param cita objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean actualizar(Cita cita) throws SQLException;

    /**
     * Cambia solo el estado de una cita.
     *
     * @param idCita id de la cita
     * @param estado nuevo estado
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean cambiarEstado(int idCita, EstadoCita estado) throws SQLException;

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean eliminar(int id) throws SQLException;
}
