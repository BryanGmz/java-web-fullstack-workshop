package gt.edu.usac.cunoc.ipc2.biblioq.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {

    private static final Path ARCHIVO = Path.of("db.properties");
    private static final Properties CONFIG = cargar();

    private ConexionBD() {
    }

    private static Properties cargar() {
        if (!Files.exists(ARCHIVO)) {
            throw new IllegalStateException(
                    "No existe " + ARCHIVO.toAbsolutePath()
                    + ". Copie db.properties.example como db.properties y ponga su contraseña.");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(ARCHIVO)) {
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
        return p;
    }

    // Conexión nueva en cada llamada; quien la pide la cierra con try-with-resources.
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }
}
