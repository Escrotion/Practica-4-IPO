import java.time.LocalDate;

/**
 * Registro de la aplicación: una transacción económica.
 * <p>
 * Tiene tres campos: el identificador (clave primaria, no se puede cambiar
 * una vez creada la transacción), la fecha y el importe.
 */
public class Transaccion {

    /** Identificador único de la transacción (clave primaria). */
    private final String idTransaccion;

    /** Fecha en la que se realizó la transacción. */
    private LocalDate fecha;

    /** Importe de la transacción (puede ser negativo). */
    private double importe;

    /**
     * Crea una transacción.
     *
     * @param id      identificador único (clave primaria)
     * @param fecha   fecha de la transacción
     * @param importe importe de la transacción
     */
    public Transaccion(String id, LocalDate fecha, double importe) {
        this.idTransaccion = id;
        this.fecha = fecha;
        this.importe = importe;
    }

    /** @return el identificador (clave primaria) */
    public String getIdTransaccion() { return idTransaccion; }

    /** @return la fecha de la transacción */
    public LocalDate getFecha() { return fecha; }

    /** @return el importe de la transacción */
    public double getImporte() { return importe; }

    /** @param f nueva fecha */
    public void setFecha(LocalDate f) { this.fecha = f; }

    /** @param i nuevo importe */
    public void setImporte(double i) { this.importe = i; }
}
