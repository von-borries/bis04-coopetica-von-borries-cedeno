package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.persistencia.GestorPersistencia;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Ventana principal: desde aquí se abre cada módulo del sistema. */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JLabel lblResumen = new JLabel(" ", SwingConstants.CENTER);

    /**
     * Crea la ventana principal.
     *
     * @param cooperativa sistema sobre el que operan todas las ventanas
     */
    public VentanaPrincipal(Cooperativa cooperativa) {
        super("CoopeTica R.L. - Sistema de gestión");
        this.cooperativa = cooperativa;
        construir();
        actualizarResumen();
    }

    private void construir() {
        JLabel titulo = new JLabel("CoopeTica R.L.", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        JLabel subtitulo = new JLabel("Cooperativa de ahorro y crédito", SwingConstants.CENTER);
        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        JPanel botones = new JPanel(new GridLayout(4, 2, 10, 10));
        botones.add(UtilGui.boton("Sucursales", "btnSucursales",
                e -> abrir(new VentanaSucursales(this, cooperativa))));
        botones.add(UtilGui.boton("Asociados", "btnAsociados",
                e -> abrir(new VentanaAsociados(this, cooperativa))));
        botones.add(UtilGui.boton("Aportes", "btnAportes",
                e -> abrir(new VentanaAportes(this, cooperativa))));
        botones.add(UtilGui.boton("Cuentas", "btnCuentas",
                e -> abrir(new VentanaCuentas(this, cooperativa))));
        botones.add(UtilGui.boton("Préstamos y cuotas", "btnPrestamos",
                e -> abrir(new VentanaPrestamos(this, cooperativa))));
        botones.add(UtilGui.boton("Reportes", "btnReportes",
                e -> abrir(new VentanaReportes(this, cooperativa))));
        botones.add(UtilGui.boton("Cargar datos desde una carpeta...", "btnImportar", e -> importar()));
        botones.add(UtilGui.boton("Salir", "btnSalir", e -> salir()));

        JPanel contenido = new JPanel(new BorderLayout(10, 14));
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(botones, BorderLayout.CENTER);
        lblResumen.setName("lblResumen");
        contenido.add(lblResumen, BorderLayout.SOUTH);
        setContentPane(contenido);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        setSize(520, 420);
        setLocationRelativeTo(null);
    }

    private void abrir(javax.swing.JDialog ventana) {
        ventana.setVisible(true);
        actualizarResumen();
    }

    private void actualizarResumen() {
        lblResumen.setText(cooperativa.getSucursales().size() + " sucursal(es) · "
                + cooperativa.getAsociados().size() + " asociado(s) · "
                + cooperativa.getPrestamosActivos().size() + " préstamo(s) activo(s)");
    }

    private void importar() {
        JFileChooser selector = new JFileChooser(GestorPersistencia.getInstancia().getCarpetaDatos());
        selector.setDialogTitle("Elija la carpeta con los archivos de datos");
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File carpeta = selector.getSelectedFile();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Los datos actuales serán reemplazados por los de la carpeta elegida.\n¿Desea continuar?",
                "Cargar datos", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            cooperativa.cargarDesde(carpeta);
            actualizarResumen();
            JOptionPane.showMessageDialog(this, "Datos cargados correctamente.");
        } catch (CoopeTicaException | IOException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void salir() {
        try {
            cooperativa.guardar();
        } catch (IOException ex) {
            UtilGui.error(this, "No se pudo guardar la información: " + ex.getMessage());
        }
        dispose();
        System.exit(0);
    }
}
