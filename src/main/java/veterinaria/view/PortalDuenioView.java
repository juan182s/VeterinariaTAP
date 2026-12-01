package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import veterinaria.model.Cita;
import veterinaria.view.componentes.Ui;

/**
 * Ventana del dueno (solo lectura):
 *  - Tabla con las citas que ha tenido o tiene.
 *  - Abajo, el mensaje/cuidados que le envio el veterinario en la cita seleccionada.
 */
public class PortalDuenioView {

    /** Opcion del filtro: citas actuales y proximas. */
    public static final String FILTRO_ACTUALES = "Citas actuales y próximas";
    /** Opcion del filtro: citas pasadas. */
    public static final String FILTRO_HISTORIAL = "Historial (citas pasadas)";
    /** Opcion del filtro para no filtrar. */
    public static final String FILTRO_TODAS = "Todas mis citas";

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Etiqueta nombre. */
    private final Label lblNombre = new Label();
    /** Boton cerrar sesion. */
    private final Button btnCerrarSesion = new Button("Cerrar sesión");

    /** Combo filtro. */
    private final ComboBox<String> cmbFiltro = new ComboBox<>();
    /** Boton recargar. */
    private final Button btnRecargar = new Button("Recargar");
    /** Etiqueta resumen. */
    private final Label lblResumen = new Label();
    /** Tabla de registros. */
    private final TableView<Cita> tabla = new TableView<>();
    /** Registros que muestra la tabla. */
    private final ObservableList<Cita> datos = FXCollections.observableArrayList();

    /** Etiqueta cita seleccionada. */
    private final Label lblCitaSeleccionada = new Label("Selecciona una cita para ver el mensaje del veterinario.");
    /** Campo de texto mensaje. */
    private final TextArea txtMensaje = new TextArea();

    /**
     * Construye la vista y acomoda sus componentes.
     *
     * @param nombreDuenio nombre del dueno con sesion iniciada
     */
    public PortalDuenioView(String nombreDuenio) {
        root.setTop(crearBarraSuperior(nombreDuenio));
        root.setCenter(crearContenido());
        root.getStyleClass().add("raiz");
    }

    /**
     * Crea la barra superior con el nombre del dueno y el boton de cerrar sesion.
     *
     * @param nombreDuenio nombre del dueno con sesion iniciada
     * @return la barra superior
     */
    private HBox crearBarraSuperior(String nombreDuenio) {
        Label marca = new Label("Veterinaria · Mis citas");
        marca.getStyleClass().add("menu-marca");
        lblNombre.setText(nombreDuenio);
        lblNombre.getStyleClass().add("menu-doctor");
        btnCerrarSesion.getStyleClass().add("menu-salir");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox barra = new HBox(14, marca, espacio, lblNombre, btnCerrarSesion);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(12, 18, 12, 18));
        barra.getStyleClass().add("menu-lateral");
        return barra;
    }

    /**
     * Crea la tabla de citas y el cuadro con el mensaje del veterinario
     * (de solo lectura: el dueno no puede editarlo).
     *
     * @return el contenido de la ventana
     */
    private VBox crearContenido() {
        Label titulo = new Label("Mis citas");
        titulo.getStyleClass().add("tarjeta-encabezado");
        cmbFiltro.getItems().setAll(FILTRO_ACTUALES, FILTRO_HISTORIAL, FILTRO_TODAS);
        cmbFiltro.setValue(FILTRO_ACTUALES);
        btnRecargar.getStyleClass().add("button-secundario");
        lblResumen.getStyleClass().add("texto-ayuda");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox encabezado = new HBox(10, titulo, lblResumen, espacio, new Label("Mostrar:"), cmbFiltro, btnRecargar);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay citas para mostrar"));
        tabla.getColumns().addAll(
                Ui.<Cita>columna("Fecha", "fecha", 100),
                Ui.<Cita>columna("Hora", "hora", 70),
                Ui.<Cita>columna("Mascota", "mascotaNombre", 130),
                Ui.<Cita>columna("Veterinario", "veterinarioNombre", 200),
                Ui.<Cita>columna("Motivo", "motivo", 220),
                Ui.<Cita>columna("Estado", "estado", 120));
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Cita cita, boolean vacia) {
                super.updateItem(cita, vacia);
                getStyleClass().removeAll("fila-programada", "fila-atendiendo",
                        "fila-completada", "fila-cancelada");
                if (!vacia && cita != null && cita.getEstado() != null) {
                    getStyleClass().add("fila-" + cita.getEstado().name().toLowerCase());
                }
            }
        });
        VBox.setVgrow(tabla, Priority.ALWAYS);

        VBox tarjetaCitas = new VBox(10, encabezado, tabla);
        tarjetaCitas.setPadding(new Insets(14));
        tarjetaCitas.getStyleClass().add("tarjeta-panel");
        VBox.setVgrow(tarjetaCitas, Priority.ALWAYS);

        Label tituloMensaje = new Label("Mensaje del veterinario");
        tituloMensaje.getStyleClass().add("tarjeta-encabezado");
        lblCitaSeleccionada.getStyleClass().add("texto-ayuda");
        lblCitaSeleccionada.setWrapText(true);
        txtMensaje.setEditable(false);
        txtMensaje.setWrapText(true);
        txtMensaje.setPrefRowCount(5);
        txtMensaje.setPromptText("Aquí aparecerán los cuidados y recomendaciones que te envíe el veterinario.");

        VBox tarjetaMensaje = new VBox(8, tituloMensaje, lblCitaSeleccionada, txtMensaje);
        tarjetaMensaje.setPadding(new Insets(14));
        tarjetaMensaje.getStyleClass().add("tarjeta-panel");

        VBox contenido = new VBox(14, tarjetaCitas, tarjetaMensaje);
        contenido.setPadding(new Insets(16));
        contenido.getStyleClass().add("area-contenido");
        return contenido;
    }

    /**
     * Devuelve el nodo raiz de la vista.
     *
     * @return el nodo raiz
     */
    public BorderPane getRoot() { return root; }

    /**
     * Devuelve el boton cerrar sesion.
     *
     * @return el boton cerrar sesion
     */
    public Button getBtnCerrarSesion() { return btnCerrarSesion; }

    /**
     * Devuelve el combo filtro.
     *
     * @return el combo filtro
     */
    public ComboBox<String> getCmbFiltro() { return cmbFiltro; }

    /**
     * Devuelve el boton recargar.
     *
     * @return el boton recargar
     */
    public Button getBtnRecargar() { return btnRecargar; }

    /**
     * Devuelve la etiqueta resumen.
     *
     * @return la etiqueta resumen
     */
    public Label getLblResumen() { return lblResumen; }

    /**
     * Devuelve la tabla.
     *
     * @return la tabla
     */
    public TableView<Cita> getTabla() { return tabla; }

    /**
     * Devuelve la lista que muestra la tabla.
     *
     * @return la lista de datos
     */
    public ObservableList<Cita> getDatos() { return datos; }

    /**
     * Devuelve la etiqueta cita seleccionada.
     *
     * @return la etiqueta cita seleccionada
     */
    public Label getLblCitaSeleccionada() { return lblCitaSeleccionada; }

    /**
     * Devuelve el campo de texto mensaje.
     *
     * @return el campo de texto mensaje
     */
    public TextArea getTxtMensaje() { return txtMensaje; }
}
