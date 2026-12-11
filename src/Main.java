import javax.swing.*;
import java.nio.file.*;

/**
 * Punto de entrada de la aplicación.
 * <p>
 * Busca el fichero de idiomas, el de datos y las imágenes <b>junto al .jar</b>
 * (o en el directorio de trabajo si se ejecuta desde el IDE), carga los datos
 * y muestra la ventana principal.
 */
public class Main {

    /**
     * Calcula la carpeta donde están el fichero de idiomas, el de datos y las imágenes.
     *
     * @return la carpeta que contiene el .jar; si no se ejecuta desde un .jar
     *         (por ejemplo, desde IntelliJ), el directorio de trabajo
     */
    private static Path carpetaBase() {
        try {
            Path ruta = Paths.get(Main.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (ruta.toString().endsWith(".jar")) return ruta.getParent();
        } catch (Exception ignorado) { }
        return Paths.get("").toAbsolutePath();
    }

    /**
     * Arranca la aplicación: carga los idiomas, carga las transacciones del TSV
     * y abre la ventana principal.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path base = carpetaBase();

            GestorIdiomas gi = new GestorIdiomas();
            try {
                gi.cargar(base.resolve("idiomas.txt"), base);
            } catch (Exception e) {
                // Sin fichero de idiomas no hay textos traducibles: único mensaje fijo
                JOptionPane.showMessageDialog(null, "idiomas.txt: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            GestorTransacciones gestor =
                    new GestorTransacciones(base.resolve("transacciones.tsv"));
            VentanaPrincipal ventana = new VentanaPrincipal(gi, gestor);
            try {
                gestor.cargar();
            } catch (RegistroException e) {
                ventana.mostrarError(e.getCodigoError());
            }
            ventana.setVisible(true);
        });
    }
}
