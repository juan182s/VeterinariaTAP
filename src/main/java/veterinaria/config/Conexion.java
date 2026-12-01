package veterinaria.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * PATRON SINGLETON
 *
 * Solo existe UNA instancia de esta clase en toda la aplicacion:
 *  1. El atributo "instancia" es static: pertenece a la clase.
 *  2. El constructor es private: nadie puede hacer "new Conexion()".
 *  3. getInstancia() crea el objeto la primera vez y despues siempre
 *     devuelve el mismo.
 *
 * Uso en los DAO:
 *     Connection con = Conexion.getInstancia().conectar();
 *
 * Los datos (url, usuario, contrasena) se leen UNA sola vez de
 * src/main/resources/db.properties, al crear la instancia.
 */
public class Conexion {

    /** La unica instancia de la clase (Singleton). */
    private static Conexion instancia;

    /** URL de conexion a MySQL. */
    private final String url;
    /** Usuario de MySQL. */
    private final String user;
    /** Contrasena de MySQL. */
    private final String password;

    /**
     * Constructor privado (Singleton): nadie puede hacer {@code new Conexion()}.
     * Lee db.properties una sola vez y carga el driver de MySQL.
     */
    private Conexion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = Conexion.class.getResourceAsStream("/db.properties")) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontro el archivo /db.properties");
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }

        url = propiedades.getProperty("db.url");
        user = propiedades.getProperty("db.user");
        password = propiedades.getProperty("db.password", "");

        String driver = propiedades.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontro el driver " + driver
                    + ". Agrega la dependencia com.mysql:mysql-connector-j al pom.xml "
                    + "y recarga Maven.", e);
        }
    }

    /**
     * Devuelve la unica instancia de la clase. La crea la primera vez y despues
     * siempre devuelve la misma. Es synchronized para que dos hilos no creen dos instancias.
     *
     * @return la instancia unica de Conexion
     */
    public static synchronized Conexion getInstancia() {

        if (instancia == null) {
            instancia = new Conexion();
        }

        return instancia;
    }

    /**
     * Abre una conexion nueva a MySQL con los datos de db.properties.
     * Quien la usa debe cerrarla (los DAO lo hacen con try-with-resources).
     *
     * @return conexion abierta a la base de datos
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    public Connection conectar() throws SQLException {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new SQLException("No se pudo conectar a MySQL. Revisa que el servicio "
                    + "\"MySQL80\" este iniciado (Win + R > services.msc) y que el usuario "
                    + "y la contrasena de db.properties sean correctos.\nDetalle: "
                    + e.getMessage(), e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
