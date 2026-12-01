package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;
import veterinaria.model.Mascota;
import veterinaria.model.Veterinario;
import veterinaria.view.componentes.Ui;

/**
 * Citas:
 *  - Arriba: formulario para agendar una cita nueva.
 *  - En medio: tabla de citas registradas (clic en una fila para seleccionarla).
 *  - Abajo: botones que actuan sobre la cita seleccionada
 *    (Pasar a Atendiendo, Completar, Eliminar).
 */
public class CitaView {

    /** Opcion del filtro para no filtrar. */
    public static final String FILTRO_TODAS = "Todos los estados";

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();

    /** Mascotas disponibles en el formulario "Agendar cita". */
    private final ObservableList<Mascota> mascotas = FXCollections.observableArrayList();
    /** Veterinarios. */
    private final ObservableList<Veterinario> veterinarios = FXCollections.observableArrayList();
    /** Combo mascota. */
    private final ComboBox<Mascota> cmbMascota = new ComboBox<>(mascotas);
    /** Combo veterinario. */
    private final ComboBox<Veterinario> cmbVeterinario = new ComboBox<>(veterinarios);
    /** Selector de fecha. */
    private final DatePicker dpFecha = new DatePicker();
    /** Campo de texto hora. */
    private final TextField txtHora = new TextField();
    /** Campo de texto motivo. */
    private final TextField txtMotivo = new TextField();
    /** Boton registrar. */
    private final Button btnRegistrar = new Button("Registrar cita");
    /** Boton limpiar. */
    private final Button btnLimpiar = new Button("Limpiar");

    /** Filtro por estado de la tabla "Citas registradas". */
    private final ComboBox<String> cmbFiltroEstado = new ComboBox<>();
    /** Casilla solo mias. */
    private final CheckBox chkSoloMias = new CheckBox("Solo mis citas");
    /** Boton recargar. */
    private final Button btnRecargar = new Button("Recargar");
    /** Tabla de registros. */
    private final TableView<Cita> tabla = new TableView<>();
    /** Registros que muestra la tabla. */
    private final ObservableList<Cita> datos = FXCollections.observableArrayList();

    /** Boton que pasa la cita seleccionada de PROGRAMADA a ATENDIENDO. */
    private final Button btnAtender = new Button("Pasar a Atendiendo");
    /** Boton completar. */
    private final Button btnCompletar = new Button("Marcar como Completada");
    /** Boton eliminar. */
    private final Button btnEliminar = new Button("Eliminar cita");
    /** Etiqueta seleccion. */
    private final Label lblSeleccion = new Label("Selecciona una cita en la tabla.");
    /** Etiqueta mensaje. */
    private final Label lblMensaje = new Label();
    /** Campo de texto cuidados. */
    private final TextArea txtCuidados = new TextArea();
    /** Boton guardar cuidados. */
    private final Button btnGuardarCuidados = new Button("Guardar cuidados para el dueño");
    /** Etiqueta cuidados. */
    private final Label lblCuidados = new Label("Cuidados y recomendaciones para el dueño");

    /**
     * Construye la vista y acomoda sus componentes.
     */
    public CitaView() {
        root.setTop(crearFormulario());
        root.setCenter(crearTabla());
        root.setBottom(crearAcciones());
        root.setPadding(new Insets(16));
    }

