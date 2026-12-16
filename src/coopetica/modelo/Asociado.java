package coopetica.modelo;

import coopetica.excepciones.CoopeTicaException;
import coopetica.util.Validador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Persona asociada a la cooperativa. Pertenece a exactamente una sucursal, mantiene un
 * saldo de aportes, puede tener varias cuentas y un solo préstamo activo a la vez.
 */
public class Asociado implements Persistible {

    private final String cedula;
    private final String numeroAsociado;
    private String nombre;
    private Sucursal sucursal;
    private double saldoAportes;
    private final ArrayList<Cuenta> cuentas = new ArrayList<>();
    private final ArrayList<Prestamo> prestamos = new ArrayList<>();

    /**
     * Crea un asociado y lo registra en su sucursal.
     * La cédula y el número de asociado no cambian después de creados (regla 6).
     *
     * @param cedula cédula, ya validada
     * @param numeroAsociado número de asociado, ya validado
     * @param nombre nombre completo
     * @param sucursal sucursal a la que pertenece; no puede ser null (regla 1)
     * @param saldoAportes saldo inicial de aportes (0 para un asociado nuevo)
     */
    public Asociado(String cedula, String numeroAsociado, String nombre, Sucursal sucursal, double saldoAportes) {
        if (sucursal == null) {
            throw new IllegalArgumentException("Un asociado debe pertenecer a una sucursal.");
        }
        this.cedula = cedula;
        this.numeroAsociado = numeroAsociado;
        this.nombre = nombre;
        this.sucursal = sucursal;
        this.saldoAportes = saldoAportes;
        sucursal.agregarAsociado(this);
    }

    /**
     * Devuelve la cédula.
     *
     * @return la cédula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Devuelve el número de asociado.
     *
     * @return el número de asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Devuelve el nombre completo.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre del asociado.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve la sucursal a la que pertenece.
     *
     * @return la sucursal
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Devuelve el saldo de aportes.
     *
     * @return el saldo de aportes
     */
    public double getSaldoAportes() {
        return saldoAportes;
    }

    /**
     * Deposita un aporte.
     *
     * @param monto monto a depositar; debe ser mayor que cero
     * @throws CoopeTicaException si el monto no es válido
     */
    public void depositarAporte(double monto) throws CoopeTicaException {
        Validador.verificarMontoPositivo(monto);
        saldoAportes = Validador.redondear(saldoAportes + monto);
    }

    /**
     * Retira un aporte. El retiro no puede dejar el saldo en negativo.
     *
     * @param monto monto a retirar; debe ser mayor que cero
     * @throws CoopeTicaException si el monto no es válido o excede el saldo de aportes
     */
    public void retirarAporte(double monto) throws CoopeTicaException {
        Validador.verificarMontoPositivo(monto);
        if (monto > saldoAportes) {
            throw new CoopeTicaException("El retiro excede el saldo de aportes disponible.");
        }
        saldoAportes = Validador.redondear(saldoAportes - monto);
    }

    /**
     * Devuelve las cuentas del asociado en una vista de solo lectura.
     *
     * @return lista de cuentas
     */
    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    /**
     * Agrega una cuenta al asociado. Lo invoca el constructor de {@link Cuenta}.
     *
     * @param cuenta cuenta que pertenece al asociado
     */
    void agregarCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    /**
     * Devuelve todos los préstamos del asociado (activos, cancelados y anulados).
     *
     * @return lista de préstamos de solo lectura
     */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }

    /**
     * Registra un préstamo en el asociado. Aplica la regla 2: solo un préstamo activo a la vez.
     * Lo invoca el constructor de {@link Prestamo}.
     *
     * @param prestamo préstamo a registrar
     * @throws CoopeTicaException si el asociado ya tiene un préstamo activo y este también lo es
     */
    void agregarPrestamo(Prestamo prestamo) throws CoopeTicaException {
        if (prestamo.estaActivo() && getPrestamoActivo() != null) {
            throw new CoopeTicaException("El asociado " + cedula + " ya tiene un préstamo activo.");
        }
        prestamos.add(prestamo);
    }

    /**
     * Busca el préstamo activo del asociado, recorriendo la lista con un iterador.
     *
     * @return el préstamo activo, o null si no tiene
     */
    public Prestamo getPrestamoActivo() {
        Iterator<Prestamo> it = prestamos.iterator();
        while (it.hasNext()) {
            Prestamo p = it.next();
            if (p.estaActivo()) {
                return p;
            }
        }
        return null;
    }

    /**
     * Dos asociados son iguales si tienen la misma cédula (regla 5: la cédula es única).
     *
     * @param otro objeto a comparar
     * @return true si es un asociado con la misma cédula
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Asociado)) {
            return false;
        }
        return cedula.equals(((Asociado) otro).cedula);
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return el hash de la cédula
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    /**
     * Texto descriptivo del asociado.
     *
     * @return "Nombre (cédula)"
     */
    @Override
    public String toString() {
        return nombre + " (" + cedula + ")";
    }

    /**
     * Línea de archivo: cédula;número;nombre;códigoSucursal;saldoAportes.
     *
     * @return la línea a guardar
     */
    @Override
    public String toLinea() {
        return cedula + SEPARADOR + numeroAsociado + SEPARADOR + nombre + SEPARADOR
                + sucursal.getCodigo() + SEPARADOR + saldoAportes;
    }
}
