package gt.edu.usac.cunoc.ipc2.demo;

import gt.edu.usac.cunoc.ipc2.modelo.*;
import java.util.List;

public final class Datos {

    private Datos() { }

    public static final Producto LAPTOP = new Producto("Laptop", Categoria.ELECTRONICA, 6500.00, 4);
    public static final Producto MOUSE = new Producto("Mouse", Categoria.ELECTRONICA, 120.00, 25);
    public static final Producto MONITOR = new Producto("Monitor", Categoria.ELECTRONICA, 1350.00, 0);
    public static final Producto LAMPARA = new Producto("Lámpara", Categoria.HOGAR, 210.50, 10);
    public static final Producto SILLA = new Producto("Silla", Categoria.HOGAR, 890.00, 3);
    public static final Producto LIBRO_JAVA = new Producto("Java a fondo", Categoria.LIBROS, 325.00, 7);
    public static final Producto LIBRO_SQL = new Producto("SQL práctico", Categoria.LIBROS, 180.00, 0);

    public static List<Producto> productos() {
        return List.of(LAPTOP, MOUSE, MONITOR, LAMPARA, SILLA, LIBRO_JAVA, LIBRO_SQL);
    }

    public static List<Pedido> pedidos() {
        return List.of(
            new Pedido(1, "Ana", TipoCliente.VIP, EstadoPedido.PAGADO, List.of(LAPTOP, MOUSE)),
            new Pedido(2, "Luis", TipoCliente.REGULAR, EstadoPedido.PENDIENTE, List.of(LIBRO_JAVA)),
            new Pedido(3, "Ana", TipoCliente.VIP, EstadoPedido.ENTREGADO, List.of(SILLA, LAMPARA)),
            new Pedido(4, "Marta", TipoCliente.FRECUENTE, EstadoPedido.CANCELADO, List.of(MONITOR)),
            new Pedido(5, "Luis", TipoCliente.REGULAR, EstadoPedido.ENVIADO, List.of(MOUSE, LIBRO_SQL)));
    }
}
