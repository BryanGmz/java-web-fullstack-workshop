package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.OptionalInt;

public class SesionDAO {

    private static final String SQL_CREAR = """
            INSERT INTO sesion (id_usuario, token_hash, expira_en) VALUES (?, ?, ?)
            """;

    private static final String SQL_VIGENTE = """
            SELECT id_usuario
              FROM sesion
             WHERE token_hash = ? AND revocada = FALSE AND expira_en > NOW()
               FOR UPDATE
            """;

    private static final String SQL_REVOCAR = """
            UPDATE sesion SET revocada = TRUE WHERE token_hash = ? AND revocada = FALSE
            """;

    public void crear(Connection cn, int idUsuario, String tokenHash, LocalDateTime expira) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_CREAR)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, tokenHash);
            ps.setTimestamp(3, Timestamp.valueOf(expira));
            ps.executeUpdate();
        }
    }

    public OptionalInt usuarioDeSesionVigente(Connection cn, String tokenHash) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_VIGENTE)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? OptionalInt.of(rs.getInt(1)) : OptionalInt.empty();
            }
        }
    }

    public boolean revocar(Connection cn, String tokenHash) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_REVOCAR)) {
            ps.setString(1, tokenHash);
            return ps.executeUpdate() == 1;
        }
    }
}
