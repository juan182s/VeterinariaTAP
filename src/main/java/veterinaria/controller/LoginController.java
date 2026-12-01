package veterinaria.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import veterinaria.dao.CategoriaEspecieDAO;
import veterinaria.dao.CategoriaEspecieDAOImpl;
import veterinaria.dao.UsuarioDAO;
import veterinaria.dao.UsuarioDAOImpl;
import veterinaria.dao.ZonaDAO;
import veterinaria.dao.ZonaDAOImpl;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.Rol;
import veterinaria.model.Usuario;
import veterinaria.model.Veterinario;
import veterinaria.model.Zona;
import veterinaria.security.PasswordUtil;
import veterinaria.security.Sesion;
import veterinaria.view.LoginView;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Controlador (MVC) de la seccion login: atiende los eventos de la vista
 * y usa los DAO para leer y guardar datos.
 */
public class LoginController {

    /** Intentos fallidos permitidos antes de bloquear. */
    private static final int MAX_INTENTOS = 3;
    /** Segundos que dura el bloqueo. */
    private static final int SEGUNDOS_BLOQUEO = 30;

    /** Vista que controla este controlador. */
    private final LoginView view;
    /** Acceso a datos de usuario. */
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    /** Acceso a datos de zona. */
    private final ZonaDAO zonaDAO = new ZonaDAOImpl();
    /** Acceso a datos de categoria. */
    private final CategoriaEspecieDAO categoriaDAO = new CategoriaEspecieDAOImpl();
    /** Accion a ejecutar cuando el inicio de sesion es correcto. */
    private final Runnable alIniciarSesion;
    /** Intentos fallidos seguidos. */
    private int intentosFallidos = 0;

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param alIniciarSesion accion a ejecutar cuando el inicio de sesion es correcto
     */
    public LoginController(LoginView view, Runnable alIniciarSesion) {
        this.view = view;
        this.alIniciarSesion = alIniciarSesion;

        view.getBtnEntrar().setOnAction(evento -> autenticar());
        view.getBtnRegistrar().setOnAction(evento -> registrar());
        view.getLnkIrRegistro().setOnAction(evento -> abrirRegistro());
        view.getLnkIrLogin().setOnAction(evento -> {
            view.getLblMensaje().setText("");
            view.mostrarLogin();
        });
    }

    /**
     * Valida el inicio de sesion. El tipo de cuenta debe coincidir con la casilla
     * "Soy dueno de mascota". Se muestra el mismo mensaje si el usuario no existe, la
     * contrasena es incorrecta o el tipo no coincide, para no revelar que usuarios existen.
     * Al entrar se quita el hash de memoria y la contrasena escrita se borra con Arrays.fill.
     */
    private void autenticar() {
        String nombreUsuario = view.getTxtUsuario().getText().trim();
        char[] password = view.getTxtPassword().getText().toCharArray();

        if (nombreUsuario.isEmpty() || password.length == 0) {
            LoginView.mensaje(view.getLblMensaje(), "Escribe tu usuario y contraseña.", false);
            return;
        }

        try {
            Usuario usuario = usuarioDAO.buscarPorUsuario(nombreUsuario);

            Rol rolEsperado = view.getChkSoyDuenio().isSelected() ? Rol.DUENIO : Rol.VETERINARIO;

            boolean valido = usuario != null
                    && usuario.isActivo()
                    && usuario.getRol() == rolEsperado
                    && PasswordUtil.verificar(password, usuario.getPasswordHash());

            if (!valido) {
                intentosFallidos++;
                view.getTxtPassword().clear();
                if (intentosFallidos >= MAX_INTENTOS) {
                    bloquear();
                } else {
                    LoginView.mensaje(view.getLblMensaje(),
                            "Usuario o contraseña incorrectos. Intentos restantes: "
                                    + (MAX_INTENTOS - intentosFallidos), false);
                }
                return;
            }

            usuarioDAO.registrarAcceso(usuario.getIdUsuario());
            usuario.setPasswordHash(null);
            Sesion.iniciar(usuario);
            intentosFallidos = 0;
            alIniciarSesion.run();
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensaje(),
                    "No se pudo conectar a la base de datos.\n" + e.getMessage(), false);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /**
     * Bloquea el boton de inicio de sesion 30 segundos despues de 3 intentos fallidos.
     */
    private void bloquear() {
        view.getBtnEntrar().setDisable(true);
        view.getTxtPassword().setDisable(true);

        final int[] restantes = {SEGUNDOS_BLOQUEO};
        LoginView.mensaje(view.getLblMensaje(),
                "Demasiados intentos. Espera " + restantes[0] + " s.", false);

        Timeline cuenta = new Timeline(new KeyFrame(Duration.seconds(1), evento -> {
            restantes[0]--;
            LoginView.mensaje(view.getLblMensaje(),
                    "Demasiados intentos. Espera " + restantes[0] + " s.", false);
        }));
        cuenta.setCycleCount(SEGUNDOS_BLOQUEO);
        cuenta.setOnFinished(evento -> {
            intentosFallidos = 0;
            view.getBtnEntrar().setDisable(false);
            view.getTxtPassword().setDisable(false);
            view.getLblMensaje().setText("");
            view.getTxtPassword().requestFocus();
        });
        cuenta.play();
    }

    /**
     * Carga zonas y categorias y muestra el panel de registro de doctor.
     */
    private void abrirRegistro() {
        try {
            view.getZonas().setAll(zonaDAO.listar());
            view.getCategorias().setAll(categoriaDAO.listar());
            view.getLblMensajeRegistro().setText("");
            view.mostrarRegistro();
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensaje(),
                    "No se pudo conectar a la base de datos.\n" + e.getMessage(), false);
        }
    }

