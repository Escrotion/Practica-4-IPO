import javax.swing.ImageIcon;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Núcleo de la internacionalización: lee el fichero de idiomas y devuelve
 * los textos e imágenes del idioma activo.
 * <p>
 * El fichero {@code idiomas.txt} se lee en tiempo de ejecución y está
 * <b>fuera del .jar</b>, por lo que se pueden añadir, quitar o modificar
 * idiomas y textos sin recompilar.
 * <p>
 * Formato del fichero (una línea por elemento, sin líneas en blanco):
 * <pre>
 * &lt;número de idiomas&gt;
 * &lt;código del idioma (2 letras)&gt;
 * &lt;número de cadenas&gt;
 * &lt;cadena 1&gt; ... &lt;cadena N&gt;
 * &lt;número de imágenes&gt;
 * &lt;ruta imagen 1&gt; ... &lt;ruta imagen M&gt;
 * &lt;siguiente idioma&gt; ...
 * </pre>
 * Las cadenas se identifican por su posición (ver {@link Textos}).
 */
public class GestorIdiomas {

    /** Cadenas de cada idioma, indexadas por código de idioma. */
    private final Map<String, List<String>> textos = new LinkedHashMap<>();

    /** Rutas de imágenes de cada idioma, indexadas por código de idioma. */
    private final Map<String, List<String>> imagenes = new LinkedHashMap<>();

    /** Acciones a ejecutar cuando cambia el idioma activo (refresco de la interfaz). */
    private final List<Runnable> oyentes = new ArrayList<>();

    /** Código del idioma activo (por ejemplo "es" o "en"). */
    private String actual;

    /** Carpeta respecto a la cual se resuelven las rutas relativas de las imágenes. */
    private Path base = Paths.get("");

    /**
     * Lee el fichero de idiomas indicando la carpeta base para las imágenes.
     *
     * @param fichero ruta del fichero de idiomas
     * @param base    carpeta base (normalmente, la del .jar) para resolver las rutas de imágenes
     * @throws IOException si no se puede leer o su formato es incorrecto
     */
    public void cargar(Path fichero, Path base) throws IOException {
        this.base = base;
        cargar(fichero);
    }

    /**
     * Lee el fichero de idiomas y guarda en memoria las cadenas y rutas de imágenes
     * de todos los idiomas. El idioma activo inicial es el primero del fichero.
     *
     * @param fichero ruta del fichero de idiomas
     * @throws IOException si no se puede leer, está vacío o su formato es incorrecto
     */
    public void cargar(Path fichero) throws IOException {
        List<String> lineas = new ArrayList<>();
        for (String l : Files.readAllLines(fichero, StandardCharsets.UTF_8)) {
            if (!l.isBlank()) lineas.add(l.trim());
        }
        try {
            int pos = 0;
            int numIdiomas = Integer.parseInt(lineas.get(pos++));
            for (int i = 0; i < numIdiomas; i++) {
                String codigo = lineas.get(pos++);
                int numCadenas = Integer.parseInt(lineas.get(pos++));
                List<String> cadenas = new ArrayList<>();
                for (int j = 0; j < numCadenas; j++) cadenas.add(lineas.get(pos++));
                int numImg = Integer.parseInt(lineas.get(pos++));
                List<String> rutas = new ArrayList<>();
                for (int j = 0; j < numImg; j++) rutas.add(lineas.get(pos++));
                textos.put(codigo, cadenas);
                imagenes.put(codigo, rutas);
            }
        } catch (IndexOutOfBoundsException | NumberFormatException e) {
            throw new IOException("Formato de fichero de idiomas incorrecto", e);
        }
        if (textos.isEmpty()) throw new IOException("No hay idiomas");
        actual = textos.keySet().iterator().next();
    }

    /** @return los códigos de todos los idiomas disponibles, en el orden del fichero */
    public Set<String> getCodigos() { return Collections.unmodifiableSet(textos.keySet()); }

    /** @return el código del idioma activo */
    public String getActual() { return actual; }

    /**
     * Cambia el idioma activo y avisa a los oyentes registrados para que la
     * interfaz se refresque. Si el código no existe, no hace nada.
     *
     * @param codigo código del idioma (por ejemplo "en")
     */
    public void setIdioma(String codigo) {
        if (!textos.containsKey(codigo)) return;
        actual = codigo;
        oyentes.forEach(Runnable::run);
    }

    /**
     * Devuelve una cadena del idioma activo.
     *
     * @param indice posición de la cadena (constante de {@link Textos})
     * @return la cadena, o {@code "#indice"} si no existe
     */
    public String t(int indice) { return t(actual, indice); }

    /**
     * Devuelve una cadena de un idioma concreto. Nunca lanza excepción: si
     * falta la cadena devuelve {@code "#indice"}, para que un fichero
     * incompleto no rompa la aplicación.
     *
     * @param codigo código del idioma
     * @param indice posición de la cadena (constante de {@link Textos})
     * @return la cadena, o {@code "#indice"} si no existe
     */
    public String t(String codigo, int indice) {
        List<String> l = textos.get(codigo);
        if (l == null || indice < 0 || indice >= l.size()) return "#" + indice;
        return l.get(indice);
    }

    /**
     * Carga desde disco una imagen del idioma activo.
     *
     * @param indice posición de la imagen ({@link Textos#IMG_BANDERA} o
     *               {@link Textos#IMG_INTERNACIONAL})
     * @return la imagen, o {@code null} si no hay ruta o el archivo no existe
     */
    public ImageIcon imagen(int indice) {
        List<String> l = imagenes.get(actual);
        if (l == null || indice >= l.size()) return null;
        Path p = base.resolve(l.get(indice)).normalize();
        return Files.exists(p) ? new ImageIcon(p.toString()) : null;
    }

    /**
     * Registra una acción que se ejecutará cada vez que cambie el idioma activo.
     *
     * @param r acción a ejecutar (normalmente, el refresco de la ventana)
     */
    public void addOyente(Runnable r) { oyentes.add(r); }
}
