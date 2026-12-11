import javax.swing.JFrame;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * Diálogo de <b>consulta</b>: pide el identificador y muestra los datos de la
 * transacción, con la fecha y el importe formateados según el idioma activo.
 */
public class DialogoConsulta extends DialogoOperacion {

    /**
     * @param padre ventana principal
     * @param gi    gestor de idiomas
     * @param g     gestor de transacciones
     */
    public DialogoConsulta(JFrame padre, GestorIdiomas gi, GestorTransacciones g) {
        super(padre, gi, g, Textos.CONSULTA, false, false);
    }

    /**
     * Busca la transacción y construye el texto a mostrar.
     *
     * @return texto con identificador, fecha e importe en el formato del idioma activo
     * @throws RegistroException si el ID está vacío o no existe
     */
    @Override protected String ejecutar() throws RegistroException {
        Transaccion t = gestor.consulta(leerId());
        String fecha = t.getFecha().format(
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale()));
        String importe = NumberFormat.getCurrencyInstance(localeConPais()).format(t.getImporte());
        return gi.t(Textos.ID) + ": " + t.getIdTransaccion() + "\n"
             + gi.t(Textos.FECHA) + ": " + fecha + "\n"
             + gi.t(Textos.IMPORTE) + ": " + importe;
    }
}
