package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.FiltroAutenticacion;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ServicioException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class ApiServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            super.service(req, resp);
        } catch (ServicioException e) {
            Json.error(resp, e.getStatus(), e.getMessage());
        } catch (Exception e) {
            // El detalle queda en el log del servidor; el cliente nunca ve SQL ni la pila.
            LOG.log(Level.SEVERE, "Error en " + req.getMethod() + " " + req.getRequestURI(), e);
            Json.error(resp, 500, "Error interno del servidor");
        }
    }

    protected UsuarioToken usuario(HttpServletRequest req) {
        return (UsuarioToken) req.getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO);
    }

    protected int idDeRuta(HttpServletRequest req) {
        try {
            return Integer.parseInt(req.getPathInfo().substring(1));
        } catch (RuntimeException e) {
            throw new ServicioException(400, "Identificador inválido");
        }
    }
}
