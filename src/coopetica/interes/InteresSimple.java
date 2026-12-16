package coopetica.interes;

/**
 * Interés simple: se cobra una tasa anual fija sobre el capital original durante todo el plazo.
 * Fórmula: interés = monto × tasaAnual × (meses / 12).
 */
public class InteresSimple implements PoliticaInteres {

    /** Tasa anual del 12 %. */
    public static final double TASA_ANUAL = 0.12;

    /** Crea la política de interés simple. */
    public InteresSimple() {
        // Sin estado: la tasa es una constante.
    }

    /**
     * Devuelve el nombre de la política.
     *
     * @return "SIMPLE"
     */
    @Override
    public String getNombre() {
        return "SIMPLE";
    }

    /**
     * Devuelve la descripción de la política.
     *
     * @return descripción con la tasa aplicada
     */
    @Override
    public String getDescripcion() {
        return "Interés simple del 12 % anual sobre el monto original";
    }

    /**
     * Calcula el interés simple.
     *
     * @param monto capital prestado
     * @param plazoMeses cantidad de meses
     * @return el interés total
     */
    @Override
    public double calcularInteresTotal(double monto, int plazoMeses) {
        return monto * TASA_ANUAL * plazoMeses / 12.0;
    }
}
