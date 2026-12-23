package gt.edu.usac.cunoc.ipc2.biblioq.seguridad;

import gt.edu.usac.cunoc.ipc2.biblioq.db.Configuracion;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

// "S-4"  ->  "S-4.Xr8kQ2...": el dato y su firma. Sin la clave no se puede inventar ni alterar.
public final class CodigoFirmado {

    private static final byte[] CLAVE = Configuracion.texto("qr.secreto").getBytes(StandardCharsets.UTF_8);
    private static final int LARGO_FIRMA = 16;

    private CodigoFirmado() {
    }

    public static String firmar(String dato) {
        return dato + "." + firma(dato);
    }

    // Devuelve el dato si la firma coincide; vacío si el código fue alterado o inventado.
    public static Optional<String> verificar(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        int punto = codigo.lastIndexOf('.');
        if (punto <= 0) {
            return Optional.empty();
        }
        String dato = codigo.substring(0, punto);
        byte[] esperada = firma(dato).getBytes(StandardCharsets.UTF_8);
        byte[] recibida = codigo.substring(punto + 1).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(esperada, recibida) ? Optional.of(dato) : Optional.empty();
    }

    private static String firma(String dato) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CLAVE, "HmacSHA256"));
            byte[] hmac = mac.doFinal(dato.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac).substring(0, LARGO_FIRMA);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
