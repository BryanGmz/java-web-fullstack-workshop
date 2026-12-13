package gt.edu.usac.cunoc.ipc2.biblioq.modelo;

public record LibroResumen(
        int id,
        String isbn,
        String titulo,
        String autores,
        String categoria,
        int anio,
        int disponibles) {
}
