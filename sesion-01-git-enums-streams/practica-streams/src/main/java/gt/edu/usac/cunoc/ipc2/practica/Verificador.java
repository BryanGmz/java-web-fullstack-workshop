package gt.edu.usac.cunoc.ipc2.practica;

import java.util.*;
import java.util.function.Supplier;

// No modificar. Compara cada consulta con el resultado esperado.
public class Verificador {

    private static int correctas = 0;
    private static int total = 0;

    public static void main(String[] args) {
        Consultas c = args.length > 0 && args[0].equals("solucion")
                ? new SolucionStreams()
                : new EjercicioStreams();
        List<Estudiante> e = Datos.estudiantes();

        revisar("1. nombresAprobados", () -> c.nombresAprobados(e), List.of(
            "Andrea López", "Carla Ramírez", "Diego Juárez", "Elena Cifuentes",
            "Gabriela Son", "Héctor Velásquez", "Isabel Tzoc", "Karla Orozco"));

        revisar("2. cantidadPorCarrera", () -> new TreeMap<>(c.cantidadPorCarrera(e)), new TreeMap<>(Map.of(
            Carrera.SISTEMAS, 5L, Carrera.CIVIL, 3L, Carrera.INDUSTRIAL, 2L, Carrera.MECANICA, 2L)));

        revisar("3. promedioPorCarrera", () -> redondear(c.promedioPorCarrera(e)), new TreeMap<>(Map.of(
            Carrera.SISTEMAS, 80.0, Carrera.CIVIL, 75.33, Carrera.INDUSTRIAL, 72.0, Carrera.MECANICA, 52.5)));

        revisar("4. mejorNota", () -> c.mejorNota(e).map(Estudiante::nombre), Optional.of("Elena Cifuentes"));
        revisar("4b. mejorNota (lista vacía)", () -> c.mejorNota(List.of()), Optional.empty());

        revisar("5. hayReprobadosEn SISTEMAS", () -> c.hayReprobadosEn(e, Carrera.SISTEMAS), true);
        revisar("5b. hayReprobadosEn INDUSTRIAL", () -> c.hayReprobadosEn(e, Carrera.INDUSTRIAL), false);

        revisar("6. top3 SISTEMAS", () -> c.top3(e, Carrera.SISTEMAS), List.of(
            "Elena Cifuentes (97.0)", "Karla Orozco (91.0)", "Andrea López (88.0)"));

        revisar("7. nombresPorRango", () -> ordenar(c.nombresPorRango(e)), new TreeMap<>(Map.of(
            Rango.EXCELENTE, List.of("Carla Ramírez", "Elena Cifuentes", "Karla Orozco"),
            Rango.BUENO, List.of("Andrea López", "Gabriela Son", "Isabel Tzoc"),
            Rango.APROBADO, List.of("Diego Juárez", "Héctor Velásquez"),
            Rango.REPROBADO, List.of("Brenda Pérez", "Fernando Ajú", "Jorge Mazariegos", "Luis Barrios"))));

        revisar("8. carnesReprobados", () -> c.carnesReprobados(e),
            "202130002, 202130006, 202130010, 202130012");

        System.out.printf("%nResultado: %d de %d correctas%n", correctas, total);
    }

    private static void revisar(String nombre, Supplier<Object> consulta, Object esperado) {
        total++;
        try {
            Object obtenido = consulta.get();
            if (Objects.equals(obtenido, esperado)) {
                correctas++;
                System.out.println("[OK]    " + nombre);
            } else {
                System.out.println("[FALLA] " + nombre);
                System.out.println("        esperado: " + esperado);
                System.out.println("        obtenido: " + obtenido);
            }
        } catch (UnsupportedOperationException ex) {
            System.out.println("[--]    " + nombre + " (pendiente)");
        } catch (RuntimeException ex) {
            System.out.println("[ERROR] " + nombre + ": " + ex);
        }
    }

    private static Map<Carrera, Double> redondear(Map<Carrera, Double> m) {
        Map<Carrera, Double> r = new TreeMap<>();
        m.forEach((k, v) -> r.put(k, Math.round(v * 100) / 100.0));
        return r;
    }

    private static Map<Rango, List<String>> ordenar(Map<Rango, List<String>> m) {
        Map<Rango, List<String>> r = new TreeMap<>();
        m.forEach((k, v) -> r.put(k, v.stream().sorted().toList()));
        return r;
    }
}
