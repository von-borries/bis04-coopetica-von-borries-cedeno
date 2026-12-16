package coopetica.persistencia;

import coopetica.modelo.Persistible;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor de archivos de texto. Aplica el patrón Singleton: existe una única instancia
 * que sabe en qué carpeta están los datos, para que todo el sistema lea y escriba en el mismo lugar.
 * Solo se ocupa de archivos y líneas; convertir líneas en objetos le toca a la clase Cooperativa.
 */
public final class GestorPersistencia {

    /** Nombres de los archivos de datos. */
    public static final String SUCURSALES = "sucursales.txt";
    /** Archivo de asociados. */
    public static final String ASOCIADOS = "asociados.txt";
    /** Archivo de cuentas. */
    public static final String CUENTAS = "cuentas.txt";
    /** Archivo de préstamos. */
    public static final String PRESTAMOS = "prestamos.txt";
    /** Archivo de cuotas. */
    public static final String CUOTAS = "cuotas.txt";

    private static GestorPersistencia instancia;

    private File carpetaDatos = new File("datos");

    private GestorPersistencia() {
        // Constructor privado: parte del patrón Singleton.
    }

    /**
     * Devuelve la única instancia del gestor, creándola la primera vez.
     *
     * @return la instancia única
     */
    public static synchronized GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Devuelve la carpeta donde se guardan los datos.
     *
     * @return la carpeta de datos
     */
    public File getCarpetaDatos() {
        return carpetaDatos;
    }

    /**
     * Cambia la carpeta de datos (se usa en las pruebas para no tocar los datos reales).
     *
     * @param carpetaDatos nueva carpeta
     */
    public void setCarpetaDatos(File carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
    }

    /**
     * Verifica con {@link File} que la carpeta y los cinco archivos existan, y los crea si faltan.
     * Se llama al arrancar el programa.
     *
     * @throws IOException si no se puede crear la carpeta o algún archivo
     */
    public void inicializar() throws IOException {
        if (!carpetaDatos.exists() && !carpetaDatos.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de datos: " + carpetaDatos.getAbsolutePath());
        }
        if (!carpetaDatos.isDirectory()) {
            throw new IOException("La ruta de datos no es una carpeta: " + carpetaDatos.getAbsolutePath());
        }
        String[] nombres = {SUCURSALES, ASOCIADOS, CUENTAS, PRESTAMOS, CUOTAS};
        for (String nombre : nombres) {
            File archivo = new File(carpetaDatos, nombre);
            if (!archivo.exists() && !archivo.createNewFile()) {
                throw new IOException("No se pudo crear el archivo: " + archivo.getAbsolutePath());
            }
        }
    }

    /**
     * Escribe una línea por objeto en el archivo indicado, reemplazando su contenido.
     *
     * @param nombreArchivo nombre del archivo dentro de la carpeta de datos
     * @param elementos objetos a guardar
     * @throws IOException si falla la escritura
     */
    public void escribirLineas(String nombreArchivo, List<? extends Persistible> elementos) throws IOException {
        File archivo = new File(carpetaDatos, nombreArchivo);
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8)) {
            for (Persistible elemento : elementos) {
                escritor.write(elemento.toLinea());
                escritor.newLine();
            }
        }
    }

    /**
     * Lee un archivo de la carpeta de datos y separa cada línea en campos.
     *
     * @param nombreArchivo nombre del archivo
     * @return lista con un arreglo de campos por línea (las líneas vacías se ignoran)
     * @throws IOException si falla la lectura
     */
    public List<String[]> leerLineas(String nombreArchivo) throws IOException {
        return leerLineas(carpetaDatos, nombreArchivo);
    }

    /**
     * Lee un archivo de cualquier carpeta y separa cada línea en campos.
     *
     * @param carpeta carpeta donde está el archivo
     * @param nombreArchivo nombre del archivo
     * @return lista con un arreglo de campos por línea (las líneas vacías se ignoran)
     * @throws IOException si falla la lectura
     */
    public List<String[]> leerLineas(File carpeta, String nombreArchivo) throws IOException {
        List<String[]> resultado = new ArrayList<>();
        File archivo = new File(carpeta, nombreArchivo);
        try (BufferedReader lector = Files.newBufferedReader(archivo.toPath(), StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    resultado.add(linea.split(Persistible.SEPARADOR, -1));
                }
            }
        }
        return resultado;
    }
}
