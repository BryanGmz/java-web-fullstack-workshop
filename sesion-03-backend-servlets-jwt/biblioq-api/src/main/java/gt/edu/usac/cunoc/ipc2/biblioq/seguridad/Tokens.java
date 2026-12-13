package gt.edu.usac.cunoc.ipc2.biblioq.seguridad;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import gt.edu.usac.cunoc.ipc2.biblioq.db.Configuracion;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Rol;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.UsuarioToken;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

public final class Tokens {

    private static final String EMISOR = "biblioq-api";
    private static final Algorithm ALGORITMO = Algorithm.HMAC256(Configuracion.texto("jwt.secreto"));
    private static final JWTVerifier VERIFICADOR = JWT.require(ALGORITMO).withIssuer(EMISOR).build();
    private static final SecureRandom AZAR = new SecureRandom();

    public static final int MINUTOS_ACCESO = Configuracion.entero("jwt.minutos");

    private Tokens() {
    }

    public static String crearAcceso(UsuarioToken u) {
        Instant ahora = Instant.now();
        return JWT.create()
                .withIssuer(EMISOR)
                .withSubject(String.valueOf(u.id()))
                .withClaim("nombre", u.nombre())
                .withClaim("rol", u.rol().name())
                .withIssuedAt(ahora)
                .withExpiresAt(ahora.plusSeconds(MINUTOS_ACCESO * 60L))
                .sign(ALGORITMO);
    }

    public static Optional<UsuarioToken> verificarAcceso(String token) {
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

    public static String crearRefresh() {
        byte[] bytes = new byte[32];
        AZAR.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
