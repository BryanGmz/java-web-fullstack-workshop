package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Libro;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.LibroServicio;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

// GET /api/libros?q=   GET /api/libros/{id}   POST /api/libros   PUT /api/libros/{id}   DELETE /api/libros/{id}
@WebServlet("/api/libros/*")
public class LibroServlet extends ApiServlet {

    private final LibroServicio servicio = new LibroServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if (sinId(req)) {
                Json.escribir(resp, 200, servicio.listar(req.getParameter("q")));
            } else {
                Json.escribir(resp, 200, servicio.buscar(idDeRuta(req)));
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Libro nuevo = Json.leer(req, Libro.class);
        try {
            Json.escribir(resp, 201, servicio.crear(nuevo));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = idDeRuta(req);
        Libro datos = Json.leer(req, Libro.class);
        try {
            Json.escribir(resp, 200, servicio.actualizar(id, datos));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = idDeRuta(req);
        try {
            servicio.eliminar(id);
            resp.setStatus(204);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private boolean sinId(HttpServletRequest req) {
        return req.getPathInfo() == null || req.getPathInfo().equals("/");
    }
}
