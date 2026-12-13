package gt.edu.usac.cunoc.ipc2.biblioq.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PrestamoVista(
        int id,
        LocalDateTime fechaPrestamo,
        LocalDate fechaVencimiento,
        String estado,
        List<String> titulos) {
}
