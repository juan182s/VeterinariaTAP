package veterinaria;

import javafx.application.Application;


/**
 * Punto de entrada del programa: lanza la aplicacion JavaFX {@link VeterinariaApplication}.
 */
public final class MainApp {

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private MainApp() {
    }

    /**
     * Arranca la aplicacion JavaFX.
     *
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        Application.launch(VeterinariaApplication.class, args);
    }
}
