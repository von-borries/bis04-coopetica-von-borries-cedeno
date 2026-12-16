package coopetica.servicio;

import coopetica.excepciones.CoopeTicaException;
import coopetica.interes.FabricaPoliticas;
import coopetica.interes.PoliticaInteres;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.Persistible;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.persistencia.GestorPersistencia;
import coopetica.util.Validador;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Lógica de negocio de CoopeTica. Es el punto único por el que las ventanas operan sobre el
 * sistema: guarda las listas de sucursales, asociados y préstamos, aplica las reglas de negocio
 * y coordina la persistencia. No contiene código de interfaz gráfica.
 */
public class Cooperativa {

    private final ArrayList<Sucursal> sucursales = new ArrayList<>();
    private final ArrayList<Asociado> asociados = new ArrayList<>();
    private final ArrayList<Prestamo> prestamos = new ArrayList<>();
    private boolean autoguardado = false;

    /** Crea una cooperativa vacía, sin guardado automático. */
    public Cooperativa() {
        // Las listas se inicializan en su declaración.
    }

    /**
     * Activa o desactiva el guardado automático después de cada operación.
     *
     * @param autoguardado true para guardar en archivos tras cada cambio
     */
    public void setAutoguardado(boolean autoguardado) {
        this.autoguardado = autoguardado;
    }

    // ------------------------------------------------------------------ Sucursales

    /**
     * Registra una sucursal nueva.
     *
     * @param codigo código digitado
     * @param nombre nombre digitado
     * @return la sucursal creada
     * @throws CoopeTicaException si algún dato es inválido o el código ya existe
     */
    public Sucursal registrarSucursal(String codigo, String nombre) throws CoopeTicaException {
        String codigoValido = Validador.codigo(codigo);
        String nombreValido = Validador.textoObligatorio(nombre, "nombre de la sucursal");
        if (buscarSucursal(codigoValido) != null) {
            throw new CoopeTicaException("Ya existe una sucursal con el código " + codigoValido + ".");
        }
        Sucursal sucursal = new Sucursal(codigoValido, nombreValido);
        sucursales.add(sucursal);
        autoGuardar();
        return sucursal;
    }

