package gt.edu.usac.cunoc.ipc2.biblioq.modelo;

public record Usuario(
        int id,
        String nombreCompleto,
        String username,
        String passwordHash,
        Rol rol,
        EstadoUsuario estado,
        int intentosFallidos,
        boolean bloqueado) {
}