    /**
     * Crea la tarjeta "Agendar cita".
     *
     * @return la tarjeta del formulario
     */
    private VBox crearFormulario() {
        Label titulo = new Label("Agendar cita");
        titulo.getStyleClass().add("tarjeta-encabezado");

        cmbMascota.setPromptText("Mascota");
        cmbVeterinario.setPromptText("Veterinario");
        dpFecha.setPromptText("Fecha");
        txtHora.setPromptText("HH:mm");
        txtMotivo.setPromptText("Ej. Vacunación anual");

        cmbMascota.setPrefWidth(170);
        cmbVeterinario.setPrefWidth(230);
        dpFecha.setPrefWidth(140);
        txtHora.setPrefWidth(80);

        btnRegistrar.getStyleClass().add("button-exito");
        btnLimpiar.getStyleClass().add("button-secundario");

        HBox campos = new HBox(10,
                campo("Mascota *", cmbMascota),
                campo("Veterinario *", cmbVeterinario),
                campo("Fecha *", dpFecha),
                campo("Hora *", txtHora),
                campo("Motivo *", txtMotivo));
        HBox.setHgrow(campos.getChildren().get(4), Priority.ALWAYS);
        txtMotivo.setMaxWidth(Double.MAX_VALUE);

        HBox botones = new HBox(8, btnRegistrar, btnLimpiar);
        botones.setAlignment(Pos.BOTTOM_LEFT);

        HBox fila = new HBox(12, campos, botones);
        fila.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(campos, Priority.ALWAYS);

        VBox tarjeta = new VBox(10, titulo, fila);
        tarjeta.setPadding(new Insets(14));
        tarjeta.getStyleClass().add("tarjeta-panel");
        VBox.setMargin(tarjeta, new Insets(0, 0, 14, 0));
        return new VBox(tarjeta);
    }

