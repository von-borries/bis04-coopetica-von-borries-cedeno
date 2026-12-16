package coopetica.gui;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Utilidades comunes de las ventanas: mensajes, tablas de solo lectura, formato de montos
 * y construcción rápida de campos y botones.
 */
public final class UtilGui {

    private UtilGui() {
        // Clase de utilidades: no se instancia.
    }

    /**
     * Muestra un mensaje de error en un cuadro de diálogo.
     *
     * @param padre componente sobre el que se muestra el cuadro
     * @param mensaje texto del error
     */
    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar la operación",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Da formato a un monto con separador de miles y dos decimales.
     *
     * @param valor monto
     * @return el monto formateado, por ejemplo "1,250.00"
     */
    public static String monto(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /**
     * Crea un modelo de tabla cuyas celdas no se pueden editar.
     *
     * @param columnas títulos de las columnas
     * @return el modelo de tabla
     */
    public static DefaultTableModel modeloTabla(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /**
     * Crea una tabla de selección de una sola fila.
     *
     * @param modelo modelo de datos de la tabla
     * @param nombre nombre interno del componente
     * @return la tabla
     */
    public static JTable tabla(DefaultTableModel modelo, String nombre) {
        JTable tabla = new JTable(modelo);
        tabla.setName(nombre);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        return tabla;
    }

    /**
     * Fija el ancho preferido de cada columna de una tabla; el resto se reparte proporcionalmente.
     *
     * @param tabla tabla a ajustar
     * @param anchos ancho preferido de cada columna, en píxeles
     */
    public static void anchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    /**
     * Crea un campo de texto con nombre interno.
     *
     * @param nombre nombre interno del componente
     * @param columnas ancho aproximado en columnas
     * @return el campo de texto
     */
    public static JTextField campo(String nombre, int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setName(nombre);
        return campo;
    }

    /**
     * Crea un botón con nombre interno y su acción.
     *
     * @param texto texto visible
     * @param nombre nombre interno del componente
     * @param accion acción que se ejecuta al hacer clic
     * @return el botón
     */
    public static JButton boton(String texto, String nombre, ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setName(nombre);
        boton.addActionListener(accion);
        return boton;
    }

    /**
     * Agrega una etiqueta y un componente en una fila de un panel con GridBagLayout.
     *
     * @param panel panel con GridBagLayout
     * @param fila número de fila
     * @param columna columna de inicio (0 o 2 para dos bloques por fila)
     * @param etiqueta texto de la etiqueta
     * @param componente componente de entrada
     */
    public static void agregarFila(JPanel panel, int fila, int columna, String etiqueta, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = fila;
        c.gridx = columna;
        c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = columna + 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        panel.add(componente, c);
    }
}
