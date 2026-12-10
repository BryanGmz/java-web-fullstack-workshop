package gt.edu.usac.cunoc.ipc2.demo;

import gt.edu.usac.cunoc.ipc2.modelo.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {
        List<Producto> productos = Datos.productos();
        List<Pedido> pedidos = Datos.pedidos();

        titulo("1. Enums con atributos y métodos");
        for (EstadoPedido e : EstadoPedido.values()) {
            System.out.printf("%-10s ordinal=%d etiqueta=%s%n", e, e.ordinal(), e.etiqueta());
        }
        EstadoPedido estado = EstadoPedido.valueOf("PAGADO");
        System.out.println("PAGADO -> ENVIADO?   " + estado.puedeCambiarA(EstadoPedido.ENVIADO));
        System.out.println("PAGADO -> ENTREGADO? " + estado.puedeCambiarA(EstadoPedido.ENTREGADO));
        System.out.println("VIP sobre Q1500: " + TipoCliente.VIP.aplicarDescuento(1500));

        titulo("2. Records");
        Producto p = productos.get(0);
        System.out.println(p);
        System.out.println(p.nombre() + " vale en inventario Q" + p.valorInventario());
        System.out.println("equals por valor: "
            + p.equals(new Producto("Laptop", Categoria.ELECTRONICA, 6500.00, 4)));
        try {
            new Producto("Error", Categoria.HOGAR, -5, 1);
        } catch (IllegalArgumentException ex) {
            System.out.println("Validación: " + ex.getMessage());
        }

        titulo("3. filter + map + sorted + toList");
        List<String> disponibles = productos.stream()
            .filter(prod -> prod.stock() > 0)
            .sorted(Comparator.comparingDouble(Producto::precio).reversed())
            .map(Producto::nombre)
            .toList();
        System.out.println(disponibles);

        titulo("4. groupingBy: productos por categoría");
        Map<Categoria, Long> porCategoria = productos.stream()
            .collect(Collectors.groupingBy(Producto::categoria,
                     () -> new EnumMap<>(Categoria.class), Collectors.counting()));
        porCategoria.forEach((cat, n) -> System.out.println(cat.nombre() + ": " + n));

        titulo("5. Valor de inventario por categoría");
        Map<Categoria, Double> valor = productos.stream()
            .collect(Collectors.groupingBy(Producto::categoria,
                     () -> new EnumMap<>(Categoria.class),
                     Collectors.summingDouble(Producto::valorInventario)));
        valor.forEach((cat, v) -> System.out.printf("%s: Q%.2f%n", cat.nombre(), v));

        titulo("6. Predicados combinados y partitioningBy");
        Predicate<Producto> agotado = prod -> prod.stock() == 0;
        Predicate<Producto> caro = prod -> prod.precio() >= 1000;
        System.out.println("Caros y disponibles: " + productos.stream()
            .filter(caro.and(agotado.negate())).map(Producto::nombre).toList());
        Map<Boolean, List<String>> particion = productos.stream()
            .collect(Collectors.partitioningBy(agotado,
                     Collectors.mapping(Producto::nombre, Collectors.toList())));
        System.out.println("Agotados: " + particion.get(true));
        System.out.println("Con stock: " + particion.get(false));

        titulo("7. Operaciones terminales con pedidos");
        double ventas = pedidos.stream()
            .filter(ped -> ped.estado() != EstadoPedido.CANCELADO)
            .mapToDouble(Pedido::total)
            .sum();
        System.out.printf("Total vendido (sin cancelados): Q%.2f%n", ventas);

        OptionalDouble promedio = pedidos.stream().mapToDouble(Pedido::total).average();
        System.out.printf("Promedio por pedido: Q%.2f%n", promedio.orElse(0));

        Optional<Pedido> mayor = pedidos.stream().max(Comparator.comparingDouble(Pedido::total));
        mayor.ifPresent(ped -> System.out.println("Pedido mayor: #" + ped.id() + " de " + ped.cliente()));

        boolean hayPendientes = pedidos.stream().anyMatch(ped -> ped.estado() == EstadoPedido.PENDIENTE);
        System.out.println("¿Hay pendientes? " + hayPendientes);

        Map<String, Double> totalPorCliente = pedidos.stream()
            .collect(Collectors.groupingBy(Pedido::cliente, TreeMap::new,
                     Collectors.summingDouble(Pedido::total)));
        System.out.println("Total por cliente: " + totalPorCliente);

        titulo("8. flatMap: productos distintos vendidos");
        List<String> vendidos = pedidos.stream()
            .flatMap(ped -> ped.items().stream())
            .map(Producto::nombre)
            .distinct()
            .sorted()
            .toList();
        System.out.println(vendidos);

        titulo("9. switch moderno sobre un enum");
        for (Pedido ped : pedidos) {
            String accion = switch (ped.estado()) {
                case PENDIENTE -> "Esperar pago";
                case PAGADO -> "Preparar envío";
                case ENVIADO -> "Dar seguimiento";
                case ENTREGADO, CANCELADO -> "Nada que hacer";
            };
            System.out.println("#" + ped.id() + " " + ped.estado().etiqueta() + ": " + accion);
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }
}
