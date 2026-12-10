package gt.edu.usac.cunoc.ipc2.practica;

public enum Carrera {
    SISTEMAS("Ingeniería en Ciencias y Sistemas"),
    CIVIL("Ingeniería Civil"),
    INDUSTRIAL("Ingeniería Industrial"),
    MECANICA("Ingeniería Mecánica");

    private final String nombre;

    Carrera(String nombre) { this.nombre = nombre; }

    public String nombre() { return nombre; }
}
