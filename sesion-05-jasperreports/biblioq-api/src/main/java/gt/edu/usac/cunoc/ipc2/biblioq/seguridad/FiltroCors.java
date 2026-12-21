package gt.edu.usac.cunoc.ipc2.biblioq.seguridad;

import gt.edu.usac.cunoc.ipc2.biblioq.db.Configuracion;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class FiltroCors extends HttpFilter {

    private static final String ORIGEN_PERMITIDO = Configuracion.texto("cors.origen");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String origen = req.getHeader("Origin");
        boolean permitido = ORIGEN_PERMITIDO.equals(origen);

        if (permitido) {
            resp.setHeader("Access-Control-Allow-Origin", origen);
            resp.setHeader("Vary", "Origin");
            resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            resp.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
            resp.setHeader("Access-Control-Max-Age", "600");
        }

        if ("OPTIONS".equals(req.getMethod())) {
            resp.setStatus(permitido ? 204 : 403);
            return;
        }
        chain.doFilter(req, resp);
    }
}
