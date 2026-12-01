package veterinaria.controller;

import veterinaria.dao.CitaCuidadoDAO;
import veterinaria.dao.CitaCuidadoDAOImpl;
import veterinaria.dao.CitaDAO;
import veterinaria.dao.CitaDAOImpl;
import veterinaria.dao.MascotaDAO;
import veterinaria.dao.MascotaDAOImpl;
import veterinaria.dao.VeterinarioDAO;
import veterinaria.dao.VeterinarioDAOImpl;
import veterinaria.model.Cita;
import veterinaria.model.EstadoCita;
import veterinaria.model.Mascota;
import veterinaria.model.Veterinario;
import veterinaria.security.Sesion;
import veterinaria.view.CitaView;
import veterinaria.view.LoginView;
import veterinaria.view.componentes.Alertas;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Agenda citas y cambia su estado.
 * En la tabla se da clic en una cita y despues se elige el boton:
 *   - Pasar a Atendiendo  (solo si esta PROGRAMADA)
 *   - Marcar Completada   (solo si esta ATENDIENDO)
 *   - Eliminar
 */
public class CitaController {

    /** Vista que controla este controlador. */
    private final CitaView view;
    /** Acceso a datos de cita. */
    private final CitaDAO citaDAO = new CitaDAOImpl();
    /** Acceso a datos de cita cuidado. */
    private final CitaCuidadoDAO citaCuidadoDAO = new CitaCuidadoDAOImpl();
    /** Acceso a datos de mascota. */
    private final MascotaDAO mascotaDAO = new MascotaDAOImpl();
    /** Acceso a datos de veterinario. */
    private final VeterinarioDAO veterinarioDAO = new VeterinarioDAOImpl();
    /** Funcion para mostrar mensajes en la barra de estado. */
    private final Consumer<String> estado;

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param estado funcion para mostrar mensajes en la barra de estado
     */
    public CitaController(CitaView view, Consumer<String> estado) {
        this.view = view;
        this.estado = estado;

        view.getBtnRegistrar().setOnAction(evento -> registrar());
        view.getBtnLimpiar().setOnAction(evento -> limpiarFormulario());
        view.getBtnRecargar().setOnAction(evento -> cargar());
        view.getCmbFiltroEstado().setOnAction(evento -> cargarCitas(null));
        view.getChkSoloMias().setOnAction(evento -> cargarCitas(null));

        view.getBtnAtender().setOnAction(evento -> cambiarEstado(EstadoCita.ATENDIENDO));
        view.getBtnCompletar().setOnAction(evento -> cambiarEstado(EstadoCita.COMPLETADA));
        view.getBtnEliminar().setOnAction(evento -> eliminar());
        view.getBtnGuardarCuidados().setOnAction(evento -> guardarCuidados());

        view.getTabla().getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> actualizarBotones(actual));
    }

    /** Recarga combos y tabla. */
    public void cargar() {
        try {
            view.getMascotas().setAll(mascotaDAO.listar());
            view.getVeterinarios().setAll(veterinarioDAO.listar());
            if (view.getCmbVeterinario().getValue() == null) {
                seleccionarDoctorEnSesion();
            }
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar mascotas y veterinarios.\n" + e.getMessage());
            return;
        }
        cargarCitas(null);
    }

    /**
     * Llena la tabla respetando los filtros; vuelve a seleccionar la cita indicada.
     *
     * @param folioSeleccionar folio a seleccionar despues de recargar, o null
     */
    private void cargarCitas(Integer folioSeleccionar) {
        try {
            List<Cita> citas = view.getChkSoloMias().isSelected()
                    ? citaDAO.listarPorVeterinario(Sesion.getIdVeterinario())
                    : citaDAO.listar();

            String filtro = view.getCmbFiltroEstado().getValue();
            if (filtro != null && !CitaView.FILTRO_TODAS.equals(filtro)) {
                EstadoCita estadoFiltro = EstadoCita.valueOf(filtro);
                citas = citas.stream().filter(c -> c.getEstado() == estadoFiltro).toList();
            }

            view.getDatos().setAll(citas);
            if (folioSeleccionar != null) {
                view.getDatos().stream()
                        .filter(c -> c.getIdCita() == folioSeleccionar)
                        .findFirst()
                        .ifPresent(c -> view.getTabla().getSelectionModel().select(c));
            }
            actualizarBotones(view.getTabla().getSelectionModel().getSelectedItem());
            estado.accept("Citas mostradas: " + citas.size());
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar las citas.\n" + e.getMessage());
        }
    }

    /**
     * Valida el formulario y agenda una cita nueva como PROGRAMADA.
     */
    private void registrar() {
        Mascota mascota = view.getCmbMascota().getValue();
        Veterinario veterinario = view.getCmbVeterinario().getValue();
        LocalDate fecha = view.getDpFecha().getValue();
        String motivo = view.getTxtMotivo().getText().trim();

        if (mascota == null || veterinario == null || fecha == null || motivo.isEmpty()) {
            LoginView.mensaje(view.getLblMensaje(),
                    "ERROR: Mascota, veterinario, fecha, hora y motivo son obligatorios.", false);
            return;
        }
        if (fecha.isBefore(LocalDate.now())) {
            LoginView.mensaje(view.getLblMensaje(), "ERROR: No se puede agendar en una fecha pasada.", false);
            return;
        }

        LocalTime hora;
        try {
            hora = leerHora(view.getTxtHora().getText().trim());
        } catch (DateTimeParseException e) {
            LoginView.mensaje(view.getLblMensaje(), "ERROR: Hora inválida. Usa HH:mm, por ejemplo 10:30.", false);
            return;
        }

        Cita cita = new Cita(mascota.getIdMascota(), veterinario.getIdVeterinario(),
                fecha, hora, motivo, EstadoCita.PROGRAMADA);
        try {
            citaDAO.insertar(cita);
            LoginView.mensaje(view.getLblMensaje(),
                    "¡Cita agendada correctamente! Folio: " + cita.getIdCita(), true);
            estado.accept("Cita registrada para " + mascota.getNombre() + ".");
            limpiarFormulario();
            cargarCitas(cita.getIdCita());
        } catch (SQLException e) {
            String detalle = e.getErrorCode() == 1062
                    ? "Ese veterinario ya tiene una cita el " + fecha + " a las " + hora + "."
                    : e.getMessage();
            LoginView.mensaje(view.getLblMensaje(), "ERROR: " + detalle, false);
        }
    }

    /**
     * Cambia el estado de la cita seleccionada. Solo se permite
     * PROGRAMADA a ATENDIENDO y ATENDIENDO a COMPLETADA.
     *
     * @param nuevo estado al que se quiere pasar
     */
    private void cambiarEstado(EstadoCita nuevo) {
        Cita seleccionada = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            LoginView.mensaje(view.getLblMensaje(), "Selecciona una cita en la tabla.", false);
            return;
        }

        EstadoCita actual = seleccionada.getEstado();
        boolean permitido = (nuevo == EstadoCita.ATENDIENDO && actual == EstadoCita.PROGRAMADA)
                || (nuevo == EstadoCita.COMPLETADA && actual == EstadoCita.ATENDIENDO);
        if (!permitido) {
            LoginView.mensaje(view.getLblMensaje(),
                    "La cita está " + actual + "; no puede pasar a " + nuevo + ".", false);
            return;
        }

        try {
            citaDAO.cambiarEstado(seleccionada.getIdCita(), nuevo);
            LoginView.mensaje(view.getLblMensaje(), "Folio " + seleccionada.getIdCita()
                    + " (" + seleccionada.getMascotaNombre() + ") ahora está " + nuevo + ".", true);
            cargarCitas(seleccionada.getIdCita());
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensaje(), "ERROR: " + e.getMessage(), false);
        }
    }

    /**
     * Elimina la cita seleccionada despues de pedir confirmacion.
     */
    private void eliminar() {
        Cita seleccionada = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            LoginView.mensaje(view.getLblMensaje(), "Selecciona una cita en la tabla.", false);
            return;
        }
        if (!Alertas.confirmar("¿Eliminar la cita folio " + seleccionada.getIdCita() + " de "
                + seleccionada.getMascotaNombre() + " (" + seleccionada.getFecha() + ")?")) {
            return;
        }
        try {
            citaDAO.eliminar(seleccionada.getIdCita());
            LoginView.mensaje(view.getLblMensaje(), "Cita folio " + seleccionada.getIdCita() + " eliminada.", true);
            cargarCitas(null);
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensaje(), "ERROR: " + e.getMessage(), false);
        }
    }

    /**
     * Habilita solo los botones que tienen sentido para el estado de la cita.
     *
     * @param cita cita
     */
    private void actualizarBotones(Cita cita) {
        if (cita == null) {
            view.getBtnAtender().setDisable(true);
            view.getBtnCompletar().setDisable(true);
            view.getBtnEliminar().setDisable(true);
            view.getBtnGuardarCuidados().setDisable(true);
            view.getTxtCuidados().clear();
            view.getLblSeleccion().setText("Selecciona una cita en la tabla.");
            return;
        }
        view.getBtnAtender().setDisable(cita.getEstado() != EstadoCita.PROGRAMADA);
        view.getBtnCompletar().setDisable(cita.getEstado() != EstadoCita.ATENDIENDO);
        view.getBtnEliminar().setDisable(false);
        view.getLblSeleccion().setText("Seleccionada: folio " + cita.getIdCita() + " · "
                + cita.getMascotaNombre() + " · " + cita.getFecha() + " " + cita.getHora()
                + " · " + cita.getEstado());
        view.getBtnGuardarCuidados().setDisable(cita.getEstado() == EstadoCita.PROGRAMADA
                || cita.getEstado() == EstadoCita.CANCELADA);
        try {
            view.getTxtCuidados().setText(citaCuidadoDAO.buscarPorCita(cita.getIdCita()));
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar los cuidados de la cita.\n" + e.getMessage());
        }
    }

    /** Guarda las recomendaciones asociadas a la cita seleccionada. */
    private void guardarCuidados() {
        Cita cita = view.getTabla().getSelectionModel().getSelectedItem();
        if (cita == null) {
            LoginView.mensaje(view.getLblMensaje(), "Selecciona una cita primero.", false);
            return;
        }
        if (cita.getEstado() == EstadoCita.PROGRAMADA || cita.getEstado() == EstadoCita.CANCELADA) {
            LoginView.mensaje(view.getLblMensaje(), "Los cuidados se registran cuando la cita está en atención o completada.", false);
            return;
        }
        String recomendaciones = view.getTxtCuidados().getText().trim();
        if (recomendaciones.isEmpty()) {
            LoginView.mensaje(view.getLblMensaje(), "Escribe los cuidados que recibirá el dueño.", false);
            return;
        }
        try {
            citaCuidadoDAO.guardar(cita.getIdCita(), recomendaciones);
            LoginView.mensaje(view.getLblMensaje(), "Cuidados guardados para compartir con el dueño.", true);
            estado.accept("Cuidados guardados para la cita " + cita.getIdCita() + ".");
        } catch (SQLException e) {
            LoginView.mensaje(view.getLblMensaje(), "No se pudieron guardar los cuidados: " + e.getMessage(), false);
        }
    }

    /**
     * Limpia el formulario y deja seleccionado al doctor con sesion iniciada.
     */
    private void limpiarFormulario() {
        view.getCmbMascota().setValue(null);
        seleccionarDoctorEnSesion();
        view.getDpFecha().setValue(null);
        view.getTxtHora().clear();
        view.getTxtMotivo().clear();
    }

    /** Pone por defecto al doctor que inicio sesion. */
    private void seleccionarDoctorEnSesion() {
        view.getVeterinarios().stream()
                .filter(v -> v.getIdVeterinario() == Sesion.getIdVeterinario())
                .findFirst()
                .ifPresentOrElse(view.getCmbVeterinario()::setValue,
                        () -> view.getCmbVeterinario().setValue(null));
    }

    /**
     * Convierte el texto de la hora (HH:mm o H:mm) a LocalTime.
     *
     * @param texto hora escrita
     * @return la hora
     */
    private LocalTime leerHora(String texto) {
        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException e) {
            return LocalTime.parse(texto, DateTimeFormatter.ofPattern("H:mm"));
        }
    }
}
