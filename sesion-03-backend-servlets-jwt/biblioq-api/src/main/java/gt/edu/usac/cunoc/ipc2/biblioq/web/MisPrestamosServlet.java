package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.servicio.PrestamoServicio;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/mis-prestamos")
public class MisPrestamosServlet extends ApiServlet {

    private final PrestamoServicio servicio = new PrestamoServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            // El id sale del token, nunca de un parámetro que el cliente pueda cambiar.
            Json.escribir(resp, 200, servicio.deSocio(usuario(req).id()));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
