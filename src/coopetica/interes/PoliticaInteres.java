package coopetica.interes;

/**
 * Patrón Estrategia: define cómo se calcula el interés de un préstamo.
 * Cada implementación es una política intercambiable; {@code Prestamo} no sabe cuál usa.
 */
public interface PoliticaInteres {

    /**
     * Nombre corto de la política, tal como se guarda en el archivo de préstamos.
     *
     * @return el nombre de la política
     */
    String getNombre();

    /**
     * Descripción de la política, pensada para mostrarse a la persona usuaria.
     *
     * @return la descripción
     */
    String getDescripcion();

    /**
     * Calcula el interés total que se cobra durante todo el plazo.
     *
     * @param monto capital prestado
     * @param plazoMeses cantidad de meses del préstamo
     * @return el interés total
     */
    double calcularInteresTotal(double monto, int plazoMeses);
}
