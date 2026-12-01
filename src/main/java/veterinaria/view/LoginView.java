package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.Zona;

/**
 * Pantalla de acceso con dos paneles (se muestra uno a la vez):
 *  - Iniciar sesion
 *  - Registro de doctor (crea el veterinario y su cuenta)
 */
public class LoginView {

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Contenedor. */
    private final StackPane contenedor = new StackPane();

    /** Panel "Iniciar sesion" (se muestra uno de los dos paneles a la vez). */
    private final VBox panelLogin = new VBox(10);
    /** Campo de texto usuario. */
    private final TextField txtUsuario = new TextField();
    /** Campo de texto password. */
    private final PasswordField txtPassword = new PasswordField();
    /** Boton entrar. */
    private final Button btnEntrar = new Button("Iniciar sesión");
    /** Etiqueta mensaje. */
    private final Label lblMensaje = new Label();
    /** Enlace ir registro. */
    private final Hyperlink lnkIrRegistro = new Hyperlink("¿Eres doctor nuevo? Regístrate aquí");
    /** Casilla soy dueno. */
    private final CheckBox chkSoyDuenio = new CheckBox("Soy dueño de mascota");
    /** Etiqueta subtitulo login. */
    private final Label lblSubtituloLogin = new Label("Entra con tu usuario de doctor");

    /** Panel "Registro de doctor", con scroll porque tiene muchos campos. */
    private final ScrollPane panelRegistro = new ScrollPane();
    /** Zonas. */
    private final ObservableList<Zona> zonas = FXCollections.observableArrayList();
    /** Categorias. */
    private final ObservableList<CategoriaEspecie> categorias = FXCollections.observableArrayList();

    /** Campo de texto nombre. */
    private final TextField txtNombre = new TextField();
    /** Campo de texto cedula. */
    private final TextField txtCedula = new TextField();
    /** Campo de texto telefono. */
    private final TextField txtTelefono = new TextField();
    /** Campo de texto correo. */
    private final TextField txtCorreo = new TextField();
    /** Combo zona. */
    private final ComboBox<Zona> cmbZona = new ComboBox<>(zonas);
    /** Casilla exoticos. */
    private final CheckBox chkExoticos = new CheckBox("Atiendo especies exóticas");
    /** Lista categorias. */
    private final ListView<CategoriaEspecie> lstCategorias = new ListView<>(categorias);
    /** Campo de texto reg usuario. */
    private final TextField txtRegUsuario = new TextField();
    /** Campo de texto reg password. */
    private final PasswordField txtRegPassword = new PasswordField();
    /** Campo de texto reg confirmar. */
    private final PasswordField txtRegConfirmar = new PasswordField();
    /** Boton registrar. */
    private final Button btnRegistrar = new Button("Registrar doctor");
    /** Etiqueta mensaje registro. */
    private final Label lblMensajeRegistro = new Label();
    /** Enlace ir login. */
    private final Hyperlink lnkIrLogin = new Hyperlink("Ya tengo cuenta, iniciar sesión");

    /**
     * Construye la vista y acomoda sus componentes.
     */
    public LoginView() {
        root.setLeft(crearPanelMarca());
        construirLogin();
        construirRegistro();

        contenedor.getChildren().addAll(panelLogin, panelRegistro);
        contenedor.setPadding(new Insets(30));
        contenedor.getStyleClass().add("acceso-contenido");
        root.setCenter(contenedor);
        root.getStyleClass().add("raiz");

        mostrarLogin();
    }

    /**
     * Franja izquierda con el nombre del sistema.
     *
     * @return el resultado
     */
    private VBox crearPanelMarca() {
        Label icono = new Label("VET");
        icono.getStyleClass().add("marca-icono");
        Label titulo = new Label("Veterinaria");
        titulo.getStyleClass().add("marca-titulo");
        Label texto = new Label("Sistema de consultas para\nmascotas comunes y exóticas");
        texto.getStyleClass().add("marca-texto");

        VBox marca = new VBox(10, icono, titulo, texto);
        marca.setAlignment(Pos.CENTER_LEFT);
        marca.setPadding(new Insets(40));
        marca.setPrefWidth(300);
        marca.getStyleClass().add("marca-panel");
        return marca;
    }