    /**
     * Crea la tarjeta "Citas registradas". Cada fila se colorea segun el estado de la cita.
     *
     * @return la tarjeta con la tabla
     */
    private VBox crearTabla() {
        Label titulo = new Label("Citas registradas");
        titulo.getStyleClass().add("tarjeta-encabezado");

        cmbFiltroEstado.getItems().add(FILTRO_TODAS);
        for (EstadoCita estado : EstadoCita.values()) {
            cmbFiltroEstado.getItems().add(estado.name());
        }
        cmbFiltroEstado.setValue(FILTRO_TODAS);
        btnRecargar.getStyleClass().add("button-secundario");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox encabezado = new HBox(10, titulo, espacio,
                new Label("Estado:"), cmbFiltroEstado, chkSoloMias, btnRecargar);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin citas registradas"));
        tabla.getColumns().addAll(
                Ui.<Cita>columna("Folio", "idCita", 60),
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

        VBox tarjeta = new VBox(10, encabezado, tabla);
        tarjeta.setPadding(new Insets(14));
        tarjeta.getStyleClass().add("tarjeta-panel");
        return tarjeta;
    }

    /**
     * Crea la barra inferior con los botones que actuan sobre la cita seleccionada.
     *
     * @return la barra de acciones
     */
    private VBox crearAcciones() {
        btnAtender.getStyleClass().add("button-atender");
        btnCompletar.getStyleClass().add("button-exito");
        btnEliminar.getStyleClass().add("button-peligro");
        btnAtender.setDisable(true);
        btnCompletar.setDisable(true);
        btnEliminar.setDisable(true);

        lblSeleccion.getStyleClass().add("texto-ayuda");
        lblMensaje.getStyleClass().add("mensaje");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox botones = new HBox(10, btnAtender, btnCompletar, btnEliminar, espacio, lblMensaje);
        botones.setAlignment(Pos.CENTER_LEFT);

        lblCuidados.getStyleClass().add("tarjeta-encabezado");
        txtCuidados.setPromptText("Escribe aquí los cuidados, medicamentos indicados, alimentación y recomendaciones para casa...");
        txtCuidados.setWrapText(true);
        txtCuidados.setPrefRowCount(3);
        btnGuardarCuidados.getStyleClass().add("button-exito");
        btnGuardarCuidados.setDisable(true);
        VBox panelCuidados = new VBox(8, lblCuidados, txtCuidados, btnGuardarCuidados);
        panelCuidados.setPadding(new Insets(12));
        panelCuidados.getStyleClass().add("tarjeta-panel");
        VBox acciones = new VBox(10, lblSeleccion, botones, panelCuidados);
        acciones.setPadding(new Insets(12, 0, 0, 0));
        return acciones;
    }

    /**
     * Crea una etiqueta con su campo debajo.
     *
     * @param etiqueta texto de la etiqueta
     * @param control campo del formulario
     * @return caja con la etiqueta y el campo
     */
    private VBox campo(String etiqueta, Control control) {
        Label lbl = new Label(etiqueta);
        lbl.getStyleClass().add("etiqueta-campo");
        return new VBox(4, lbl, control);
    }

    /**
     * Devuelve el nodo raiz de la vista.
     *
     * @return el nodo raiz
     */
    public BorderPane getRoot() { return root; }

    /**
     * Devuelve la lista de mascotas que usan los combos.
     *
     * @return lista de mascotas
     */
    public ObservableList<Mascota> getMascotas() { return mascotas; }

    /**
     * Devuelve la lista de veterinarios que usan los combos.
     *
     * @return lista de veterinarios
     */
    public ObservableList<Veterinario> getVeterinarios() { return veterinarios; }

    /**
     * Devuelve el combo mascota.
     *
     * @return el combo mascota
     */
    public ComboBox<Mascota> getCmbMascota() { return cmbMascota; }

    /**
     * Devuelve el combo veterinario.
     *
     * @return el combo veterinario
     */
    public ComboBox<Veterinario> getCmbVeterinario() { return cmbVeterinario; }

    /**
     * Devuelve el selector de fecha fecha.
     *
     * @return el selector de fecha fecha
     */
    public DatePicker getDpFecha() { return dpFecha; }

    /**
     * Devuelve el campo de texto hora.
     *
     * @return el campo de texto hora
     */
    public TextField getTxtHora() { return txtHora; }

    /**
     * Devuelve el campo de texto motivo.
     *
     * @return el campo de texto motivo
     */
    public TextField getTxtMotivo() { return txtMotivo; }

    /**
     * Devuelve el boton registrar.
     *
     * @return el boton registrar
     */
    public Button getBtnRegistrar() { return btnRegistrar; }

    /**
     * Devuelve el boton limpiar.
     *
     * @return el boton limpiar
     */
    public Button getBtnLimpiar() { return btnLimpiar; }

    /**
     * Devuelve el combo filtro estado.
     *
     * @return el combo filtro estado
     */
    public ComboBox<String> getCmbFiltroEstado() { return cmbFiltroEstado; }

    /**
     * Devuelve la casilla solo mias.
     *
     * @return la casilla solo mias
     */
    public CheckBox getChkSoloMias() { return chkSoloMias; }

    /**
     * Devuelve el boton recargar.
     *
     * @return el boton recargar
     */
    public Button getBtnRecargar() { return btnRecargar; }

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
     * Devuelve el boton atender.
     *
     * @return el boton atender
     */
    public Button getBtnAtender() { return btnAtender; }

    /**
     * Devuelve el boton completar.
     *
     * @return el boton completar
     */
    public Button getBtnCompletar() { return btnCompletar; }

    /**
     * Devuelve el boton eliminar.
     *
     * @return el boton eliminar
     */
    public Button getBtnEliminar() { return btnEliminar; }

    /**
     * Devuelve la etiqueta seleccion.
     *
     * @return la etiqueta seleccion
     */
    public Label getLblSeleccion() { return lblSeleccion; }

    /**
     * Devuelve la etiqueta mensaje.
     *
     * @return la etiqueta mensaje
     */
    public Label getLblMensaje() { return lblMensaje; }

    /**
     * Devuelve el campo de texto cuidados.
     *
     * @return el campo de texto cuidados
     */
    public TextArea getTxtCuidados() { return txtCuidados; }

    /**
     * Devuelve el boton guardar cuidados.
     *
     * @return el boton guardar cuidados
     */
    public Button getBtnGuardarCuidados() { return btnGuardarCuidados; }
}
