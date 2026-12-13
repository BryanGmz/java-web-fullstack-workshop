package gt.edu.usac.cunoc.ipc2.biblioq.seguridad;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Rol;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import gt.edu.usac.cunoc.ipc2.biblioq.web.Json;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class FiltroAutenticacion extends HttpFilter {

    public static final String ATRIBUTO_USUARIO = "usuario";

    record Regla(String metodo, String prefijo, Set<Rol> roles) {

        boolean aplica(String m, String ruta) {
            return metodo.equals(m) && ruta.startsWith(prefijo);
        }

        boolean publica() {
            return roles.isEmpty();
        }
    }

    // TODO paso 5: reglas por método y ruta. Lo que no aparece se niega.
    private static final List<Regla> REGLAS = List.of(
            new Regla("POST", "/api/auth/", Set.of()));

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        // TODO paso 5: buscar la regla; si es pública, seguir. Si no, verificar el token (401),
        // revisar el rol (403) y guardar el usuario en el atributo ATRIBUTO_USUARIO.
        chain.doFilter(req, resp);
    }

    private Optional<String> leerToken(HttpServletRequest req) {
        String cabecera = req.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            return Optional.empty();
        }
        return Optional.of(cabecera.substring(7).trim());
    }
}
