package veterinaria.controller;

import veterinaria.dao.DuenioDAO;
import veterinaria.dao.DuenioDAOImpl;
import veterinaria.dao.UsuarioDAO;
import veterinaria.dao.UsuarioDAOImpl;
import veterinaria.dao.ZonaDAO;
import veterinaria.dao.ZonaDAOImpl;
import veterinaria.model.Duenio;
import veterinaria.model.Usuario;
import veterinaria.model.Zona;
import veterinaria.security.PasswordUtil;
import veterinaria.view.DuenioView;
import veterinaria.view.componentes.Alertas;

import java.sql.SQLException;
import java.text.Normalizer;
import java.util.function.Consumer;

/**
 * Controlador (MVC) de la seccion dueno: atiende los eventos de la vista
 * y usa los DAO para leer y guardar datos.
 */
public class DuenioController {

    /** Vista que controla este controlador. */
    private final DuenioView view;
    /** Acceso a datos de dueno. */
    private final DuenioDAO duenioDAO = new DuenioDAOImpl();
    /** Acceso a datos de zona. */
    private final ZonaDAO zonaDAO = new ZonaDAOImpl();
    /** Acceso a datos de usuario. */
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    /** Funcion para mostrar mensajes en la barra de estado. */
    private final Consumer<String> estado;

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param estado funcion para mostrar mensajes en la barra de estado
     */
    public DuenioController(DuenioView view, Consumer<String> estado) {
        this.view = view;
        this.estado = estado;

        view.getBtnGuardar().setOnAction(evento -> guardar());
        view.getBtnEliminar().setOnAction(evento -> eliminar());
        view.getBtnLimpiar().setOnAction(evento -> limpiar());
        view.getBtnRecargar().setOnAction(evento -> cargar());
        view.getBtnAcceso().setOnAction(evento -> generarAcceso());
        view.getTabla().getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> {
                    if (actual != null) {
                        mostrar(actual);
                    }
                });
    }

    /**
     * Recarga desde la base de datos lo que muestra la vista.
     */
    public void cargar() {
        try {
            view.getDatos().setAll(duenioDAO.listar());
            view.getZonas().setAll(zonaDAO.listar());
            limpiar();
            estado.accept("Dueños cargados: " + view.getDatos().size());
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar los dueños.\n" + e.getMessage());
        }
    }

    /**
     * Valida el formulario y guarda. Si el dueno es nuevo, ademas le crea
     * automaticamente su usuario para ver sus citas.
     */
    private void guardar() {
        String nombre = view.getTxtNombre().getText().trim();
        Zona zona = view.getCmbZona().getValue();

        if (nombre.isEmpty() || zona == null) {
            Alertas.error("El nombre y la zona son obligatorios.");
            return;
        }

        Duenio duenio = new Duenio(
                nombre,
                Util.textoONull(view.getTxtTelefono().getText()),
                Util.textoONull(view.getTxtCorreo().getText()),
                Util.textoONull(view.getTxtDireccion().getText()),
                zona.getIdZona());

        Duenio seleccionado = view.getTabla().getSelectionModel().getSelectedItem();
        try {
            if (seleccionado == null) {
                duenioDAO.insertar(duenio);
                estado.accept("Dueño registrado: " + duenio.getNombre());
                crearAcceso(duenio);
            } else {
                duenio.setIdDuenio(seleccionado.getIdDuenio());
                duenioDAO.actualizar(duenio);
                estado.accept("Dueño actualizado: " + duenio.getNombre());
            }
            cargar();
        } catch (SQLException e) {
            Alertas.error("No se pudo guardar el dueño.\n" + e.getMessage());
        }
    }

    /**
     * Elimina el registro seleccionado despues de pedir confirmacion.
     */
    private void eliminar() {
        Duenio seleccionado = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.error("Selecciona un dueño en la tabla.");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar a " + seleccionado.getNombre() + "?")) {
            return;
        }
        try {
            duenioDAO.eliminar(seleccionado.getIdDuenio());
            cargar();
            estado.accept("Dueño eliminado: " + seleccionado.getNombre());
        } catch (SQLException e) {
            Alertas.error("No se pudo eliminar el dueño. Puede tener mascotas registradas.\n"
                    + e.getMessage());
        }
    }

    /**
     * Pasa los datos del registro seleccionado al formulario para editarlo.
     *
     * @param duenio dueno
     */
    private void mostrar(Duenio duenio) {
        view.getTxtNombre().setText(duenio.getNombre());
        view.getTxtTelefono().setText(valor(duenio.getTelefono()));
        view.getTxtCorreo().setText(valor(duenio.getCorreo()));
        view.getTxtDireccion().setText(valor(duenio.getDireccion()));
        view.getCmbZona().getItems().stream()
                .filter(zona -> zona.getIdZona() == duenio.getIdZona())
                .findFirst()
                .ifPresent(view.getCmbZona()::setValue);
    }

    /**
     * Limpia el formulario para capturar un registro nuevo.
     */
    private void limpiar() {
        view.getTabla().getSelectionModel().clearSelection();
        view.getTxtNombre().clear();
        view.getTxtTelefono().clear();
        view.getTxtCorreo().clear();
        view.getTxtDireccion().clear();
        view.getCmbZona().setValue(null);
    }

    /**
     * Crea el usuario del dueno con una contrasena aleatoria de 4 digitos.
     *
     * @param duenio dueno
     */
    private void crearAcceso(Duenio duenio) {
        String pin = PasswordUtil.generarPin();
        try {
            String usuario = generarNombreUsuario(duenio);
            usuarioDAO.crearUsuarioDuenio(duenio.getIdDuenio(), usuario, pin.toCharArray());
            mostrarCredenciales(duenio, usuario, pin);
        } catch (SQLException e) {
            Alertas.error("El dueño se guardó, pero no se pudo crear su usuario.\n"
                    + "Selecciónalo y usa \"Generar nueva contraseña de acceso\".\n" + e.getMessage());
        }
    }

    /** Boton: da una contrasena nueva (o crea la cuenta si el dueno aun no tiene). */
    private void generarAcceso() {
        Duenio seleccionado = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.error("Selecciona un dueño en la tabla.");
            return;
        }
        try {
            Usuario cuenta = usuarioDAO.buscarPorDuenio(seleccionado.getIdDuenio());
            if (cuenta == null) {
                crearAcceso(seleccionado);
                return;
            }
            if (!Alertas.confirmar("¿Generar una nueva contraseña para " + seleccionado.getNombre()
                    + "? La anterior dejará de funcionar.")) {
                return;
            }
            String pin = PasswordUtil.generarPin();
            usuarioDAO.cambiarPassword(cuenta.getIdUsuario(), pin.toCharArray());
            mostrarCredenciales(seleccionado, cuenta.getUsuario(), pin);
        } catch (SQLException e) {
            Alertas.error("No se pudo generar el acceso.\n" + e.getMessage());
        }
    }

    /**
     * Muestra el usuario y la contrasena de 4 digitos para entregarselos al dueno.
     *
     * @param duenio dueno
     * @param usuario nombre de usuario
     * @param pin contrasena de 4 digitos generada
     */
    private void mostrarCredenciales(Duenio duenio, String usuario, String pin) {
        Alertas.info("Acceso para " + duenio.getNombre() + "\n\n"
                + "Usuario:      " + usuario + "\n"
                + "Contraseña:  " + pin + "\n\n"
                + "Entrégale estos datos al dueño. En el inicio de sesión debe marcar "
                + "\"Soy dueño de mascota\".\n"
                + "La contraseña no se puede volver a consultar (solo se guarda su hash).");
        estado.accept("Acceso generado para " + duenio.getNombre() + " (usuario: " + usuario + ").");
    }

    /**
     * Usuario a partir del correo (antes de la @) o, si no hay correo, de la
     * inicial del nombre + primer apellido. Ej: "Juan Pérez López" -> "jperez".
     * Quita acentos con {@link Normalizer} y deja solo letras, numeros, punto y
     * guion bajo. Si ya existe se le agrega el id del dueno.
     *
     * @param duenio dueno
     * @return el resultado
     * @throws SQLException si ocurre un error al consultar la base de datos
     */
    private String generarNombreUsuario(Duenio duenio) throws SQLException {
        String base;
        if (duenio.getCorreo() != null && duenio.getCorreo().contains("@")) {
            base = duenio.getCorreo().substring(0, duenio.getCorreo().indexOf('@'));
        } else {
            String[] partes = duenio.getNombre().trim().split("\\s+");
            base = partes.length > 1 ? partes[0].charAt(0) + partes[1] : partes[0];
        }
        base = Normalizer.normalize(base, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9._]", "");
        if (base.length() < 4) {
            base = base + "dueno";
        }
        if (base.length() > 40) {
            base = base.substring(0, 40);
        }
        String usuario = base;
        if (usuarioDAO.existeUsuario(usuario)) {
            usuario = base + duenio.getIdDuenio();
        }
        return usuario;
    }

    /**
     * Devuelve el texto sin espacios, o null si esta vacio.
     *
     * @param texto texto
     * @return texto limpio o null
     */
    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
