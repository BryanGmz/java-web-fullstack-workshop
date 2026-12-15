package gt.edu.usac.cunoc.ipc2.biblioq.servicio;

import gt.edu.usac.cunoc.ipc2.biblioq.dao.LibroDAO;
import gt.edu.usac.cunoc.ipc2.biblioq.db.ConexionBD;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Categoria;
import gt.edu.usac.cunoc.ipc2.biblioq.modelo.Libro;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class LibroServicio {

    private static final int DUPLICADO = 1062;
    private static final int TIENE_HIJOS = 1451;
    private static final int NO_EXISTE_PADRE = 1452;

    private final LibroDAO dao = new LibroDAO();

    public List<Libro> listar(String texto) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            return dao.listar(cn, texto);
        }
    }

    public Libro buscar(int id) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            return dao.buscarPorId(cn, id)
                    .orElseThrow(() -> new ServicioException(404, "No existe el libro " + id));
        }
    }

    public Libro crear(Libro l) throws SQLException {
        validar(l);
        try (Connection cn = ConexionBD.obtener()) {
            int id = dao.insertar(cn, l);
            return dao.buscarPorId(cn, id).orElseThrow();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw traducir(e);
        }
    }

    public Libro actualizar(int id, Libro l) throws SQLException {
        validar(l);
        try (Connection cn = ConexionBD.obtener()) {
            if (!dao.actualizar(cn, id, l)) {
                throw new ServicioException(404, "No existe el libro " + id);
            }
            return dao.buscarPorId(cn, id).orElseThrow();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw traducir(e);
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            if (!dao.eliminar(cn, id)) {
                throw new ServicioException(404, "No existe el libro " + id);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw traducir(e);
        }
    }

    public List<Categoria> categorias() throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            return dao.categorias(cn);
        }
    }

    private void validar(Libro l) {
        if (l.isbn() == null || !l.isbn().matches("\\d{10}|\\d{13}")) {
            throw new ServicioException(400, "El ISBN debe tener 10 o 13 dígitos");
        }
        if (l.titulo() == null || l.titulo().isBlank() || l.titulo().length() > 200) {
            throw new ServicioException(400, "El título es obligatorio (máximo 200 caracteres)");
        }
        if (l.editorial() == null || l.editorial().isBlank() || l.editorial().length() > 100) {
            throw new ServicioException(400, "La editorial es obligatoria (máximo 100 caracteres)");
        }
        if (l.anio() < 1450 || l.anio() > 2100) {
            throw new ServicioException(400, "El año debe estar entre 1450 y 2100");
        }
    }

    private ServicioException traducir(SQLIntegrityConstraintViolationException e) {
        return switch (e.getErrorCode()) {
            case DUPLICADO -> new ServicioException(409, "Ya existe un libro con ese ISBN");
            case TIENE_HIJOS -> new ServicioException(409, "El libro tiene copias o autores registrados");
            case NO_EXISTE_PADRE -> new ServicioException(400, "La categoría no existe");
            default -> new ServicioException(409, "Los datos no cumplen las reglas de la base");
        };
    }
}
