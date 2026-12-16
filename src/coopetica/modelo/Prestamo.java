package coopetica.modelo;

import coopetica.excepciones.CoopeTicaException;
import coopetica.interes.PoliticaInteres;
import coopetica.util.Validador;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Préstamo de un asociado. Al solicitarse genera automáticamente una cuota por cada mes.
 * Las cuotas le pertenecen (composición): si el préstamo se anula, sus cuotas se anulan.
 * Depende de {@link PoliticaInteres} solo para calcular el interés al crearse (dependencia).
 */
public class Prestamo implements Persistible {

    private final int id;
    private final Asociado asociado;
    private final double monto;
    private final int plazoMeses;
    private final LocalDate fechaSolicitud;
    private final String nombrePolitica;
    private EstadoPrestamo estado;
    private final ArrayList<Cuota> cuotas = new ArrayList<>();

    /**
     * Solicita un préstamo nuevo y genera sus cuotas mensuales.
     * Cada cuota vence un mes después de la anterior, empezando un mes después de la solicitud.
     *
     * @param id identificador único del préstamo
     * @param asociado asociado que lo solicita
     * @param monto capital solicitado; debe ser mayor que cero
     * @param plazoMeses cantidad de cuotas mensuales (1 a {@link Validador#PLAZO_MAXIMO})
     * @param fechaSolicitud fecha de la solicitud
     * @param politica política de interés que se aplica al capital (estrategia)
     * @throws CoopeTicaException si el monto o el plazo no son válidos, o si el asociado ya tiene un préstamo activo
     */
    public Prestamo(int id, Asociado asociado, double monto, int plazoMeses, LocalDate fechaSolicitud,
            PoliticaInteres politica) throws CoopeTicaException {
        this(id, asociado, monto, plazoMeses, fechaSolicitud, politica.getNombre(), EstadoPrestamo.ACTIVO);
        generarCuotas(politica);
    }

    /**
     * Reconstruye un préstamo leído de archivo, sin generar cuotas
     * (las cuotas se agregan después con {@link #cargarCuota}).
     *
     * @param id identificador del préstamo
     * @param asociado asociado dueño
     * @param monto capital
     * @param plazoMeses cantidad de cuotas
     * @param fechaSolicitud fecha de solicitud
     * @param nombrePolitica nombre de la política de interés usada
     * @param estado estado guardado
     * @throws CoopeTicaException si los datos no son válidos o rompen la regla del préstamo único
     */
    public Prestamo(int id, Asociado asociado, double monto, int plazoMeses, LocalDate fechaSolicitud,
            String nombrePolitica, EstadoPrestamo estado) throws CoopeTicaException {
        Validador.verificarMontoPositivo(monto);
        if (plazoMeses < 1 || plazoMeses > Validador.PLAZO_MAXIMO) {
            throw new CoopeTicaException("El plazo debe estar entre 1 y " + Validador.PLAZO_MAXIMO + " meses.");
        }
        this.id = id;
        this.asociado = asociado;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.fechaSolicitud = fechaSolicitud;
        this.nombrePolitica = nombrePolitica;
        this.estado = estado;
        asociado.agregarPrestamo(this);
    }

    private void generarCuotas(PoliticaInteres politica) {
        double total = Validador.redondear(monto + politica.calcularInteresTotal(monto, plazoMeses));
        double base = Validador.redondear(total / plazoMeses);
        double acumulado = 0;
        for (int i = 1; i <= plazoMeses; i++) {
            double montoCuota = (i == plazoMeses) ? Validador.redondear(total - acumulado) : base;
            acumulado += montoCuota;
            cuotas.add(new Cuota(this, i, montoCuota, fechaSolicitud.plusMonths(i), EstadoCuota.PENDIENTE));
        }
    }

    /**
     * Agrega una cuota leída de archivo.
     *
     * @param numero número de cuota
     * @param monto monto de la cuota
     * @param vencimiento fecha de vencimiento
     * @param estadoCuota estado guardado
     */
    public void cargarCuota(int numero, double monto, LocalDate vencimiento, EstadoCuota estadoCuota) {
        cuotas.add(new Cuota(this, numero, monto, vencimiento, estadoCuota));
    }

    /**
     * Devuelve el identificador.
     *
     * @return el id
     */
    public int getId() {
        return id;
    }

    /**
     * Devuelve el asociado dueño del préstamo.
     *
     * @return el asociado
     */
    public Asociado getAsociado() {
        return asociado;
    }

    /**
     * Devuelve el capital solicitado.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve el plazo.
     *
     * @return cantidad de meses
     */
    public int getPlazoMeses() {
        return plazoMeses;
    }

    /**
     * Devuelve la fecha de solicitud.
     *
     * @return la fecha
     */
    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Devuelve el nombre de la política de interés aplicada.
     *
     * @return el nombre de la política
     */
    public String getNombrePolitica() {
        return nombrePolitica;
    }

