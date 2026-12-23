package gt.edu.usac.cunoc.ipc2.biblioq.modelo;

import java.math.BigDecimal;

public record FilaPrestamo(String fecha, String socio, String libro, String ejemplar,
        String estado, BigDecimal multa) {
}
