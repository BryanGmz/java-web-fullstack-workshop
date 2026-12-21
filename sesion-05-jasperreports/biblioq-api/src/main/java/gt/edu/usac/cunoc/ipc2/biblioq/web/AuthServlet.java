package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.servicio.AuthServicio;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/auth/login")
public class AuthServlet extends ApiServlet {

    record LoginRequest(String username, String password) {
    }

    private final AuthServicio servicio = new AuthServicio();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LoginRequest body = Json.leer(req, LoginRequest.class);
        try {
            Json.escribir(resp, 200, servicio.iniciar(body.username(), body.password()));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
