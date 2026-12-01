package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Veterinario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link VeterinarioDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class VeterinarioDAOImpl implements VeterinarioDAO {

    /** Consulta base con los JOIN para traer tambien los nombres relacionados. */
    private static final String SELECT =
            "SELECT v.id_veterinario, v.nombre, v.cedula, v.telefono, v.correo, v.id_zona, "
                    + "v.atiende_exoticos, z.nombre AS zona_nombre, "
                    + "(SELECT GROUP_CONCAT(c.nombre ORDER BY c.nombre SEPARATOR ', ') "
                    + " FROM veterinario_categoria vc "
                    + " JOIN categoria_especie c ON c.id_categoria = vc.id_categoria "
                    + " WHERE vc.id_veterinario = v.id_veterinario) AS categorias_nombres "
                    + "FROM veterinario v "
                    + "JOIN zona z ON z.id_zona = v.id_zona";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Veterinario mapear(ResultSet rs) throws SQLException {
        Veterinario veterinario = new Veterinario(
                rs.getInt("id_veterinario"),
                rs.getString("nombre"),
                rs.getString("cedula"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getInt("id_zona"),
                rs.getBoolean("atiende_exoticos"));
        veterinario.setZonaNombre(rs.getString("zona_nombre"));
        veterinario.setCategoriasNombres(rs.getString("categorias_nombres"));
        return veterinario;
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param veterinario objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(Veterinario veterinario) throws SQLException {
        String sql = "INSERT INTO veterinario (nombre, cedula, telefono, correo, id_zona, "
                + "atiende_exoticos) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, veterinario.getNombre());
            ps.setString(2, veterinario.getCedula());
            ps.setString(3, veterinario.getTelefono());
            ps.setString(4, veterinario.getCorreo());
            ps.setInt(5, veterinario.getIdZona());
            ps.setBoolean(6, veterinario.isAtiendeExoticos());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    veterinario.setIdVeterinario(claves.getInt(1));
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
    public Veterinario buscarPorId(int id) throws SQLException {
        String sql = SELECT + " WHERE v.id_veterinario = ?";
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
    public List<Veterinario> listar() throws SQLException {
        List<Veterinario> lista = new ArrayList<>();
        String sql = SELECT + " ORDER BY v.nombre";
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
     * Devuelve los veterinarios de una zona.
     *
     * @param idZona id de la zona
     * @return lista de veterinarios
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Veterinario> listarPorZona(int idZona) throws SQLException {
        List<Veterinario> lista = new ArrayList<>();
        String sql = SELECT + " WHERE v.id_zona = ? ORDER BY v.nombre";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idZona);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Devuelve los veterinarios que atienden especies exoticas.
     *
     * @return lista de veterinarios
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Veterinario> listarExoticos() throws SQLException {
        List<Veterinario> lista = new ArrayList<>();
        String sql = SELECT + " WHERE v.atiende_exoticos = 1 ORDER BY v.nombre";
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
     * @param veterinario objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(Veterinario veterinario) throws SQLException {
        String sql = "UPDATE veterinario SET nombre = ?, cedula = ?, telefono = ?, correo = ?, "
                + "id_zona = ?, atiende_exoticos = ? WHERE id_veterinario = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, veterinario.getNombre());
            ps.setString(2, veterinario.getCedula());
            ps.setString(3, veterinario.getTelefono());
            ps.setString(4, veterinario.getCorreo());
            ps.setInt(5, veterinario.getIdZona());
            ps.setBoolean(6, veterinario.isAtiendeExoticos());
            ps.setInt(7, veterinario.getIdVeterinario());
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
        String sql = "DELETE FROM veterinario WHERE id_veterinario = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
