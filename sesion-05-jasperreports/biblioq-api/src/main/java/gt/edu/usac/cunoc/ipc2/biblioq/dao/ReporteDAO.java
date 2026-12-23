package gt.edu.usac.cunoc.ipc2.biblioq.dao;

import gt.edu.usac.cunoc.ipc2.biblioq.modelo.FilaPrestamo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    // La misma consulta que está en reportes/prestamos.jrxml. Sin fecha (null) no se filtra.
    private static final String SQL_PRESTAMOS = """
            SELECT p.fecha_prestamo, u.nombre_completo AS socio, l.titulo AS libro,
                   e.codigo_inventario AS ejemplar, p.estado, COALESCE(m.monto, 0) AS multa
              FROM prestamo p
              JOIN usuario u           ON u.id_usuario = p.id_socio
              JOIN detalle_prestamo dp ON dp.id_prestamo = p.id_prestamo
              JOIN ejemplar e          ON e.id_ejemplar = dp.id_ejemplar
              JOIN libro l             ON l.id_libro = e.id_libro
              LEFT JOIN multa m        ON m.id_prestamo = dp.id_prestamo AND m.id_ejemplar = dp.id_ejemplar
             WHERE (? IS NULL OR p.fecha_prestamo >= ?)
               AND (? IS NULL OR p.fecha_prestamo < DATE_ADD(?, INTERVAL 1 DAY))
             ORDER BY u.nombre_completo, p.fecha_prestamo
            """;

    public List<FilaPrestamo> prestamos(Connection cn, Date desde, Date hasta) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(SQL_PRESTAMOS)) {
            ps.setDate(1, desde);
            ps.setDate(2, desde);
            ps.setDate(3, hasta);
            ps.setDate(4, hasta);
            try (ResultSet rs = ps.executeQuery()) {
                List<FilaPrestamo> filas = new ArrayList<>();
                while (rs.next()) {
                    filas.add(new FilaPrestamo(
                            rs.getObject("fecha_prestamo", LocalDateTime.class).toString(),
                            rs.getString("socio"),
                            rs.getString("libro"),
                            rs.getString("ejemplar"),
                            rs.getString("estado"),
                            rs.getBigDecimal("multa")));
                }
                return filas;
            }
        }
    }
}
