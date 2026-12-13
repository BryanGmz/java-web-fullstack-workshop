package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

import gt.edu.usac.cunoc.ipc2.biblioq.dao.PrestamoDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.dao.PrestamoDAO.EjemplarBloqueado;
import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.PrestamoVista;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PrestamoServicio {

    public record PrestamoCreado(int idPrestamo, LocalDate vence, List<String> codigos) {
    }

    private static final int MAX_COPIAS = 3;
    private static final int DIAS_PLAZO = 14;

    private final PrestamoDAO dao = new PrestamoDAO();

    public PrestamoCreado registrar(int idBibliotecario, Integer idSocio, List<String> codigos) throws SQLException {
        if (idSocio == null || codigos == null || codigos.isEmpty()) {
            throw new ServicioException(400, "Indique el socio y al menos un código de copia");
        }
        List<String> limpios = codigos.stream()
                .filter(c -> c != null && !c.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
        if (limpios.size() != codigos.size()) {
            throw new ServicioException(400, "Hay códigos vacíos o repetidos");
        }

        try (Connection cn = ConexionBD.obtener()) {
            // TODO paso 6: setAutoCommit(false), commit al terminar y rollback ante cualquier error.
            // Sin transacción, el FOR UPDATE de bloquearEjemplares no protege nada.
            return registrarEnTransaccion(cn, idBibliotecario, idSocio, limpios);
        }
    }

    private PrestamoCreado registrarEnTransaccion(Connection cn, int idBibliotecario, int idSocio,
            List<String> codigos) throws SQLException {
        if (!dao.socioActivo(cn, idSocio)) {
            throw new ServicioException(409, "El socio no existe o no está activo");
        }
        if (dao.tieneMultaPendiente(cn, idSocio)) {
            throw new ServicioException(409, "El socio tiene una multa pendiente");
        }
        if (dao.copiasEnPrestamo(cn, idSocio) + codigos.size() > MAX_COPIAS) {
            throw new ServicioException(409, "El socio pasaría de " + MAX_COPIAS + " copias prestadas");
        }

        List<EjemplarBloqueado> ejemplares = dao.bloquearEjemplares(cn, codigos);

        Set<String> encontrados = ejemplares.stream().map(EjemplarBloqueado::codigo).collect(Collectors.toSet());
        List<String> inexistentes = codigos.stream().filter(c -> !encontrados.contains(c)).toList();
        if (!inexistentes.isEmpty()) {
            throw new ServicioException(404, "No existen las copias: " + String.join(", ", inexistentes));
        }

        List<String> ocupadas = ejemplares.stream()
                .filter(e -> !"DISPONIBLE".equals(e.estado()))
                .map(e -> e.codigo() + " (" + e.estado() + ")")
                .toList();
        if (!ocupadas.isEmpty()) {
            throw new ServicioException(409, "Copias no disponibles: " + String.join(", ", ocupadas));
        }

        LocalDate vence = LocalDate.now().plusDays(DIAS_PLAZO);
        int idPrestamo = dao.insertar(cn, idSocio, idBibliotecario, vence);
        for (EjemplarBloqueado e : ejemplares) {
            dao.agregarEjemplar(cn, idPrestamo, e.id());
        }
        return new PrestamoCreado(idPrestamo, vence, codigos);
    }

    public List<PrestamoVista> deSocio(int idSocio) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            return dao.listarDeSocio(cn, idSocio);
        }
    }
}
