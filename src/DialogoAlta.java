import javax.swing.JFrame;

/**
 * Diálogo de <b>alta</b>: pide identificador, fecha e importe y añade una
 * transacción nueva.
 */
public class DialogoAlta extends DialogoOperacion {

    /**
     * @param padre ventana principal
     * @param gi    gestor de idiomas
     * @param g     gestor de transacciones
     */
    public DialogoAlta(JFrame padre, GestorIdiomas gi, GestorTransacciones g) {
        super(padre, gi, g, Textos.ALTA, true, true);
    }

    /**
     * Da de alta la transacción con los datos del formulario.
     *
     * @return mensaje de éxito en el idioma activo
     * @throws RegistroException si faltan datos, son inválidos o el ID ya existe
     */
    @Override protected String ejecutar() throws RegistroException {
        gestor.alta(new Transaccion(leerId(), leerFecha(), leerImporte()));
        return gi.t(Textos.EXITO);
    }
}
