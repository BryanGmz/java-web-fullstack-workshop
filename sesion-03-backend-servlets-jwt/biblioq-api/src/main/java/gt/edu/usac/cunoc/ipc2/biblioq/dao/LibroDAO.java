package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.LibroResumen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LibroDAO {

    private static final String SQL_BASE = """
            SELECT l.id_libro, l.isbn, l.titulo, l.anio, c.nombre AS categoria,
                   (SELECT GROUP_CONCAT(a.nombre ORDER BY la.orden SEPARATOR ', ')
                      FROM libro_autor la JOIN autor a ON a.id_autor = la.id_autor
                     WHERE la.id_libro = l.id_libro) AS autores,
                   (SELECT COUNT(*) FROM ejemplar e
                     WHERE e.id_libro = l.id_libro AND e.estado = 'DISPONIBLE') AS disponibles
              FROM libro l
              JOIN categoria c ON c.id_categoria = l.id_categoria
             WHERE 1 = 1
            """;

    public List<LibroResumen> buscar(Connection cn, String texto, Integer idCategoria) throws SQLException {
        // TODO paso 3: agregar a SQL_BASE los filtros opcionales (texto en título o ISBN, categoría)
        // con signos de pregunta, y llenar el PreparedStatement. Ordenar por título.
        return new ArrayList<>();
    }

    public Optional<LibroResumen> buscarPorId(Connection cn, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_BASE + " AND l.id_libro = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    private LibroResumen leer(ResultSet rs) throws SQLException {
        return new LibroResumen(
                rs.getInt("id_libro"),
                rs.getString("isbn"),
                rs.getString("titulo"),
                rs.getString("autores"),
                rs.getString("categoria"),
                rs.getInt("anio"),
                rs.getInt("disponibles"));
    }
}