    /**
     * Valida los datos del registro y crea el veterinario con su cuenta.
     */
    private void registrar() {
        String nombre = view.getTxtNombre().getText().trim();
        String cedula = view.getTxtCedula().getText().trim();
        String telefono = view.getTxtTelefono().getText().trim();
        String correo = view.getTxtCorreo().getText().trim();
        Zona zona = view.getCmbZona().getValue();
        String usuario = view.getTxtRegUsuario().getText().trim();
        char[] password = view.getTxtRegPassword().getText().toCharArray();
        char[] confirmar = view.getTxtRegConfirmar().getText().toCharArray();

        try {
            String error = validar(nombre, cedula, telefono, correo, zona, usuario, password, confirmar);
            if (error != null) {
                LoginView.mensaje(view.getLblMensajeRegistro(), "ERROR: " + error, false);
                return;
            }

            if (usuarioDAO.existeUsuario(usuario)) {
                LoginView.mensaje(view.getLblMensajeRegistro(),
                        "ERROR: El usuario \"" + usuario + "\" ya está ocupado, elige otro.", false);
                return;
            }

            Veterinario veterinario = new Veterinario(
                    nombre,
                    cedula,
                    Util.textoONull(telefono),
                    Util.textoONull(correo),
                    zona.getIdZona(),
                    view.getChkExoticos().isSelected());

            List<Integer> idsCategorias = view.getLstCategorias().getSelectionModel()
                    .getSelectedItems().stream()
                    .map(CategoriaEspecie::getIdCategoria)
                    .toList();

            usuarioDAO.registrarVeterinario(veterinario, idsCategorias, usuario, password);

            limpiarRegistro();
            view.mostrarLogin();
            view.getTxtUsuario().setText(usuario);
            view.getTxtPassword().requestFocus();
            LoginView.mensaje(view.getLblMensaje(),
                    "¡Doctor registrado con éxito! Ya puedes iniciar sesión.", true);
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensajeRegistro(), "ERROR: " + traducirError(e), false);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmar, '\0');
        }
    }

    /**
     * Devuelve el primer error encontrado o null si todo esta bien.
     *
     * @param nombre nombre
     * @param cedula cedula profesional
     * @param telefono telefono
     * @param correo correo electronico
     * @param zona zona
     * @param usuario nombre de usuario
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @param confirmar confirmacion de la contrasena
     * @return el resultado
     */
    private String validar(String nombre, String cedula, String telefono, String correo, Zona zona,
                           String usuario, char[] password, char[] confirmar) {
        if (nombre.length() < 3) {
            return "El nombre debe tener al menos 3 letras.";
        }
        if (cedula.isEmpty()) {
            return "La cédula profesional es obligatoria.";
        }
        if (zona == null) {
            return "Selecciona tu zona.";
        }
        if (!telefono.isEmpty() && !telefono.matches("\\d{10}")) {
            return "El teléfono debe tener 10 dígitos.";
        }
        if (!correo.isEmpty() && !correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "El correo no es válido.";
        }
        if (!usuario.matches("[A-Za-z0-9._]{4,30}")) {
            return "El usuario debe tener de 4 a 30 caracteres (letras, números, punto o guion bajo).";
        }
        String pass = new String(password);
        if (pass.length() < 4 || !pass.matches(".*[A-Za-z].*") || !pass.matches(".*\\d.*")) {
            return "La contraseña debe tener mínimo 4 caracteres, con letras y números.";
        }
        if (!Arrays.equals(password, confirmar)) {
            return "Las contraseñas no coinciden.";
        }
        return null;
    }

    /**
     * Convierte errores de MySQL en mensajes entendibles. El codigo 1062
     * ("Duplicate entry") indica cedula, correo o usuario repetido.
     *
     * @param e error devuelto por MySQL
     * @return mensaje para mostrar al usuario
     */
    private String traducirError(SQLException e) {
        if (e.getErrorCode() == 1062) {
            String detalle = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (detalle.contains("cedula")) {
                return "Ya existe un doctor con esa cédula.";
            }
            if (detalle.contains("correo")) {
                return "Ya existe un doctor con ese correo.";
            }
            if (detalle.contains("usuario")) {
                return "Ese usuario ya está ocupado.";
            }
            return "Alguno de los datos ya está registrado.";
        }
        return "No se pudo registrar.\n" + e.getMessage();
    }

    /**
     * Limpia el formulario de registro.
     */
    private void limpiarRegistro() {
        view.getTxtNombre().clear();
        view.getTxtCedula().clear();
        view.getTxtTelefono().clear();
        view.getTxtCorreo().clear();
        view.getCmbZona().setValue(null);
        view.getChkExoticos().setSelected(false);
        view.getLstCategorias().getSelectionModel().clearSelection();
        view.getTxtRegUsuario().clear();
        view.getTxtRegPassword().clear();
        view.getTxtRegConfirmar().clear();
        view.getLblMensajeRegistro().setText("");
    }
}
