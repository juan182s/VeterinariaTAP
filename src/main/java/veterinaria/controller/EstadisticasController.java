package veterinaria.controller;

import javafx.collections.FXCollections;
import javafx.scene.Cursor;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Tooltip;
import veterinaria.dao.CitaDAO;
import veterinaria.dao.CitaDAOImpl;
import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;
import veterinaria.security.Sesion;
import veterinaria.view.EstadisticasView;
import veterinaria.view.componentes.Alertas;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Cuenta las citas por mes (del anio elegido) o por semana (del mes elegido)
 * y las muestra en una grafica de barras apiladas por estado.
 */
public class EstadisticasController {

    /** Formato dd/MM para las etiquetas de las semanas. */
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    /**
     * Un periodo de la grafica: una barra.
     *
     * @param etiqueta texto de la etiqueta
     * @param desde fecha inicial (inclusive)
     * @param hasta fecha final (inclusive)
     * @return el resultado
     */
    private record Periodo(String etiqueta, LocalDate desde, LocalDate hasta) {
        boolean contiene(LocalDate fecha) {
            return fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta);
        }
    }

    /** Vista que controla este controlador. */
    private final EstadisticasView view;
    /** Acceso a datos de cita. */
    private final CitaDAO citaDAO = new CitaDAOImpl();
    /** Funcion para mostrar mensajes en la barra de estado. */
    private final Consumer<String> estado;

    /** Citas del periodo consultado. */
    private List<Cita> citasDelRango = new ArrayList<>();
    /** Texto que describe el periodo consultado. */
    private String descripcionRango = "";

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param estado funcion para mostrar mensajes en la barra de estado
     */
    public EstadisticasController(EstadisticasView view, Consumer<String> estado) {
        this.view = view;
        this.estado = estado;

        view.getCmbPeriodo().setOnAction(evento -> {
            view.getCmbMes().setDisable(!EstadisticasView.POR_SEMANA.equals(view.getCmbPeriodo().getValue()));
            cargar();
        });
        view.getCmbMes().setOnAction(evento -> cargar());
        view.getCmbAlcance().setOnAction(evento -> cargar());
        view.getSpAnio().valueProperty().addListener((obs, anterior, actual) -> cargar());
        view.getBtnActualizar().setOnAction(evento -> cargar());
    }

    /**
     * Recarga desde la base de datos lo que muestra la vista.
     */
    public void cargar() {
        int anio = view.getSpAnio().getValue();
        boolean porSemana = EstadisticasView.POR_SEMANA.equals(view.getCmbPeriodo().getValue());
        Month mes = view.getCmbMes().getValue() == null ? Month.JANUARY : view.getCmbMes().getValue();
        boolean soloMias = EstadisticasView.MIS_CITAS.equals(view.getCmbAlcance().getValue());

        List<Periodo> periodos = porSemana ? semanasDelMes(anio, mes) : mesesDelAnio(anio);
        LocalDate desde = periodos.get(0).desde();
        LocalDate hasta = periodos.get(periodos.size() - 1).hasta();
        Integer idVeterinario = soloMias ? Sesion.getIdVeterinario() : null;

        try {
            citasDelRango = citaDAO.listarPorRango(desde, hasta, idVeterinario);
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar las estadísticas.\n" + e.getMessage());
            return;
        }

        String quien = soloMias ? "de " + Sesion.getNombreVeterinario() : "de todos los veterinarios";
        descripcionRango = porSemana
                ? EstadisticasView.nombreMes(mes) + " " + anio + " por semana"
                : "Año " + anio + " por mes";
        view.getLblTitulo().setText("Citas " + quien + " · " + descripcionRango);
        view.getEjeX().setLabel(porSemana ? "Semana (lunes a domingo)" : "Mes");

        llenarResumen();
        llenarGraficaBarras(periodos);
        llenarGraficaPastel();

        estado.accept("Estadísticas: " + citasDelRango.size() + " citas · " + descripcionRango);
    }

    /**
     * Crea un periodo por cada mes del anio.
     *
     * @param anio anio
     * @return los 12 periodos
     */
    private List<Periodo> mesesDelAnio(int anio) {
        List<Periodo> lista = new ArrayList<>();
        for (Month mes : Month.values()) {
            LocalDate inicio = LocalDate.of(anio, mes, 1);
            LocalDate fin = inicio.with(TemporalAdjusters.lastDayOfMonth());
            lista.add(new Periodo(EstadisticasView.nombreMesCorto(mes), inicio, fin));
        }
        return lista;
    }

    /**
     * Semanas (lunes a domingo) que tocan el mes indicado.
     *
     * @param anio anio
     * @param mes mes
     * @return el resultado
     */
    private List<Periodo> semanasDelMes(int anio, Month mes) {
        List<Periodo> lista = new ArrayList<>();
        LocalDate primerDia = LocalDate.of(anio, mes, 1);
        LocalDate ultimoDia = primerDia.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate lunes = primerDia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        while (!lunes.isAfter(ultimoDia)) {
            LocalDate domingo = lunes.plusDays(6);
            int numSemana = lunes.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            String etiqueta = "Sem " + numSemana + "\n"
                    + lunes.format(DIA_MES) + " - " + domingo.format(DIA_MES);
            lista.add(new Periodo(etiqueta, lunes, domingo));
            lunes = lunes.plusWeeks(1);
        }
        return lista;
    }

    /**
     * Cuenta cuantas citas hay de cada estado.
     *
     * @param citas lista de citas
     * @return mapa estado -> cantidad
     */
    private Map<EstadoCita, Long> contarPorEstado(List<Cita> citas) {
        Map<EstadoCita, Long> conteo = new EnumMap<>(EstadoCita.class);
        for (EstadoCita e : EstadoCita.values()) {
            conteo.put(e, 0L);
        }
        for (Cita cita : citas) {
            conteo.merge(cita.getEstado(), 1L, Long::sum);
        }
        return conteo;
    }

    /**
     * Actualiza las tarjetas de resumen.
     */
    private void llenarResumen() {
        Map<EstadoCita, Long> conteo = contarPorEstado(citasDelRango);
        view.getLblTotal().setText(String.valueOf(citasDelRango.size()));
        view.getLblProgramadas().setText(String.valueOf(conteo.get(EstadoCita.PROGRAMADA)));
        view.getLblAtendiendo().setText(String.valueOf(conteo.get(EstadoCita.ATENDIENDO)));
        view.getLblCompletadas().setText(String.valueOf(conteo.get(EstadoCita.COMPLETADA)));
        view.getLblCanceladas().setText(String.valueOf(conteo.get(EstadoCita.CANCELADA)));
    }

    /**
     * Llena la grafica de barras apiladas: una serie por estado, asi la altura de cada
     * barra es el total. A cada barra se le pone tooltip y clic para filtrar la tabla
     * (los nodos existen despues de agregar la serie a la grafica).
     *
     * @param periodos periodos (barras) de la grafica
     */
    private void llenarGraficaBarras(List<Periodo> periodos) {
        var grafica = view.getGraficaBarras();
        grafica.getData().clear();

        List<String> etiquetas = new ArrayList<>();
        for (Periodo p : periodos) {
            etiquetas.add(p.etiqueta());
        }
        view.getEjeX().setCategories(FXCollections.observableArrayList(etiquetas));

        for (EstadoCita estadoCita : EstadoCita.values()) {
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName(nombreEstado(estadoCita));
            for (Periodo p : periodos) {
                long cantidad = citasDelRango.stream()
                        .filter(c -> c.getEstado() == estadoCita && p.contiene(c.getFecha()))
                        .count();
                serie.getData().add(new XYChart.Data<>(p.etiqueta(), cantidad));
            }
            grafica.getData().add(serie);

            for (int i = 0; i < periodos.size(); i++) {
                Periodo p = periodos.get(i);
                XYChart.Data<String, Number> dato = serie.getData().get(i);
                if (dato.getNode() != null) {
                    long total = citasDelRango.stream().filter(c -> p.contiene(c.getFecha())).count();
                    Tooltip.install(dato.getNode(), new Tooltip(
                            p.etiqueta().replace("\n", " ") + "\n"
                                    + serie.getName() + ": " + dato.getYValue()
                                    + "\nTotal: " + total));
                    dato.getNode().setCursor(Cursor.HAND);
                }
            }
        }
    }

    /**
     * Llena la grafica de pastel con el total de cada estado.
     */
    private void llenarGraficaPastel() {
        Map<EstadoCita, Long> conteo = contarPorEstado(citasDelRango);
        var datos = FXCollections.<PieChart.Data>observableArrayList();
        for (EstadoCita e : EstadoCita.values()) {
            datos.add(new PieChart.Data(nombreEstado(e) + " (" + conteo.get(e) + ")", conteo.get(e)));
        }
        view.getGraficaPastel().setData(datos);
    }

    /**
     * Nombre en plural del estado para la grafica.
     *
     * @param e estado de la cita
     * @return nombre del estado
     */
    private String nombreEstado(EstadoCita e) {
        return switch (e) {
            case PROGRAMADA -> "Programadas";
            case ATENDIENDO -> "Atendiendo";
            case COMPLETADA -> "Completadas";
            case CANCELADA -> "Canceladas";
        };
    }
}
