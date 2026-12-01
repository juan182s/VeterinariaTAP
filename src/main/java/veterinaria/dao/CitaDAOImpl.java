package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link CitaDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class CitaDAOImpl implements CitaDAO {

    /** Consulta base con los JOIN para traer tambien los nombres relacionados. */
    private static final String SELECT =
            "SELECT c.id_cita, c.id_mascota, c.id_veterinario, c.fecha, c.hora, c.motivo, c.estado, "
                    + "m.nombre AS mascota_nombre, v.nombre AS veterinario_nombre "
                    + "FROM cita c "
                    + "JOIN mascota m ON m.id_mascota = c.id_mascota "
                    + "JOIN veterinario v ON v.id_veterinario = c.id_veterinario";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Cita mapear(ResultSet rs) throws SQLException {
        Date fecha = rs.getDate("fecha");
        LocalDate dia = (fecha == null) ? null : fecha.toLocalDate();
        Time hora = rs.getTime("hora");
        LocalTime horaCita = (hora == null) ? null : hora.toLocalTime();

        Cita cita = new Cita(
                rs.getInt("id_cita"),
                rs.getInt("id_mascota"),
                rs.getInt("id_veterinario"),
                dia,
                horaCita,
                rs.getString("motivo"),
                EstadoCita.valueOf(rs.getString("estado")));
        cita.setMascotaNombre(rs.getString("mascota_nombre"));
        cita.setVeterinarioNombre(rs.getString("veterinario_nombre"));
        return cita;
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param cita objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(Cita cita) throws SQLException {
        String sql = "INSERT INTO cita (id_mascota, id_veterinario, fecha, hora, motivo, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cita.getIdMascota());
            ps.setInt(2, cita.getIdVeterinario());
            ps.setDate(3, Date.valueOf(cita.getFecha()));
            ps.setTime(4, Time.valueOf(cita.getHora()));
            ps.setString(5, cita.getMotivo());
            ps.setString(6, cita.getEstado().name());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cita.setIdCita(claves.getInt(1));
                }
            }
        }
    }

    /**
     * Busca un registro por su id.
     *
     * @param id id del registro
     * @return el registro encontrado, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public Cita buscarPorId(int id) throws SQLException {
        String sql = SELECT + " WHERE c.id_cita = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Devuelve todos los registros.
     *
     * @return lista de registros (vacia si no hay)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Cita> listar() throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = SELECT + " ORDER BY c.fecha DESC, c.hora";
        try (Connection con = Conexion.getInstancia().conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Devuelve los registros de un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @return lista de registros del veterinario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Cita> listarPorVeterinario(int idVeterinario) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = SELECT + " WHERE c.id_veterinario = ? ORDER BY c.fecha DESC, c.hora";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Devuelve las citas de un dia.
     *
     * @param fecha fecha
     * @return lista de citas de ese dia
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Cita> listarPorFecha(LocalDate fecha) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = SELECT + " WHERE c.fecha = ? ORDER BY c.hora";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Devuelve los registros que pertenecen a un dueno.
     *
     * @param idDuenio id del dueno
     * @return lista de registros del dueno
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Cita> listarPorDuenio(int idDuenio) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = SELECT + " WHERE m.id_duenio = ? ORDER BY c.fecha DESC, c.hora DESC";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDuenio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Devuelve las citas entre dos fechas. Si idVeterinario es null trae las de todos.
     *
     * @param desde fecha inicial (inclusive)
     * @param hasta fecha final (inclusive)
     * @param idVeterinario id del veterinario, o null para todos
     * @return lista de citas ordenadas por fecha y hora
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Cita> listarPorRango(LocalDate desde, LocalDate hasta, Integer idVeterinario)
            throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = SELECT + " WHERE c.fecha BETWEEN ? AND ?"
                + (idVeterinario == null ? "" : " AND c.id_veterinario = ?")
                + " ORDER BY c.fecha, c.hora";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            if (idVeterinario != null) {
                ps.setInt(3, idVeterinario);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param cita objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(Cita cita) throws SQLException {
        String sql = "UPDATE cita SET id_mascota = ?, id_veterinario = ?, fecha = ?, hora = ?, "
                + "motivo = ?, estado = ? WHERE id_cita = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cita.getIdMascota());
            ps.setInt(2, cita.getIdVeterinario());
            ps.setDate(3, Date.valueOf(cita.getFecha()));
            ps.setTime(4, Time.valueOf(cita.getHora()));
            ps.setString(5, cita.getMotivo());
            ps.setString(6, cita.getEstado().name());
            ps.setInt(7, cita.getIdCita());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cambia solo el estado de una cita.
     *
     * @param idCita id de la cita
     * @param estado nuevo estado
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean cambiarEstado(int idCita, EstadoCita estado) throws SQLException {
        String sql = "UPDATE cita SET estado = ? WHERE id_cita = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            ps.setInt(2, idCita);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un registro por su id.
     *
     * @param id id del registro
     * @return true si se elimino
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM cita WHERE id_cita = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
