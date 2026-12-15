package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Categoria;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Libro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LibroDAO {

    private static final String SQL_SELECT = """
            SELECT l.id_libro, l.isbn, l.titulo, l.editorial, l.anio, l.id_categoria, c.nombre AS categoria
              FROM libro l
              JOIN categoria c ON c.id_categoria = l.id_categoria
            """;

    public List<Libro> listar(Connection cn, String texto) throws SQLException {
        String sql = SQL_SELECT + " WHERE l.titulo LIKE ? OR l.isbn = ? ORDER BY l.titulo";
        String t = texto == null ? "" : texto.trim();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + t + "%");
            ps.setString(2, t);
            try (ResultSet rs = ps.executeQuery()) {
                List<Libro> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
            }
        }
    }

    public Optional<Libro> buscarPorId(Connection cn, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_SELECT + " WHERE l.id_libro = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    public int insertar(Connection cn, Libro l) throws SQLException {
        String sql = "INSERT INTO libro (isbn, titulo, editorial, anio, id_categoria) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.isbn());
            ps.setString(2, l.titulo());
            ps.setString(3, l.editorial());
            ps.setInt(4, l.anio());
            ps.setInt(5, l.idCategoria());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean actualizar(Connection cn, int id, Libro l) throws SQLException {
        String sql = "UPDATE libro SET isbn = ?, titulo = ?, editorial = ?, anio = ?, id_categoria = ? WHERE id_libro = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, l.isbn());
            ps.setString(2, l.titulo());
            ps.setString(3, l.editorial());
            ps.setInt(4, l.anio());
            ps.setInt(5, l.idCategoria());
            ps.setInt(6, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean eliminar(Connection cn, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM libro WHERE id_libro = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Categoria> categorias(Connection cn) throws SQLException {
        String sql = "SELECT id_categoria, nombre FROM categoria WHERE activa ORDER BY nombre";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Categoria> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre")));
            }
            return lista;
        }
    }

    private Libro leer(ResultSet rs) throws SQLException {
        return new Libro(
                rs.getInt("id_libro"),
                rs.getString("isbn"),
                rs.getString("titulo"),
                rs.getString("editorial"),
                rs.getInt("anio"),
                rs.getInt("id_categoria"),
                rs.getString("categoria"));
    }
}
