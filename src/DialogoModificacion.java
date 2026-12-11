import javax.swing.JFrame;

/**
 * Diálogo de <b>modificación</b>: pide el identificador de una transacción
 * existente y los nuevos valores de fecha e importe.
 */
public class DialogoModificacion extends DialogoOperacion {

    /**
     * @param padre ventana principal
     * @param gi    gestor de idiomas
     * @param g     gestor de transacciones
     */
    public DialogoModificacion(JFrame padre, GestorIdiomas gi, GestorTransacciones g) {
        super(padre, gi, g, Textos.MODIFICACION, true, true);
    }

    /**
     * Modifica la transacción indicada. Primero se valida todo (existencia,
     * fecha e importe) y solo después se cambia nada.
     *
     * @return mensaje de éxito en el idioma activo
     * @throws RegistroException si el ID no existe o algún dato no es válido
     */
    @Override protected String ejecutar() throws RegistroException {
        String id = leerId();
        gestor.consulta(id);                          // lanza ERR_NO_EXISTE si no está
        gestor.modificacion(id, leerFecha(), leerImporte());
        return gi.t(Textos.EXITO);
    }
}
