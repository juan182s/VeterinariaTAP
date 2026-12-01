package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Especie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link EspecieDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class EspecieDAOImpl implements EspecieDAO {

    /** Consulta base con los JOIN para traer tambien los nombres relacionados. */
    private static final String SELECT =
            "SELECT e.id_especie, e.id_categoria, e.nombre, e.nombre_cientifico, "
                    + "e.esperanza_vida, e.descripcion, c.nombre AS categoria_nombre "
                    + "FROM especie e "
                    + "JOIN categoria_especie c ON c.id_categoria = e.id_categoria";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Especie mapear(ResultSet rs) throws SQLException {
        Especie especie = new Especie(
                rs.getInt("id_especie"),
                rs.getInt("id_categoria"),
                rs.getString("nombre"),
                rs.getString("nombre_cientifico"),
                rs.getString("esperanza_vida"),
                rs.getString("descripcion"));
        especie.setCategoriaNombre(rs.getString("categoria_nombre"));
        return especie;
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param especie objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(Especie especie) throws SQLException {
        String sql = "INSERT INTO especie (id_categoria, nombre, nombre_cientifico, "
                + "esperanza_vida, descripcion) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, especie.getIdCategoria());
            ps.setString(2, especie.getNombre());
            ps.setString(3, especie.getNombreCientifico());
            ps.setString(4, especie.getEsperanzaVida());
            ps.setString(5, especie.getDescripcion());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    especie.setIdEspecie(claves.getInt(1));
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
    public Especie buscarPorId(int id) throws SQLException {
        String sql = SELECT + " WHERE e.id_especie = ?";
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
    public List<Especie> listar() throws SQLException {
        List<Especie> lista = new ArrayList<>();
        String sql = SELECT + " ORDER BY e.nombre";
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
     * Devuelve las especies de una categoria.
     *
     * @param idCategoria id de la categoria
     * @return lista de especies
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<Especie> listarPorCategoria(int idCategoria) throws SQLException {
        List<Especie> lista = new ArrayList<>();
        String sql = SELECT + " WHERE e.id_categoria = ? ORDER BY e.nombre";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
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
     * @param especie objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(Especie especie) throws SQLException {
        String sql = "UPDATE especie SET id_categoria = ?, nombre = ?, nombre_cientifico = ?, "
                + "esperanza_vida = ?, descripcion = ? WHERE id_especie = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, especie.getIdCategoria());
            ps.setString(2, especie.getNombre());
            ps.setString(3, especie.getNombreCientifico());
            ps.setString(4, especie.getEsperanzaVida());
            ps.setString(5, especie.getDescripcion());
            ps.setInt(6, especie.getIdEspecie());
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
        String sql = "DELETE FROM especie WHERE id_especie = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
