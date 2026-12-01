package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Duenio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link DuenioDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class DuenioDAOImpl implements DuenioDAO {

    /** Consulta base con los JOIN para traer tambien los nombres relacionados. */
    private static final String SELECT =
            "SELECT d.id_duenio, d.nombre, d.telefono, d.correo, d.direccion, d.id_zona, "
                    + "z.nombre AS zona_nombre "
                    + "FROM duenio d "
                    + "JOIN zona z ON z.id_zona = d.id_zona";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Duenio mapear(ResultSet rs) throws SQLException {
        Duenio duenio = new Duenio(
                rs.getInt("id_duenio"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getString("direccion"),
                rs.getInt("id_zona"));
        duenio.setZonaNombre(rs.getString("zona_nombre"));
        return duenio;
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param duenio objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(Duenio duenio) throws SQLException {
        String sql = "INSERT INTO duenio (nombre, telefono, correo, direccion, id_zona) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, duenio.getNombre());
            ps.setString(2, duenio.getTelefono());
            ps.setString(3, duenio.getCorreo());
            ps.setString(4, duenio.getDireccion());
            ps.setInt(5, duenio.getIdZona());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    duenio.setIdDuenio(claves.getInt(1));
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
    public Duenio buscarPorId(int id) throws SQLException {
        String sql = SELECT + " WHERE d.id_duenio = ?";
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
    public List<Duenio> listar() throws SQLException {
        List<Duenio> lista = new ArrayList<>();
        String sql = SELECT + " ORDER BY d.nombre";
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
     * Actualiza los datos de un registro existente (se identifica por su id).
     *
     * @param duenio objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(Duenio duenio) throws SQLException {
        String sql = "UPDATE duenio SET nombre = ?, telefono = ?, correo = ?, "
                + "direccion = ?, id_zona = ? WHERE id_duenio = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, duenio.getNombre());
            ps.setString(2, duenio.getTelefono());
            ps.setString(3, duenio.getCorreo());
            ps.setString(4, duenio.getDireccion());
            ps.setInt(5, duenio.getIdZona());
            ps.setInt(6, duenio.getIdDuenio());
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
        String sql = "DELETE FROM duenio WHERE id_duenio = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
