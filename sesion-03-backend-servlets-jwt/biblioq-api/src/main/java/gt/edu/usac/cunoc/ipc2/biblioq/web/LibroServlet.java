package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.dao.LibroDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ServicioException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/libros/*")
public class LibroServlet extends ApiServlet {

    @SuppressWarnings("unused")
    private final LibroDAO dao = new LibroDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // TODO paso 2: sin pathInfo, lista con dao.buscar(cn, q, categoria);
        // con /{id}, dao.buscarPorId o 404. Responder con Json.escribir.
        Json.error(resp, 501, "TODO paso 2");
    }

    private Integer enteroOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            throw new ServicioException(400, "categoria debe ser un número");
        }
    }
}
