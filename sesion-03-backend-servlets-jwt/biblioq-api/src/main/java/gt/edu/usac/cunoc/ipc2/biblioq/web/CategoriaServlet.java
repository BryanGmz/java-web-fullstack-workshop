package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.servicio.LibroServicio;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/api/categorias")
public class CategoriaServlet extends ApiServlet {

    private final LibroServicio servicio = new LibroServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Json.escribir(resp, 200, servicio.categorias());
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
