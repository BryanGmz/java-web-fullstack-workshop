package gt.edu.usac.cunoc.ipc2.practica;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Cada consulta se resuelve con un solo stream, sin ciclos. */
public interface Consultas {

    /** 1. Nombres de los aprobados (nota >= 61), en orden alfabético. */
    List<String> nombresAprobados(List<Estudiante> lista);

    /** 2. Cantidad de estudiantes por carrera. */
    Map<Carrera, Long> cantidadPorCarrera(List<Estudiante> lista);

    /** 3. Promedio de nota por carrera. */
    Map<Carrera, Double> promedioPorCarrera(List<Estudiante> lista);

    /** 4. El estudiante con la nota más alta (vacío si la lista está vacía). */
    Optional<Estudiante> mejorNota(List<Estudiante> lista);

    /** 5. ¿Algún estudiante de la carrera indicada reprobó? */
    boolean hayReprobadosEn(List<Estudiante> lista, Carrera carrera);

    /** 6. Los 3 mejores de una carrera como "Nombre (nota)", de mayor a menor nota. */
    List<String> top3(List<Estudiante> lista, Carrera carrera);

    /** 7. Nombres agrupados por rango (usar el enum Rango). */
    Map<Rango, List<String>> nombresPorRango(List<Estudiante> lista);

    /** 8. Carnés de los reprobados separados por coma y espacio, en orden de carné. */
    String carnesReprobados(List<Estudiante> lista);
}
