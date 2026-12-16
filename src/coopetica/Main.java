package coopetica;

import coopetica.excepciones.CoopeTicaException;
import coopetica.gui.VentanaPrincipal;
import coopetica.persistencia.GestorPersistencia;
import coopetica.servicio.Cooperativa;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada del sistema CoopeTica. */
public final class Main {

    private Main() {
        // Clase de arranque: no se instancia.
    }

    /**
     * Arranca el sistema: verifica los archivos de datos, los carga y abre la ventana principal.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // Si Nimbus no está disponible se usa el aspecto por defecto.
        }
        Cooperativa cooperativa = new Cooperativa();
        try {
            GestorPersistencia.getInstancia().inicializar();
            cooperativa.cargar();
            cooperativa.setAutoguardado(true);
        } catch (IOException | CoopeTicaException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudieron cargar los datos:\n" + e.getMessage()
                    + "\n\nRevise la carpeta 'datos' o consulte el manual técnico.",
                    "CoopeTica", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal(cooperativa).setVisible(true));
    }
}
