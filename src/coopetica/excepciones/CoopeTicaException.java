package coopetica.excepciones;

/**
 * Excepción de negocio del sistema CoopeTica.
 * Se lanza cuando una operación viola una regla de negocio, cuando un dato de
 * entrada es inválido o cuando falla la lectura o escritura de los archivos de datos.
 * Es una excepción verificada: obliga a quien llama a decidir qué mostrarle a la persona usuaria.
 */
public class CoopeTicaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje pensado para mostrarse a la persona usuaria.
     *
     * @param mensaje descripción del problema, en lenguaje de la cooperativa
     */
    public CoopeTicaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción conservando la causa original (por ejemplo, un NumberFormatException).
     *
     * @param mensaje descripción del problema, en lenguaje de la cooperativa
     * @param causa excepción original que provocó el problema
     */
    public CoopeTicaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
