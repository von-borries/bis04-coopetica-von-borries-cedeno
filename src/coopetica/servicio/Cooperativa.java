package coopetica.servicio;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import coopetica.persistencia.GestorPersistencia;
import coopetica.util.Validador;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lógica de negocio de CoopeTica (versión inicial: sucursales, asociados y aportes; cuentas y préstamos se agregan en ramas posteriores). Es el punto único por el que las ventanas operan sobre el
 * sistema: guarda las listas de sucursales, asociados y préstamos, aplica las reglas de negocio
 * y coordina la persistencia. No contiene código de interfaz gráfica.
 */
public class Cooperativa {

    private final ArrayList<Sucursal> sucursales = new ArrayList<>();
    private final ArrayList<Asociado> asociados = new ArrayList<>();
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
     * Guarda la información en los archivos de texto de la carpeta de datos.
     *
     * @throws IOException si falla la escritura
     */
    public void guardar() throws IOException {
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        gestor.inicializar();
        gestor.escribirLineas(GestorPersistencia.SUCURSALES, sucursales);
        gestor.escribirLineas(GestorPersistencia.ASOCIADOS, asociados);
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
     * Reemplaza la información en memoria con la de otra carpeta. Si algo falla, no se toca lo actual.
     *
     * @param carpeta carpeta que contiene los archivos de datos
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
        } catch (NumberFormatException e) {
            throw new CoopeTicaException("Un archivo de datos tiene un número mal escrito: " + e.getMessage(), e);
        }
        sucursales.clear();
        sucursales.addAll(nuevasSucursales);
        asociados.clear();
        asociados.addAll(nuevosAsociados);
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
}
