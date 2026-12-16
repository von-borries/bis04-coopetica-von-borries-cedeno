package coopetica.interes;

import coopetica.excepciones.CoopeTicaException;

/**
 * Crea la política de interés a partir de su nombre. Se usa al solicitar un préstamo
 * desde la interfaz y al leer los préstamos guardados.
 */
public final class FabricaPoliticas {

    private FabricaPoliticas() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Nombres de las políticas disponibles.
     *
     * @return arreglo con los nombres
     */
    public static String[] nombresDisponibles() {
        return new String[] {"SIMPLE", "DECRECIENTE"};
    }

    /**
     * Crea la política indicada.
     *
     * @param nombre nombre de la política ("SIMPLE" o "DECRECIENTE")
     * @return la política correspondiente
     * @throws CoopeTicaException si el nombre no corresponde a ninguna política
     */
    public static PoliticaInteres crear(String nombre) throws CoopeTicaException {
        if ("SIMPLE".equals(nombre)) {
            return new InteresSimple();
        }
        if ("DECRECIENTE".equals(nombre)) {
            return new InteresSaldoDecreciente();
        }
        throw new CoopeTicaException("Política de interés desconocida: " + nombre);
    }
}
