package coopetica.reportes;

import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genera los reportes de texto de la cooperativa. Depende de {@link Cooperativa} solo para
 * leer datos (relación de dependencia): no modifica nada.
 */
public final class GeneradorReportes {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private GeneradorReportes() {
        // Clase de utilidades: no se instancia.
    }

    private static String dinero(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /**
     * Reporte de asociados agrupados por sucursal, con su saldo de aportes y los totales.
     *
     * @param cooperativa sistema del que se leen los datos
     * @return el texto del reporte
     */
    public static String reporteAsociadosPorSucursal(Cooperativa cooperativa) {
        StringBuilder sb = new StringBuilder();
        sb.append("COOPETICA R.L. - ASOCIADOS POR SUCURSAL\n");
        sb.append("Generado el ").append(LocalDate.now().format(FECHA)).append("\n");
        sb.append("=".repeat(78)).append("\n");
        double granTotal = 0;
        for (Sucursal sucursal : cooperativa.getSucursales()) {
            sb.append("\nSucursal ").append(sucursal.getCodigo()).append(" - ").append(sucursal.getNombre()).append("\n");
            sb.append(String.format("  %-14s %-10s %-30s %15s%n", "Cédula", "N° asoc.", "Nombre", "Aportes"));
            if (sucursal.getAsociados().isEmpty()) {
                sb.append("  (sin asociados)\n");
            }
            for (Asociado a : sucursal.getAsociados()) {
                sb.append(String.format("  %-14s %-10s %-30s %15s%n", a.getCedula(), a.getNumeroAsociado(),
                        a.getNombre(), dinero(a.getSaldoAportes())));
            }
            sb.append(String.format("  %-56s %15s%n", "Total de la sucursal:", dinero(sucursal.getTotalAportes())));
            granTotal += sucursal.getTotalAportes();
        }
        sb.append("\n").append("=".repeat(78)).append("\n");
        sb.append(String.format("%-58s %15s%n", "TOTAL GENERAL DE APORTES:", dinero(granTotal)));
        return sb.toString();
    }

    /**
     * Reporte del estado de los préstamos activos: avance de pagos, saldo pendiente y próxima cuota.
     *
     * @param cooperativa sistema del que se leen los datos
     * @return el texto del reporte
     */
    public static String reporteEstadoPrestamos(Cooperativa cooperativa) {
        StringBuilder sb = new StringBuilder();
        sb.append("COOPETICA R.L. - ESTADO DE PRÉSTAMOS ACTIVOS\n");
        sb.append("Generado el ").append(LocalDate.now().format(FECHA)).append("\n");
        sb.append("=".repeat(96)).append("\n");
        sb.append(String.format("%-4s %-30s %12s %-12s %-7s %14s %-12s%n", "ID", "Asociado", "Monto",
                "Política", "Pagadas", "Saldo pend.", "Próx. venc."));
        double totalPendiente = 0;
        int cantidad = 0;
        for (Prestamo p : cooperativa.getPrestamosActivos()) {
            Cuota proxima = p.getProximaCuota();
            sb.append(String.format("%-4d %-30s %12s %-12s %-7s %14s %-12s%n", p.getId(),
                    p.getAsociado().getNombre(), dinero(p.getMonto()), p.getNombrePolitica(),
                    p.getCuotasPagadas() + "/" + p.getPlazoMeses(), dinero(p.getSaldoPendiente()),
                    proxima == null ? "-" : proxima.getFechaVencimiento().format(FECHA)));
            totalPendiente += p.getSaldoPendiente();
            cantidad++;
        }
        if (cantidad == 0) {
            sb.append("(no hay préstamos activos)\n");
        }
        sb.append("=".repeat(96)).append("\n");
        sb.append("Préstamos activos: ").append(cantidad).append("\n");
        sb.append("Saldo pendiente total: ").append(dinero(totalPendiente)).append("\n");
        return sb.toString();
    }

    /**
     * Guarda el texto de un reporte en un archivo.
     *
     * @param contenido texto del reporte
     * @param destino archivo donde se guarda (se reemplaza si existe)
     * @throws IOException si falla la escritura
     */
    public static void guardarReporte(String contenido, File destino) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            escritor.write(contenido);
        }
    }
}
