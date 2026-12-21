package gt.edu.usac.cunoc.ipc2.biblioq.web;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.usac.cunoc.ipc2.biblioq.servicio.ServicioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public final class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Json() {
    }

    public static <T> T leer(HttpServletRequest req, Class<T> tipo) throws IOException {
        try {
            T valor = MAPPER.readValue(req.getInputStream(), tipo);
            if (valor == null) {
                throw new ServicioException(400, "El cuerpo de la petición está vacío");
            }
            return valor;
        } catch (JacksonException e) {
            throw new ServicioException(400, "JSON inválido");
        }
    }

    public static void escribir(HttpServletResponse resp, int status, Object cuerpo) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(resp.getOutputStream(), cuerpo);
    }

    public static void error(HttpServletResponse resp, int status, String mensaje) throws IOException {
        escribir(resp, status, Map.of("error", mensaje));
    }
}
