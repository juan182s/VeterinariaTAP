package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.TipoCategoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link VeterinarioCategoriaDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class VeterinarioCategoriaDAOImpl implements VeterinarioCategoriaDAO {

    /**
     * Asigna una categoria a un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @param idCategoria id de la categoria
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void asignar(int idVeterinario, int idCategoria) throws SQLException {
        String sql = "INSERT IGNORE INTO veterinario_categoria (id_veterinario, id_categoria) VALUES (?, ?)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setInt(2, idCategoria);
            ps.executeUpdate();
        }
    }

    /**
     * Quita una categoria a un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @param idCategoria id de la categoria
     * @return true si se quito
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean desasignar(int idVeterinario, int idCategoria) throws SQLException {
        String sql = "DELETE FROM veterinario_categoria WHERE id_veterinario = ? AND id_categoria = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setInt(2, idCategoria);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Devuelve los registros de un veterinario.
     *
     * @param idVeterinario id del veterinario
     * @return lista de registros del veterinario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public List<CategoriaEspecie> listarPorVeterinario(int idVeterinario) throws SQLException {
        List<CategoriaEspecie> lista = new ArrayList<>();
        String sql = "SELECT c.id_categoria, c.nombre, c.tipo "
                + "FROM categoria_especie c "
                + "JOIN veterinario_categoria vc ON vc.id_categoria = c.id_categoria "
                + "WHERE vc.id_veterinario = ? "
                + "ORDER BY c.nombre";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CategoriaEspecie(
                            rs.getInt("id_categoria"),
                            rs.getString("nombre"),
                            TipoCategoria.valueOf(rs.getString("tipo"))));
                }
            }
        }
        return lista;
    }

    /**
     * Reemplaza todas las categorias de un veterinario por las de la lista.
     *
     * @param idVeterinario id del veterinario
     * @param idsCategorias ids de las categorias que atiende
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void reemplazar(int idVeterinario, List<Integer> idsCategorias) throws SQLException {
        try (Connection con = Conexion.getInstancia().conectar()) {
            try {
                con.setAutoCommit(false);

                try (PreparedStatement borrar = con.prepareStatement(
                        "DELETE FROM veterinario_categoria WHERE id_veterinario = ?")) {
                    borrar.setInt(1, idVeterinario);
                    borrar.executeUpdate();
                }

                try (PreparedStatement insertar = con.prepareStatement(
                        "INSERT INTO veterinario_categoria (id_veterinario, id_categoria) VALUES (?, ?)")) {
                    for (Integer idCategoria : idsCategorias) {
                        insertar.setInt(1, idVeterinario);
                        insertar.setInt(2, idCategoria);
                        insertar.addBatch();
                    }
                    insertar.executeBatch();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
