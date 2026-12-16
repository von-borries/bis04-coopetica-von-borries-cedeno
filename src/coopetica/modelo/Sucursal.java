package coopetica.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Sucursal de la cooperativa. Agrupa a los asociados que pertenecen a ella
 * (relación de agregación: los asociados se crean y se guardan por separado).
 */
public class Sucursal implements Persistible {

    private final String codigo;
    private String nombre;
    private final ArrayList<Asociado> asociados = new ArrayList<>();

    /**
     * Crea una sucursal.
     *
     * @param codigo código único de la sucursal (no cambia)
     * @param nombre nombre de la sucursal
     */
    public Sucursal(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    /**
     * Devuelve el código de la sucursal.
     *
     * @return el código
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve el nombre de la sucursal.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre de la sucursal.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve los asociados de la sucursal, en una vista que no se puede modificar.
     *
     * @return lista de solo lectura de asociados
     */
    public List<Asociado> getAsociados() {
        return Collections.unmodifiableList(asociados);
    }

    /**
     * Registra un asociado dentro de la sucursal. Lo invoca el constructor de {@link Asociado}.
     *
     * @param asociado asociado que pertenece a esta sucursal
     */
    void agregarAsociado(Asociado asociado) {
        if (!asociados.contains(asociado)) {
            asociados.add(asociado);
        }
    }

    /**
     * Suma los saldos de aportes de todos los asociados de la sucursal.
     *
     * @return el total de aportes de la sucursal
     */
    public double getTotalAportes() {
        double total = 0;
        for (Asociado a : asociados) {
            total += a.getSaldoAportes();
        }
        return total;
    }

    /**
     * Dos sucursales son iguales si tienen el mismo código.
     *
     * @param otro objeto a comparar
     * @return true si es una sucursal con el mismo código
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Sucursal)) {
            return false;
        }
        return codigo.equals(((Sucursal) otro).codigo);
    }

    /**
     * Código hash coherente con {@link #equals(Object)}.
     *
     * @return el hash del código
     */
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    /**
     * Texto con el que la sucursal aparece en listas y cuadros combinados.
     *
     * @return "CÓDIGO - Nombre"
     */
    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    /**
     * Línea de archivo: código;nombre.
     *
     * @return la línea a guardar
     */
    @Override
    public String toLinea() {
        return codigo + SEPARADOR + nombre;
    }
}
