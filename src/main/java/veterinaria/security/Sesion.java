package veterinaria.security;

import veterinaria.model.Usuario;

/**
 * Guarda el usuario (veterinario o dueno) que inicio sesion mientras la app esta abierta.
 */
public final class Sesion {

    /** Cuenta con sesion iniciada, o null si no hay sesion. */
    private static Usuario usuarioActual;

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private Sesion() {
    }

    /**
     * Guarda la cuenta que acaba de iniciar sesion.
     *
     * @param usuario cuenta que inicio sesion
     */
    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    /**
     * Borra la sesion actual.
     */
    public static void cerrar() {
        usuarioActual = null;
    }

    /**
     * Indica si hay alguien con sesion iniciada.
     *
     * @return true si hay sesion activa
     */
    public static boolean activa() {
        return usuarioActual != null;
    }

    /**
     * Devuelve la cuenta con sesion iniciada.
     *
     * @return la cuenta actual o null
     */
    public static Usuario getUsuario() {
        return usuarioActual;
    }

    /**
     * Devuelve el id del veterinario con sesion iniciada.
     *
     * @return id del veterinario, o 0 si no hay sesion o es un dueno
     */
    public static int getIdVeterinario() {
        return usuarioActual == null ? 0 : usuarioActual.getIdVeterinario();
    }

    /**
     * Devuelve el nombre de quien inicio sesion.
     *
     * @return nombre, o texto vacio si no hay sesion
     */
    public static String getNombreVeterinario() {
        return usuarioActual == null ? "" : usuarioActual.getVeterinarioNombre();
    }

    /**
     * Indica si quien inicio sesion es un dueno.
     *
     * @return true si la cuenta es de rol DUENIO
     */
    public static boolean esDuenio() {
        return usuarioActual != null && usuarioActual.esDuenio();
    }

    /**
     * Devuelve el id del dueno con sesion iniciada.
     *
     * @return id del dueno, o 0 si no hay sesion o es un veterinario
     */
    public static int getIdDuenio() {
        return usuarioActual == null ? 0 : usuarioActual.getIdDuenio();
    }

    /**
     * Nombre de quien inicio sesion (veterinario o dueno).
     *
     * @return el resultado
     */
    public static String getNombre() {
        return usuarioActual == null ? "" : usuarioActual.getNombre();
    }
}
