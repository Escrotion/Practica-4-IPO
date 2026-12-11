import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Clase base de los cuatro diálogos de operación (alta, baja, consulta y
 * modificación).
 * <p>
 * Es una ventana modal con un formulario y los botones Aceptar y Cancelar.
 * Todos los textos (título, etiquetas y botones) se obtienen del idioma
 * activo. Al pulsar Aceptar se llama a {@link #ejecutar()}: si todo va bien,
 * el diálogo se cierra y se muestra un mensaje; si lanza una
 * {@link RegistroException}, se muestra una ventana de error traducida y el
 * diálogo permanece abierto para corregir los datos.
 */
public abstract class DialogoOperacion extends JDialog {

    /** Gestor de idiomas, para obtener los textos traducidos. */
    protected final GestorIdiomas gi;
    /** Gestor de transacciones sobre el que se realiza la operación. */
    protected final GestorTransacciones gestor;
    /** Campo de texto del identificador. */
    protected final JTextField txtId = new JTextField(15);
    /** Campo de texto de la fecha. */
    protected final JTextField txtFecha = new JTextField(15);
    /** Campo de texto del importe. */
    protected final JTextField txtImporte = new JTextField(15);
    /** Posición del título de la operación (también se usa en el mensaje final). */
    private final int tituloTexto;

    /**
     * Construye el diálogo.
     *
     * @param padre        ventana principal (propietaria del diálogo)
     * @param gi           gestor de idiomas
     * @param gestor       gestor de transacciones
     * @param tituloTexto  constante de {@link Textos} con el título de la operación
     * @param pedirFecha   si el formulario incluye el campo fecha
     * @param pedirImporte si el formulario incluye el campo importe
     */
    protected DialogoOperacion(JFrame padre, GestorIdiomas gi, GestorTransacciones gestor,
                               int tituloTexto, boolean pedirFecha, boolean pedirImporte) {
        super(padre, gi.t(tituloTexto), true);   // true = modal
        this.gi = gi;
        this.gestor = gestor;
        this.tituloTexto = tituloTexto;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        form.add(new JLabel(gi.t(Textos.ID)));
        form.add(txtId);
        if (pedirFecha) {
            form.add(new JLabel(gi.t(Textos.FECHA)));
            form.add(txtFecha);
        }
        if (pedirImporte) {
            form.add(new JLabel(gi.t(Textos.IMPORTE)));
            form.add(txtImporte);
        }

        JButton bAceptar = new JButton(gi.t(Textos.ACEPTAR));
        JButton bCancelar = new JButton(gi.t(Textos.CANCELAR));
        bAceptar.addActionListener(e -> aceptar());
        bCancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        botones.add(bAceptar);
        botones.add(bCancelar);

        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(bAceptar);   // Enter = Aceptar
        pack();
        setLocationRelativeTo(padre);
    }

    /**
     * Realiza la operación concreta (la implementa cada subclase).
     *
     * @return el mensaje que se mostrará al completarse la operación
     * @throws RegistroException si los datos no son válidos o la operación falla
     */
    protected abstract String ejecutar() throws RegistroException;

    /** Acción del botón Aceptar: ejecuta la operación y gestiona el resultado. */
    private void aceptar() {
        try {
            String mensaje = ejecutar();
            Window dueno = getOwner();
            dispose();   // la ventana se cierra al completarse la tarea
            JOptionPane.showMessageDialog(dueno, mensaje, gi.t(tituloTexto),
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RegistroException e) {
            JOptionPane.showMessageDialog(this, gi.t(e.getCodigoError()),
                    gi.t(Textos.TITULO_ERROR), JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Lectura y validación de campos ----------

    /**
     * Lee el identificador del formulario.
     *
     * @return el identificador sin espacios sobrantes
     * @throws RegistroException si está vacío ({@link Textos#ERR_CAMPO_VACIO})
     */
    protected String leerId() throws RegistroException {
        String id = txtId.getText().trim();
        if (id.isEmpty()) throw new RegistroException(Textos.ERR_CAMPO_VACIO);
        return id;
    }

    /**
     * Lee la fecha del formulario (formato aaaa-mm-dd).
     *
     * @return la fecha introducida
     * @throws RegistroException si está vacía ({@link Textos#ERR_CAMPO_VACIO})
     *         o no es válida ({@link Textos#ERR_FECHA})
     */
    protected LocalDate leerFecha() throws RegistroException {
        String s = txtFecha.getText().trim();
        if (s.isEmpty()) throw new RegistroException(Textos.ERR_CAMPO_VACIO);
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new RegistroException(Textos.ERR_FECHA);
        }
    }

    /**
     * Lee el importe del formulario, interpretándolo según el formato numérico
     * del idioma activo (por ejemplo, {@code 250,50} en español y
     * {@code 250.50} en inglés).
     *
     * @return el importe introducido
     * @throws RegistroException si está vacío ({@link Textos#ERR_CAMPO_VACIO})
     *         o no es un número válido ({@link Textos#ERR_IMPORTE})
     */
    protected double leerImporte() throws RegistroException {
        String s = txtImporte.getText().trim();
        if (s.isEmpty()) throw new RegistroException(Textos.ERR_CAMPO_VACIO);
        NumberFormat nf = NumberFormat.getNumberInstance(locale());
        nf.setGroupingUsed(false);   // evita que "27.5" (es) o "24,8" (en) se lean como 275 / 248
        ParsePosition pp = new ParsePosition(0);
        Number n = nf.parse(s, pp);
        if (n == null || pp.getIndex() != s.length())   // rechaza textos como "12abc"
            throw new RegistroException(Textos.ERR_IMPORTE);
        return n.doubleValue();
    }

    /** @return el {@link Locale} correspondiente al idioma activo */
    protected Locale locale() { return Locale.forLanguageTag(gi.getActual()); }

    /**
     * Locale con país para el idioma activo (necesario para que el formato de moneda
     * muestre el símbolo correcto y no "¤"). Si el idioma no está en la tabla,
     * se usa el primer locale disponible de ese idioma que tenga país.
     */
    protected Locale localeConPais() {
        Locale base = locale();
        if (!base.getCountry().isEmpty()) return base;
        String pais = switch (base.getLanguage()) {
            case "es" -> "ES";
            case "en" -> "US";
            case "fr" -> "FR";
            case "de" -> "DE";
            case "it" -> "IT";
            case "pt" -> "PT";
            default -> "";
        };
        if (pais.isEmpty()) {
            for (Locale l : Locale.getAvailableLocales()) {
                if (l.getLanguage().equals(base.getLanguage()) && !l.getCountry().isEmpty()) {
                    pais = l.getCountry();
                    break;
                }
            }
        }
        if (pais.isEmpty()) return base;
        return new Locale.Builder().setLanguage(base.getLanguage()).setRegion(pais).build();
    }
}
