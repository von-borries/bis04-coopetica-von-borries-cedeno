package coopetica.modelo;

/**
 * Cuenta corriente: admite un sobregiro limitado y cobra una comisión mensual fija.
 */
public class CuentaCorriente extends Cuenta {

    /** Sobregiro máximo permitido, en colones. */
    public static final double LIMITE_SOBREGIRO = 50_000.0;

    /** Comisión mensual de manejo, en colones. */
    public static final double COMISION_MENSUAL = 1_500.0;

    /**
     * Crea una cuenta corriente.
     *
     * @param numero número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo inicial
     */
    public CuentaCorriente(String numero, Asociado titular, double saldoInicial) {
        super(numero, titular, saldoInicial);
    }

    /**
     * La cuenta corriente puede llegar hasta el límite de sobregiro.
     *
     * @return el límite de sobregiro en negativo
     */
    @Override
    protected double getSaldoMinimoPermitido() {
        return -LIMITE_SOBREGIRO;
    }

    /**
     * Devuelve el tipo de cuenta.
     *
     * @return "CORRIENTE"
     */
    @Override
    public String getTipo() {
        return "CORRIENTE";
    }

    /**
     * Cargo mensual por manejo de la cuenta.
     *
     * @return la comisión mensual, en negativo
     */
    @Override
    public double calcularMovimientoMensual() {
        return -COMISION_MENSUAL;
    }
}
