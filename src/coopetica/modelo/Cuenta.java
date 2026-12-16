package coopetica.modelo;

import coopetica.excepciones.CoopeTicaException;
import coopetica.util.Validador;
import java.util.Objects;

/**
 * Cuenta de un asociado. Clase abstracta: define lo común (número, titular, saldo,
 * depósito y retiro) y deja que cada tipo de cuenta decida cuánto puede retirarse
 * y cuál es su movimiento mensual. Es la raíz de la jerarquía de generalización
 * {@link CuentaAhorro} y {@link CuentaCorriente}.
 */
public abstract class Cuenta implements Persistible {

    private final String numero;
    private final Asociado titular;
    private double saldo;

    /**
     * Crea la cuenta y la agrega a la lista de cuentas del titular.
     *
     * @param numero número único de la cuenta
     * @param titular asociado dueño de la cuenta
     * @param saldoInicial saldo con el que nace la cuenta
     */
    protected Cuenta(String numero, Asociado titular, double saldoInicial) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial;
        titular.agregarCuenta(this);
    }

    /**
     * Devuelve el número de cuenta.
     *
     * @return el número
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Devuelve el titular.
     *
     * @return el asociado dueño de la cuenta
     */
    public Asociado getTitular() {
        return titular;
    }

    /**
     * Devuelve el saldo actual.
     *
     * @return el saldo
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Deposita dinero en la cuenta.
     *
     * @param monto monto a depositar; debe ser mayor que cero
     * @throws CoopeTicaException si el monto no es válido
     */
    public void depositar(double monto) throws CoopeTicaException {
        Validador.verificarMontoPositivo(monto);
        saldo = Validador.redondear(saldo + monto);
    }

    /**
     * Retira dinero de la cuenta. La misma llamada se comporta distinto según el tipo
     * de cuenta, porque cada una define su {@link #getSaldoMinimoPermitido()}.
     *
     * @param monto monto a retirar; debe ser mayor que cero
     * @throws CoopeTicaException si el monto no es válido o el retiro supera lo permitido
     */
    public void retirar(double monto) throws CoopeTicaException {
        Validador.verificarMontoPositivo(monto);
        if (saldo - monto < getSaldoMinimoPermitido()) {
            throw new CoopeTicaException("Fondos insuficientes en la cuenta " + numero + ".");
        }
        saldo = Validador.redondear(saldo - monto);
    }

    /**
     * Saldo más bajo al que puede llegar la cuenta después de un retiro.
     *
     * @return 0 para una cuenta sin sobregiro, o un valor negativo si se permite sobregiro
     */
    protected abstract double getSaldoMinimoPermitido();

    /**
     * Nombre del tipo de cuenta, tal como se guarda en el archivo.
     *
     * @return "AHORRO" o "CORRIENTE"
     */
    public abstract String getTipo();

    /**
     * Movimiento mensual de la cuenta: positivo si es un rendimiento, negativo si es un cargo.
     *
     * @return el monto del movimiento mensual
     */
    public abstract double calcularMovimientoMensual();

    /**
     * Dos cuentas son iguales si tienen el mismo número.
     *
     * @param otro objeto a comparar
     * @return true si es una cuenta con el mismo número
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cuenta)) {
            return false;
        }
        return numero.equals(((Cuenta) otro).numero);
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return el hash del número de cuenta
     */
    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    /**
     * Texto descriptivo de la cuenta.
     *
     * @return tipo, número y saldo
     */
    @Override
    public String toString() {
        return getTipo() + " " + numero + " (saldo " + String.format(java.util.Locale.US, "%,.2f", saldo) + ")";
    }

    /**
     * Línea de archivo: tipo;número;cédulaTitular;saldo.
     *
     * @return la línea a guardar
     */
    @Override
    public String toLinea() {
        return getTipo() + SEPARADOR + numero + SEPARADOR + titular.getCedula() + SEPARADOR + saldo;
    }
}
