package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

import at.favre.lib.crypto.bcrypt.BCrypt;
import gt.edu.usac.cunoc.ipc2.biblioq.dao.UsuarioDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.EstadoUsuario;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Usuario;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.Tokens;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class AuthServicio {

    public record Sesion(String token, UsuarioToken usuario) {
    }

    private final UsuarioDAO usuarios = new UsuarioDAO();

    public Sesion iniciar(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ServicioException(400, "Usuario y contraseña son obligatorios");
        }
        try (Connection cn = ConexionBD.obtener()) {
            Optional<Usuario> encontrado = usuarios.buscarPorUsername(cn, username);
            boolean coincide = encontrado.isPresent()
                    && BCrypt.verifyer().verify(password.toCharArray(), encontrado.get().passwordHash()).verified;

            // El mismo mensaje si no existe o si la contraseña no coincide: no se delata qué falló.
            if (!coincide) {
                throw new ServicioException(401, "Usuario o contraseña incorrectos");
            }
            Usuario u = encontrado.get();
            if (u.estado() != EstadoUsuario.ACTIVO) {
                throw new ServicioException(403, "La cuenta no está activa");
            }
            UsuarioToken datos = new UsuarioToken(u.id(), u.nombreCompleto(), u.rol());
            return new Sesion(Tokens.crear(datos), datos);
        }
    }
}
