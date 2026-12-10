package gt.edu.usac.cunoc.ipc2.practica;

public record Estudiante(String carne, String nombre, Carrera carrera, int semestre, double nota) {

    public Estudiante {
        if (nota < 0 || nota > 100) {
            throw new IllegalArgumentException("Nota fuera de rango: " + nota);
        }
    }

    public boolean aprobado() {
        return nota >= Rango.APROBADO.minimo();
    }

    public Rango rango() {
        return Rango.desde(nota);
    }
}
