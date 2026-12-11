import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal de la aplicación, con un menú de escritorio
 * (Archivo, Operaciones, Idioma y Ayuda), la bandera del idioma activo y una
 * imagen internacionalizada.
 * <p>
 * Toda la funcionalidad cuelga de esta única ventana: cada operación abre un
 * diálogo nuevo. Se suscribe a {@link GestorIdiomas} para refrescar todos sus
 * textos, la bandera y la imagen cuando se cambia de idioma, sin reiniciar.
 */
public class VentanaPrincipal extends JFrame {

    /** Gestor de idiomas (textos e imágenes). */
    private final GestorIdiomas gi;
    /** Gestor de transacciones (datos en memoria y persistencia). */
    private final GestorTransacciones gestor;

    private final JMenu mArchivo = new JMenu();
    private final JMenu mOperaciones = new JMenu();
    private final JMenu mIdioma = new JMenu();
    private final JMenu mAyuda = new JMenu();
    private final JMenuItem iAlta = new JMenuItem();
    private final JMenuItem iBaja = new JMenuItem();
    private final JMenuItem iConsulta = new JMenuItem();
    private final JMenuItem iModificacion = new JMenuItem();
    private final JMenuItem iSalir = new JMenuItem();
    private final JMenuItem iAcercaDe = new JMenuItem();

    /** Bandera del idioma activo, situada a la derecha de la barra de menú. */
    private final JLabel lblBandera = new JLabel();
    /** Imagen principal cuyo contenido cambia según el idioma. */
    private final JLabel lblImagen = new JLabel();

    /**
     * Construye la ventana, su menú y sus acciones, y se suscribe a los
     * cambios de idioma.
     *
     * @param gi     gestor de idiomas
     * @param gestor gestor de transacciones
     */
    public VentanaPrincipal(GestorIdiomas gi, GestorTransacciones gestor) {
        this.gi = gi;
        this.gestor = gestor;

        // Barra de menú
        JMenuBar barra = new JMenuBar();
        mArchivo.add(iSalir);
        mOperaciones.add(iAlta);
        mOperaciones.add(iBaja);
        mOperaciones.add(iConsulta);
        mOperaciones.add(iModificacion);
        mAyuda.add(iAcercaDe);
        barra.add(mArchivo);
        barra.add(mOperaciones);
        barra.add(mIdioma);
        barra.add(mAyuda);
        barra.add(Box.createHorizontalGlue());   // empuja la bandera a la derecha
        barra.add(lblBandera);
        setJMenuBar(barra);

        // Contenido: la imagen internacionalizada
        lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
        add(lblImagen, BorderLayout.CENTER);

        // Acciones: cada operación abre un diálogo nuevo
        iSalir.addActionListener(e -> salir());
        iAlta.addActionListener(e -> new DialogoAlta(this, gi, gestor).setVisible(true));
        iBaja.addActionListener(e -> new DialogoBaja(this, gi, gestor).setVisible(true));
        iConsulta.addActionListener(e -> new DialogoConsulta(this, gi, gestor).setVisible(true));
        iModificacion.addActionListener(e -> new DialogoModificacion(this, gi, gestor).setVisible(true));
        iAcercaDe.addActionListener(e -> JOptionPane.showMessageDialog(
                this, gi.t(Textos.TITULO_APP), gi.t(Textos.ACERCA_DE),
                JOptionPane.INFORMATION_MESSAGE));

        // Cerrar con la X también guarda los datos
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { salir(); }
        });

        // Cada cambio de idioma refresca toda la interfaz
        gi.addOyente(this::refrescar);
        refrescar();

        setSize(600, 450);
        setLocationRelativeTo(null);
    }

    /**
     * Aplica el idioma activo a todos los textos de la ventana, a la bandera,
     * a la imagen principal y a los botones de los cuadros de diálogo estándar.
     */
    private void refrescar() {
        setTitle(gi.t(Textos.TITULO_APP));
        mArchivo.setText(gi.t(Textos.MENU_ARCHIVO));
        mOperaciones.setText(gi.t(Textos.MENU_OPERACIONES));
        mIdioma.setText(gi.t(Textos.MENU_IDIOMA));
        mAyuda.setText(gi.t(Textos.MENU_AYUDA));
        iAlta.setText(gi.t(Textos.ALTA));
        iBaja.setText(gi.t(Textos.BAJA));
        iConsulta.setText(gi.t(Textos.CONSULTA));
        iModificacion.setText(gi.t(Textos.MODIFICACION));
        iSalir.setText(gi.t(Textos.SALIR));
        iAcercaDe.setText(gi.t(Textos.ACERCA_DE));

        // Traduce los botones de los JOptionPane
        UIManager.put("OptionPane.okButtonText", gi.t(Textos.ACEPTAR));
        UIManager.put("OptionPane.cancelButtonText", gi.t(Textos.CANCELAR));

        lblBandera.setIcon(escalar(gi.imagen(Textos.IMG_BANDERA), 32, 22));
        lblImagen.setIcon(escalar(gi.imagen(Textos.IMG_INTERNACIONAL), 400, 300));

        reconstruirMenuIdiomas();
    }

    /**
     * Reconstruye el menú Idioma con un elemento por cada idioma del fichero,
     * marcando el activo. Es dinámico: refleja los idiomas que haya en el fichero.
     */
    private void reconstruirMenuIdiomas() {
        mIdioma.removeAll();
        ButtonGroup grupo = new ButtonGroup();
        for (String codigo : gi.getCodigos()) {
            JRadioButtonMenuItem item =
                    new JRadioButtonMenuItem(gi.t(codigo, Textos.NOMBRE_IDIOMA));
            item.setSelected(codigo.equals(gi.getActual()));
            item.addActionListener(e -> gi.setIdioma(codigo));
            grupo.add(item);
            mIdioma.add(item);
        }
    }

    /**
     * Escala un icono a un tamaño dado.
     *
     * @param icono icono original (puede ser {@code null})
     * @param ancho ancho final en píxeles
     * @param alto  alto final en píxeles
     * @return el icono escalado, o {@code null} si el original era {@code null}
     */
    private Icon escalar(ImageIcon icono, int ancho, int alto) {
        if (icono == null) return null;
        Image img = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /**
     * Muestra una ventana emergente de error con título y mensaje traducidos.
     *
     * @param codigo posición del mensaje de error en el fichero de idiomas
     */
    public void mostrarError(int codigo) {
        JOptionPane.showMessageDialog(this, gi.t(codigo),
                gi.t(Textos.TITULO_ERROR), JOptionPane.ERROR_MESSAGE);
    }

    /** Guarda los datos en el TSV (mostrando un error si falla) y cierra la aplicación. */
    private void salir() {
        try {
            gestor.guardar();
        } catch (RegistroException e) {
            mostrarError(e.getCodigoError());
        }
        dispose();
        System.exit(0);
    }
}
