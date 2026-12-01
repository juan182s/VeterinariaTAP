package veterinaria.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Pestana de estadisticas: cuantas citas hubo, agrupadas por mes o por semana,
 * con graficas basicas de JavaFX (StackedBarChart y PieChart).
 */
public class EstadisticasView {

    /** Opcion del combo: agrupar por mes. */
    public static final String POR_MES = "Por mes";
    /** Opcion del combo: agrupar por semana. */
    public static final String POR_SEMANA = "Por semana";
    /** Opcion del combo: solo las citas del doctor en sesion. */
    public static final String MIS_CITAS = "Mis citas";
    /** Opcion del combo: citas de todos. */
    public static final String TODAS = "Todas las citas";

    /** Idioma espanol de Mexico para los nombres de los meses. */
    private static final Locale ES = Locale.forLanguageTag("es-MX");

    /** Nodo raiz de la vista. */
    private final BorderPane root = new BorderPane();

    /** Filtro: agrupar por mes o por semana. */
    private final ComboBox<String> cmbPeriodo = new ComboBox<>();
    /** Selector numerico anio. */
    private final Spinner<Integer> spAnio =
            new Spinner<>(2020, 2040, LocalDate.now().getYear());
    /** Combo mes. */
    private final ComboBox<Month> cmbMes = new ComboBox<>();
    /** Combo alcance. */
    private final ComboBox<String> cmbAlcance = new ComboBox<>();
    /** Boton actualizar. */
    private final Button btnActualizar = new Button("Actualizar");

    /** Titulo del resumen (que periodo y de quien son las citas). */
    private final Label lblTitulo = new Label();
    /** Etiqueta total. */
    private final Label lblTotal = new Label("0");
    /** Etiqueta programadas. */
    private final Label lblProgramadas = new Label("0");
    /** Etiqueta atendiendo. */
    private final Label lblAtendiendo = new Label("0");
    /** Etiqueta completadas. */
    private final Label lblCompletadas = new Label("0");
    /** Etiqueta canceladas. */
    private final Label lblCanceladas = new Label("0");

    /** Eje X de la grafica de barras (meses o semanas). */
    private final CategoryAxis ejeX = new CategoryAxis();
    /** Eje y. */
    private final NumberAxis ejeY = new NumberAxis();
    /** Grafica barras. */
    private final StackedBarChart<String, Number> graficaBarras = new StackedBarChart<>(ejeX, ejeY);
    /** Grafica pastel. */
    private final PieChart graficaPastel = new PieChart();

    /**
     * Construye la vista: filtros, tarjetas de resumen, graficas y tabla.
     * El combo de mes empieza desactivado porque solo se usa "Por semana", y el eje Y
     * solo muestra numeros enteros.
     */
    public EstadisticasView() {
        cmbPeriodo.getItems().setAll(POR_MES, POR_SEMANA);
        cmbPeriodo.setValue(POR_MES);

        spAnio.setEditable(true);
        spAnio.setPrefWidth(95);

        cmbMes.getItems().setAll(Month.values());
        cmbMes.setValue(LocalDate.now().getMonth());
        cmbMes.setConverter(new StringConverter<>() {
            @Override
            public String toString(Month mes) {
                return mes == null ? "" : nombreMes(mes);
            }

            @Override
            public Month fromString(String texto) {
                return null;
            }
        });
        cmbMes.setDisable(true);

        cmbAlcance.getItems().setAll(MIS_CITAS, TODAS);
        cmbAlcance.setValue(MIS_CITAS);

        HBox filtros = new HBox(8,
                new Label("Agrupar:"), cmbPeriodo,
                new Label("Año:"), spAnio,
                new Label("Mes:"), cmbMes,
                new Label("Mostrar:"), cmbAlcance,
                btnActualizar);
        filtros.setAlignment(Pos.CENTER_LEFT);
        filtros.setPadding(new Insets(0, 0, 8, 0));

        lblTitulo.getStyleClass().add("titulo-formulario");
        HBox tarjetas = new HBox(10,
                tarjeta("Total de citas", lblTotal, "tarjeta-total"),
                tarjeta("Programadas", lblProgramadas, "tarjeta-programada"),
                tarjeta("Atendiendo", lblAtendiendo, "tarjeta-atendiendo"),
                tarjeta("Completadas", lblCompletadas, "tarjeta-completada"),
                tarjeta("Canceladas", lblCanceladas, "tarjeta-cancelada"));

        ejeX.setLabel("Periodo");
        ejeY.setLabel("Número de citas");
        ejeY.setMinorTickVisible(false);
        ejeY.setForceZeroInRange(true);
        ejeY.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number valor) {
                double d = valor.doubleValue();
                return d == Math.rint(d) ? String.valueOf((long) d) : "";
            }

