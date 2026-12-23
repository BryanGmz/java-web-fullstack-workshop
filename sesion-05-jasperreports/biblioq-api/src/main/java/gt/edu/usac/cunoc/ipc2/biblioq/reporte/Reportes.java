package gt.edu.usac.cunoc.ipc2.biblioq.reporte;

import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

// .jrxml (diseño) -> compilar -> llenar con parámetros y la conexión -> exportar a PDF
public final class Reportes {

    private static final Locale GUATEMALA = Locale.of("es", "GT");
    private static final TimeZone HORA_GUATEMALA = TimeZone.getTimeZone("America/Guatemala");
    private static final Map<String, JasperReport> COMPILADOS = new ConcurrentHashMap<>();

    private Reportes() {
    }

    public static byte[] pdf(String nombre, Map<String, Object> parametros) throws SQLException {
        Map<String, Object> params = new HashMap<>(parametros);
        params.put(JRParameter.REPORT_LOCALE, GUATEMALA);
        params.put(JRParameter.REPORT_TIME_ZONE, HORA_GUATEMALA);
        try (Connection cn = ConexionBD.obtener()) {
            JasperPrint lleno = JasperFillManager.fillReport(compilado(nombre), params, cn);
            return JasperExportManager.exportReportToPdf(lleno);
        } catch (JRException e) {
            throw new IllegalStateException("No se pudo generar el reporte " + nombre, e);
        }
    }

    public static void enviar(HttpServletResponse resp, byte[] pdf, String archivo) throws IOException {
        resp.setStatus(200);
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + archivo + "\"");
        resp.setContentLength(pdf.length);
        resp.getOutputStream().write(pdf);
    }

    // Se compila la primera vez que se pide; las siguientes se usa el que quedó en memoria.
    private static JasperReport compilado(String nombre) {
        return COMPILADOS.computeIfAbsent(nombre, n -> {
            String ruta = "/reportes/" + n + ".jrxml";
            try (InputStream in = Reportes.class.getResourceAsStream(ruta)) {
                if (in == null) {
                    throw new IllegalStateException("No existe " + ruta + " en src/main/resources");
                }
                return JasperCompileManager.compileReport(in);
            } catch (IOException | JRException e) {
                throw new IllegalStateException("No se pudo compilar " + ruta, e);
            }
        });
    }
}
