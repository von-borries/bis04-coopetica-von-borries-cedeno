package coopetica.interes;

/**
 * Interés sobre saldos: la tasa se aplica cada mes al capital que todavía se debe,
 * suponiendo que el capital se amortiza en partes iguales.
 * Fórmula: interés = monto × tasaMensual × (n + 1) / 2.
 */
public class InteresSaldoDecreciente implements PoliticaInteres {

    /** Tasa anual del 9 %, menor que la simple porque se cobra sobre el saldo. */
    public static final double TASA_ANUAL = 0.09;

    /** Crea la política de interés sobre saldos. */
    public InteresSaldoDecreciente() {
        // Sin estado: la tasa es una constante.
    }

    /**
     * Devuelve el nombre de la política.
     *
     * @return "DECRECIENTE"
     */
    @Override
    public String getNombre() {
        return "DECRECIENTE";
    }

    /**
     * Devuelve la descripción de la política.
     *
     * @return descripción con la tasa aplicada
     */
    @Override
    public String getDescripcion() {
        return "Interés del 9 % anual sobre el saldo pendiente";
    }

    /**
     * Calcula el interés sobre saldos decrecientes.
     *
     * @param monto capital prestado
     * @param plazoMeses cantidad de meses
     * @return el interés total
     */
    @Override
    public double calcularInteresTotal(double monto, int plazoMeses) {
        double tasaMensual = TASA_ANUAL / 12.0;
        return monto * tasaMensual * (plazoMeses + 1) / 2.0;
    }
}
