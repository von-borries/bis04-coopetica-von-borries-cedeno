package coopetica.modelo;

/**
 * Cuenta de ahorro: no admite sobregiro y genera un rendimiento mensual sobre el saldo.
 */
public class CuentaAhorro extends Cuenta {

    /** Tasa de rendimiento mensual sobre el saldo (0,5 %). */
    public static final double TASA_MENSUAL = 0.005;

    /**
     * Crea una cuenta de ahorro.
     *
     * @param numero número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo inicial
     */
    public CuentaAhorro(String numero, Asociado titular, double saldoInicial) {
        super(numero, titular, saldoInicial);
    }

    /**
     * La cuenta de ahorro nunca puede quedar con saldo negativo.
     *
     * @return 0
     */
    @Override
    protected double getSaldoMinimoPermitido() {
        return 0;
    }

    /**
     * Devuelve el tipo de cuenta.
     *
     * @return "AHORRO"
     */
    @Override
    public String getTipo() {
        return "AHORRO";
    }

    /**
     * Rendimiento mensual: saldo por {@link #TASA_MENSUAL}.
     *
     * @return el rendimiento (positivo)
     */
    @Override
    public double calcularMovimientoMensual() {
        return Math.round(getSaldo() * TASA_MENSUAL * 100.0) / 100.0;
    }
}
