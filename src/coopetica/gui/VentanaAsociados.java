package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import coopetica.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.util.List;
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

/** Ventana del módulo Asociados: registrar, consultar, listar y buscar por cédula. */
public class VentanaAsociados extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = UtilGui.campo("txtCedula", 14);
    private final JTextField txtNombre = UtilGui.campo("txtNombre", 24);
    private final JTextField txtNumero = UtilGui.campo("txtNumero", 10);
    private final JComboBox<Sucursal> cmbSucursal = new JComboBox<>();
    private final JTextField txtBuscar = UtilGui.campo("txtBuscar", 14);
    private final DefaultTableModel modelo =
            UtilGui.modeloTabla("Cédula", "N° asociado", "Nombre", "Sucursal", "Aportes");
    private final JTable tabla = UtilGui.tabla(modelo, "tablaAsociados");
    private final JLabel lblEstado = new JLabel(" ");

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema sobre el que se opera
     */
    public VentanaAsociados(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Asociados", true);
        this.cooperativa = cooperativa;
        cmbSucursal.setName("cmbSucursal");
        construir();
        UtilGui.anchos(tabla, 110, 100, 260, 130, 110);
        cargarSucursales();
        mostrar(cooperativa.getAsociados());
    }

    private void construir() {
        JPanel registro = new JPanel(new GridBagLayout());
        registro.setBorder(BorderFactory.createTitledBorder("Registrar asociado"));
        UtilGui.agregarFila(registro, 0, 0, "Cédula:", txtCedula);
        UtilGui.agregarFila(registro, 0, 2, "N° de asociado:", txtNumero);
        UtilGui.agregarFila(registro, 1, 0, "Nombre:", txtNombre);
        UtilGui.agregarFila(registro, 1, 2, "Sucursal:", cmbSucursal);
        JPanel botonesRegistro = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesRegistro.add(UtilGui.boton("Registrar", "btnRegistrar", e -> registrar()));

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busqueda.setBorder(BorderFactory.createTitledBorder("Consultar"));
        busqueda.add(new JLabel("Cédula:"));
        busqueda.add(txtBuscar);
        busqueda.add(UtilGui.boton("Buscar", "btnBuscar", e -> buscar()));
        busqueda.add(UtilGui.boton("Mostrar todos", "btnListar", e -> mostrar(cooperativa.getAsociados())));
        txtBuscar.addActionListener(e -> buscar());

        JPanel norte = new JPanel(new BorderLayout());
        JPanel registroCompleto = new JPanel(new BorderLayout());
        registroCompleto.add(registro, BorderLayout.CENTER);
        registroCompleto.add(botonesRegistro, BorderLayout.SOUTH);
        norte.add(registroCompleto, BorderLayout.CENTER);
        norte.add(busqueda, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(760, 560);
        setLocationRelativeTo(getOwner());
    }

    private void cargarSucursales() {
        cmbSucursal.removeAllItems();
        for (Sucursal s : cooperativa.getSucursales()) {
            cmbSucursal.addItem(s);
        }
    }

    private void registrar() {
        try {
            Sucursal elegida = (Sucursal) cmbSucursal.getSelectedItem();
            if (elegida == null) {
                throw new CoopeTicaException("Primero registre al menos una sucursal.");
            }
            Asociado a = cooperativa.registrarAsociado(txtCedula.getText(), txtNombre.getText(),
                    txtNumero.getText(), elegida.getCodigo());
            txtCedula.setText("");
            txtNombre.setText("");
            txtNumero.setText("");
            mostrar(cooperativa.getAsociados());
            lblEstado.setText("Asociado registrado: " + a);
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void buscar() {
        try {
            Asociado a = cooperativa.buscarAsociado(Validador.cedula(txtBuscar.getText()));
            if (a == null) {
                mostrar(List.of());
                lblEstado.setText("No existe un asociado con esa cédula.");
            } else {
                mostrar(List.of(a));
                lblEstado.setText("Asociado encontrado.");
            }
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void mostrar(List<Asociado> lista) {
        modelo.setRowCount(0);
        for (Asociado a : lista) {
            modelo.addRow(new Object[] {a.getCedula(), a.getNumeroAsociado(), a.getNombre(),
                a.getSucursal().getNombre(), UtilGui.monto(a.getSaldoAportes())});
        }
        if (lista.size() == cooperativa.getAsociados().size()) {
            lblEstado.setText(lista.size() + " asociado(s) registrado(s).");
        }
    }
}
