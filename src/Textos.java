/**
 * Constantes con la posición de cada cadena dentro del bloque de un idioma
 * en el fichero {@code idiomas.txt}.
 * <p>
 * El fichero identifica las cadenas por su posición, así que esta clase da
 * un nombre a cada posición y evita usar números sueltos en el código.
 * <b>El orden de las cadenas de cada idioma en el fichero debe coincidir
 * con estos valores.</b>
 */
public final class Textos {

    private Textos() {}

    // ---------- Cadenas de texto ----------

    /** Nombre del propio idioma ("Español", "English"); se usa en el menú Idioma. */
    public static final int NOMBRE_IDIOMA = 0;
    /** Título de la ventana principal. */
    public static final int TITULO_APP = 1;
    /** Menú "Archivo". */
    public static final int MENU_ARCHIVO = 2;
    /** Menú "Operaciones". */
    public static final int MENU_OPERACIONES = 3;
    /** Menú "Idioma". */
    public static final int MENU_IDIOMA = 4;
    /** Menú "Ayuda". */
    public static final int MENU_AYUDA = 5;
    /** Operación de alta (también título de su ventana). */
    public static final int ALTA = 6;
    /** Operación de baja (también título de su ventana). */
    public static final int BAJA = 7;
    /** Operación de consulta (también título de su ventana). */
    public static final int CONSULTA = 8;
    /** Operación de modificación (también título de su ventana). */
    public static final int MODIFICACION = 9;
    /** Opción de salir de la aplicación. */
    public static final int SALIR = 10;
    /** Botón "Aceptar". */
    public static final int ACEPTAR = 11;
    /** Botón "Cancelar". */
    public static final int CANCELAR = 12;
    /** Etiqueta del campo identificador. */
    public static final int ID = 13;
    /** Etiqueta del campo fecha. */
    public static final int FECHA = 14;
    /** Etiqueta del campo importe. */
    public static final int IMPORTE = 15;
    /** Título de las ventanas de error. */
    public static final int TITULO_ERROR = 16;
    /** Opción "Acerca de" del menú Ayuda. */
    public static final int ACERCA_DE = 17;

    // ---------- Mensajes de error ----------

    /** Error: ya existe una transacción con ese identificador. */
    public static final int ERR_ID_DUPLICADO = 18;
    /** Error: no existe ninguna transacción con ese identificador. */
    public static final int ERR_NO_EXISTE = 19;
    /** Error: hay campos obligatorios vacíos. */
    public static final int ERR_CAMPO_VACIO = 20;
    /** Error: la fecha no tiene un formato válido. */
    public static final int ERR_FECHA = 21;
    /** Error: el importe no es un número válido. */
    public static final int ERR_IMPORTE = 22;
    /** Error al leer o escribir el archivo de datos. */
    public static final int ERR_FICHERO = 23;

    /** Mensaje de confirmación al completar una operación. */
    public static final int EXITO = 24;

    /** Número de cadenas que debe tener cada idioma en el fichero. */
    public static final int TOTAL = 25;

    // ---------- Imágenes (posición en la lista de rutas de cada idioma) ----------

    /** Bandera del idioma. */
    public static final int IMG_BANDERA = 0;
    /** Imagen principal cuyo contenido cambia según el idioma. */
    public static final int IMG_INTERNACIONAL = 1;
}
