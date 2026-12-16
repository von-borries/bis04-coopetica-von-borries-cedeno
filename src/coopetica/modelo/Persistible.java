package coopetica.modelo;

/**
 * Contrato de los objetos del modelo que se guardan en archivos de texto.
 * Cada objeto sabe convertirse en una línea de texto con sus campos separados por
 * {@link #SEPARADOR}. Esta es la interfaz propia del proyecto, implementada por
 * Sucursal, Asociado, Cuenta (y sus hijas), Prestamo y Cuota.
 */
public interface Persistible {

    /** Carácter que separa los campos dentro de una línea de archivo. */
    String SEPARADOR = ";";

    /**
     * Convierte el objeto en una línea de texto lista para escribirse en un archivo.
     *
     * @return la línea con los campos del objeto separados por {@link #SEPARADOR}
     */
    String toLinea();
}
