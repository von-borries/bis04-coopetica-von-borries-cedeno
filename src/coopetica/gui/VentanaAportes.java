package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Ventana del módulo Aportes: depositar y retirar aportes de un asociado. */
public class VentanaAportes extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = UtilGui.campo("txtCedula", 14);
    private final JTextField txtMonto = UtilGui.campo("txtMonto", 12);
    private final JLabel lblSaldo = new JLabel("Seleccione un asociado de la lista o digite su cédula.");
    private final DefaultTableModel modelo = UtilGui.modeloTabla("Cédula", "Nombre", "Saldo de aportes");
    private final JTable tabla = UtilGui.tabla(modelo, "tablaAportes");

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema sobre el que se opera
     */
    public VentanaAportes(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Aportes", true);
        this.cooperativa = cooperativa;
        construir();
        UtilGui.anchos(tabla, 120, 280, 140);
        refrescar();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Movimiento de aportes"));
        UtilGui.agregarFila(formulario, 0, 0, "Cédula:", txtCedula);
        UtilGui.agregarFila(formulario, 1, 0, "Monto:", txtMonto);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(UtilGui.boton("Consultar saldo", "btnConsultar", e -> consultar()));
        botones.add(UtilGui.boton("Depositar", "btnDepositar", e -> mover(true)));
        botones.add(UtilGui.boton("Retirar", "btnRetirar", e -> mover(false)));

        // Al elegir una fila de la tabla, su cédula pasa al campo de texto.
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                txtCedula.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                consultar();
            }
        });

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        lblSaldo.setName("lblSaldo");
        contenido.add(lblSaldo, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(560, 500);
        setLocationRelativeTo(getOwner());
    }

    private void consultar() {
        try {
            Asociado a = cooperativa.exigirAsociado(txtCedula.getText());
            lblSaldo.setText("Saldo de aportes de " + a.getNombre() + ": " + UtilGui.monto(a.getSaldoAportes()));
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void mover(boolean deposito) {
        try {
            double saldo = deposito
                    ? cooperativa.depositarAporte(txtCedula.getText(), txtMonto.getText())
                    : cooperativa.retirarAporte(txtCedula.getText(), txtMonto.getText());
            txtMonto.setText("");
            refrescar();
            lblSaldo.setText((deposito ? "Depósito realizado. " : "Retiro realizado. ")
                    + "Nuevo saldo de aportes: " + UtilGui.monto(saldo));
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void refrescar() {
        modelo.setRowCount(0);
        for (Asociado a : cooperativa.getAsociados()) {
            modelo.addRow(new Object[] {a.getCedula(), a.getNombre(), UtilGui.monto(a.getSaldoAportes())});
        }
    }
}
