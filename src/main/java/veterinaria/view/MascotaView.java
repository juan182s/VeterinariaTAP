package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import veterinaria.model.Duenio;
import veterinaria.model.Especie;
import veterinaria.model.Mascota;
import veterinaria.model.Sexo;
import veterinaria.view.componentes.Ui;

/**
 * Vista (MVC) de la seccion mascota: solo crea y acomoda los componentes.
 */
public class MascotaView {

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Tabla de registros. */
    private final TableView<Mascota> tabla = new TableView<>();
    /** Registros que muestra la tabla. */
    private final ObservableList<Mascota> datos = FXCollections.observableArrayList();
    /** Duenos. */
    private final ObservableList<Duenio> duenios = FXCollections.observableArrayList();
    /** Especies. */
    private final ObservableList<Especie> especies = FXCollections.observableArrayList();

    /** Campo de texto nombre. */
    private final TextField txtNombre = new TextField();
    /** Campo de texto raza. */
    private final TextField txtRaza = new TextField();
    /** Combo sexo. */
    private final ComboBox<Sexo> cmbSexo = new ComboBox<>();
    /** Selector de fecha. */
    private final DatePicker dpFecha = new DatePicker();
    /** Campo de texto peso. */
    private final TextField txtPeso = new TextField();
    /** Combo dueno. */
    private final ComboBox<Duenio> cmbDuenio = new ComboBox<>(duenios);
    /** Combo especie. */
    private final ComboBox<Especie> cmbEspecie = new ComboBox<>(especies);

    /** Boton guardar. */
    private final Button btnGuardar = new Button("Guardar");
    /** Boton eliminar. */
    private final Button btnEliminar = new Button("Eliminar");
    /** Boton limpiar. */
    private final Button btnLimpiar = new Button("Limpiar");
    /** Boton recargar. */
    private final Button btnRecargar = new Button("Recargar");

    /**
     * Construye la vista y acomoda sus componentes.
     */
    public MascotaView() {
        cmbSexo.getItems().setAll(Sexo.values());
        txtPeso.setPromptText("Ej. 28.50");

        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin mascotas registradas"));
        tabla.getColumns().addAll(
                Ui.<Mascota>columna("ID", "idMascota", 55),
                Ui.<Mascota>columna("Nombre", "nombre", 120),
                Ui.<Mascota>columna("Especie", "especieNombre", 130),
                Ui.<Mascota>columna("Dueño", "duenioNombre", 160),
                Ui.<Mascota>columna("Raza", "raza", 110),
                Ui.<Mascota>columna("Sexo", "sexo", 60),
                Ui.<Mascota>columna("Nacimiento", "fechaNacimiento", 110),
                Ui.<Mascota>columna("Peso (kg)", "pesoKg", 90));

        btnEliminar.getStyleClass().add("button-peligro");
        btnRecargar.getStyleClass().add("button-secundario");

        GridPane form = Ui.formulario("Datos de la mascota");
        int fila = 1;
        Ui.fila(form, fila++, "Nombre *", txtNombre);
        Ui.fila(form, fila++, "Especie *", cmbEspecie);
        Ui.fila(form, fila++, "Dueño *", cmbDuenio);
        Ui.fila(form, fila++, "Raza", txtRaza);
        Ui.fila(form, fila++, "Sexo *", cmbSexo);
        Ui.fila(form, fila++, "Nacimiento", dpFecha);
        Ui.fila(form, fila++, "Peso (kg)", txtPeso);
        form.add(Ui.botones(btnGuardar, btnEliminar), 0, fila++, 2, 1);
        form.add(Ui.botones(btnLimpiar, btnRecargar), 0, fila, 2, 1);

        root.setCenter(tabla);
        root.setRight(Ui.panelDerecho(form));
        root.setPadding(new Insets(8));
    }

    /**
     * Devuelve el nodo raiz de la vista.
     *
     * @return el nodo raiz
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * Devuelve la tabla.
     *
     * @return la tabla
     */
    public TableView<Mascota> getTabla() {
        return tabla;
    }

    /**
     * Devuelve la lista que muestra la tabla.
     *
     * @return la lista de datos
     */
    public ObservableList<Mascota> getDatos() {
        return datos;
    }

    /**
     * Devuelve la lista de duenos que usan los combos.
     *
     * @return lista de duenos
     */
    public ObservableList<Duenio> getDuenios() {
        return duenios;
    }

    /**
     * Devuelve la lista de especies que usan los combos.
     *
     * @return lista de especies
     */
    public ObservableList<Especie> getEspecies() {
        return especies;
    }

    /**
     * Devuelve el campo de texto nombre.
     *
     * @return el campo de texto nombre
     */
    public TextField getTxtNombre() {
        return txtNombre;
    }

    /**
     * Devuelve el campo de texto raza.
     *
     * @return el campo de texto raza
     */
    public TextField getTxtRaza() {
        return txtRaza;
    }

    /**
     * Devuelve el combo sexo.
     *
     * @return el combo sexo
     */
    public ComboBox<Sexo> getCmbSexo() {
        return cmbSexo;
    }

    /**
     * Devuelve el selector de fecha fecha.
     *
     * @return el selector de fecha fecha
     */
    public DatePicker getDpFecha() {
        return dpFecha;
    }

    /**
     * Devuelve el campo de texto peso.
     *
     * @return el campo de texto peso
     */
    public TextField getTxtPeso() {
        return txtPeso;
    }

    /**
     * Devuelve el combo dueno.
     *
     * @return el combo dueno
     */
    public ComboBox<Duenio> getCmbDuenio() {
        return cmbDuenio;
    }

    /**
     * Devuelve el combo especie.
     *
     * @return el combo especie
     */
    public ComboBox<Especie> getCmbEspecie() {
        return cmbEspecie;
    }

    /**
     * Devuelve el boton guardar.
     *
     * @return el boton guardar
     */
    public Button getBtnGuardar() {
        return btnGuardar;
    }

    /**
     * Devuelve el boton eliminar.
     *
     * @return el boton eliminar
     */
    public Button getBtnEliminar() {
        return btnEliminar;
    }

    /**
     * Devuelve el boton limpiar.
     *
     * @return el boton limpiar
     */
    public Button getBtnLimpiar() {
        return btnLimpiar;
    }

    /**
     * Devuelve el boton recargar.
     *
     * @return el boton recargar
     */
    public Button getBtnRecargar() {
        return btnRecargar;
    }
}
