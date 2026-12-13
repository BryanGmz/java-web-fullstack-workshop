package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BitacoraDAO {

    private static final String SQL = """
            INSERT INTO bitacora_acceso (username, exitoso, ip) VALUES (?, ?, ?)
            """;

    public void registrar(Connection cn, String username, boolean exitoso, String ip) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL)) {
            ps.setString(1, username.length() > 40 ? username.substring(0, 40) : username);
            ps.setBoolean(2, exitoso);
            ps.setString(3, ip);
            ps.executeUpdate();
        }
    }
}
