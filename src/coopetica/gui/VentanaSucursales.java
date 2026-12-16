package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Ventana del módulo Sucursales: registrar y listar sucursales. */
public class VentanaSucursales extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JTextField txtCodigo = UtilGui.campo("txtCodigo", 10);
    private final JTextField txtNombre = UtilGui.campo("txtNombre", 24);
    private final DefaultTableModel modelo = UtilGui.modeloTabla("Código", "Nombre", "Asociados");
    private final JTable tabla = UtilGui.tabla(modelo, "tablaSucursales");
    private final JLabel lblEstado = new JLabel(" ");

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema sobre el que se opera
     */
    public VentanaSucursales(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Sucursales", true);
        this.cooperativa = cooperativa;
        construir();
        UtilGui.anchos(tabla, 80, 280, 90);
        refrescar();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar sucursal"));
        UtilGui.agregarFila(formulario, 0, 0, "Código:", txtCodigo);
        UtilGui.agregarFila(formulario, 1, 0, "Nombre:", txtNombre);
        JButton btnRegistrar = UtilGui.boton("Registrar", "btnRegistrar", e -> registrar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnRegistrar);
        txtNombre.addActionListener(e -> registrar()); // Enter en el nombre también registra

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.CENTER);
        norte.add(botones, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(520, 440);
        setLocationRelativeTo(getOwner());
    }

    private void registrar() {
        try {
            Sucursal sucursal = cooperativa.registrarSucursal(txtCodigo.getText(), txtNombre.getText());
            txtCodigo.setText("");
            txtNombre.setText("");
            refrescar();
            lblEstado.setText("Sucursal registrada: " + sucursal);
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void refrescar() {
        modelo.setRowCount(0);
        for (Sucursal s : cooperativa.getSucursales()) {
            modelo.addRow(new Object[] {s.getCodigo(), s.getNombre(), s.getAsociados().size()});
        }
    }
}
