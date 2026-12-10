package gt.edu.usac.cunoc.ipc2.modelo;

import java.util.List;

public record Pedido(int id, String cliente, TipoCliente tipo,
                     EstadoPedido estado, List<Producto> items) {

    public Pedido {
        items = List.copyOf(items);
    }

    public double subtotal() {
        return items.stream().mapToDouble(Producto::precio).sum();
    }

    public double total() {
        return tipo.aplicarDescuento(subtotal());
    }
}
