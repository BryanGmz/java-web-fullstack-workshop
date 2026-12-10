package gt.edu.usac.cunoc.ipc2.biblioq.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaConexion {

    private static final String SQL = """
            SELECT l.titulo, COUNT(e.id_ejemplar) AS disponibles
              FROM libro l
              LEFT JOIN ejemplar e
                     ON e.id_libro = l.id_libro AND e.estado = ?
             GROUP BY l.id_libro, l.titulo
             ORDER BY l.titulo
            """;

    public static void main(String[] args) {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL)) {

            System.out.println("Conectado como: " + cn.getMetaData().getUserName());
            System.out.println("Servidor MySQL: " + cn.getMetaData().getDatabaseProductVersion());
            System.out.println();

            ps.setString(1, "DISPONIBLE");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%-30s %d disponible(s)%n",
                            rs.getString("titulo"), rs.getInt("disponibles"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos [" + e.getErrorCode() + "]: " + e.getMessage());
            System.exit(1);
        }
    }
}
