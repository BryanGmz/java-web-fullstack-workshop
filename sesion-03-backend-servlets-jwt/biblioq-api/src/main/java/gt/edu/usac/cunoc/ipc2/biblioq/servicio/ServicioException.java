package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

public class ServicioException extends RuntimeException {

    private final int status;

    public ServicioException(int status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
