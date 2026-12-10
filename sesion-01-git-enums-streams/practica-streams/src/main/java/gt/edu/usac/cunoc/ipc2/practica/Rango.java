package gt.edu.usac.cunoc.ipc2.practica;

public enum Rango {
    EXCELENTE(90), BUENO(75), APROBADO(61), REPROBADO(0);

    private final int minimo;

    Rango(int minimo) { this.minimo = minimo; }

    public int minimo() { return minimo; }

    public static Rango desde(double nota) {
        // values() respeta el orden de declaración, de mayor a menor
        for (Rango r : values()) {
            if (nota >= r.minimo) return r;
        }
        return REPROBADO;
    }
}
