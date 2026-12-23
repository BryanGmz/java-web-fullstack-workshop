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

    // Sin roles: pública. Se revisan en orden y lo que no aparece se niega.
    record Regla(String metodo, String prefijo, Set<Rol> roles) {
    }

    private static final Set<Rol> GESTION = Set.of(Rol.ADMIN, Rol.BIBLIOTECARIO);

    private static final List<Regla> REGLAS = List.of(
            new Regla("POST", "/api/auth/login", Set.of()),
            new Regla("GET", "/api/libros", Set.of()),
            new Regla("GET", "/api/categorias", Set.of()),
            new Regla("POST", "/api/libros", GESTION),
            new Regla("PUT", "/api/libros/", GESTION),
            new Regla("DELETE", "/api/libros/", GESTION),
            new Regla("GET", "/api/reportes/prestamos", GESTION),
            new Regla("GET", "/api/reportes/carne", Set.of(Rol.SOCIO)),
            new Regla("GET", "/api/carnes/verificar", GESTION));

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        Optional<Regla> regla = REGLAS.stream()
                .filter(r -> r.metodo().equals(req.getMethod()) && ruta.startsWith(r.prefijo()))
                .findFirst();

        if (regla.isPresent() && regla.get().roles().isEmpty()) {
            chain.doFilter(req, resp);
            return;
        }

        Optional<UsuarioToken> usuario = leerToken(req).flatMap(Tokens::verificar);
        if (usuario.isEmpty()) {
            Json.error(resp, 401, "Falta el token o ya venció");
            return;
        }
        if (regla.isEmpty() || !regla.get().roles().contains(usuario.get().rol())) {
            Json.error(resp, 403, "No tiene permiso para esta operación");
            return;
        }
        req.setAttribute(ATRIBUTO_USUARIO, usuario.get());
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
