package coopetica.gui;

import coopetica.reportes.GeneradorReportes;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Ventana del módulo Reportes: generar reportes y guardarlos en un archivo con JFileChooser. */
public class VentanaReportes extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JTextArea areaReporte = new JTextArea();
    private final JLabel lblEstado = new JLabel("Elija un reporte para generarlo.");
    private final JButton btnGuardar = UtilGui.boton("Guardar reporte en archivo...", "btnGuardar", e -> guardar());
    private String nombreSugerido = "reporte.txt";

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema del que se leen los datos
     */
    public VentanaReportes(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Reportes", true);
        this.cooperativa = cooperativa;
        lblEstado.setName("lblEstado");
        areaReporte.setName("areaReporte");
        construir();
    }

    /** Genera el reporte de asociados por sucursal y lo muestra en pantalla. */
    public void generarAsociadosPorSucursal() {
        areaReporte.setText(GeneradorReportes.reporteAsociadosPorSucursal(cooperativa));
        areaReporte.setCaretPosition(0);
        nombreSugerido = "reporte-asociados-por-sucursal.txt";
        btnGuardar.setEnabled(true);
        lblEstado.setText("Reporte generado: asociados por sucursal.");
    }

    /** Genera el reporte de préstamos activos y lo muestra en pantalla. */
    public void generarEstadoPrestamos() {
        areaReporte.setText(GeneradorReportes.reporteEstadoPrestamos(cooperativa));
        areaReporte.setCaretPosition(0);
        nombreSugerido = "reporte-prestamos-activos.txt";
        btnGuardar.setEnabled(true);
        lblEstado.setText("Reporte generado: estado de los préstamos activos.");
    }

    private void construir() {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(UtilGui.boton("Asociados por sucursal", "btnReporteAsociados", e -> generarAsociadosPorSucursal()));
        botones.add(UtilGui.boton("Estado de préstamos activos", "btnReportePrestamos", e -> generarEstadoPrestamos()));
        btnGuardar.setEnabled(false);
        botones.add(btnGuardar);

        areaReporte.setEditable(false);
        areaReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(botones, BorderLayout.NORTH);
        contenido.add(new JScrollPane(areaReporte), BorderLayout.CENTER);
        contenido.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(900, 560);
        setLocationRelativeTo(getOwner());
    }

    private void guardar() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        selector.setSelectedFile(new File(nombreSugerido));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".txt")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".txt");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Desea reemplazarlo?", "Confirmar", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            GeneradorReportes.guardarReporte(areaReporte.getText(), destino);
            lblEstado.setText("Reporte guardado en " + destino.getAbsolutePath());
        } catch (IOException ex) {
            UtilGui.error(this, "No se pudo guardar el archivo: " + ex.getMessage());
        }
    }
}