    /**
     * Arma el panel de inicio de sesion. Enter presiona "Iniciar sesion". Al marcar
     * "Soy dueno de mascota" cambia el texto de ayuda y se oculta el enlace de registro de doctores.
     */
    private void construirLogin() {
        Label titulo = new Label("Iniciar sesión");
        titulo.getStyleClass().add("acceso-titulo");
        Label subtitulo = lblSubtituloLogin;
        subtitulo.getStyleClass().add("acceso-subtitulo");

        chkSoyDuenio.selectedProperty().addListener((obs, antes, esDuenio) -> {
            lblSubtituloLogin.setText(esDuenio
                    ? "Entra con el usuario y la contraseña de 4 caracteres que te dio la veterinaria"
                    : "Entra con tu usuario de doctor");
            lnkIrRegistro.setVisible(!esDuenio);
            lnkIrRegistro.setManaged(!esDuenio);
        });
        lblSubtituloLogin.setWrapText(true);

        txtUsuario.setPromptText("Usuario");
        txtPassword.setPromptText("Contraseña");
        btnEntrar.setDefaultButton(true);
        btnEntrar.setMaxWidth(Double.MAX_VALUE);
        btnEntrar.getStyleClass().add("button-grande");
        lblMensaje.setWrapText(true);
        lblMensaje.getStyleClass().add("mensaje");

        panelLogin.getChildren().addAll(
                titulo, subtitulo,
                new Label("Usuario"), txtUsuario,
                new Label("Contraseña"), txtPassword,
                chkSoyDuenio,
                btnEntrar, lblMensaje, lnkIrRegistro);
        panelLogin.setMaxWidth(360);
        panelLogin.setAlignment(Pos.CENTER_LEFT);
        StackPane.setAlignment(panelLogin, Pos.CENTER);
    }

    /**
     * Arma el panel de registro de doctor (datos del doctor y su cuenta).
     */
    private void construirRegistro() {
        Label titulo = new Label("Registro de doctor");
        titulo.getStyleClass().add("acceso-titulo");
        Label subtitulo = new Label("Crea tu cuenta para atender citas");
        subtitulo.getStyleClass().add("acceso-subtitulo");

        txtNombre.setPromptText("Ej. Dra. Laura Mendoza Ríos");
        txtCedula.setPromptText("Ej. CED-100007");
        txtTelefono.setPromptText("10 dígitos");
        txtCorreo.setPromptText("correo@vet.com");
        cmbZona.setPromptText("Selecciona tu zona");
        txtRegUsuario.setPromptText("Mínimo 4 caracteres, sin espacios");
        txtRegPassword.setPromptText("Mínimo 8, con letras y números");
        txtRegConfirmar.setPromptText("Repite la contraseña");

        lstCategorias.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lstCategorias.setPrefHeight(120);

        GridPane datos = new GridPane();
        datos.setHgap(12);
        datos.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        datos.getColumnConstraints().addAll(c1, c2);

        int f = 0;
        datos.add(seccion("Datos del doctor"), 0, f++, 2, 1);
        datos.add(campo("Nombre completo *", txtNombre), 0, f, 2, 1);
        f++;
        datos.add(campo("Cédula profesional *", txtCedula), 0, f);
        datos.add(campo("Zona *", cmbZona), 1, f++);
        datos.add(campo("Teléfono", txtTelefono), 0, f);
        datos.add(campo("Correo", txtCorreo), 1, f++);
        datos.add(chkExoticos, 0, f++, 2, 1);
        datos.add(campo("Categorías que atiendes (Ctrl + clic para varias)", lstCategorias), 0, f++, 2, 1);

        datos.add(seccion("Cuenta de acceso"), 0, f++, 2, 1);
        datos.add(campo("Usuario *", txtRegUsuario), 0, f++, 2, 1);
        datos.add(campo("Contraseña *", txtRegPassword), 0, f);
        datos.add(campo("Confirmar contraseña *", txtRegConfirmar), 1, f++);

        btnRegistrar.setMaxWidth(Double.MAX_VALUE);
        btnRegistrar.getStyleClass().addAll("button-grande", "button-exito");
        lblMensajeRegistro.setWrapText(true);
        lblMensajeRegistro.getStyleClass().add("mensaje");

        VBox contenido = new VBox(10, titulo, subtitulo, datos, btnRegistrar, lblMensajeRegistro, lnkIrLogin);
        contenido.setPadding(new Insets(4, 12, 4, 4));

        panelRegistro.setContent(contenido);
        panelRegistro.setFitToWidth(true);
        panelRegistro.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        panelRegistro.getStyleClass().add("scroll-transparente");
    }

    /**
     * Crea un subtitulo dentro del formulario de registro.
     *
     * @param texto texto
     * @return la etiqueta
     */
    private Label seccion(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("seccion-formulario");
        return etiqueta;
    }

    /**
     * Crea una etiqueta con su campo debajo.
     *
     * @param etiqueta texto de la etiqueta
     * @param control campo del formulario
     * @return caja con la etiqueta y el campo
     */
    private VBox campo(String etiqueta, javafx.scene.control.Control control) {
        control.setMaxWidth(Double.MAX_VALUE);
        VBox caja = new VBox(4, new Label(etiqueta), control);
        VBox.setVgrow(control, Priority.NEVER);
        HBox.setHgrow(caja, Priority.ALWAYS);
        return caja;
    }

