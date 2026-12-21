package gt.edu.usac.cunoc.ipc2.biblioq.db;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Configuracion {

    private static final String ARCHIVO = "config.properties";
    private static final Properties PROPS = cargar();

    private Configuracion() {
    }

    private static Properties cargar() {
        try (InputStream in = Configuracion.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Falta src/main/resources/" + ARCHIVO
                        + ". Copie config.properties.example y ponga sus valores.");
            }
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
    }

    public static String texto(String clave) {
        String valor = PROPS.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la clave " + clave + " en " + ARCHIVO);
        }
        return valor.trim();
    }

    public static int entero(String clave) {
        return Integer.parseInt(texto(clave));
    }
}
