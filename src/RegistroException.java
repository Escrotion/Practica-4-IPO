/**
 * Error producido al gestionar los registros o los archivos de datos.
 * <p>
 * No guarda un texto, sino un <b>código de error</b>: la posición del
 * mensaje correspondiente en el fichero de idiomas (ver {@link Textos}).
 * Así, quien captura la excepción obtiene el mensaje en el idioma activo
 * con {@code gestorIdiomas.t(e.getCodigoError())}.
 */
public class RegistroException extends Exception {

    /** Posición del mensaje de error en el fichero de idiomas. */
    private final int codigoError;

    /**
     * @param codigoError constante de {@link Textos} con la posición del mensaje
     */
    public RegistroException(int codigoError) {
        super("Error " + codigoError);
        this.codigoError = codigoError;
    }

    /** @return la posición del mensaje de error en el fichero de idiomas */
    public int getCodigoError() { return codigoError; }
}
