package veterinaria.controller;

import veterinaria.dao.CitaCuidadoDAO;
import veterinaria.dao.CitaCuidadoDAOImpl;
import veterinaria.dao.CitaDAO;
import veterinaria.dao.CitaDAOImpl;
import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;
import veterinaria.security.Sesion;
import veterinaria.view.PortalDuenioView;
import veterinaria.view.componentes.Alertas;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Portal del dueno: solo consulta sus citas y el mensaje del veterinario.
 * No puede crear, cambiar ni borrar nada.
 */
public class PortalDuenioController {

    /** Vista que controla este controlador. */
    private final PortalDuenioView view;
    /** Acceso a datos de cita. */
    private final CitaDAO citaDAO = new CitaDAOImpl();
    /** Acceso a datos de cita cuidado. */
    private final CitaCuidadoDAO citaCuidadoDAO = new CitaCuidadoDAOImpl();
    /** Todas las citas del dueno (sin filtrar). */
    private List<Cita> todas = new ArrayList<>();

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param alCerrarSesion accion a ejecutar al cerrar sesion
     */
    public PortalDuenioController(PortalDuenioView view, Runnable alCerrarSesion) {
        this.view = view;

        view.getCmbFiltro().setOnAction(evento -> filtrar());
        view.getBtnRecargar().setOnAction(evento -> cargar());
        view.getTabla().getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> mostrarMensaje(actual));
        view.getBtnCerrarSesion().setOnAction(evento -> {
            if (Alertas.confirmar("¿Cerrar la sesión?")) {
                alCerrarSesion.run();
            }
        });
    }

    /**
     * Carga solo las citas de las mascotas del dueno que inicio sesion.
     */
    public void cargar() {
        try {
            todas = citaDAO.listarPorDuenio(Sesion.getIdDuenio());
            long actuales = todas.stream().filter(this::esActual).count();
            view.getLblResumen().setText("Tienes " + actuales + " cita(s) actual(es) o próxima(s) · "
                    + todas.size() + " en total");
            filtrar();
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar tus citas.\n" + e.getMessage());
        }
    }

    /**
     * Cita actual: programada o en atencion, o de hoy en adelante (y no cancelada).
     *
     * @param cita cita
     * @return true si se cumple
     */
    private boolean esActual(Cita cita) {
        if (cita.getEstado() == EstadoCita.PROGRAMADA || cita.getEstado() == EstadoCita.ATENDIENDO) {
            return true;
        }
        return cita.getEstado() != EstadoCita.CANCELADA
                && cita.getFecha() != null
                && !cita.getFecha().isBefore(LocalDate.now());
    }

    /**
     * Muestra las citas actuales, el historial o todas, segun el filtro.
     */
    private void filtrar() {
        String filtro = view.getCmbFiltro().getValue();
        List<Cita> lista;
        if (PortalDuenioView.FILTRO_ACTUALES.equals(filtro)) {
            lista = todas.stream().filter(this::esActual).toList();
        } else if (PortalDuenioView.FILTRO_HISTORIAL.equals(filtro)) {
            lista = todas.stream().filter(c -> !esActual(c)).toList();
        } else {
            lista = todas;
        }
        view.getDatos().setAll(lista);
        if (!lista.isEmpty()) {
            view.getTabla().getSelectionModel().selectFirst();
        } else {
            mostrarMensaje(null);
        }
    }

    /**
     * Muestra el mensaje que el veterinario envio en la cita seleccionada.
     *
     * @param cita cita seleccionada, o null
     */
    private void mostrarMensaje(Cita cita) {
        if (cita == null) {
            view.getLblCitaSeleccionada().setText("Selecciona una cita para ver el mensaje del veterinario.");
            view.getTxtMensaje().clear();
            return;
        }
        view.getLblCitaSeleccionada().setText("Cita del " + cita.getFecha() + " a las " + cita.getHora()
                + " · " + cita.getMascotaNombre() + " · " + cita.getVeterinarioNombre()
                + " · " + cita.getEstado());
        try {
            String mensaje = citaCuidadoDAO.buscarPorCita(cita.getIdCita());
            view.getTxtMensaje().setText(mensaje == null || mensaje.isBlank()
                    ? "El veterinario todavía no ha enviado un mensaje para esta cita."
                    : mensaje);
        } catch (SQLException e) {
            view.getTxtMensaje().setText("No se pudo cargar el mensaje: " + e.getMessage());
        }
    }
}