    /**
     * Devuelve el estado del préstamo.
     *
     * @return el estado
     */
    public EstadoPrestamo getEstado() {
        return estado;
    }

    /**
     * Indica si el préstamo está activo.
     *
     * @return true si su estado es ACTIVO
     */
    public boolean estaActivo() {
        return estado == EstadoPrestamo.ACTIVO;
    }

    /**
     * Devuelve las cuotas en una vista de solo lectura.
     *
     * @return lista de cuotas
     */
    public List<Cuota> getCuotas() {
        return Collections.unmodifiableList(cuotas);
    }

    /**
     * Busca una cuota por su número.
     *
     * @param numero número de cuota
     * @return la cuota, o null si no existe
     */
    public Cuota buscarCuota(int numero) {
        for (Cuota c : cuotas) {
            if (c.getNumero() == numero) {
                return c;
            }
        }
        return null;
    }

    /**
     * Marca una cuota como pagada. Si con ella se pagan todas, el préstamo queda CANCELADO.
     *
     * @param numero número de la cuota a pagar
     * @throws CoopeTicaException si el préstamo no está activo, la cuota no existe o ya no está pendiente
     */
    public void pagarCuota(int numero) throws CoopeTicaException {
        if (!estaActivo()) {
            throw new CoopeTicaException("Solo se pueden pagar cuotas de un préstamo activo.");
        }
        Cuota cuota = buscarCuota(numero);
        if (cuota == null) {
            throw new CoopeTicaException("La cuota " + numero + " no existe en este préstamo.");
        }
        if (cuota.getEstado() != EstadoCuota.PENDIENTE) {
            throw new CoopeTicaException("La cuota " + numero + " ya no está pendiente.");
        }
        cuota.setEstado(EstadoCuota.PAGADA);
        if (getCuotasPendientes() == 0) {
            estado = EstadoPrestamo.CANCELADO;
        }
    }

    /**
     * Anula el préstamo y todas sus cuotas pendientes (regla 3).
     *
     * @throws CoopeTicaException si el préstamo no está activo
     */
    public void anular() throws CoopeTicaException {
        if (!estaActivo()) {
            throw new CoopeTicaException("Solo se puede anular un préstamo activo.");
        }
        estado = EstadoPrestamo.ANULADO;
        Iterator<Cuota> it = cuotas.iterator();
        while (it.hasNext()) {
            Cuota c = it.next();
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                c.setEstado(EstadoCuota.ANULADA);
            }
        }
    }

    /**
     * Cuenta las cuotas pendientes.
     *
     * @return cantidad de cuotas en estado PENDIENTE
     */
    public int getCuotasPendientes() {
        int cantidad = 0;
        for (Cuota c : cuotas) {
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Cuenta las cuotas ya pagadas.
     *
     * @return cantidad de cuotas en estado PAGADA
     */
    public int getCuotasPagadas() {
        int cantidad = 0;
        for (Cuota c : cuotas) {
            if (c.getEstado() == EstadoCuota.PAGADA) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Suma los montos de todas las cuotas: capital más interés.
     *
     * @return el total a pagar
     */
    public double getTotalAPagar() {
        double total = 0;
        for (Cuota c : cuotas) {
            total += c.getMonto();
        }
        return Validador.redondear(total);
    }

    /**
     * Suma lo que falta por pagar (cuotas pendientes).
     *
     * @return el saldo pendiente
     */
    public double getSaldoPendiente() {
        double total = 0;
        for (Cuota c : cuotas) {
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                total += c.getMonto();
            }
        }
        return Validador.redondear(total);
    }

    /**
     * Devuelve la próxima cuota por pagar.
     *
     * @return la primera cuota pendiente, o null si no hay
     */
    public Cuota getProximaCuota() {
        for (Cuota c : cuotas) {
            if (c.getEstado() == EstadoCuota.PENDIENTE) {
                return c;
            }
        }
        return null;
    }

    /**
     * Dos préstamos son iguales si tienen el mismo id.
     *
     * @param otro objeto a comparar
     * @return true si es un préstamo con el mismo id
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Prestamo)) {
            return false;
        }
        return id == ((Prestamo) otro).id;
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return el hash del id
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Texto descriptivo del préstamo.
     *
     * @return id, asociado, monto, plazo y estado
     */
    @Override
    public String toString() {
        return "Préstamo " + id + " de " + asociado.getNombre() + " - "
                + String.format(java.util.Locale.US, "%,.2f", monto) + " a " + plazoMeses + " meses - " + estado;
    }

    /**
     * Línea de archivo: id;cédula;monto;plazo;política;fechaSolicitud;estado.
     *
     * @return la línea a guardar
     */
    @Override
    public String toLinea() {
        return id + SEPARADOR + asociado.getCedula() + SEPARADOR + monto + SEPARADOR + plazoMeses + SEPARADOR
                + nombrePolitica + SEPARADOR + fechaSolicitud + SEPARADOR + estado;
    }
}
