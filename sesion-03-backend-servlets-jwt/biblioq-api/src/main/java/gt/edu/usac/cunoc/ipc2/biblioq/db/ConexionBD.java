package gt.edu.usac.cunoc.ipc2.biblioq.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class ConexionBD {

    private static HikariDataSource pool;

    private ConexionBD() {
    }

    public static synchronized void iniciar() {
        if (pool != null) {
            return;
        }
        HikariConfig cfg = new HikariConfig();
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setJdbcUrl(Configuracion.texto("db.url"));
        cfg.setUsername(Configuracion.texto("db.user"));
        cfg.setPassword(Configuracion.texto("db.password"));
        cfg.setMaximumPoolSize(Configuracion.entero("db.pool.max"));
        cfg.setPoolName("biblioq");
        pool = new HikariDataSource(cfg);
    }

    // Prestada por el pool; close() la devuelve, no la cierra de verdad.
    public static Connection obtener() throws SQLException {
        if (pool == null) {
            iniciar();
        }
        return pool.getConnection();
    }

    public static synchronized void cerrar() {
        if (pool != null) {
            pool.close();
            pool = null;
        }
    }
}
