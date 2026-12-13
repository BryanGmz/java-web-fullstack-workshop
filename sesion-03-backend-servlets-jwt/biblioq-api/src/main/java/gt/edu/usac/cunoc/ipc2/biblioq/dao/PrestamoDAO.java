package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.PrestamoVista;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PrestamoDAO {

    public record EjemplarBloqueado(int id, String codigo, String estado) {
    }

    private static final String SQL_SOCIO_ACTIVO = """
            SELECT COUNT(*) FROM usuario u JOIN socio s ON s.id_usuario = u.id_usuario
             WHERE u.id_usuario = ? AND u.estado = 'ACTIVO'
            """;

    private static final String SQL_MULTAS = """
            SELECT COUNT(*) FROM multa m JOIN prestamo p ON p.id_prestamo = m.id_prestamo
             WHERE p.id_socio = ? AND m.estado = 'PENDIENTE'
            """;

    private static final String SQL_COPIAS_ACTIVAS = """
            SELECT COUNT(*) FROM detalle_prestamo d JOIN prestamo p ON p.id_prestamo = d.id_prestamo
             WHERE p.id_socio = ? AND d.fecha_devolucion IS NULL
            """;

    private static final String SQL_INSERTAR = """
            INSERT INTO prestamo (id_socio, id_bibliotecario, fecha_vencimiento) VALUES (?, ?, ?)
            """;

    private static final String SQL_DETALLE = """
            INSERT INTO detalle_prestamo (id_prestamo, id_ejemplar) VALUES (?, ?)
            """;

    private static final String SQL_MARCAR = """
            UPDATE ejemplar SET estado = 'PRESTADO' WHERE id_ejemplar = ?
            """;

    private static final String SQL_DE_SOCIO = """
            SELECT p.id_prestamo, p.fecha_prestamo, p.fecha_vencimiento, p.estado, l.titulo
              FROM prestamo p
              JOIN detalle_prestamo d ON d.id_prestamo = p.id_prestamo
              JOIN ejemplar e ON e.id_ejemplar = d.id_ejemplar
              JOIN libro l ON l.id_libro = e.id_libro
             WHERE p.id_socio = ?
             ORDER BY p.fecha_prestamo DESC, l.titulo
            """;

    public boolean socioActivo(Connection cn, int idSocio) throws SQLException {
        return contar(cn, SQL_SOCIO_ACTIVO, idSocio) == 1;
    }

    public boolean tieneMultaPendiente(Connection cn, int idSocio) throws SQLException {
        return contar(cn, SQL_MULTAS, idSocio) > 0;
    }

    public int copiasEnPrestamo(Connection cn, int idSocio) throws SQLException {
        return contar(cn, SQL_COPIAS_ACTIVAS, idSocio);
    }

    // FOR UPDATE: otra transacción que pida estas filas espera hasta nuestro COMMIT o ROLLBACK.
    public List<EjemplarBloqueado> bloquearEjemplares(Connection cn, List<String> codigos) throws SQLException {
        String marcas = String.join(", ", Collections.nCopies(codigos.size(), "?"));
        String sql = "SELECT id_ejemplar, codigo_inventario, estado FROM ejemplar"
                + " WHERE codigo_inventario IN (" + marcas + ") ORDER BY id_ejemplar FOR UPDATE";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < codigos.size(); i++) {
                ps.setString(i + 1, codigos.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<EjemplarBloqueado> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new EjemplarBloqueado(rs.getInt(1), rs.getString(2), rs.getString(3)));
                }
                return lista;
            }
        }
    }

    public int insertar(Connection cn, int idSocio, int idBibliotecario, LocalDate vence) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idSocio);
            ps.setInt(2, idBibliotecario);
            ps.setDate(3, Date.valueOf(vence));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void agregarEjemplar(Connection cn, int idPrestamo, int idEjemplar) throws SQLException {
        try (PreparedStatement det = cn.prepareStatement(SQL_DETALLE);
             PreparedStatement marca = cn.prepareStatement(SQL_MARCAR)) {
            det.setInt(1, idPrestamo);
            det.setInt(2, idEjemplar);
            det.executeUpdate();
            marca.setInt(1, idEjemplar);
            marca.executeUpdate();
        }
    }

    public List<PrestamoVista> listarDeSocio(Connection cn, int idSocio) throws SQLException {
        Map<Integer, PrestamoVista> porId = new LinkedHashMap<>();
        try (PreparedStatement ps = cn.prepareStatement(SQL_DE_SOCIO)) {
            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_prestamo");
                    PrestamoVista p = porId.get(id);
                    if (p == null) {
                        p = new PrestamoVista(id,
                                rs.getTimestamp("fecha_prestamo").toLocalDateTime(),
                                rs.getDate("fecha_vencimiento").toLocalDate(),
                                rs.getString("estado"),
                                new ArrayList<>());
                        porId.put(id, p);
                    }
                    p.titulos().add(rs.getString("titulo"));
                }
            }
        }
        return new ArrayList<>(porId.values());
    }

    private int contar(Connection cn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
