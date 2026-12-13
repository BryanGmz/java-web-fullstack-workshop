package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.servicio.PrestamoServicio;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/prestamos")
public class PrestamoServlet extends ApiServlet {

    record PrestamoRequest(Integer idSocio, List<String> codigos) {
    }

    private final PrestamoServicio servicio = new PrestamoServicio();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        PrestamoRequest body = Json.leer(req, PrestamoRequest.class);
        try {
            int idBibliotecario = usuario(req).id();
            Json.escribir(resp, 201, servicio.registrar(idBibliotecario, body.idSocio(), body.codigos()));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
