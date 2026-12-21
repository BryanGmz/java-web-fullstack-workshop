package gt.edu.usac.cunoc.ipc2.biblioq.seguridad;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import gt.edu.usac.cunoc.ipc2.biblioq.db.Configuracion;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Rol;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import java.time.Instant;
import java.util.Optional;

public final class Tokens {

    private static final String EMISOR = "biblioq-api";
    private static final Algorithm ALGORITMO = Algorithm.HMAC256(Configuracion.texto("jwt.secreto"));
    private static final JWTVerifier VERIFICADOR = JWT.require(ALGORITMO).withIssuer(EMISOR).build();
    private static final int MINUTOS = Configuracion.entero("jwt.minutos");

    private Tokens() {
    }

    public static String crear(UsuarioToken u) {
        Instant ahora = Instant.now();
        return JWT.create()
                .withIssuer(EMISOR)
                .withSubject(String.valueOf(u.id()))
                .withClaim("nombre", u.nombre())
                .withClaim("rol", u.rol().name())
                .withIssuedAt(ahora)
                .withExpiresAt(ahora.plusSeconds(MINUTOS * 60L))
                .sign(ALGORITMO);
    }

    public static Optional<UsuarioToken> verificar(String token) {
        try {
            DecodedJWT jwt = VERIFICADOR.verify(token);
            return Optional.of(new UsuarioToken(
                    Integer.parseInt(jwt.getSubject()),
                    jwt.getClaim("nombre").asString(),
                    Rol.valueOf(jwt.getClaim("rol").asString())));
        } catch (JWTVerificationException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
