package coopetica.gui;

import coopetica.excepciones.CoopeTicaException;
import coopetica.interes.FabricaPoliticas;
import coopetica.modelo.Cuota;
import coopetica.modelo.Prestamo;
import coopetica.servicio.Cooperativa;
import coopetica.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Ventana de los módulos Préstamos y Cuotas: solicitar, anular, listar cuotas y marcarlas como pagadas. */
public class VentanaPrestamos extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Cooperativa cooperativa;
    private final JTextField txtCedula = UtilGui.campo("txtCedula", 14);
    private final JTextField txtMonto = UtilGui.campo("txtMonto", 12);
    private final JTextField txtPlazo = UtilGui.campo("txtPlazo", 6);
    private final JComboBox<String> cmbPolitica = new JComboBox<>(FabricaPoliticas.nombresDisponibles());
    private final DefaultTableModel modeloPrestamos =
            UtilGui.modeloTabla("ID", "Cédula", "Asociado", "Monto", "Plazo", "Política", "Estado");
    private final JTable tablaPrestamos = UtilGui.tabla(modeloPrestamos, "tablaPrestamos");
    private final DefaultTableModel modeloCuotas = UtilGui.modeloTabla("N°", "Monto", "Vencimiento", "Estado");
    private final JTable tablaCuotas = UtilGui.tabla(modeloCuotas, "tablaCuotas");
    private final JLabel lblEstado = new JLabel(" ");

    /**
     * Crea la ventana.
     *
     * @param dueno ventana principal (puede ser null)
     * @param cooperativa sistema sobre el que se opera
     */
    public VentanaPrestamos(Frame dueno, Cooperativa cooperativa) {
        super(dueno, "Préstamos y cuotas", true);
        this.cooperativa = cooperativa;
        cmbPolitica.setName("cmbPolitica");
        lblEstado.setName("lblEstado");
        construir();
        UtilGui.anchos(tablaPrestamos, 40, 100, 230, 110, 80, 110, 100);
        mostrar(cooperativa.getPrestamos());
    }

    /**
     * Selecciona un préstamo en la tabla y muestra sus cuotas.
     *
     * @param id identificador del préstamo
     */
    public void seleccionarPrestamo(int id) {
        for (int fila = 0; fila < modeloPrestamos.getRowCount(); fila++) {
            if (Integer.parseInt(String.valueOf(modeloPrestamos.getValueAt(fila, 0))) == id) {
                tablaPrestamos.setRowSelectionInterval(fila, fila);
            }
        }
    }

    private void construir() {
        JPanel solicitud = new JPanel(new GridBagLayout());
        solicitud.setBorder(BorderFactory.createTitledBorder("Solicitar préstamo"));
        UtilGui.agregarFila(solicitud, 0, 0, "Cédula:", txtCedula);
        UtilGui.agregarFila(solicitud, 0, 2, "Monto:", txtMonto);
        UtilGui.agregarFila(solicitud, 1, 0, "Plazo (meses):", txtPlazo);
        UtilGui.agregarFila(solicitud, 1, 2, "Interés:", cmbPolitica);
        JPanel botonesSolicitud = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesSolicitud.add(UtilGui.boton("Ver préstamos del asociado", "btnFiltrar", e -> filtrar()));
        botonesSolicitud.add(UtilGui.boton("Ver todos", "btnTodos", e -> mostrar(cooperativa.getPrestamos())));
        botonesSolicitud.add(UtilGui.boton("Solicitar préstamo", "btnSolicitar", e -> solicitar()));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(solicitud, BorderLayout.CENTER);
        norte.add(botonesSolicitud, BorderLayout.SOUTH);

        // Al elegir un préstamo, se listan sus cuotas.
        tablaPrestamos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarCuotas();
            }
        });

        JPanel panelPrestamos = new JPanel(new BorderLayout());
        panelPrestamos.setBorder(BorderFactory.createTitledBorder("Préstamos"));
        panelPrestamos.add(new JScrollPane(tablaPrestamos), BorderLayout.CENTER);
        JPanel botonesPrestamo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesPrestamo.add(UtilGui.boton("Anular préstamo seleccionado", "btnAnular", e -> anular()));
        panelPrestamos.add(botonesPrestamo, BorderLayout.SOUTH);

        JPanel panelCuotas = new JPanel(new BorderLayout());
        panelCuotas.setBorder(BorderFactory.createTitledBorder("Cuotas del préstamo seleccionado"));
        panelCuotas.add(new JScrollPane(tablaCuotas), BorderLayout.CENTER);
        JPanel botonesCuota = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesCuota.add(UtilGui.boton("Marcar cuota como pagada", "btnPagar", e -> pagar()));
        panelCuotas.add(botonesCuota, BorderLayout.SOUTH);

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelPrestamos, panelCuotas);
        division.setResizeWeight(0.5);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(norte, BorderLayout.NORTH);
        contenido.add(division, BorderLayout.CENTER);
        contenido.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setSize(880, 760);
        setLocationRelativeTo(getOwner());
    }

    private void solicitar() {
        try {
            Prestamo p = cooperativa.solicitarPrestamo(txtCedula.getText(), txtMonto.getText(),
                    txtPlazo.getText(), (String) cmbPolitica.getSelectedItem());
            txtMonto.setText("");
            txtPlazo.setText("");
            mostrar(cooperativa.getPrestamos());
            seleccionarPrestamo(p.getId());
            lblEstado.setText("Préstamo " + p.getId() + " creado con " + p.getCuotas().size()
                    + " cuotas. Total a pagar: " + UtilGui.monto(p.getTotalAPagar()));
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void filtrar() {
        try {
            mostrar(cooperativa.exigirAsociado(txtCedula.getText()).getPrestamos());
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private Prestamo prestamoSeleccionado() throws CoopeTicaException {
        int fila = tablaPrestamos.getSelectedRow();
        if (fila < 0) {
            throw new CoopeTicaException("Seleccione un préstamo de la tabla.");
        }
        return cooperativa.buscarPrestamo(Integer.parseInt(String.valueOf(modeloPrestamos.getValueAt(fila, 0))));
    }

    private void anular() {
        try {
            Prestamo p = prestamoSeleccionado();
            cooperativa.anularPrestamo(p.getId());
            refrescarManteniendoSeleccion(p.getId());
            lblEstado.setText("Préstamo " + p.getId() + " anulado junto con sus cuotas pendientes.");
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void pagar() {
        try {
            Prestamo p = prestamoSeleccionado();
            int filaCuota = tablaCuotas.getSelectedRow();
            if (filaCuota < 0) {
                throw new CoopeTicaException("Seleccione una cuota de la tabla.");
            }
            int numero = Validador.enteroPositivo(String.valueOf(modeloCuotas.getValueAt(filaCuota, 0)), "cuota");
            cooperativa.pagarCuota(p.getId(), numero);
            refrescarManteniendoSeleccion(p.getId());
            lblEstado.setText("Cuota " + numero + " marcada como pagada. Estado del préstamo: " + p.getEstado());
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }

    private void refrescarManteniendoSeleccion(int id) {
        mostrar(cooperativa.getPrestamos());
        seleccionarPrestamo(id);
    }

    private void mostrar(List<Prestamo> lista) {
        modeloPrestamos.setRowCount(0);
        modeloCuotas.setRowCount(0);
        for (Prestamo p : lista) {
            modeloPrestamos.addRow(new Object[] {p.getId(), p.getAsociado().getCedula(), p.getAsociado().getNombre(),
                UtilGui.monto(p.getMonto()), p.getPlazoMeses() + " meses", p.getNombrePolitica(), p.getEstado()});
        }
    }

    private void mostrarCuotas() {
        modeloCuotas.setRowCount(0);
        try {
            int fila = tablaPrestamos.getSelectedRow();
            if (fila >= 0) {
                for (Cuota c : prestamoSeleccionado().getCuotas()) {
                    modeloCuotas.addRow(new Object[] {c.getNumero(), UtilGui.monto(c.getMonto()),
                        c.getFechaVencimiento().format(FECHA), c.getEstado()});
                }
            }
        } catch (CoopeTicaException ex) {
            UtilGui.error(this, ex.getMessage());
        }
    }
}
