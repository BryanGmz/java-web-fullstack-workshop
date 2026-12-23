package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import gt.edu.usac.cunoc.ipc2.biblioq.reporte.Reportes;
import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.FiltroAutenticacion;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ReporteServicio;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ServicioException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

// GET /api/reportes/prestamos?desde=&hasta=       -> JSON, para verlo en pantalla
// GET /api/reportes/prestamos/pdf?desde=&hasta=   -> el mismo reporte en PDF
// GET /api/reportes/carne/pdf                      -> carné del socio que inició sesión
@WebServlet("/api/reportes/*")
public class ReporteServlet extends ApiServlet {

    private final ReporteServicio servicio = new ReporteServicio();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String ruta = req.getPathInfo() == null ? "" : req.getPathInfo();
        String desde = req.getParameter("desde");
        String hasta = req.getParameter("hasta");
        UsuarioToken usuario = (UsuarioToken) req.getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO);
        try {
            switch (ruta) {
                case "/prestamos" -> Json.escribir(resp, 200, servicio.prestamos(desde, hasta));
                case "/prestamos/pdf" -> Reportes.enviar(resp,
                        servicio.prestamosPdf(desde, hasta, usuario.nombre()), "prestamos.pdf");
                // El id sale del token, no de la URL: cada socio solo obtiene su propio carné
                case "/carne/pdf" -> Reportes.enviar(resp, servicio.carnePdf(usuario.id()), "carne.pdf");
                default -> throw new ServicioException(404, "No existe el reporte");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