    /** Muestra el panel de inicio de sesion y oculta el de registro. */
    public void mostrarLogin() {
        panelLogin.setVisible(true);
        panelRegistro.setVisible(false);
        btnEntrar.setDefaultButton(true);
        btnRegistrar.setDefaultButton(false);
        txtUsuario.requestFocus();
    }

    /** Muestra el panel de registro y oculta el de inicio de sesion. */
    public void mostrarRegistro() {
        panelLogin.setVisible(false);
        panelRegistro.setVisible(true);
        btnEntrar.setDefaultButton(false);
        btnRegistrar.setDefaultButton(true);
        panelRegistro.setVvalue(0);
        txtNombre.requestFocus();
    }

    /**
     * Pone un mensaje verde (ok) o rojo (error), como en SistemaConsultas.
     *
     * @param etiqueta texto de la etiqueta
     * @param texto texto
     * @param correcto correcto
     */
    public static void mensaje(Label etiqueta, String texto, boolean correcto) {
        etiqueta.setText(texto);
        etiqueta.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        etiqueta.getStyleClass().add(correcto ? "mensaje-ok" : "mensaje-error");
    }

    /**
     * Devuelve el nodo raiz de la vista.
     *
     * @return el nodo raiz
     */
    public BorderPane getRoot() { return root; }

    /**
     * Devuelve el campo de texto usuario.
     *
     * @return el campo de texto usuario
     */
    public TextField getTxtUsuario() { return txtUsuario; }

    /**
     * Devuelve el campo de texto password.
     *
     * @return el campo de texto password
     */
    public PasswordField getTxtPassword() { return txtPassword; }

    /**
     * Devuelve el boton entrar.
     *
     * @return el boton entrar
     */
    public Button getBtnEntrar() { return btnEntrar; }

    /**
     * Devuelve la etiqueta mensaje.
     *
     * @return la etiqueta mensaje
     */
    public Label getLblMensaje() { return lblMensaje; }

    /**
     * Devuelve el enlace ir registro.
     *
     * @return el enlace ir registro
     */
    public Hyperlink getLnkIrRegistro() { return lnkIrRegistro; }

    /**
     * Devuelve la casilla soy dueno.
     *
     * @return la casilla soy dueno
     */
    public CheckBox getChkSoyDuenio() { return chkSoyDuenio; }

    /**
     * Devuelve el enlace ir login.
     *
     * @return el enlace ir login
     */
    public Hyperlink getLnkIrLogin() { return lnkIrLogin; }

    /**
     * Devuelve la lista de zonas que usan los combos.
     *
     * @return lista de zonas
     */
    public ObservableList<Zona> getZonas() { return zonas; }

    /**
     * Devuelve la lista de categorias que usan los combos.
     *
     * @return lista de categorias
     */
    public ObservableList<CategoriaEspecie> getCategorias() { return categorias; }

    /**
     * Devuelve el campo de texto nombre.
     *
     * @return el campo de texto nombre
     */
    public TextField getTxtNombre() { return txtNombre; }

    /**
     * Devuelve el campo de texto cedula.
     *
     * @return el campo de texto cedula
     */
    public TextField getTxtCedula() { return txtCedula; }

    /**
     * Devuelve el campo de texto telefono.
     *
     * @return el campo de texto telefono
     */
    public TextField getTxtTelefono() { return txtTelefono; }

    /**
     * Devuelve el campo de texto correo.
     *
     * @return el campo de texto correo
     */
    public TextField getTxtCorreo() { return txtCorreo; }

    /**
     * Devuelve el combo zona.
     *
     * @return el combo zona
     */
    public ComboBox<Zona> getCmbZona() { return cmbZona; }

    /**
     * Devuelve la casilla exoticos.
     *
     * @return la casilla exoticos
     */
    public CheckBox getChkExoticos() { return chkExoticos; }

    /**
     * Devuelve la lista categorias.
     *
     * @return la lista categorias
     */
    public ListView<CategoriaEspecie> getLstCategorias() { return lstCategorias; }

    /**
     * Devuelve el campo de texto reg usuario.
     *
     * @return el campo de texto reg usuario
     */
    public TextField getTxtRegUsuario() { return txtRegUsuario; }

    /**
     * Devuelve el campo de texto reg password.
     *
     * @return el campo de texto reg password
     */
    public PasswordField getTxtRegPassword() { return txtRegPassword; }

    /**
     * Devuelve el campo de texto reg confirmar.
     *
     * @return el campo de texto reg confirmar
     */
    public PasswordField getTxtRegConfirmar() { return txtRegConfirmar; }

    /**
     * Devuelve el boton registrar.
     *
     * @return el boton registrar
     */
    public Button getBtnRegistrar() { return btnRegistrar; }

    /**
     * Devuelve la etiqueta mensaje registro.
     *
     * @return la etiqueta mensaje registro
     */
    public Label getLblMensajeRegistro() { return lblMensajeRegistro; }
}
