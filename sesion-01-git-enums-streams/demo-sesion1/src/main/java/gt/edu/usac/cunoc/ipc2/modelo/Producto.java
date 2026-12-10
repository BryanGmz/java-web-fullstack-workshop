package gt.edu.usac.cunoc.ipc2.modelo;

public record Producto(String nombre, Categoria categoria, double precio, int stock) {

    public Producto {
        if (precio < 0) throw new IllegalArgumentException("Precio negativo: " + nombre);
        if (stock < 0) throw new IllegalArgumentException("Stock negativo: " + nombre);
    }

    public double valorInventario() {
        return precio * stock;
    }
}
