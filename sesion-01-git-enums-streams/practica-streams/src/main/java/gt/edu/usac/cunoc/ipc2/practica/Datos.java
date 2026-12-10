package gt.edu.usac.cunoc.ipc2.practica;

import java.util.List;

public final class Datos {

    private Datos() { }

    public static List<Estudiante> estudiantes() {
        return List.of(
            new Estudiante("202130001", "Andrea López", Carrera.SISTEMAS, 6, 88),
            new Estudiante("202130002", "Brenda Pérez", Carrera.SISTEMAS, 5, 54),
            new Estudiante("202130003", "Carla Ramírez", Carrera.CIVIL, 7, 92),
            new Estudiante("202130004", "Diego Juárez", Carrera.INDUSTRIAL, 4, 61),
            new Estudiante("202130005", "Elena Cifuentes", Carrera.SISTEMAS, 6, 97),
            new Estudiante("202130006", "Fernando Ajú", Carrera.MECANICA, 8, 45),
            new Estudiante("202130007", "Gabriela Son", Carrera.CIVIL, 6, 76),
            new Estudiante("202130008", "Héctor Velásquez", Carrera.SISTEMAS, 7, 70),
            new Estudiante("202130009", "Isabel Tzoc", Carrera.INDUSTRIAL, 5, 83),
            new Estudiante("202130010", "Jorge Mazariegos", Carrera.MECANICA, 6, 60),
            new Estudiante("202130011", "Karla Orozco", Carrera.SISTEMAS, 4, 91),
            new Estudiante("202130012", "Luis Barrios", Carrera.CIVIL, 5, 58));
    }
}
