package veterinaria.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import veterinaria.model.Duenio;
import veterinaria.model.Zona;
import veterinaria.view.componentes.Ui;

/**
 * Vista (MVC) de la seccion dueno: solo crea y acomoda los componentes.
 */
public class DuenioView {

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();
    /** Tabla de registros. */
    private final TableView<Duenio> tabla = new TableView<>();
    /** Registros que muestra la tabla. */
    private final ObservableList<Duenio> datos = FXCollections.observableArrayList();
    /** Zonas. */
    private final ObservableList<Zona> zonas = FXCollections.observableArrayList();

    /** Campo de texto nombre. */
    private final TextField txtNombre = new TextField();
    /** Campo de texto telefono. */
    private final TextField txtTelefono = new TextField();
    /** Campo de texto correo. */
    private final TextField txtCorreo = new TextField();
    /** Campo de texto direccion. */
    private final TextField txtDireccion = new TextField();
    /** Combo zona. */
    private final ComboBox<Zona> cmbZona = new ComboBox<>(zonas);

    /** Boton guardar. */
    private final Button btnGuardar = new Button("Guardar");
    /** Boton eliminar. */
    private final Button btnEliminar = new Button("Eliminar");
    /** Boton limpiar. */
    private final Button btnLimpiar = new Button("Limpiar");
    /** Boton recargar. */
    private final Button btnRecargar = new Button("Recargar");
    /** Boton acceso. */
    private final Button btnAcceso = new Button("Generar nueva contraseña de acceso");

    /**
     * Construye la vista: tabla de duenos a la izquierda y formulario a la derecha,
     * con el boton para generar la contrasena de acceso del dueno (su cuenta se crea
     * sola al registrarlo).
     */
    public DuenioView() {
        tabla.setItems(datos);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("Sin dueños registrados"));
        tabla.getColumns().addAll(
                Ui.<Duenio>columna("ID", "idDuenio", 60),
                Ui.<Duenio>columna("Nombre", "nombre", 170),
                Ui.<Duenio>columna("Teléfono", "telefono", 110),
                Ui.<Duenio>columna("Correo", "correo", 190),
                Ui.<Duenio>columna("Dirección", "direccion", 190),
                Ui.<Duenio>columna("Zona", "zonaNombre", 150));

        btnEliminar.getStyleClass().add("button-peligro");
        btnRecargar.getStyleClass().add("button-secundario");

        GridPane form = Ui.formulario("Datos del dueño");
        int fila = 1;
        Ui.fila(form, fila++, "Nombre *", txtNombre);
        Ui.fila(form, fila++, "Teléfono", txtTelefono);
        Ui.fila(form, fila++, "Correo", txtCorreo);
        Ui.fila(form, fila++, "Dirección", txtDireccion);
        Ui.fila(form, fila++, "Zona *", cmbZona);
        form.add(Ui.botones(btnGuardar, btnEliminar), 0, fila++, 2, 1);
        form.add(Ui.botones(btnLimpiar, btnRecargar), 0, fila++, 2, 1);

        btnAcceso.getStyleClass().add("button-secundario");
        btnAcceso.setMaxWidth(Double.MAX_VALUE);
        Label ayudaAcceso = new Label("Al registrar un dueño se le crea su usuario con una "
                + "contraseña de 4 caracteres. Si la olvida, selecciónalo y genera una nueva.");
        ayudaAcceso.setWrapText(true);
        ayudaAcceso.setMaxWidth(260);
        ayudaAcceso.getStyleClass().add("texto-ayuda");
        form.add(ayudaAcceso, 0, fila++, 2, 1);
        form.add(btnAcceso, 0, fila, 2, 1);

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
    public TableView<Duenio> getTabla() {
        return tabla;
    }

    /**
     * Devuelve la lista que muestra la tabla.
     *
     * @return la lista de datos
     */
    public ObservableList<Duenio> getDatos() {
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
     * Devuelve el campo de texto nombre.
     *
     * @return el campo de texto nombre
     */
    public TextField getTxtNombre() {
        return txtNombre;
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
     * Devuelve el campo de texto direccion.
     *
     * @return el campo de texto direccion
     */
    public TextField getTxtDireccion() {
        return txtDireccion;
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
     * Devuelve el boton acceso.
     *
     * @return el boton acceso
     */
    public Button getBtnAcceso() {
        return btnAcceso;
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
