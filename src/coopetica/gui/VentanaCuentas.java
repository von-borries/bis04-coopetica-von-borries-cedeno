package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Ventana del módulo Cuentas: abrir cuentas, consultar saldo, depositar y retirar. */
public class VentanaCuentas extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = UtilGui.campo("txtCedula", 14);
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[] {"AHORRO", "CORRIENTE"});
    private final JTextField txtMonto = UtilGui.campo("txtMonto", 12);
    private final DefaultTableModel modelo = UtilGui.modeloTabla("N° de cuenta", "Tipo", "Saldo");
    private final JTable tabla = UtilGui.tabla(modelo, "tablaCuentas");
    private final JLabel lblEstado = new JLabel("Digite la cédula del asociado y presione Buscar.");
    private Asociado actual;

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema sobre el que se opera
     */
    public VentanaCuentas(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Cuentas", true);
        this.cooperativa = cooperativa;
        cmbTipo.setName("cmbTipo");
        lblEstado.setName("lblEstado");
        construir();
    }

    /**
     * Carga las cuentas de un asociado en la tabla, como si se hubiera presionado Buscar.
     *
     * @param cedula cédula del asociado
     */
    public void buscarAsociado(String cedula) {
        txtCedula.setText(cedula);
        buscar();
    }

    private void construir() {
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busqueda.setBorder(BorderFactory.createTitledBorder("Asociado"));
        busqueda.add(new JLabel("Cédula:"));
        busqueda.add(txtCedula);
        busqueda.add(UtilGui.boton("Buscar", "btnBuscar", e -> buscar()));
        busqueda.add(new JLabel("   Tipo de cuenta nueva:"));
        busqueda.add(cmbTipo);
        JButton btnAbrir = UtilGui.boton("Abrir cuenta", "btnAbrir", e -> abrir());
        busqueda.add(btnAbrir);
        txtCedula.addActionListener(e -> buscar());

        JPanel movimiento = new JPanel(new GridBagLayout());
        movimiento.setBorder(BorderFactory.createTitledBorder("Movimiento sobre la cuenta seleccionada"));
        UtilGui.agregarFila(movimiento, 0, 0, "Monto:", txtMonto);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(UtilGui.boton("Consultar saldo", "btnSaldo", e -> consultarSaldo()));
        botones.add(UtilGui.boton("Depositar", "btnDepositar", e -> mover(true)));
        botones.add(UtilGui.boton("Retirar", "btnRetirar", e -> mover(false)));

        // Al elegir una cuenta, se muestra su saldo.
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                consultarSaldo();
            }
        });

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(movimiento, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.EAST);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(busqueda, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        centro.add(sur, BorderLayout.SOUTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(820, 480);
        setLocationRelativeTo(getOwner());
    }

    private void buscar() {
        try {
            actual = cooperativa.exigirAsociado(txtCedula.getText());
            refrescar();
            lblEstado.setText("Cuentas de " + actual.getNombre() + ": " + actual.getCuentas().size());
        } catch (CoopeTicaException ex) {
            actual = null;
            modelo.setRowCount(0);
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void abrir() {
        try {
            Cuenta cuenta = cooperativa.abrirCuenta(txtCedula.getText(), (String) cmbTipo.getSelectedItem());
            actual = cooperativa.exigirAsociado(txtCedula.getText());
            refrescar();
            lblEstado.setText("Cuenta abierta: " + cuenta.getNumero());
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private String numeroSeleccionado() throws CoopeTicaException {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new CoopeTicaException("Seleccione una cuenta de la tabla.");
        }
        return String.valueOf(modelo.getValueAt(fila, 0));
    }

    private void consultarSaldo() {
        try {
            Cuenta cuenta = cooperativa.buscarCuenta(numeroSeleccionado());
            lblEstado.setText("Saldo de la cuenta " + cuenta.getNumero() + ": " + UtilGui.monto(cuenta.getSaldo()));
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void mover(boolean deposito) {
        try {
            String numero = numeroSeleccionado();
            double saldo = deposito
                    ? cooperativa.depositarEnCuenta(numero, txtMonto.getText())
                    : cooperativa.retirarDeCuenta(numero, txtMonto.getText());
            txtMonto.setText("");
            refrescar();
            lblEstado.setText((deposito ? "Depósito realizado. " : "Retiro realizado. ")
                    + "Nuevo saldo de " + numero + ": " + UtilGui.monto(saldo));
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void refrescar() {
        modelo.setRowCount(0);
        if (actual != null) {
            for (Cuenta c : actual.getCuentas()) {
                modelo.addRow(new Object[] {c.getNumero(), c.getTipo(), UtilGui.monto(c.getSaldo())});
            }
        }
    }
}
