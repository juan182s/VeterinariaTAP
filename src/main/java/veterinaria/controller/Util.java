package veterinaria.controller;

/**
 * Utilidades compartidas por los controladores.
 */
public final class Util {

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private Util() {
    }

    /**
     * Devuelve null cuando el texto esta vacio, para guardar NULL en la base.
     *
     * @param valor valor escrito por el usuario
     * @return el resultado
     */
    public static String textoONull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
