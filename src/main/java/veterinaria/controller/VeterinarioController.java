package veterinaria.controller;

import veterinaria.dao.CategoriaEspecieDAO;
import veterinaria.dao.CategoriaEspecieDAOImpl;
import veterinaria.dao.VeterinarioCategoriaDAO;
import veterinaria.dao.VeterinarioCategoriaDAOImpl;
import veterinaria.dao.VeterinarioDAO;
import veterinaria.dao.VeterinarioDAOImpl;
import veterinaria.dao.ZonaDAO;
import veterinaria.dao.ZonaDAOImpl;
import veterinaria.model.CategoriaEspecie;
import veterinaria.model.Veterinario;
import veterinaria.model.Zona;
import veterinaria.view.VeterinarioView;
import veterinaria.view.componentes.Alertas;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Controlador (MVC) de la seccion veterinario: atiende los eventos de la vista
 * y usa los DAO para leer y guardar datos.
 */
public class VeterinarioController {

    /** Vista que controla este controlador. */
    private final VeterinarioView view;
    /** Acceso a datos de veterinario. */
    private final VeterinarioDAO veterinarioDAO = new VeterinarioDAOImpl();
    /** Acceso a datos de veterinario categoria. */
    private final VeterinarioCategoriaDAO veterinarioCategoriaDAO = new VeterinarioCategoriaDAOImpl();
    /** Acceso a datos de zona. */
    private final ZonaDAO zonaDAO = new ZonaDAOImpl();
    /** Acceso a datos de categoria. */
    private final CategoriaEspecieDAO categoriaDAO = new CategoriaEspecieDAOImpl();
    /** Funcion para mostrar mensajes en la barra de estado. */
    private final Consumer<String> estado;

    /**
     * Crea el controlador y conecta los eventos de la vista.
     *
     * @param view vista que controla
     * @param estado funcion para mostrar mensajes en la barra de estado
     */
    public VeterinarioController(VeterinarioView view, Consumer<String> estado) {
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
            view.getDatos().setAll(veterinarioDAO.listar());
            view.getZonas().setAll(zonaDAO.listar());
            view.getCategorias().setAll(categoriaDAO.listar());
            limpiar();
            estado.accept("Veterinarios cargados: " + view.getDatos().size());
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar los veterinarios.\n" + e.getMessage());
        }
    }

    /**
     * Valida el formulario y guarda: inserta si es nuevo o actualiza si ya existe.
     */
    private void guardar() {
        String nombre = view.getTxtNombre().getText().trim();
        String cedula = view.getTxtCedula().getText().trim();
        Zona zona = view.getCmbZona().getValue();

        if (nombre.isEmpty() || cedula.isEmpty() || zona == null) {
            Alertas.error("Nombre, cédula y zona son obligatorios.");
            return;
        }

        Veterinario veterinario = new Veterinario(
                nombre,
                cedula,
                Util.textoONull(view.getTxtTelefono().getText()),
                Util.textoONull(view.getTxtCorreo().getText()),
                zona.getIdZona(),
                view.getChkExoticos().isSelected());

        List<Integer> idsCategorias = view.getLstCategorias().getSelectionModel().getSelectedItems()
                .stream()
                .map(CategoriaEspecie::getIdCategoria)
                .toList();

        Veterinario seleccionado = view.getTabla().getSelectionModel().getSelectedItem();
        try {
            if (seleccionado == null) {
                veterinarioDAO.insertar(veterinario);
                estado.accept("Veterinario registrado: " + veterinario.getNombre());
            } else {
                veterinario.setIdVeterinario(seleccionado.getIdVeterinario());
                veterinarioDAO.actualizar(veterinario);
                estado.accept("Veterinario actualizado: " + veterinario.getNombre());
            }
            veterinarioCategoriaDAO.reemplazar(veterinario.getIdVeterinario(), idsCategorias);
            cargar();
        } catch (SQLException e) {
            Alertas.error("No se pudo guardar el veterinario.\n" + e.getMessage());
        }
    }

    /**
     * Elimina el registro seleccionado despues de pedir confirmacion.
     */
    private void eliminar() {
        Veterinario seleccionado = view.getTabla().getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.error("Selecciona un veterinario en la tabla.");
            return;
        }
        if (!Alertas.confirmar("¿Eliminar a " + seleccionado.getNombre() + "?")) {
            return;
        }
        try {
            veterinarioDAO.eliminar(seleccionado.getIdVeterinario());
            cargar();
            estado.accept("Veterinario eliminado: " + seleccionado.getNombre());
        } catch (SQLException e) {
            Alertas.error("No se pudo eliminar el veterinario. Puede tener citas registradas.\n"
                    + e.getMessage());
        }
    }

    /**
     * Pasa los datos del registro seleccionado al formulario para editarlo.
     *
     * @param veterinario veterinario
     */
    private void mostrar(Veterinario veterinario) {
        view.getTxtNombre().setText(veterinario.getNombre());
        view.getTxtCedula().setText(veterinario.getCedula());
        view.getTxtTelefono().setText(valor(veterinario.getTelefono()));
        view.getTxtCorreo().setText(valor(veterinario.getCorreo()));
        view.getChkExoticos().setSelected(veterinario.isAtiendeExoticos());

        view.getCmbZona().getItems().stream()
                .filter(zona -> zona.getIdZona() == veterinario.getIdZona())
                .findFirst()
                .ifPresent(view.getCmbZona()::setValue);

        view.getLstCategorias().getSelectionModel().clearSelection();
        try {
            for (CategoriaEspecie asignada :
                    veterinarioCategoriaDAO.listarPorVeterinario(veterinario.getIdVeterinario())) {
                for (int i = 0; i < view.getCategorias().size(); i++) {
                    if (view.getCategorias().get(i).getIdCategoria() == asignada.getIdCategoria()) {
                        view.getLstCategorias().getSelectionModel().select(i);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            Alertas.error("No se pudieron leer las categorías del veterinario.\n" + e.getMessage());
        }
    }

    /**
     * Limpia el formulario para capturar un registro nuevo.
     */
    private void limpiar() {
        view.getTabla().getSelectionModel().clearSelection();
        view.getTxtNombre().clear();
        view.getTxtCedula().clear();
        view.getTxtTelefono().clear();
        view.getTxtCorreo().clear();
        view.getCmbZona().setValue(null);
        view.getChkExoticos().setSelected(false);
        view.getLstCategorias().getSelectionModel().clearSelection();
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
