import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Gestiona las transacciones en memoria y su persistencia en un archivo TSV.
 * <p>
 * Los registros se guardan en un {@link LinkedHashMap} (clave: identificador),
 * que mantiene el orden de inserción. Al arrancar se leen del archivo con
 * {@link #cargar()} y al salir se sobrescribe el archivo con
 * {@link #guardar()}.
 * <p>
 * Formato del TSV: una transacción por línea, con tres columnas separadas
 * por un tabulador: {@code id}, {@code fecha} (ISO, aaaa-mm-dd) e
 * {@code importe} (con punto decimal). Es un formato independiente del idioma.
 */
public class GestorTransacciones {

    /** Código de error: identificador duplicado. */
    public static final int ERR_ID_DUPLICADO = Textos.ERR_ID_DUPLICADO;
    /** Código de error: la transacción no existe. */
    public static final int ERR_NO_EXISTE    = Textos.ERR_NO_EXISTE;
    /** Código de error: campo obligatorio vacío. */
    public static final int ERR_CAMPO_VACIO  = Textos.ERR_CAMPO_VACIO;
    /** Código de error: fecha no válida. */
    public static final int ERR_FECHA        = Textos.ERR_FECHA;
    /** Código de error: importe no válido. */
    public static final int ERR_IMPORTE      = Textos.ERR_IMPORTE;
    /** Código de error: fallo al leer o escribir el archivo. */
    public static final int ERR_FICHERO      = Textos.ERR_FICHERO;

    /** Transacciones en memoria, indexadas por su identificador. */
    private final Map<String, Transaccion> datos = new LinkedHashMap<>();

    /** Ruta del archivo TSV de datos. */
    private final Path fichero;

    /**
     * @param fichero ruta del archivo TSV donde se leen y guardan los datos
     */
    public GestorTransacciones(Path fichero) { this.fichero = fichero; }

    // ---------- Operaciones CRUD ----------

    /**
     * Alta: añade una transacción nueva.
     *
     * @param t transacción a añadir
     * @throws RegistroException si el identificador está vacío
     *         ({@link #ERR_CAMPO_VACIO}) o ya existe ({@link #ERR_ID_DUPLICADO})
     */
    public void alta(Transaccion t) throws RegistroException {
        if (t.getIdTransaccion().isBlank()) throw new RegistroException(ERR_CAMPO_VACIO);
        if (datos.containsKey(t.getIdTransaccion())) throw new RegistroException(ERR_ID_DUPLICADO);
        datos.put(t.getIdTransaccion(), t);
    }

    /**
     * Baja: elimina una transacción.
     *
     * @param id identificador de la transacción a eliminar
     * @throws RegistroException si no existe ({@link #ERR_NO_EXISTE})
     */
    public void baja(String id) throws RegistroException {
        if (datos.remove(id) == null) throw new RegistroException(ERR_NO_EXISTE);
    }

    /**
     * Consulta: busca una transacción por su identificador.
     *
     * @param id identificador buscado
     * @return la transacción encontrada
     * @throws RegistroException si no existe ({@link #ERR_NO_EXISTE})
     */
    public Transaccion consulta(String id) throws RegistroException {
        Transaccion t = datos.get(id);
        if (t == null) throw new RegistroException(ERR_NO_EXISTE);
        return t;
    }

    /**
     * Modificación: cambia la fecha y el importe de una transacción existente
     * (la clave primaria no se puede modificar).
     *
     * @param id      identificador de la transacción a modificar
     * @param fecha   nueva fecha
     * @param importe nuevo importe
     * @throws RegistroException si no existe ({@link #ERR_NO_EXISTE})
     */
    public void modificacion(String id, LocalDate fecha, double importe) throws RegistroException {
        consulta(id).setFecha(fecha);
        datos.get(id).setImporte(importe);
    }

    /** @return vista de solo lectura de todas las transacciones */
    public Collection<Transaccion> todas() { return Collections.unmodifiableCollection(datos.values()); }

    // ---------- Persistencia TSV ----------

    /**
     * Lee el archivo TSV y carga todas las transacciones en memoria.
     * Si el archivo no existe (primera ejecución) no hace nada.
     *
     * @throws RegistroException ({@link #ERR_FICHERO}) si el archivo no se puede
     *         leer o tiene un formato incorrecto (columnas, fecha o importe)
     */
    public void cargar() throws RegistroException {
        if (!Files.exists(fichero)) return;
        try (BufferedReader br = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] c = linea.split("\t");
                if (c.length != 3) throw new RegistroException(ERR_FICHERO);
                datos.put(c[0], new Transaccion(c[0], LocalDate.parse(c[1]), Double.parseDouble(c[2])));
            }
        } catch (IOException | DateTimeParseException | NumberFormatException e) {
            throw new RegistroException(ERR_FICHERO);
        }
    }

    /**
     * Sobrescribe el archivo TSV con todas las transacciones que hay en memoria.
     *
     * @throws RegistroException ({@link #ERR_FICHERO}) si no se puede escribir
     */
    public void guardar() throws RegistroException {
        try (BufferedWriter bw = Files.newBufferedWriter(fichero, StandardCharsets.UTF_8)) {
            for (Transaccion t : datos.values()) {
                // Formato independiente del idioma: fecha ISO y punto decimal
                bw.write(t.getIdTransaccion() + "\t" + t.getFecha() + "\t" + t.getImporte());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RegistroException(ERR_FICHERO);
        }
    }
}