            @Override
            public Number fromString(String texto) {
                return Integer.parseInt(texto);
            }
        });

        graficaBarras.setAnimated(false);
        ejeX.setAnimated(false);
        ejeY.setAnimated(false);
        graficaBarras.setLegendVisible(true);
        graficaBarras.setCategoryGap(18);
        graficaBarras.setMinHeight(300);
        HBox.setHgrow(graficaBarras, Priority.ALWAYS);

        graficaPastel.setTitle("Por estado");
        graficaPastel.setLabelsVisible(false);
        graficaPastel.setLegendVisible(true);
        graficaPastel.setAnimated(false);
        graficaPastel.setPrefWidth(300);
        graficaPastel.setMinWidth(260);

        HBox graficas = new HBox(10, graficaBarras, graficaPastel);
        VBox.setVgrow(graficas, Priority.ALWAYS);

        VBox contenido = new VBox(10, filtros, lblTitulo, tarjetas, graficas);
        contenido.setFillWidth(true);
        root.setCenter(contenido);
        root.setPadding(new Insets(10));
    }

    /**
     * Crea una tarjeta de resumen (titulo y numero).
     *
     * @param titulo titulo
     * @param valor etiqueta con el numero
     * @param estilo clase CSS de la tarjeta
     * @return la tarjeta
     */
    private VBox tarjeta(String titulo, Label valor, String estilo) {
        Label lblTituloTarjeta = new Label(titulo);
        lblTituloTarjeta.getStyleClass().add("tarjeta-titulo");
        valor.getStyleClass().add("tarjeta-valor");
        VBox caja = new VBox(2, lblTituloTarjeta, valor);
        caja.setPadding(new Insets(10, 16, 10, 16));
        caja.getStyleClass().addAll("tarjeta", estilo);
        caja.setMinWidth(150);
        HBox.setHgrow(caja, Priority.ALWAYS);
        caja.setMaxWidth(Double.MAX_VALUE);
        return caja;
    }

    /**
     * "enero", "febrero"... con la primera letra en mayuscula.
     *
     * @param mes mes
     * @return el resultado
     */
    public static String nombreMes(Month mes) {
        String nombre = mes.getDisplayName(TextStyle.FULL, ES);
        return nombre.substring(0, 1).toUpperCase(ES) + nombre.substring(1);
    }

    /**
     * Nombre corto del mes en espanol (Ene, Feb...).
     *
     * @param mes mes
     * @return nombre corto con mayuscula inicial
     */
    public static String nombreMesCorto(Month mes) {
        String nombre = mes.getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        return nombre.substring(0, 1).toUpperCase(ES) + nombre.substring(1);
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
     * Devuelve el combo periodo.
     *
     * @return el combo periodo
     */
    public ComboBox<String> getCmbPeriodo() {
        return cmbPeriodo;
    }

    /**
     * Devuelve el selector numerico anio.
     *
     * @return el selector numerico anio
     */
    public Spinner<Integer> getSpAnio() {
        return spAnio;
    }

    /**
     * Devuelve el combo mes.
     *
     * @return el combo mes
     */
    public ComboBox<Month> getCmbMes() {
        return cmbMes;
    }

    /**
     * Devuelve el combo alcance.
     *
     * @return el combo alcance
     */
    public ComboBox<String> getCmbAlcance() {
        return cmbAlcance;
    }

    /**
     * Devuelve el boton actualizar.
     *
     * @return el boton actualizar
     */
    public Button getBtnActualizar() {
        return btnActualizar;
    }

    /**
     * Devuelve la etiqueta titulo.
     *
     * @return la etiqueta titulo
     */
    public Label getLblTitulo() {
        return lblTitulo;
    }

    /**
     * Devuelve la etiqueta total.
     *
     * @return la etiqueta total
     */
    public Label getLblTotal() {
        return lblTotal;
    }

    /**
     * Devuelve la etiqueta programadas.
     *
     * @return la etiqueta programadas
     */
    public Label getLblProgramadas() {
        return lblProgramadas;
    }

    /**
     * Devuelve la etiqueta atendiendo.
     *
     * @return la etiqueta atendiendo
     */
    public Label getLblAtendiendo() {
        return lblAtendiendo;
    }

    /**
     * Devuelve la etiqueta completadas.
     *
     * @return la etiqueta completadas
     */
    public Label getLblCompletadas() {
        return lblCompletadas;
    }

    /**
     * Devuelve la etiqueta canceladas.
     *
     * @return la etiqueta canceladas
     */
    public Label getLblCanceladas() {
        return lblCanceladas;
    }

    /**
     * Devuelve el eje x.
     *
     * @return el eje x
     */
    public CategoryAxis getEjeX() {
        return ejeX;
    }

    /**
     * Devuelve la grafica barras.
     *
     * @return la grafica barras
     */
    public StackedBarChart<String, Number> getGraficaBarras() {
        return graficaBarras;
    }

    /**
     * Devuelve la grafica pastel.
     *
     * @return la grafica pastel
     */
    public PieChart getGraficaPastel() {
        return graficaPastel;
    }

}
