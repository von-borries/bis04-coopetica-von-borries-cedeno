package coopetica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Sucursal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de la jerarquía Cuenta y de su polimorfismo. */
class CuentaTest {

    private Asociado titular;

    @BeforeEach
    void preparar() {
        titular = new Asociado("101230456", "A-001", "Ana Mora", new Sucursal("SJ", "San José"), 0.0);
    }

    @Test
    void cuentaAhorroNoPermiteSaldoNegativo() throws CoopeTicaException {
        Cuenta ahorro = new CuentaAhorro("AH-0001", titular, 10000);
        assertThrows(CoopeTicaException.class, () -> ahorro.retirar(10000.01));
        assertEquals(10000, ahorro.getSaldo(), 0.001);
    }

    @Test
    void cuentaCorrientePermiteSobregiroLimitado() throws CoopeTicaException {
        Cuenta corriente = new CuentaCorriente("CC-0001", titular, 1000);
        corriente.retirar(30000);
        assertEquals(-29000, corriente.getSaldo(), 0.001);
        assertThrows(CoopeTicaException.class, () -> corriente.retirar(30000));
    }

    @Test
    void laMismaLlamadaSeComportaDistintoSegunElTipo() throws CoopeTicaException {
        Cuenta ahorro = new CuentaAhorro("AH-0001", titular, 0);
        Cuenta corriente = new CuentaCorriente("CC-0001", titular, 0);
        assertThrows(CoopeTicaException.class, () -> ahorro.retirar(100));
        corriente.retirar(100); // la corriente acepta el mismo retiro gracias al sobregiro
        assertEquals(-100, corriente.getSaldo(), 0.001);
    }

    @Test
    void depositarMontoNegativoLanzaExcepcion() {
        Cuenta ahorro = new CuentaAhorro("AH-0001", titular, 0);
        assertThrows(CoopeTicaException.class, () -> ahorro.depositar(-1));
    }

    @Test
    void movimientoMensualDependeDelTipo() {
        Cuenta ahorro = new CuentaAhorro("AH-0001", titular, 100000);
        Cuenta corriente = new CuentaCorriente("CC-0001", titular, 100000);
        assertEquals(500.0, ahorro.calcularMovimientoMensual(), 0.001);
        assertEquals(-1500.0, corriente.calcularMovimientoMensual(), 0.001);
    }

    @Test
    void elAsociadoPuedeTenerVariasCuentas() {
        new CuentaAhorro("AH-0001", titular, 0);
        new CuentaCorriente("CC-0001", titular, 0);
        assertEquals(2, titular.getCuentas().size());
    }
}
