package gt.edu.usac.cunoc.ipc2.biblioq.modelo;

// Viaja como JSON en los dos sentidos. Al crear, id y categoria llegan vacíos.
public record Libro(Integer id, String isbn, String titulo, String editorial, int anio,
        int idCategoria, String categoria) {
}
