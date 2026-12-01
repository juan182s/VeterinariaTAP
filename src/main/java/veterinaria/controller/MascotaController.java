package veterinaria.controller;

import veterinaria.dao.DuenioDAO;
import veterinaria.dao.DuenioDAOImpl;
import veterinaria.dao.EspecieDAO;
import veterinaria.dao.EspecieDAOImpl;
import veterinaria.dao.MascotaDAO;
import veterinaria.dao.MascotaDAOImpl;
import veterinaria.model.Duenio;
import veterinaria.model.Especie;
import veterinaria.model.Mascota;
import veterinaria.model.Sexo;
import veterinaria.view.MascotaView;
import veterinaria.view.componentes.Alertas;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.function.Consumer;

/**
 * Controlador (MVC) de la seccion mascota: atiende los eventos de la vista
 * y usa los DAO para leer y guardar datos.
 */
public class MascotaController {

    /** Vista que controla este controlador. */
    private final MascotaView view;
    /** Acceso a datos de mascota. */
    private final MascotaDAO mascotaDAO = new MascotaDAOImpl();
    /** Acceso a datos de dueno. */
    private final DuenioDAO duenioDAO = new DuenioDAOImpl();
    /** Acceso a datos de especie. */
    private final EspecieDAO especieDAO = new EspecieDAOImpl();
    /** Funcion para mostrar mensajes en la barra de estado. */
    private final Consumer<String> estado;

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param estado funcion para mostrar mensajes en la barra de estado
     */
    public MascotaController(MascotaView view, Consumer<String> estado) {
        this.view = view;
        this.estado = estado;

        view.getBtnGuardar().setOnAction(evento -> guardar());
        view.getBtnEliminar().setOnAction(evento -> eliminar());
        view.getBtnLimpiar().setOnAction(evento -> limpiar());
        view.getBtnRecargar().setOnAction(evento -> cargar());
        view.getTabla().getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> {
                    if (actual != null) {
                        mostrar(actual);
                    }
                });
    }

    /**
     * Recarga desde la base de datos lo que muestra la vista.
     */
    public void cargar() {
        try {
            view.getDatos().setAll(mascotaDAO.listar());
            view.getDuenios().setAll(duenioDAO.listar());
            view.getEspecies().setAll(especieDAO.listar());
            limpiar();
            estado.accept("Mascotas cargadas: " + view.getDatos().size());
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar las mascotas.\n" + e.getMessage());
        }
    }

    /**
     * Valida el formulario y guarda: inserta si es nuevo o actualiza si ya existe.
     */
    private void guardar() {
        String nombre = view.getTxtNombre().getText().trim();
        Duenio duenio = view.getCmbDuenio().getValue();
        Especie especie = view.getCmbEspecie().getValue();
        Sexo sexo = view.getCmbSexo().getValue();

        if (nombre.isEmpty() || duenio == null || especie == null || sexo == null) {
            Alertas.error("Nombre, especie, dueño y sexo son obligatorios.");
            return;
        }

        BigDecimal peso = null;
        String textoPeso = view.getTxtPeso().getText().trim();
        if (!textoPeso.isEmpty()) {
            try {
                peso = new BigDecimal(textoPeso.replace(',', '.'));
            } catch (NumberFormatException e) {
                Alertas.error("El peso debe ser un número, por ejemplo 12.50");
                return;
            }
        }

        Mascota mascota = new Mascota(
                duenio.getIdDuenio(),
                especie.getIdEspecie(),
                nombre,
                Util.textoONull(view.getTxtRaza().getText()),
                sexo,
                view.getDpFecha().getValue(),
                peso);

        Mascota seleccionada = view.getTabla().getSelectionModel().getSelectedItem();
        try {
            if (seleccionada == null) {
                mascotaDAO.insertar(mascota);
                estado.accept("Mascota registrada: " + mascota.getNombre());
            } else {
                mascota.setIdMascota(seleccionada.getIdMascota());
                mascotaDAO.actualizar(mascota);
                estado.accept("Mascota actualizada: " + mascota.getNombre());
            }
            cargar();
        } catch (SQLException e) {
            Alertas.error("No se pudo guardar la mascota.\n" + e.getMessage());
        }
    }

    /**
     * Elimina el registro seleccionado despues de pedir confirmacion.
     */
    private void eliminar() {
        Mascota seleccionada = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.error("Selecciona una mascota en la tabla.");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar a " + seleccionada.getNombre() + "?")) {
            return;
        }
        try {
            mascotaDAO.eliminar(seleccionada.getIdMascota());
            cargar();
            estado.accept("Mascota eliminada: " + seleccionada.getNombre());
        } catch (SQLException e) {
            Alertas.error("No se pudo eliminar la mascota. Puede tener citas registradas.\n"
                    + e.getMessage());
        }
    }

    /**
     * Pasa los datos del registro seleccionado al formulario para editarlo.
     *
     * @param mascota mascota
     */
    private void mostrar(Mascota mascota) {
        view.getTxtNombre().setText(mascota.getNombre());
        view.getTxtRaza().setText(valor(mascota.getRaza()));
        view.getCmbSexo().setValue(mascota.getSexo());
        view.getDpFecha().setValue(mascota.getFechaNacimiento());
        view.getTxtPeso().setText(mascota.getPesoKg() == null ? "" : mascota.getPesoKg().toPlainString());

        view.getCmbDuenio().getItems().stream()
                .filter(duenio -> duenio.getIdDuenio() == mascota.getIdDuenio())
                .findFirst()
                .ifPresent(view.getCmbDuenio()::setValue);
        view.getCmbEspecie().getItems().stream()
                .filter(especie -> especie.getIdEspecie() == mascota.getIdEspecie())
                .findFirst()
                .ifPresent(view.getCmbEspecie()::setValue);
    }

    /**
     * Limpia el formulario para capturar un registro nuevo.
     */
    private void limpiar() {
        view.getTabla().getSelectionModel().clearSelection();
        view.getTxtNombre().clear();
        view.getTxtRaza().clear();
        view.getCmbSexo().setValue(null);
        view.getDpFecha().setValue(null);
        view.getTxtPeso().clear();
        view.getCmbDuenio().setValue(null);
        view.getCmbEspecie().setValue(null);
    }

    /**
     * Devuelve el texto sin espacios, o null si esta vacio.
     *
     * @param texto texto
     * @return texto limpio o null
     */
    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
