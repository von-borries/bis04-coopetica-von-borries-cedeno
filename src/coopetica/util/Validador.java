package coopetica.util;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Persistible;

/**
 * Validaciones de entrada reutilizables. Toda cadena que escribe la persona usuaria
 * pasa por esta clase antes de usarse; si algo es inválido se lanza una
 * {@link CoopeTicaException} con un mensaje comprensible.
 */
public final class Validador {

    /** Monto máximo aceptado en cualquier operación, para evitar errores de digitación. */
    public static final double MONTO_MAXIMO = 1_000_000_000.0;

    /** Plazo máximo de un préstamo, en meses. */
    public static final int PLAZO_MAXIMO = 120;

    private Validador() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Verifica que un texto no esté vacío ni contenga el separador de archivos.
     *
     * @param valor texto digitado
     * @param campo nombre del campo, usado en el mensaje de error
     * @return el texto sin espacios al inicio ni al final
     * @throws CoopeTicaException si el texto está vacío o contiene punto y coma
     */
    public static String textoObligatorio(String valor, String campo) throws CoopeTicaException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new CoopeTicaException("El campo " + campo + " es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.contains(Persistible.SEPARADOR)) {
            throw new CoopeTicaException("El campo " + campo + " no puede contener el carácter ';'.");
        }
        return limpio;
    }

    /**
     * Valida una cédula: solo dígitos, entre 9 y 12 caracteres.
     *
     * @param valor cédula digitada
     * @return la cédula validada, sin espacios
     * @throws CoopeTicaException si no cumple el formato
     */
    public static String cedula(String valor) throws CoopeTicaException {
        String limpio = textoObligatorio(valor, "cédula");
        if (!limpio.matches("\\d{9,12}")) {
            throw new CoopeTicaException("La cédula debe tener entre 9 y 12 dígitos, sin guiones ni espacios.");
        }
        return limpio;
    }

    /**
     * Valida el código de una sucursal: letras y números, entre 2 y 10 caracteres.
     *
     * @param valor código digitado
     * @return el código en mayúsculas
     * @throws CoopeTicaException si no cumple el formato
     */
    public static String codigo(String valor) throws CoopeTicaException {
        String limpio = textoObligatorio(valor, "código");
        if (!limpio.matches("[A-Za-z0-9]{2,10}")) {
            throw new CoopeTicaException("El código debe tener de 2 a 10 letras o números, sin espacios.");
        }
        return limpio.toUpperCase();
    }

    /**
     * Valida el número de asociado: letras, números o guion, hasta 15 caracteres.
     *
     * @param valor número digitado
     * @return el número en mayúsculas
     * @throws CoopeTicaException si no cumple el formato
     */
    public static String numeroAsociado(String valor) throws CoopeTicaException {
        String limpio = textoObligatorio(valor, "número de asociado");
        if (!limpio.matches("[A-Za-z0-9-]{1,15}")) {
            throw new CoopeTicaException("El número de asociado solo admite letras, números y guion (máximo 15).");
        }
        return limpio.toUpperCase();
    }

    /**
     * Convierte un texto en un monto positivo con hasta dos decimales.
     * Se acepta coma o punto como separador decimal, pero no separadores de miles.
     *
     * @param valor texto digitado
     * @param campo nombre del campo, usado en el mensaje de error
     * @return el monto como número
     * @throws CoopeTicaException si no es un número, no es positivo o excede {@link #MONTO_MAXIMO}
     */
    public static double monto(String valor, String campo) throws CoopeTicaException {
        String texto = textoObligatorio(valor, campo);
        if (!texto.contains(".")) {
            texto = texto.replace(',', '.');
        }
        if (!texto.matches("\\d+(\\.\\d{1,2})?")) {
            throw new CoopeTicaException("El campo " + campo + " debe ser un número positivo con hasta dos decimales.");
        }
        double numero;
        try {
            numero = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new CoopeTicaException("El campo " + campo + " no es un número válido.", e);
        }
        verificarMontoPositivo(numero);
        return numero;
    }

    /**
     * Convierte un texto en un entero positivo.
     *
     * @param valor texto digitado
     * @param campo nombre del campo, usado en el mensaje de error
     * @return el entero
     * @throws CoopeTicaException si no es un entero mayor que cero
     */
    public static int enteroPositivo(String valor, String campo) throws CoopeTicaException {
        String texto = textoObligatorio(valor, campo);
        int numero;
        try {
            numero = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new CoopeTicaException("El campo " + campo + " debe ser un número entero.", e);
        }
        if (numero <= 0) {
            throw new CoopeTicaException("El campo " + campo + " debe ser mayor que cero.");
        }
        return numero;
    }

    /**
     * Regla de negocio 4: no se permiten montos en cero, negativos ni absurdamente grandes.
     *
     * @param monto monto a verificar
     * @throws CoopeTicaException si el monto es cero, negativo, no numérico o mayor que {@link #MONTO_MAXIMO}
     */
    public static void verificarMontoPositivo(double monto) throws CoopeTicaException {
        if (Double.isNaN(monto) || Double.isInfinite(monto) || monto <= 0) {
            throw new CoopeTicaException("El monto debe ser mayor que cero.");
        }
        if (monto > MONTO_MAXIMO) {
            throw new CoopeTicaException("El monto excede el máximo permitido.");
        }
    }

    /**
     * Redondea un valor a dos decimales.
     *
     * @param valor valor a redondear
     * @return el valor con dos decimales
     */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
