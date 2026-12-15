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

    private static final String SQL_POR_USERNAME = """
            SELECT id_usuario, nombre_completo, username, password_hash, rol, estado
              FROM usuario
             WHERE username = ?
            """;

    public Optional<Usuario> buscarPorUsername(Connection cn, String username) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_POR_USERNAME)) {
            ps.setString(1, username);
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
                        EstadoUsuario.valueOf(rs.getString("estado"))));
            }
        }
    }
}
