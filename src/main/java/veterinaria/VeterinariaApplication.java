package veterinaria;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import veterinaria.controller.LoginController;
import veterinaria.controller.MainController;
import veterinaria.controller.PortalDuenioController;
import veterinaria.security.Sesion;
import veterinaria.view.LoginView;
import veterinaria.view.MainView;
import veterinaria.view.PortalDuenioView;

import java.net.URL;

/**
 * Aplicacion JavaFX. Muestra primero el inicio de sesion y despues la ventana
 * del veterinario o el portal del dueno, segun quien inicio sesion.
 */
public class VeterinariaApplication extends Application {

    /** Ventana principal de la aplicacion. */
    private Stage stage;

    /**
     * Lo llama JavaFX al iniciar: muestra la pantalla de inicio de sesion.
     *
     * @param stage ventana principal que crea JavaFX
     */
    @Override
    public void start(Stage stage) {
        this.stage = stage;
        mostrarLogin();
        stage.show();
    }

    /**
     * Muestra la pantalla de inicio de sesion y registro de doctores.
     */
    private void mostrarLogin() {
        LoginView view = new LoginView();
        new LoginController(view, this::mostrarPrincipal);

        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setScene(crearEscena(view.getRoot(), 960, 640));
        stage.setTitle("Veterinaria · Iniciar sesión");
        stage.setResizable(false);
        stage.centerOnScreen();
        view.mostrarLogin();
    }

    /**
     * Se ejecuta despues de un inicio de sesion correcto. Nadie entra sin sesion:
     * si no hay sesion activa regresa al login. Los duenos solo ven su portal de citas;
     * los veterinarios ven la ventana completa con el menu lateral.
     */
    private void mostrarPrincipal() {
        if (!Sesion.activa()) {
            mostrarLogin();
            return;
        }

        if (Sesion.esDuenio()) {
            mostrarPortalDuenio();
            return;
        }

        MainView view = new MainView(Sesion.getNombreVeterinario());
        MainController controller = new MainController(view, this::cerrarSesion);

        stage.setResizable(true);
        stage.setScene(crearEscena(view.getRoot(), 1250, 760));
        stage.setTitle("Veterinaria · " + Sesion.getNombreVeterinario());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.centerOnScreen();

        controller.cargarTodo();
    }

    /**
     * Muestra la ventana de solo lectura del dueno con sus citas.
     */
    private void mostrarPortalDuenio() {
        PortalDuenioView view = new PortalDuenioView(Sesion.getNombre());
        PortalDuenioController controller = new PortalDuenioController(view, this::cerrarSesion);

        stage.setResizable(true);
        stage.setScene(crearEscena(view.getRoot(), 1050, 700));
        stage.setTitle("Veterinaria · Mis citas · " + Sesion.getNombre());
        stage.setMinWidth(850);
        stage.setMinHeight(560);
        stage.centerOnScreen();

        controller.cargar();
    }

    /**
     * Cierra la sesion y regresa a la pantalla de inicio de sesion.
     */
    private void cerrarSesion() {
        Sesion.cerrar();
        mostrarLogin();
    }

    /**
     * Crea una escena con la hoja de estilos app.css.
     *
     * @param raiz nodo raiz de la pantalla
     * @param ancho ancho en pixeles
     * @param alto alto en pixeles
     * @return la escena lista para mostrarse
     */
    private Scene crearEscena(Parent raiz, double ancho, double alto) {
        Scene scene = new Scene(raiz, ancho, alto);
        URL css = VeterinariaApplication.class.getResource("/css/app.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        return scene;
    }
}
