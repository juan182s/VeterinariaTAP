package veterinaria.view.componentes;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Utilidades para construir formularios y tablas sin repetir codigo en cada vista.
 */
public final class Ui {

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private Ui() {
    }

    /**
     * Crea la cuadricula de un formulario con su titulo en la primera fila.
     *
     * @param titulo titulo del formulario
     * @return el formulario vacio
     */
    public static GridPane formulario(String titulo) {
        GridPane formulario = new GridPane();
        formulario.setHgap(8);
        formulario.setVgap(8);
        formulario.setPadding(new Insets(12));
        formulario.setPrefWidth(340);

        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("titulo-formulario");
        formulario.add(etiqueta, 0, 0, 2, 1);
        return formulario;
    }

    /**
     * Agrega una fila al formulario: etiqueta a la izquierda y campo a la derecha,
     * estirado a todo lo ancho.
     *
     * @param formulario formulario donde se agrega
     * @param fila numero de fila
     * @param etiqueta texto de la etiqueta
     * @param control campo del formulario
     */
    public static void fila(GridPane formulario, int fila, String etiqueta, Node control) {
        formulario.add(new Label(etiqueta), 0, fila);
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        GridPane.setHgrow(control, Priority.ALWAYS);
        formulario.add(control, 1, fila);
    }

    /**
     * Acomoda varios botones en una fila horizontal.
     *
     * @param nodos componentes a acomodar
     * @return la fila con los botones
     */
    public static HBox botones(Node... nodos) {
        HBox caja = new HBox(8, nodos);
        caja.setPadding(new Insets(8, 0, 0, 0));
        return caja;
    }

    /**
     * Mete el formulario en un panel con scroll para la parte derecha de la pantalla.
     *
     * @param formulario formulario donde se agrega
     * @return el panel con scroll
     */
    public static ScrollPane panelDerecho(GridPane formulario) {
        ScrollPane scroll = new ScrollPane(formulario);
        scroll.setFitToWidth(true);
        scroll.setPrefWidth(370);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }

    /**
     * Crea una columna de tabla ligada a un atributo del modelo con PropertyValueFactory.
     *
     * @param <S> tipo de objeto que muestra la tabla
     * @param titulo encabezado de la columna
     * @param propiedad nombre del atributo del modelo (se llama a su getter)
     * @param ancho ancho preferido en pixeles
     * @return la columna configurada
     */
    public static <S> TableColumn<S, Object> columna(String titulo, String propiedad, double ancho) {
        TableColumn<S, Object> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        columna.setPrefWidth(ancho);
        return columna;
    }
}
