package gt.edu.usac.cunoc.ipc2.practica;

import java.util.List;
import java.util.Map;
import java.util.Optional;

// Reemplace cada throw por un stream y corra: mvn -q compile exec:java
public class EjercicioStreams implements Consultas {

    @Override
    public List<String> nombresAprobados(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public Map<Carrera, Long> cantidadPorCarrera(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public Map<Carrera, Double> promedioPorCarrera(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public Optional<Estudiante> mejorNota(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public boolean hayReprobadosEn(List<Estudiante> lista, Carrera carrera) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public List<String> top3(List<Estudiante> lista, Carrera carrera) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public Map<Rango, List<String>> nombresPorRango(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }

    @Override
    public String carnesReprobados(List<Estudiante> lista) {
        throw new UnsupportedOperationException("Pendiente");
    }
}
