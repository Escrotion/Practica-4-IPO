import javax.swing.JFrame;

/**
 * Diálogo de <b>baja</b>: pide el identificador y elimina la transacción
 * correspondiente.
 */
public class DialogoBaja extends DialogoOperacion {

    /**
     * @param padre ventana principal
     * @param gi    gestor de idiomas
     * @param g     gestor de transacciones
     */
    public DialogoBaja(JFrame padre, GestorIdiomas gi, GestorTransacciones g) {
        super(padre, gi, g, Textos.BAJA, false, false);
    }

    /**
     * Elimina la transacción cuyo identificador se ha introducido.
     *
     * @return mensaje de éxito en el idioma activo
     * @throws RegistroException si el ID está vacío o no existe
     */
    @Override protected String ejecutar() throws RegistroException {
        gestor.baja(leerId());
        return gi.t(Textos.EXITO);
    }
}
