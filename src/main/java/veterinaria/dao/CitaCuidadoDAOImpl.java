package veterinaria.dao;

import veterinaria.config.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Guarda las recomendaciones que el veterinario comparte con el dueño para una cita. */
public class CitaCuidadoDAOImpl implements CitaCuidadoDAO {
    /**
     * Guarda (o reemplaza si ya existian) los cuidados que se envian al dueno en una cita.
     *
     * @param idCita id de la cita
     * @param recomendaciones cuidados y seguimiento para el dueno
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void guardar(int idCita, String recomendaciones) throws SQLException {
        String sql = "INSERT INTO cita_cuidado (id_cita, recomendaciones) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE recomendaciones = VALUES(recomendaciones), fecha_actualizacion = CURRENT_TIMESTAMP";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setString(2, recomendaciones);
            ps.executeUpdate();
        }
    }

    /**
     * Devuelve los cuidados enviados al dueno en una cita.
     *
     * @param idCita id de la cita
     * @return el texto guardado, o texto vacio si no hay
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public String buscarPorCita(int idCita) throws SQLException {
        String sql = "SELECT recomendaciones FROM cita_cuidado WHERE id_cita = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("recomendaciones") : "";
            }
        }
    }
}