    /**
     * Busca una sucursal por código.
     *
     * @param codigo código a buscar
     * @return la sucursal, o null si no existe
     */
    public Sucursal buscarSucursal(String codigo) {
        for (Sucursal s : sucursales) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Lista las sucursales.
     *
     * @return vista de solo lectura de las sucursales
     */
    public List<Sucursal> getSucursales() {
        return Collections.unmodifiableList(sucursales);
    }

    // ------------------------------------------------------------------ Asociados

    /**
     * Registra un asociado nuevo con saldo de aportes en cero.
     *
     * @param cedula cédula digitada
     * @param nombre nombre digitado
     * @param numeroAsociado número de asociado digitado
     * @param codigoSucursal código de la sucursal a la que pertenece
     * @return el asociado creado
     * @throws CoopeTicaException si algún dato es inválido, la cédula o el número ya existen, o la sucursal no existe
     */
    public Asociado registrarAsociado(String cedula, String nombre, String numeroAsociado, String codigoSucursal)
            throws CoopeTicaException {
        String cedulaValida = Validador.cedula(cedula);
        String nombreValido = Validador.textoObligatorio(nombre, "nombre");
        String numeroValido = Validador.numeroAsociado(numeroAsociado);
        if (buscarAsociado(cedulaValida) != null) {
            throw new CoopeTicaException("Ya existe un asociado con la cédula " + cedulaValida + ".");
        }
        for (Asociado a : asociados) {
            if (a.getNumeroAsociado().equals(numeroValido)) {
                throw new CoopeTicaException("Ya existe un asociado con el número " + numeroValido + ".");
            }
        }
        Sucursal sucursal = buscarSucursal(codigoSucursal == null ? "" : codigoSucursal);
        if (sucursal == null) {
            throw new CoopeTicaException("Debe elegir una sucursal existente.");
        }
        Asociado asociado = new Asociado(cedulaValida, numeroValido, nombreValido, sucursal, 0.0);
        asociados.add(asociado);
        autoGuardar();
        return asociado;
    }

    /**
     * Busca un asociado por cédula.
     *
     * @param cedula cédula a buscar
     * @return el asociado, o null si no existe
     */
    public Asociado buscarAsociado(String cedula) {
        for (Asociado a : asociados) {
            if (a.getCedula().equals(cedula)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Busca un asociado y lanza una excepción si no existe.
     *
     * @param cedula cédula digitada
     * @return el asociado
     * @throws CoopeTicaException si la cédula es inválida o no hay un asociado con ella
     */
    public Asociado exigirAsociado(String cedula) throws CoopeTicaException {
        Asociado asociado = buscarAsociado(Validador.cedula(cedula));
        if (asociado == null) {
            throw new CoopeTicaException("No existe un asociado con esa cédula.");
        }
        return asociado;
    }

    /**
     * Lista los asociados.
     *
     * @return vista de solo lectura de los asociados
     */
    public List<Asociado> getAsociados() {
        return Collections.unmodifiableList(asociados);
    }

    // ------------------------------------------------------------------ Aportes

    /**
     * Deposita un aporte a un asociado.
     *
     * @param cedula cédula del asociado
     * @param monto monto digitado
     * @return el nuevo saldo de aportes
     * @throws CoopeTicaException si algún dato es inválido o el asociado no existe
     */
    public double depositarAporte(String cedula, String monto) throws CoopeTicaException {
        Asociado asociado = exigirAsociado(cedula);
        asociado.depositarAporte(Validador.monto(monto, "monto"));
        autoGuardar();
        return asociado.getSaldoAportes();
    }

    /**
     * Retira un aporte de un asociado, sin dejar el saldo en negativo.
     *
     * @param cedula cédula del asociado
     * @param monto monto digitado
     * @return el nuevo saldo de aportes
     * @throws CoopeTicaException si algún dato es inválido, el asociado no existe o el saldo no alcanza
     */
    public double retirarAporte(String cedula, String monto) throws CoopeTicaException {
        Asociado asociado = exigirAsociado(cedula);
        asociado.retirarAporte(Validador.monto(monto, "monto"));
        autoGuardar();
        return asociado.getSaldoAportes();
    }

    // ------------------------------------------------------------------ Cuentas

    /**
     * Abre una cuenta de ahorro o corriente con saldo cero.
     *
     * @param cedula cédula del asociado
     * @param tipo "AHORRO" o "CORRIENTE"
     * @return la cuenta creada
     * @throws CoopeTicaException si el asociado no existe o el tipo es desconocido
     */
    public Cuenta abrirCuenta(String cedula, String tipo) throws CoopeTicaException {
        Asociado asociado = exigirAsociado(cedula);
        Cuenta cuenta;
        if ("AHORRO".equals(tipo)) {
            cuenta = new CuentaAhorro(siguienteNumeroCuenta("AH"), asociado, 0.0);
        } else if ("CORRIENTE".equals(tipo)) {
            cuenta = new CuentaCorriente(siguienteNumeroCuenta("CC"), asociado, 0.0);
        } else {
            throw new CoopeTicaException("Tipo de cuenta desconocido: " + tipo);
        }
        autoGuardar();
        return cuenta;
    }

    private String siguienteNumeroCuenta(String prefijo) {
        int mayor = 0;
        for (Cuenta c : getCuentas()) {
            if (c.getNumero().startsWith(prefijo + "-")) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(c.getNumero().substring(prefijo.length() + 1)));
                } catch (NumberFormatException e) {
                    // Un número con formato ajeno al del sistema no cuenta para la secuencia.
                }
            }
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    /**
     * Reúne todas las cuentas de todos los asociados.
     *
     * @return lista nueva con todas las cuentas
     */
    public List<Cuenta> getCuentas() {
        List<Cuenta> todas = new ArrayList<>();
        for (Asociado a : asociados) {
            todas.addAll(a.getCuentas());
        }
        return todas;
    }

    /**
     * Busca una cuenta por número.
     *
     * @param numero número de cuenta
     * @return la cuenta, o null si no existe
     */
    public Cuenta buscarCuenta(String numero) {
        for (Cuenta c : getCuentas()) {
            if (c.getNumero().equals(numero)) {
                return c;
            }
        }
        return null;
    }

    private Cuenta exigirCuenta(String numero) throws CoopeTicaException {
        Cuenta cuenta = buscarCuenta(numero);
        if (cuenta == null) {
            throw new CoopeTicaException("No existe la cuenta " + numero + ".");
        }
        return cuenta;
    }

    /**
     * Deposita dinero en una cuenta.
     *
     * @param numeroCuenta número de cuenta
     * @param monto monto digitado
     * @return el nuevo saldo
     * @throws CoopeTicaException si algún dato es inválido o la cuenta no existe
     */
    public double depositarEnCuenta(String numeroCuenta, String monto) throws CoopeTicaException {
        Cuenta cuenta = exigirCuenta(numeroCuenta);
        cuenta.depositar(Validador.monto(monto, "monto"));
        autoGuardar();
        return cuenta.getSaldo();
    }

    /**
     * Retira dinero de una cuenta. Cada tipo de cuenta decide cuánto permite retirar (polimorfismo).
     *
     * @param numeroCuenta número de cuenta
     * @param monto monto digitado
     * @return el nuevo saldo
     * @throws CoopeTicaException si algún dato es inválido, la cuenta no existe o no hay fondos
     */
    public double retirarDeCuenta(String numeroCuenta, String monto) throws CoopeTicaException {
        Cuenta cuenta = exigirCuenta(numeroCuenta);
        cuenta.retirar(Validador.monto(monto, "monto"));
        autoGuardar();
        return cuenta.getSaldo();
    }

    // ------------------------------------------------------------------ Préstamos y cuotas

    /**
     * Solicita un préstamo y genera sus cuotas mensuales.
     *
     * @param cedula cédula del asociado
     * @param monto monto digitado
     * @param plazo plazo en meses, digitado
     * @param nombrePolitica "SIMPLE" o "DECRECIENTE"
     * @return el préstamo creado, con sus cuotas
     * @throws CoopeTicaException si algún dato es inválido, el asociado no existe o ya tiene un préstamo activo
     */
    public Prestamo solicitarPrestamo(String cedula, String monto, String plazo, String nombrePolitica)
            throws CoopeTicaException {
        Asociado asociado = exigirAsociado(cedula);
        double montoValido = Validador.monto(monto, "monto");
        int plazoValido = Validador.enteroPositivo(plazo, "plazo (meses)");
        PoliticaInteres politica = FabricaPoliticas.crear(nombrePolitica);
        Prestamo prestamo = new Prestamo(siguienteIdPrestamo(), asociado, montoValido, plazoValido,
                LocalDate.now(), politica);
        prestamos.add(prestamo);
        autoGuardar();
        return prestamo;
    }

    private int siguienteIdPrestamo() {
        int mayor = 0;
        for (Prestamo p : prestamos) {
            mayor = Math.max(mayor, p.getId());
        }
        return mayor + 1;
    }

    /**
     * Busca un préstamo por id.
     *
     * @param id identificador
     * @return el préstamo, o null si no existe
     */
    public Prestamo buscarPrestamo(int id) {
        for (Prestamo p : prestamos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Lista todos los préstamos.
     *
     * @return vista de solo lectura de los préstamos
     */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }

    /**
     * Lista solo los préstamos activos, recorriendo con un iterador.
     *
     * @return lista nueva con los préstamos activos
     */
    public List<Prestamo> getPrestamosActivos() {
        List<Prestamo> activos = new ArrayList<>();
        Iterator<Prestamo> it = prestamos.iterator();
        while (it.hasNext()) {
            Prestamo p = it.next();
            if (p.estaActivo()) {
                activos.add(p);
            }
        }
        return activos;
    }

    /**
     * Marca una cuota de un préstamo como pagada.
     *
     * @param idPrestamo identificador del préstamo
     * @param numeroCuota número de la cuota
     * @throws CoopeTicaException si el préstamo o la cuota no existen, o la cuota no está pendiente
     */
    public void pagarCuota(int idPrestamo, int numeroCuota) throws CoopeTicaException {
        Prestamo prestamo = buscarPrestamo(idPrestamo);
        if (prestamo == null) {
            throw new CoopeTicaException("No existe el préstamo " + idPrestamo + ".");
        }
        prestamo.pagarCuota(numeroCuota);
        autoGuardar();
    }

    /**
     * Anula un préstamo y, con él, todas sus cuotas pendientes.
     *
     * @param idPrestamo identificador del préstamo
     * @throws CoopeTicaException si el préstamo no existe o no está activo
     */
    public void anularPrestamo(int idPrestamo) throws CoopeTicaException {
        Prestamo prestamo = buscarPrestamo(idPrestamo);
        if (prestamo == null) {
            throw new CoopeTicaException("No existe el préstamo " + idPrestamo + ".");
        }
        prestamo.anular();
        autoGuardar();
    }

    // ------------------------------------------------------------------ Persistencia

    private void autoGuardar() throws CoopeTicaException {
        if (autoguardado) {
            try {
                guardar();
            } catch (IOException e) {
                throw new CoopeTicaException("La operación se realizó, pero no se pudo guardar en archivo: "
                        + e.getMessage(), e);
            }
        }
    }

    /**
     * Guarda toda la información en los cinco archivos de texto de la carpeta de datos.
     *
     * @throws IOException si falla la escritura
     */
    public void guardar() throws IOException {
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        gestor.inicializar();
        gestor.escribirLineas(GestorPersistencia.SUCURSALES, sucursales);
        gestor.escribirLineas(GestorPersistencia.ASOCIADOS, asociados);
        gestor.escribirLineas(GestorPersistencia.CUENTAS, getCuentas());
        gestor.escribirLineas(GestorPersistencia.PRESTAMOS, prestamos);
        List<Persistible> todasLasCuotas = new ArrayList<>();
        for (Prestamo p : prestamos) {
            todasLasCuotas.addAll(p.getCuotas());
        }
        gestor.escribirLineas(GestorPersistencia.CUOTAS, todasLasCuotas);
    }

    /**
     * Carga la información desde la carpeta de datos configurada en el gestor.
     *
     * @throws CoopeTicaException si algún archivo tiene un formato inválido
     * @throws IOException si falla la lectura
     */
    public void cargar() throws CoopeTicaException, IOException {
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        gestor.inicializar();
        cargarDesde(gestor.getCarpetaDatos());
    }

    /**
     * Reemplaza la información en memoria con la de otra carpeta (por ejemplo, el juego de datos de ejemplo)
     * y la guarda en la carpeta de datos habitual. Si algo falla, la información actual no se toca.
     *
     * @param carpeta carpeta que contiene los cinco archivos de datos
     * @throws CoopeTicaException si la carpeta no tiene archivos de CoopeTica o su formato es inválido
     * @throws IOException si falla la lectura o el guardado
     */
    public void cargarDesde(File carpeta) throws CoopeTicaException, IOException {
        if (carpeta == null || !new File(carpeta, GestorPersistencia.SUCURSALES).exists()) {
            throw new CoopeTicaException("La carpeta elegida no contiene archivos de datos de CoopeTica.");
        }
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        ArrayList<Sucursal> nuevasSucursales = new ArrayList<>();
        ArrayList<Asociado> nuevosAsociados = new ArrayList<>();
        ArrayList<Prestamo> nuevosPrestamos = new ArrayList<>();
        try {
            for (String[] c : leer(gestor, carpeta, GestorPersistencia.SUCURSALES, 2)) {
                nuevasSucursales.add(new Sucursal(c[0], c[1]));
            }
            for (String[] c : leer(gestor, carpeta, GestorPersistencia.ASOCIADOS, 5)) {
                Sucursal sucursal = null;
                for (Sucursal s : nuevasSucursales) {
                    if (s.getCodigo().equals(c[3])) {
                        sucursal = s;
                    }
                }
                if (sucursal == null) {
                    throw new CoopeTicaException("El asociado " + c[0] + " apunta a una sucursal inexistente: " + c[3]);
                }
                nuevosAsociados.add(new Asociado(c[0], c[1], c[2], sucursal, Double.parseDouble(c[4])));
            }
            for (String[] c : leer(gestor, carpeta, GestorPersistencia.CUENTAS, 4)) {
                Asociado titular = buscarEn(nuevosAsociados, c[2]);
                double saldo = Double.parseDouble(c[3]);
                if ("AHORRO".equals(c[0])) {
                    new CuentaAhorro(c[1], titular, saldo);
                } else if ("CORRIENTE".equals(c[0])) {
                    new CuentaCorriente(c[1], titular, saldo);
                } else {
                    throw new CoopeTicaException("Tipo de cuenta desconocido en el archivo: " + c[0]);
                }
            }
            for (String[] c : leer(gestor, carpeta, GestorPersistencia.PRESTAMOS, 7)) {
                nuevosPrestamos.add(new Prestamo(Integer.parseInt(c[0]), buscarEn(nuevosAsociados, c[1]),
                        Double.parseDouble(c[2]), Integer.parseInt(c[3]), LocalDate.parse(c[5]), c[4],
                        EstadoPrestamo.valueOf(c[6])));
            }
            for (String[] c : leer(gestor, carpeta, GestorPersistencia.CUOTAS, 5)) {
                Prestamo dueno = null;
                for (Prestamo p : nuevosPrestamos) {
                    if (p.getId() == Integer.parseInt(c[0])) {
                        dueno = p;
                    }
                }
                if (dueno == null) {
                    throw new CoopeTicaException("Una cuota apunta a un préstamo inexistente: " + c[0]);
                }
                dueno.cargarCuota(Integer.parseInt(c[1]), Double.parseDouble(c[2]), LocalDate.parse(c[3]),
                        EstadoCuota.valueOf(c[4]));
            }
        } catch (NumberFormatException e) {
            throw new CoopeTicaException("Un archivo de datos tiene un número mal escrito: " + e.getMessage(), e);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new CoopeTicaException("Un archivo de datos tiene un valor inválido: " + e.getMessage(), e);
        }
        sucursales.clear();
        sucursales.addAll(nuevasSucursales);
        asociados.clear();
        asociados.addAll(nuevosAsociados);
        prestamos.clear();
        prestamos.addAll(nuevosPrestamos);
        if (autoguardado) {
            guardar();
        }
    }

    private static List<String[]> leer(GestorPersistencia gestor, File carpeta, String archivo, int campos)
            throws CoopeTicaException, IOException {
        List<String[]> lineas = gestor.leerLineas(carpeta, archivo);
        int numeroLinea = 0;
        for (String[] linea : lineas) {
            numeroLinea++;
            if (linea.length != campos) {
                throw new CoopeTicaException("Línea " + numeroLinea + " de " + archivo + ": se esperaban "
                        + campos + " campos y hay " + linea.length + ".");
            }
        }
        return lineas;
    }

    private static Asociado buscarEn(List<Asociado> lista, String cedula) throws CoopeTicaException {
        for (Asociado a : lista) {
            if (a.getCedula().equals(cedula)) {
                return a;
            }
        }
        throw new CoopeTicaException("Un registro apunta a un asociado inexistente: " + cedula);
    }
}
