package veterinaria.dao;

import veterinaria.config.Conexion;
import veterinaria.model.Rol;
import veterinaria.model.Usuario;
import veterinaria.model.Veterinario;
import veterinaria.security.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

/**
 * Implementacion JDBC de {@link UsuarioDAO} para MySQL (patron DAO).
 * Cada metodo abre su conexion con {@code Conexion.getInstancia().conectar()}.
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    /**
     * Consulta base de usuarios. Usa LEFT JOIN a veterinario y a duenio porque
     * la cuenta es de un veterinario O de un dueno; COALESCE toma el nombre del que exista.
     */
    private static final String SELECT =
            "SELECT u.id_usuario, u.rol, u.id_veterinario, u.id_duenio, u.usuario, u.password_hash, "
                    + "u.activo, u.ultimo_acceso, COALESCE(v.nombre, d.nombre) AS nombre "
                    + "FROM usuario u "
                    + "LEFT JOIN veterinario v ON v.id_veterinario = u.id_veterinario "
                    + "LEFT JOIN duenio d ON d.id_duenio = u.id_duenio";

    /**
     * Convierte la fila actual del ResultSet en un objeto del modelo.
     *
     * @param rs resultado de la consulta, posicionado en la fila a leer
     * @return el objeto con los datos de la fila
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getInt("id_usuario"));
        usuario.setRol(Rol.valueOf(rs.getString("rol")));
        usuario.setIdVeterinario(rs.getInt("id_veterinario"));
        usuario.setIdDuenio(rs.getInt("id_duenio"));
        usuario.setUsuario(rs.getString("usuario"));
        usuario.setPasswordHash(rs.getString("password_hash"));
        usuario.setActivo(rs.getBoolean("activo"));
        Timestamp acceso = rs.getTimestamp("ultimo_acceso");
        usuario.setUltimoAcceso(acceso == null ? null : acceso.toLocalDateTime());
        usuario.setNombre(rs.getString("nombre"));
        return usuario;
    }

    /**
     * Busca una cuenta por nombre de usuario.
     *
     * @param usuario nombre de usuario
     * @return la cuenta, o null si no existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public Usuario buscarPorUsuario(String usuario) throws SQLException {
        return buscarUno(SELECT + " WHERE u.usuario = ?", usuario);
    }

    /**
     * Busca la cuenta de acceso de un dueno.
     *
     * @param idDuenio id del dueno
     * @return la cuenta, o null si el dueno todavia no tiene
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public Usuario buscarPorDuenio(int idDuenio) throws SQLException {
        return buscarUno(SELECT + " WHERE u.id_duenio = ?", idDuenio);
    }

    /**
     * Ejecuta una consulta que devuelve a lo mas una cuenta.
     *
     * @param sql consulta SQL con un parametro ?
     * @param parametro valor que sustituye al ? de la consulta
     * @return la cuenta encontrada, o null
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private Usuario buscarUno(String sql, Object parametro) throws SQLException {
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Guarda la fecha y hora del inicio de sesion.
     *
     * @param idUsuario id de la cuenta de usuario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void registrarAcceso(int idUsuario) throws SQLException {
        String sql = "UPDATE usuario SET ultimo_acceso = NOW() WHERE id_usuario = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    /**
     * Cambia la contrasena guardando el hash SHA-256 de la nueva.
     *
     * @param idUsuario id de la cuenta de usuario
     * @param nuevaPassword contrasena nueva
     * @return true si se cambio
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean cambiarPassword(int idUsuario, char[] nuevaPassword) throws SQLException {
        String sql = "UPDATE usuario SET password_hash = ? WHERE id_usuario = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(nuevaPassword));
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Indica si ya existe una cuenta con ese nombre de usuario.
     *
     * @param usuario nombre de usuario
     * @return true si ya existe
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public boolean existeUsuario(String usuario) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE usuario = ?";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registro de un doctor nuevo en UNA transaccion: 1) inserta el veterinario,
     * 2) sus categorias y 3) su cuenta de acceso (solo el hash, nunca la contrasena).
     * Si algo falla hace rollback y no se guarda nada.
     *
     * @param veterinario datos del doctor (al terminar queda con su id)
     * @param idsCategorias ids de las categorias que atiende
     * @param usuario nombre de usuario
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void registrarVeterinario(Veterinario veterinario, List<Integer> idsCategorias,
                                     String usuario, char[] password) throws SQLException {
        String sqlVeterinario = "INSERT INTO veterinario (nombre, cedula, telefono, correo, id_zona, "
                + "atiende_exoticos) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlCategoria = "INSERT INTO veterinario_categoria (id_veterinario, id_categoria) VALUES (?, ?)";
        String sqlUsuario = "INSERT INTO usuario (rol, id_veterinario, usuario, password_hash, activo) "
                + "VALUES ('VETERINARIO', ?, ?, ?, 1)";

        String hash = PasswordUtil.hash(password);

        try (Connection con = Conexion.getInstancia().conectar()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlVeterinario,
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, veterinario.getNombre());
                    ps.setString(2, veterinario.getCedula());
                    ps.setString(3, veterinario.getTelefono());
                    ps.setString(4, veterinario.getCorreo());
                    ps.setInt(5, veterinario.getIdZona());
                    ps.setBoolean(6, veterinario.isAtiendeExoticos());
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("No se obtuvo el id del veterinario.");
                        }
                        veterinario.setIdVeterinario(claves.getInt(1));
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlCategoria)) {
                    for (Integer idCategoria : idsCategorias) {
                        ps.setInt(1, veterinario.getIdVeterinario());
                        ps.setInt(2, idCategoria);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlUsuario)) {
                    ps.setInt(1, veterinario.getIdVeterinario());
                    ps.setString(2, usuario);
                    ps.setString(3, hash);
                    ps.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /**
     * Crea la cuenta de acceso de un dueno (rol DUENIO) guardando el hash de la contrasena.
     *
     * @param idDuenio id del dueno
     * @param usuario nombre de usuario
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    @Override
    public void crearUsuarioDuenio(int idDuenio, String usuario, char[] password) throws SQLException {
        String sql = "INSERT INTO usuario (rol, id_duenio, usuario, password_hash, activo) "
                + "VALUES ('DUENIO', ?, ?, ?, 1)";
        try (Connection con = Conexion.getInstancia().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDuenio);
            ps.setString(2, usuario);
            ps.setString(3, PasswordUtil.hash(password));
            ps.executeUpdate();
        }
    }
}
