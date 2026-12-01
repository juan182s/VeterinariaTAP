package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Mascota;
import veterinaria.model.Sexo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link MascotaDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class MascotaDAOImpl implements MascotaDAO {

    /** Consulta base con los JOIN para traer tambien los nombres relacionados. */
    private static final String SELECT =
            "SELECT m.id_mascota, m.id_duenio, m.id_especie, m.nombre, m.raza, m.sexo, "
                    + "m.fecha_nacimiento, m.peso_kg, "
                    + "d.nombre AS duenio_nombre, e.nombre AS especie_nombre "
                    + "FROM mascota m "
                    + "JOIN duenio d ON d.id_duenio = m.id_duenio "
                    + "JOIN especie e ON e.id_especie = m.id_especie";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Mascota mapear(ResultSet rs) throws SQLException {
        Date fecha = rs.getDate("fecha_nacimiento");
        LocalDate fechaNacimiento = (fecha == null) ? null : fecha.toLocalDate();

        Mascota mascota = new Mascota(
                rs.getInt("id_mascota"),
                rs.getInt("id_duenio"),
                rs.getInt("id_especie"),
                rs.getString("nombre"),
                rs.getString("raza"),
                Sexo.valueOf(rs.getString("sexo")),
                fechaNacimiento,
                rs.getBigDecimal("peso_kg"));
        mascota.setDuenioNombre(rs.getString("duenio_nombre"));
        mascota.setEspecieNombre(rs.getString("especie_nombre"));
        return mascota;
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param mascota objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(Mascota mascota) throws SQLException {
        String sql = "INSERT INTO mascota (id_duenio, id_especie, nombre, raza, sexo, "
                + "fecha_nacimiento, peso_kg) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mascota.getIdDuenio());
            ps.setInt(2, mascota.getIdEspecie());
            ps.setString(3, mascota.getNombre());
            ps.setString(4, mascota.getRaza());
            ps.setString(5, mascota.getSexo().name());
            if (mascota.getFechaNacimiento() == null) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(mascota.getFechaNacimiento()));
            }
            if (mascota.getPesoKg() == null) {
                ps.setNull(7, Types.DECIMAL);
            } else {
                ps.setBigDecimal(7, mascota.getPesoKg());
            }
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    mascota.setIdMascota(claves.getInt(1));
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
    public Mascota buscarPorId(int id) throws SQLException {
        String sql = SELECT + " WHERE m.id_mascota = ?";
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
    public List<Mascota> listar() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = SELECT + " ORDER BY m.nombre";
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
     * Devuelve los registros que pertenecen a un dueno.
     *
     * @param idDuenio id del dueno
     * @return lista de registros del dueno
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Mascota> listarPorDuenio(int idDuenio) throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = SELECT + " WHERE m.id_duenio = ? ORDER BY m.nombre";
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
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param mascota objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(Mascota mascota) throws SQLException {
        String sql = "UPDATE mascota SET id_duenio = ?, id_especie = ?, nombre = ?, raza = ?, "
                + "sexo = ?, fecha_nacimiento = ?, peso_kg = ? WHERE id_mascota = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mascota.getIdDuenio());
            ps.setInt(2, mascota.getIdEspecie());
            ps.setString(3, mascota.getNombre());
            ps.setString(4, mascota.getRaza());
            ps.setString(5, mascota.getSexo().name());
            if (mascota.getFechaNacimiento() == null) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(mascota.getFechaNacimiento()));
            }
            if (mascota.getPesoKg() == null) {
                ps.setNull(7, Types.DECIMAL);
            } else {
                ps.setBigDecimal(7, mascota.getPesoKg());
            }
            ps.setInt(8, mascota.getIdMascota());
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
        String sql = "DELETE FROM mascota WHERE id_mascota = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
