package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.EstadoUsuario;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Rol;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    public static final int MAX_INTENTOS = 5;

    private static final String SQL_POR_USERNAME = """
            SELECT id_usuario, nombre_completo, username, password_hash, rol, estado,
                   intentos_fallidos, bloqueado
              FROM usuario
             WHERE username = ?
            """;

    private static final String SQL_POR_ID = """
            SELECT id_usuario, nombre_completo, username, password_hash, rol, estado,
                   intentos_fallidos, bloqueado
              FROM usuario
             WHERE id_usuario = ?
            """;

    private static final String SQL_FALLIDO = """
            UPDATE usuario
               SET bloqueado = (intentos_fallidos + 1 >= ?),
                   intentos_fallidos = intentos_fallidos + 1
             WHERE id_usuario = ?
            """;

    private static final String SQL_REINICIAR = """
            UPDATE usuario SET intentos_fallidos = 0 WHERE id_usuario = ?
            """;

    public Optional<Usuario> buscarPorUsername(Connection cn, String username) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_POR_USERNAME)) {
            ps.setString(1, username);
            return leerUno(ps);
        }
    }

    public Optional<Usuario> buscarPorId(Connection cn, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_POR_ID)) {
            ps.setInt(1, id);
            return leerUno(ps);
        }
    }

    public void registrarIntentoFallido(Connection cn, int idUsuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_FALLIDO)) {
            ps.setInt(1, MAX_INTENTOS);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public void reiniciarIntentos(Connection cn, int idUsuario) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_REINICIAR)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    private Optional<Usuario> leerUno(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new Usuario(
                    rs.getInt("id_usuario"),
                    rs.getString("nombre_completo"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    Rol.valueOf(rs.getString("rol")),
                    EstadoUsuario.valueOf(rs.getString("estado")),
                    rs.getInt("intentos_fallidos"),
                    rs.getBoolean("bloqueado")));
        }
    }
}
