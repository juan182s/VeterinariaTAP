package veterinaria.dao;

import veterinaria.model.Usuario;
import veterinaria.model.Veterinario;

import java.sql.SQLException;
import java.util.List;

/**
 * Patron DAO: operaciones de acceso a datos de usuario.
 * Los controladores solo usan esta interfaz, nunca SQL directo.
 */
public interface UsuarioDAO {

    /**
     * Busca la cuenta por nombre de usuario; devuelve null si no existe.
     *
     * @param usuario nombre de usuario
     * @return el resultado
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Usuario buscarPorUsuario(String usuario) throws SQLException;

    /**
     * Busca la cuenta de un dueno; devuelve null si todavia no tiene.
     *
     * @param idDuenio id del dueno
     * @return el resultado
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    Usuario buscarPorDuenio(int idDuenio) throws SQLException;

    /**
     * Guarda la fecha y hora del inicio de sesion.
     *
     * @param idUsuario id de la cuenta de usuario
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void registrarAcceso(int idUsuario) throws SQLException;

    /**
     * Cambia la contrasena (guarda su nuevo hash).
     *
     * @param idUsuario id de la cuenta de usuario
     * @param nuevaPassword contrasena nueva
     * @return true si se cumple
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean cambiarPassword(int idUsuario, char[] nuevaPassword) throws SQLException;

    /**
     * true si ya existe una cuenta con ese nombre de usuario.
     *
     * @param usuario nombre de usuario
     * @return true si se cumple
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    boolean existeUsuario(String usuario) throws SQLException;

    /**
     * Registro de un doctor nuevo: guarda el veterinario, sus categorias y su
     * cuenta de acceso en UNA sola transaccion (si algo falla no se guarda nada).
     *
     * @param veterinario veterinario
     * @param idsCategorias ids de las categorias que atiende
     * @param usuario nombre de usuario
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void registrarVeterinario(Veterinario veterinario, List<Integer> idsCategorias,
                              String usuario, char[] password) throws SQLException;

    /**
     * Crea la cuenta de acceso de un dueno (rol DUENIO).
     *
     * @param idDuenio id del dueno
     * @param usuario nombre de usuario
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    void crearUsuarioDuenio(int idDuenio, String usuario, char[] password) throws SQLException;
}
