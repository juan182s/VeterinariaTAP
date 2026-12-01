package veterinaria.view.componentes;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Clase de utilidades para mostrar ventanas emergentes (error, informacion y
 * confirmacion) con el mismo formato en todo el programa.
 */
public final class Alertas {

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private Alertas() {
    }

    /**
     * Muestra una ventana de error con boton OK y espera a que se cierre.
     *
     * @param mensaje texto a mostrar
     */
    public static void error(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje, ButtonType.OK);
        alerta.setTitle("Veterinaria");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    /**
     * Muestra una ventana informativa con boton OK y espera a que se cierre.
     *
     * @param mensaje texto a mostrar
     */
    public static void info(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setTitle("Veterinaria");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    /**
     * Muestra una ventana de confirmacion con OK y Cancelar.
     *
     * @param mensaje pregunta a mostrar
     * @return true si se presiono OK
     */
    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(boton -> boton == ButtonType.OK).isPresent();
    }
}
