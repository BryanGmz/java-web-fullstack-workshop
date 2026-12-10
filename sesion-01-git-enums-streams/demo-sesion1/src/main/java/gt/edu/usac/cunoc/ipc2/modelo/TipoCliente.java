package gt.edu.usac.cunoc.ipc2.modelo;

import java.util.function.DoubleUnaryOperator;

public enum TipoCliente {
    REGULAR(total -> total),
    FRECUENTE(total -> total * 0.95),
    VIP(total -> total > 1000 ? total * 0.85 : total * 0.90);

    private final DoubleUnaryOperator regla;

    TipoCliente(DoubleUnaryOperator regla) { this.regla = regla; }

    public double aplicarDescuento(double total) {
        return regla.applyAsDouble(total);
    }
}
