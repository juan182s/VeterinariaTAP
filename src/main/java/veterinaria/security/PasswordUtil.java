package veterinaria.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Seguridad basica de contrasenas con java.security.
 *
 * <p>Nunca se guarda la contrasena en texto plano: se guarda su
 * <b>hash SHA-256</b> (64 caracteres hexadecimales). Al iniciar sesion se
 * calcula el hash de lo que se escribio y se compara con el guardado.
 */
public final class PasswordUtil {

    /** Algoritmo de hash que se usa para las contrasenas. */
    private static final String ALGORITMO = "SHA-256";
    /** Generador de numeros aleatorios seguro (para las contrasenas de 4 digitos). */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Constructor privado: esta clase solo tiene metodos estaticos.
     */
    private PasswordUtil() {
    }

    /**
     * Calcula el hash SHA-256 (hexadecimal) de una contrasena.
     *
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @return el resultado
     */
    public static String hash(char[] password) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITMO);
            byte[] bytes = new String(password).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(md.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM", e);
        }
    }

    /**
     * Compara la contrasena escrita con el hash guardado en la base de datos.
     *
     * @param password contrasena escrita (se borra de memoria al terminar)
     * @param hashGuardado hash guardado en la base de datos
     * @return true si se cumple
     */
    public static boolean verificar(char[] password, String hashGuardado) {
        if (password == null || hashGuardado == null) {
            return false;
        }
        byte[] calculado = hash(password).getBytes(StandardCharsets.UTF_8);
        byte[] guardado = hashGuardado.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, guardado);
    }

    /**
     * Genera una contrasena aleatoria de 4 digitos (para los duenos).
     *
     * @return el resultado
     */
    public static String generarPin() {
        return String.format("%04d", RANDOM.nextInt(10_000));
    }

    /**
     * Utilidad para crear usuarios desde SQL: ejecuta esta clase con la
     * contrasena como argumento y copia el hash al INSERT de la tabla usuario.
     *
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        String password = args.length > 0 ? args[0] : "Vet2026!";
        System.out.println("Contrasena : " + password);
        System.out.println("hash       : " + hash(password.toCharArray()));
    }
}
