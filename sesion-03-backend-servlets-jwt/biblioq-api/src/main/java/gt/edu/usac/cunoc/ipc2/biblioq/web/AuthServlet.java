package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.servicio.AuthServicio;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ServicioException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/auth/*")
public class AuthServlet extends ApiServlet {

    record LoginRequest(String username, String password) {
    }

    record RefreshRequest(String refreshToken) {
    }

    private final AuthServicio servicio = new AuthServicio();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String accion = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            switch (accion) {
                case "/login" -> {
                    LoginRequest body = Json.leer(req, LoginRequest.class);
                    Json.escribir(resp, 200, servicio.iniciar(body.username(), body.password(), req.getRemoteAddr()));
                }
                case "/refresh" -> {
                    RefreshRequest body = Json.leer(req, RefreshRequest.class);
                    Json.escribir(resp, 200, servicio.renovar(body.refreshToken()));
                }
                case "/logout" -> {
                    RefreshRequest body = Json.leer(req, RefreshRequest.class);
                    servicio.cerrar(body.refreshToken());
                    resp.setStatus(204);
                }
                default -> throw new ServicioException(404, "Ruta no encontrada");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
