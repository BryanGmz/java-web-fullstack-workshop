package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

import at.favre.lib.crypto.bcrypt.BCrypt;
import gt.edu.usac.cunoc.ipc2.biblioq.dao.BitacoraDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.dao.SesionDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.dao.UsuarioDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.db.Configuracion;
import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.EstadoUsuario;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Usuario;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.Tokens;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.OptionalInt;

public class AuthServicio {

    public record Sesion(String accessToken, String refreshToken, int expiraEnSegundos, UsuarioToken usuario) {
    }

    private static final String MENSAJE_GENERICO = "Usuario o contraseña incorrectos";
    private static final String HASH_FALSO = "$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq";
    private static final int HORAS_REFRESH = Configuracion.entero("refresh.horas");

    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final SesionDAO sesiones = new SesionDAO();
    private final BitacoraDAO bitacora = new BitacoraDAO();

    public Sesion iniciar(String username, String password, String ip) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ServicioException(400, "Usuario y contraseña son obligatorios");
        }
        // TODO paso 4: buscar el usuario, comparar con BCrypt (con HASH_FALSO si no existe),
        // contar intentos fallidos, revisar bloqueo y estado, registrar en bitácora y abrirSesion.
        throw new ServicioException(501, "TODO paso 4");
    }

    public Sesion renovar(String refreshToken) throws SQLException {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ServicioException(401, "Sesión no válida");
        }
        String hash = Tokens.sha256(refreshToken);
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                OptionalInt idUsuario = sesiones.usuarioDeSesionVigente(cn, hash);
                if (idUsuario.isEmpty()) {
                    throw new ServicioException(401, "Sesión vencida o cerrada");
                }
                Usuario u = usuarios.buscarPorId(cn, idUsuario.getAsInt())
                        .filter(x -> x.estado() == EstadoUsuario.ACTIVO && !x.bloqueado())
                        .orElseThrow(() -> new ServicioException(401, "Sesión no válida"));

                sesiones.revocar(cn, hash);
                Sesion nueva = abrirSesion(cn, new UsuarioToken(u.id(), u.nombreCompleto(), u.rol()));
                cn.commit();
                return nueva;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void cerrar(String refreshToken) throws SQLException {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        try (Connection cn = ConexionBD.obtener()) {
            sesiones.revocar(cn, Tokens.sha256(refreshToken));
        }
    }

    private Sesion abrirSesion(Connection cn, UsuarioToken u) throws SQLException {
        String refresh = Tokens.crearRefresh();
        sesiones.crear(cn, u.id(), Tokens.sha256(refresh), LocalDateTime.now().plusHours(HORAS_REFRESH));
        return new Sesion(Tokens.crearAcceso(u), refresh, Tokens.MINUTOS_ACCESO * 60, u);
    }
}
