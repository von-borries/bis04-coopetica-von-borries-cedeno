package coopetica.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Cuota mensual de un préstamo. No existe fuera de su préstamo (composición): su
 * constructor es visible solo dentro del paquete y únicamente {@link Prestamo} la crea.
 */
public class Cuota implements Persistible {

    private final Prestamo prestamo;
    private final int numero;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private EstadoCuota estado;

    /**
     * Crea una cuota. Solo la invoca {@link Prestamo}.
     *
     * @param prestamo préstamo dueño de la cuota
     * @param numero número de cuota dentro del préstamo (1, 2, 3...)
     * @param monto monto de la cuota
     * @param fechaVencimiento fecha en que vence
     * @param estado estado inicial
     */
    Cuota(Prestamo prestamo, int numero, double monto, LocalDate fechaVencimiento, EstadoCuota estado) {
        this.prestamo = prestamo;
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    /**
     * Devuelve el préstamo al que pertenece la cuota.
     *
     * @return el préstamo dueño
     */
    public Prestamo getPrestamo() {
        return prestamo;
    }

    /**
     * Devuelve el número de cuota.
     *
     * @return el número
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Devuelve el monto de la cuota.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve la fecha de vencimiento.
     *
     * @return la fecha de vencimiento
     */
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /**
     * Devuelve el estado de la cuota.
     *
     * @return el estado
     */
    public EstadoCuota getEstado() {
        return estado;
    }

    /**
     * Cambia el estado de la cuota. Solo lo usa {@link Prestamo} al pagar o anular.
     *
     * @param estado nuevo estado
     */
    void setEstado(EstadoCuota estado) {
        this.estado = estado;
    }

    /**
     * Texto descriptivo de la cuota.
     *
     * @return número, monto, vencimiento y estado
     */
    @Override
    public String toString() {
        return "Cuota " + numero + " - " + String.format(Locale.US, "%,.2f", monto) + " - vence "
                + fechaVencimiento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " - " + estado;
    }

    /**
     * Línea de archivo: idPréstamo;número;monto;vencimiento(AAAA-MM-DD);estado.
     *
     * @return la línea a guardar
     */
    @Override
    public String toLinea() {
        return prestamo.getId() + SEPARADOR + numero + SEPARADOR + monto + SEPARADOR
                + fechaVencimiento + SEPARADOR + estado;
    }
}
