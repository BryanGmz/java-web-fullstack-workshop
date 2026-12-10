package gt.edu.usac.cunoc.ipc2.practica;

import java.util.*;
import java.util.stream.Collectors;

public class SolucionStreams implements Consultas {

    @Override
    public List<String> nombresAprobados(List<Estudiante> lista) {
        return lista.stream()
            .filter(Estudiante::aprobado)
            .map(Estudiante::nombre)
            .sorted()
            .toList();
    }

    @Override
    public Map<Carrera, Long> cantidadPorCarrera(List<Estudiante> lista) {
        return lista.stream()
            .collect(Collectors.groupingBy(Estudiante::carrera,
                     () -> new EnumMap<>(Carrera.class), Collectors.counting()));
    }

    @Override
    public Map<Carrera, Double> promedioPorCarrera(List<Estudiante> lista) {
        return lista.stream()
            .collect(Collectors.groupingBy(Estudiante::carrera,
                     () -> new EnumMap<>(Carrera.class),
                     Collectors.averagingDouble(Estudiante::nota)));
    }

    @Override
    public Optional<Estudiante> mejorNota(List<Estudiante> lista) {
        return lista.stream()
            .max(Comparator.comparingDouble(Estudiante::nota));
    }

    @Override
    public boolean hayReprobadosEn(List<Estudiante> lista, Carrera carrera) {
        return lista.stream()
            .anyMatch(e -> e.carrera() == carrera && !e.aprobado());
    }

    @Override
    public List<String> top3(List<Estudiante> lista, Carrera carrera) {
        return lista.stream()
            .filter(e -> e.carrera() == carrera)
            .sorted(Comparator.comparingDouble(Estudiante::nota).reversed())
            .limit(3)
            .map(e -> e.nombre() + " (" + e.nota() + ")")
            .toList();
    }

    @Override
    public Map<Rango, List<String>> nombresPorRango(List<Estudiante> lista) {
        return lista.stream()
            .collect(Collectors.groupingBy(Estudiante::rango,
                     () -> new EnumMap<>(Rango.class),
                     Collectors.mapping(Estudiante::nombre, Collectors.toList())));
    }

    @Override
    public String carnesReprobados(List<Estudiante> lista) {
        return lista.stream()
            .filter(e -> !e.aprobado())
            .map(Estudiante::carne)
            .sorted()
            .collect(Collectors.joining(", "));
    }
}
