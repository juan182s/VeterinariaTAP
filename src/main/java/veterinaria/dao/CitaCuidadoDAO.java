package veterinaria.dao;

import java.sql.SQLException;

/**
 * Patron DAO: operaciones de acceso a datos de cita cuidado.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface CitaCuidadoDAO {
    /**
     * Guarda (o reemplaza si ya existian) los cuidados que se envian al dueno en una cita.
     *
     * @param idCita id de la cita
     * @param recomendaciones cuidados y seguimiento para el dueno
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void guardar(int idCita, String recomendaciones) throws SQLException;
    /**
     * Devuelve los cuidados enviados al dueno en una cita.
     *
     * @param idCita id de la cita
     * @return el texto guardado, o texto vacio si no hay
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    String buscarPorCita(int idCita) throws SQLException;
}
