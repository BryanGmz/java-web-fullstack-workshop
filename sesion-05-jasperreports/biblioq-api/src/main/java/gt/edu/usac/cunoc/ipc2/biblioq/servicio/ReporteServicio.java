package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

import gt.edu.usac.cunoc.ipc2.biblioq.dao.ReporteDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.FilaPrestamo;
import gt.edu.usac.cunoc.ipc2.biblioq.reporte.Reportes;
import gt.edu.usac.cunoc.ipc2.biblioq.seguridad.CodigoFirmado;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteServicio {

    private final ReporteDAO dao = new ReporteDAO();

    // Lo que se ve en pantalla (JSON)
    public List<FilaPrestamo> prestamos(String desde, String hasta) throws SQLException {
        Intervalo i = intervalo(desde, hasta);
        try (Connection cn = ConexionBD.obtener()) {
            return dao.prestamos(cn, i.desde(), i.hasta());
        }
    }

    // Lo mismo, en PDF. Los nombres de los parámetros son los del .jrxml.
    public byte[] prestamosPdf(String desde, String hasta, String generadoPor) throws SQLException {
        Intervalo i = intervalo(desde, hasta);
        Map<String, Object> params = new HashMap<>();
        params.put("DESDE", i.desde());
        params.put("HASTA", i.hasta());
        params.put("GENERADO_POR", generadoPor);
        return Reportes.pdf("prestamos", params);
    }

    // Carné del socio con su código firmado para el QR
    public byte[] carnePdf(int idSocio) throws SQLException {
        Map<String, Object> params = new HashMap<>();
        params.put("ID_SOCIO", idSocio);
        params.put("CODIGO", CodigoFirmado.firmar("S-" + idSocio));
        return Reportes.pdf("carne", params);
    }

    record Intervalo(Date desde, Date hasta) {
    }

    // "2026-12-01" -> java.sql.Date; vacío -> null (sin filtro)
    private Intervalo intervalo(String desde, String hasta) {
        Date d = fecha(desde, "desde");
        Date h = fecha(hasta, "hasta");
        if (d != null && h != null && d.after(h)) {
            throw new ServicioException(400, "La fecha inicial no puede ser mayor que la final");
        }
        return new Intervalo(d, h);
    }

    private Date fecha(String texto, String nombre) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(texto.trim()));
        } catch (DateTimeParseException e) {
            throw new ServicioException(400, "La fecha '" + nombre + "' debe tener el formato AAAA-MM-DD");
        }
    }
}
