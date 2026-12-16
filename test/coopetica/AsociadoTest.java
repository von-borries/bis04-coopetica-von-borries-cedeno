package coopetica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de los aportes y de la igualdad de asociados (reglas 4 y 5). */
class AsociadoTest {

    private Asociado asociado;

    @BeforeEach
    void preparar() {
        asociado = new Asociado("101230456", "A-001", "Ana Mora", new Sucursal("SJ", "San José"), 0.0);
    }

    @Test
    void depositarAporteSumaAlSaldo() throws CoopeTicaException {
        asociado.depositarAporte(15000.50);
        assertEquals(15000.50, asociado.getSaldoAportes(), 0.001);
    }

    @Test
    void depositarMontoCeroLanzaExcepcion() {
        assertThrows(CoopeTicaException.class, () -> asociado.depositarAporte(0));
    }

    @Test
    void depositarMontoNegativoLanzaExcepcion() {
        assertThrows(CoopeTicaException.class, () -> asociado.depositarAporte(-500));
    }

    @Test
    void retirarMasDelSaldoLanzaExcepcionYNoCambiaElSaldo() throws CoopeTicaException {
        asociado.depositarAporte(1000);
        assertThrows(CoopeTicaException.class, () -> asociado.retirarAporte(1000.01));
        assertEquals(1000, asociado.getSaldoAportes(), 0.001);
    }

    @Test
    void retirarTodoElSaldoEsValido() throws CoopeTicaException {
        asociado.depositarAporte(1000);
        asociado.retirarAporte(1000);
        assertEquals(0, asociado.getSaldoAportes(), 0.001);
    }

    @Test
    void dosAsociadosConLaMismaCedulaSonIguales() {
        Asociado otro = new Asociado("101230456", "A-099", "Otro Nombre", new Sucursal("HE", "Heredia"), 0);
        assertEquals(asociado, otro);
        assertEquals(asociado.hashCode(), otro.hashCode());
    }

    @Test
    void asociadosConDistintaCedulaNoSonIguales() {
        Asociado otro = new Asociado("202340567", "A-002", "Luis Soto", new Sucursal("SJ", "San José"), 0);
        assertNotEquals(asociado, otro);
    }
}
