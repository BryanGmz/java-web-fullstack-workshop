package gt.edu.usac.cunoc.ipc2.biblioq.web;

import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.CodigoFirmado;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

// GET /api/carnes/verificar?codigo=S-4.Xr8k...   Lo que hace el lector del QR en la puerta.
@WebServlet("/api/carnes/verificar")
public class CarneServlet extends ApiServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String codigo = req.getParameter("codigo");
        Map<String, Object> respuesta = CodigoFirmado.verificar(codigo)
                .<Map<String, Object>>map(dato -> Map.of("valido", true, "dato", dato))
                .orElse(Map.of("valido", false, "motivo", "Código alterado o inventado"));
        Json.escribir(resp, 200, respuesta);
    }
}
