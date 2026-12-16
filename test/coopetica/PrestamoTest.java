package coopetica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import coopetica.excepciones.CoopeTicaException;
import coopetica.interes.InteresSaldoDecreciente;
import coopetica.interes.InteresSimple;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de generación de cuotas, préstamo único y anulación (reglas 2 y 3). */
class PrestamoTest {

    private Asociado asociado;

    @BeforeEach
    void preparar() {
        asociado = new Asociado("101230456", "A-001", "Ana Mora", new Sucursal("SJ", "San José"), 0.0);
    }

    @Test
    void generaUnaCuotaPorMesConFechasConsecutivas() throws CoopeTicaException {
        Prestamo p = new Prestamo(1, asociado, 120000, 6, LocalDate.of(2026, 1, 31), new InteresSimple());
        assertEquals(6, p.getCuotas().size());
        assertEquals(LocalDate.of(2026, 2, 28), p.getCuotas().get(0).getFechaVencimiento());
        assertEquals(LocalDate.of(2026, 7, 31), p.getCuotas().get(5).getFechaVencimiento());
        assertEquals(1, p.getCuotas().get(0).getNumero());
    }

    @Test
    void laSumaDeLasCuotasEsCapitalMasInteres() throws CoopeTicaException {
        Prestamo p = new Prestamo(1, asociado, 100000, 12, LocalDate.of(2026, 1, 1), new InteresSimple());
        assertEquals(112000.0, p.getTotalAPagar(), 0.001);
    }

    @Test
    void laPoliticaDecrecienteCobraMenosInteresQueLaSimple() {
        double simple = new InteresSimple().calcularInteresTotal(100000, 12);
        double decreciente = new InteresSaldoDecreciente().calcularInteresTotal(100000, 12);
        assertTrue(decreciente < simple);
    }

    @Test
    void unAsociadoNoPuedeTenerDosPrestamosActivos() throws CoopeTicaException {
        new Prestamo(1, asociado, 50000, 6, LocalDate.of(2026, 1, 1), new InteresSimple());
        assertThrows(CoopeTicaException.class,
                () -> new Prestamo(2, asociado, 30000, 3, LocalDate.of(2026, 1, 1), new InteresSimple()));
        assertEquals(1, asociado.getPrestamos().size());
    }

    @Test
    void despuesDeAnularPuedeSolicitarOtroPrestamo() throws CoopeTicaException {
        Prestamo primero = new Prestamo(1, asociado, 50000, 6, LocalDate.of(2026, 1, 1), new InteresSimple());
        primero.anular();
        Prestamo segundo = new Prestamo(2, asociado, 30000, 3, LocalDate.of(2026, 1, 1), new InteresSimple());
        assertEquals(segundo, asociado.getPrestamoActivo());
    }

    @Test
    void anularUnPrestamoAnulaSusCuotasPendientes() throws CoopeTicaException {
        Prestamo p = new Prestamo(1, asociado, 60000, 4, LocalDate.of(2026, 1, 1), new InteresSimple());
        p.pagarCuota(1);
        p.anular();
        assertEquals(EstadoPrestamo.ANULADO, p.getEstado());
        assertEquals(EstadoCuota.PAGADA, p.getCuotas().get(0).getEstado());
        for (Cuota c : p.getCuotas().subList(1, 4)) {
            assertEquals(EstadoCuota.ANULADA, c.getEstado());
        }
        assertNull(asociado.getPrestamoActivo());
    }

    @Test
    void pagarTodasLasCuotasCancelaElPrestamo() throws CoopeTicaException {
        Prestamo p = new Prestamo(1, asociado, 60000, 3, LocalDate.of(2026, 1, 1), new InteresSimple());
        p.pagarCuota(1);
        p.pagarCuota(2);
        assertEquals(EstadoPrestamo.ACTIVO, p.getEstado());
        p.pagarCuota(3);
        assertEquals(EstadoPrestamo.CANCELADO, p.getEstado());
        assertEquals(0.0, p.getSaldoPendiente(), 0.001);
    }

    @Test
    void noSePuedePagarDosVecesLaMismaCuota() throws CoopeTicaException {
        Prestamo p = new Prestamo(1, asociado, 60000, 3, LocalDate.of(2026, 1, 1), new InteresSimple());
        p.pagarCuota(1);
        assertThrows(CoopeTicaException.class, () -> p.pagarCuota(1));
    }

    @Test
    void plazoInvalidoLanzaExcepcion() {
        assertThrows(CoopeTicaException.class,
                () -> new Prestamo(1, asociado, 60000, 0, LocalDate.of(2026, 1, 1), new InteresSimple()));
    }
}
