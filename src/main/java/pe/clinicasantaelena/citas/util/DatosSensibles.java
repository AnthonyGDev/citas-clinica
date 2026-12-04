package pe.clinicasantaelena.citas.util;

import org.apache.commons.lang3.StringUtils;

/**
 * Enmascara datos personales antes de escribirlos en los logs (Ley N.° 29733).
 * Ejemplo: DNI {@code 72345678} &rarr; {@code 72****78}; correo
 * {@code maria.torres@gmail.com} &rarr; {@code ma***@gmail.com}.
 */
public final class DatosSensibles {

    private DatosSensibles() { }

    /**
     * @param dni DNI completo
     * @return DNI con los 4 digitos centrales ocultos
     */
    public static String enmascararDni(String dni) {
        if (StringUtils.length(dni) < 4) {
            return "****";
        }
        return StringUtils.overlay(dni, StringUtils.repeat('*', dni.length() - 4), 2, dni.length() - 2);
    }

    /**
     * @param correo correo completo
     * @return correo con el usuario parcialmente oculto
     */
    public static String enmascararCorreo(String correo) {
        String limpio = paraLog(correo);
        if (StringUtils.isBlank(limpio) || !limpio.contains("@")) {
            return "***";
        }
        String usuario = StringUtils.substringBefore(limpio, "@");
        String dominio = StringUtils.substringAfter(limpio, "@");
        return StringUtils.left(usuario, 2) + "***@" + dominio;
    }

    /**
     * Neutraliza la inyeccion de lineas en el log (hallazgo H01, FindSecBugs CRLF_INJECTION_LOGS):
     * un usuario que escribe saltos de linea en el login podria falsificar entradas del log.
     *
     * @param texto dato ingresado por el usuario
     * @return el texto sin caracteres de control
     */
    public static String paraLog(String texto) {
        return texto == null ? null : texto.replaceAll("[\\r\\n\\t\\p{Cntrl}]", "_");
    }
}
