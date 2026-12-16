package coopetica.modelo;

/** Estados posibles de una cuota. */
public enum EstadoCuota {
    /** Cuota por pagar. */
    PENDIENTE,
    /** Cuota ya pagada. */
    PAGADA,
    /** Cuota anulada junto con su préstamo. */
    ANULADA
}
