package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.TipoCategoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link CategoriaEspecieDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class CategoriaEspecieDAOImpl implements CategoriaEspecieDAO {

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private CategoriaEspecie mapear(ResultSet rs) throws SQLException {
        return new CategoriaEspecie(
                rs.getInt("id_categoria"),
                rs.getString("nombre"),
                TipoCategoria.valueOf(rs.getString("tipo")));
    }

    /**
     * Inserta un registro nuevo. Al terminar, el objeto queda con el id que genero MySQL.
     *
     * @param categoria objeto a guardar
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void insertar(CategoriaEspecie categoria) throws SQLException {
        String sql = "INSERT INTO categoria_especie (nombre, tipo) VALUES (?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getTipo().name());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    categoria.setIdCategoria(claves.getInt(1));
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
    public CategoriaEspecie buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM categoria_especie WHERE id_categoria = ?";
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
    public List<CategoriaEspecie> listar() throws SQLException {
        List<CategoriaEspecie> lista = new ArrayList<>();
        String sql = "SELECT * FROM categoria_especie ORDER BY tipo, nombre";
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
     * @param categoria objeto con los datos nuevos
     * @return true si se actualizo
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean actualizar(CategoriaEspecie categoria) throws SQLException {
        String sql = "UPDATE categoria_especie SET nombre = ?, tipo = ? WHERE id_categoria = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getTipo().name());
            ps.setInt(3, categoria.getIdCategoria());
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
        String sql = "DELETE FROM categoria_especie WHERE id_categoria = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
