package veterinaria.controller;

import veterinaria.view.MainView;
import veterinaria.view.componentes.Alertas;

/**
 * Controlador (MVC) de la seccion main: atiende los eventos de la vista
 * y usa los DAO para leer y guardar datos.
 */
public class MainController {

    /** Vista que controla este controlador. */
    private final MainView view;
    /** Dueno controller. */
    private final DuenioController duenioController;
    /** Mascota controller. */
    private final MascotaController mascotaController;
    /** Veterinario controller. */
    private final VeterinarioController veterinarioController;
    /** Cita controller. */
    private final CitaController citaController;
    /** Estadisticas controller. */
    private final EstadisticasController estadisticasController;

    /**
     * Crea los controladores de cada seccion y conecta el menu lateral:
     * cada boton muestra su panel y recarga sus datos.
     *
     * @param view vista que controla
     * @param alCerrarSesion accion a ejecutar al cerrar sesion
     */
    public MainController(MainView view, Runnable alCerrarSesion) {
        this.view = view;
        duenioController = new DuenioController(view.getDuenioView(), view::setEstado);
        mascotaController = new MascotaController(view.getMascotaView(), view::setEstado);
        veterinarioController = new VeterinarioController(view.getVeterinarioView(), view::setEstado);
        citaController = new CitaController(view.getCitaView(), view::setEstado);
        estadisticasController = new EstadisticasController(view.getEstadisticasView(), view::setEstado);

        for (int i = 0; i < view.getBotonesMenu().size(); i++) {
            final int seccion = i;
            view.getBotonesMenu().get(i).setOnAction(evento -> abrir(seccion));
        }

        view.getBtnCerrarSesion().setOnAction(evento -> {
            if (Alertas.confirmar("¿Cerrar la sesión?")) {
                alCerrarSesion.run();
            }
        });
    }

    /**
     * Muestra una seccion y recarga sus datos.
     *
     * @param seccion numero de seccion (constantes CITAS, ESTADISTICAS...)
     */
    private void abrir(int seccion) {
        view.mostrarSeccion(seccion);
        switch (seccion) {
            case MainView.CITAS -> citaController.cargar();
            case MainView.ESTADISTICAS -> estadisticasController.cargar();
            case MainView.MASCOTAS -> mascotaController.cargar();
            case MainView.DUENIOS -> duenioController.cargar();
            case MainView.VETERINARIOS -> veterinarioController.cargar();
            default -> {
            }
        }
    }

    /**
     * Carga los datos de todas las secciones al abrir la ventana.
     */
    public void cargarTodo() {
        duenioController.cargar();
        mascotaController.cargar();
        veterinarioController.cargar();
        estadisticasController.cargar();
        citaController.cargar();
    }
}
