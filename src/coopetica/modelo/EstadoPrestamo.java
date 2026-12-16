package coopetica.modelo;

/** Estados posibles de un préstamo. */
public enum EstadoPrestamo {
    /** Préstamo vigente, con cuotas pendientes. */
    ACTIVO,
    /** Préstamo con todas sus cuotas pagadas. */
    CANCELADO,
    /** Préstamo anulado; sus cuotas pendientes quedan anuladas. */
    ANULADO
}
