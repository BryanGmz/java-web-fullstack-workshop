package gt.edu.usac.cunoc.ipc2.modelo;

public enum Categoria {
    ELECTRONICA("Electrónica"),
    HOGAR("Hogar"),
    LIBROS("Libros");

    private final String nombre;

    Categoria(String nombre) {
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }
}
