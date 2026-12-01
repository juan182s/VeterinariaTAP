package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.Veterinario;
import veterinaria.model.Zona;
import veterinaria.view.componentes.Ui;

/**
 * Vista (MVC) de la seccion veterinario: solo crea y acomoda los componentes.
 */
public class VeterinarioView {

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Tabla de registros. */
    private final TableView<Veterinario> tabla = new TableView<>();
    /** Registros que muestra la tabla. */
    private final ObservableList<Veterinario> datos = FXCollections.observableArrayList();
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
    private final CheckBox chkExoticos = new CheckBox("Atiende especies exóticas");
    /** Lista categorias. */
    private final ListView<CategoriaEspecie> lstCategorias = new ListView<>(categorias);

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
    public VeterinarioView() {
        lstCategorias.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lstCategorias.setPrefHeight(130);

        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin veterinarios registrados"));
        tabla.getColumns().addAll(
                Ui.<Veterinario>columna("ID", "idVeterinario", 55),
                Ui.<Veterinario>columna("Nombre", "nombre", 180),
                Ui.<Veterinario>columna("Cédula", "cedula", 100),
                Ui.<Veterinario>columna("Teléfono", "telefono", 110),
                Ui.<Veterinario>columna("Zona", "zonaNombre", 120),
                Ui.<Veterinario>columna("Exóticos", "atiendeExoticos", 80),
                Ui.<Veterinario>columna("Categorías", "categoriasNombres", 230));

        btnEliminar.getStyleClass().add("button-peligro");
        btnRecargar.getStyleClass().add("button-secundario");

        GridPane form = Ui.formulario("Datos del veterinario");
        int fila = 1;
        Ui.fila(form, fila++, "Nombre *", txtNombre);
        Ui.fila(form, fila++, "Cédula *", txtCedula);
        Ui.fila(form, fila++, "Teléfono", txtTelefono);
        Ui.fila(form, fila++, "Correo", txtCorreo);
        Ui.fila(form, fila++, "Zona *", cmbZona);
        form.add(chkExoticos, 1, fila++);
        Ui.fila(form, fila++, "Categorías", lstCategorias);

        Label ayuda = new Label("Ctrl/Cmd + clic para elegir varias");
        ayuda.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        form.add(ayuda, 1, fila++);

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
    public TableView<Veterinario> getTabla() {
        return tabla;
    }

    /**
     * Devuelve la lista que muestra la tabla.
     *
     * @return la lista de datos
     */
    public ObservableList<Veterinario> getDatos() {
        return datos;
    }

    /**
     * Devuelve la lista de zonas que usan los combos.
     *
     * @return lista de zonas
     */
    public ObservableList<Zona> getZonas() {
        return zonas;
    }

    /**
     * Devuelve la lista de categorias que usan los combos.
     *
     * @return lista de categorias
     */
    public ObservableList<CategoriaEspecie> getCategorias() {
        return categorias;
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
     * Devuelve el campo de texto cedula.
     *
     * @return el campo de texto cedula
     */
    public TextField getTxtCedula() {
        return txtCedula;
    }

    /**
     * Devuelve el campo de texto telefono.
     *
     * @return el campo de texto telefono
     */
    public TextField getTxtTelefono() {
        return txtTelefono;
    }

    /**
     * Devuelve el campo de texto correo.
     *
     * @return el campo de texto correo
     */
    public TextField getTxtCorreo() {
        return txtCorreo;
    }

    /**
     * Devuelve el combo zona.
     *
     * @return el combo zona
     */
    public ComboBox<Zona> getCmbZona() {
        return cmbZona;
    }

    /**
     * Devuelve la casilla exoticos.
     *
     * @return la casilla exoticos
     */
    public CheckBox getChkExoticos() {
        return chkExoticos;
    }

    /**
     * Devuelve la lista categorias.
     *
     * @return la lista categorias
     */
    public ListView<CategoriaEspecie> getLstCategorias() {
        return lstCategorias;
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
