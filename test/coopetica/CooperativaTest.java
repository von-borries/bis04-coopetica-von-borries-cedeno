package coopetica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.Prestamo;
import coopetica.persistencia.GestorPersistencia;
import coopetica.servicio.Cooperativa;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Pruebas de la lógica de la cooperativa y de la persistencia en archivos de texto. */
class CooperativaTest {

    private Cooperativa coop;

    @BeforeEach
    void preparar() throws CoopeTicaException {
        coop = new Cooperativa();
        coop.registrarSucursal("SJ", "San José");
        coop.registrarSucursal("HE", "Heredia");
        coop.registrarAsociado("101230456", "Ana Mora", "A-001", "SJ");
    }

    @Test
    void noSePermiteRegistrarDosAsociadosConLaMismaCedula() {
        assertThrows(CoopeTicaException.class,
                () -> coop.registrarAsociado("101230456", "Otra Persona", "A-002", "HE"));
        assertEquals(1, coop.getAsociados().size());
    }

    @Test
    void noSePermiteRepetirElNumeroDeAsociado() {
        assertThrows(CoopeTicaException.class,
                () -> coop.registrarAsociado("202340567", "Luis Soto", "A-001", "HE"));
    }

    @Test
    void noSePermiteRepetirElCodigoDeSucursal() {
        assertThrows(CoopeTicaException.class, () -> coop.registrarSucursal("sj", "Otra"));
    }

    @Test
    void textoNoNumericoEnUnMontoLanzaExcepcionControlada() {
        assertThrows(CoopeTicaException.class, () -> coop.depositarAporte("101230456", "abc"));
        assertThrows(CoopeTicaException.class, () -> coop.depositarAporte("101230456", "-5"));
        assertThrows(CoopeTicaException.class, () -> coop.depositarAporte("101230456", "0"));
    }

    @Test
    void depositoYRetiroDeAportesActualizanElSaldo() throws CoopeTicaException {
        assertEquals(50000.0, coop.depositarAporte("101230456", "50000"), 0.001);
        assertEquals(30000.0, coop.retirarAporte("101230456", "20000"), 0.001);
        assertThrows(CoopeTicaException.class, () -> coop.retirarAporte("101230456", "30000.01"));
    }

    @Test
    void losNumerosDeCuentaSeGeneranEnSecuencia() throws CoopeTicaException {
        Cuenta a = coop.abrirCuenta("101230456", "AHORRO");
        Cuenta b = coop.abrirCuenta("101230456", "AHORRO");
        Cuenta c = coop.abrirCuenta("101230456", "CORRIENTE");
        assertEquals("AH-0001", a.getNumero());
        assertEquals("AH-0002", b.getNumero());
        assertEquals("CC-0001", c.getNumero());
    }

    @Test
    void soloSePermiteUnPrestamoActivoPorAsociado() throws CoopeTicaException {
        coop.solicitarPrestamo("101230456", "100000", "6", "SIMPLE");
        assertThrows(CoopeTicaException.class,
                () -> coop.solicitarPrestamo("101230456", "50000", "3", "SIMPLE"));
        assertEquals(1, coop.getPrestamosActivos().size());
    }

    @Test
    void anularUnPrestamoPermiteSolicitarOtro() throws CoopeTicaException {
        Prestamo p = coop.solicitarPrestamo("101230456", "100000", "6", "DECRECIENTE");
        coop.anularPrestamo(p.getId());
        assertNotNull(coop.solicitarPrestamo("101230456", "50000", "3", "SIMPLE"));
    }

    @Test
    void laInformacionSobreviveAGuardarYVolverACargar() throws Exception {
        File carpeta = Files.createTempDirectory("coopetica-test").toFile();
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        File anterior = gestor.getCarpetaDatos();
        try {
            gestor.setCarpetaDatos(carpeta);
            coop.depositarAporte("101230456", "75000.50");
            coop.abrirCuenta("101230456", "CORRIENTE");
            coop.depositarEnCuenta("CC-0001", "20000");
            Prestamo p = coop.solicitarPrestamo("101230456", "90000", "3", "SIMPLE");
            coop.pagarCuota(p.getId(), 1);
            coop.guardar();

            Cooperativa recargada = new Cooperativa();
            recargada.cargar();

            assertEquals(2, recargada.getSucursales().size());
            Asociado ana = recargada.buscarAsociado("101230456");
            assertNotNull(ana);
            assertEquals(75000.50, ana.getSaldoAportes(), 0.001);
            assertEquals(20000, recargada.buscarCuenta("CC-0001").getSaldo(), 0.001);
            Prestamo cargado = recargada.buscarPrestamo(p.getId());
            assertEquals(3, cargado.getCuotas().size());
            assertEquals(1, cargado.getCuotasPagadas());
            assertEquals(cargado, ana.getPrestamoActivo());
            assertNull(recargada.buscarAsociado("999999999"));
        } finally {
            gestor.setCarpetaDatos(anterior);
        }
    }

    @Test
    void cargarUnaCarpetaSinArchivosDeCoopeTicaLanzaExcepcionYNoBorraNada() throws IOException {
        File vacia = Files.createTempDirectory("vacia").toFile();
        assertThrows(CoopeTicaException.class, () -> coop.cargarDesde(vacia));
        assertEquals(1, coop.getAsociados().size());
    }
}
