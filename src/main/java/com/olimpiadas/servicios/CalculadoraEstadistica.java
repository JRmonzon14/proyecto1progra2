package com.olimpiadas.servicios;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;
import java.time.YearMonth;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class CalculadoraEstadistica implements Estadistica {

    @Override
    public double calcularPromedio(List<SesionEntrenamiento> sesiones) {
        if (sesiones == null || sesiones.isEmpty()) {
            return 0.0;
        }
        return sesiones.stream()
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .average()
                .orElse(0.0);
    }

    @Override
    public double obtenerMejorMarca(List<SesionEntrenamiento> sesiones) {
        if (sesiones == null || sesiones.isEmpty()) {
            return 0.0;
        }
        return sesiones.stream()
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .max()
                .orElse(0.0);
    }

    @Override
    public void mostrarEvolucion(List<SesionEntrenamiento> sesiones) {
        if (sesiones == null || sesiones.isEmpty()) {
            System.out.println("No hay sesiones para mostrar la evolución.");
            return;
        }
        System.out.println("--- Evolución del rendimiento ---");
        sesiones.stream()
                .sorted(Comparator.comparing(SesionEntrenamiento::getFecha))
                .forEach(sesion -> System.out.printf("Fecha: %s | Rendimiento: %.2f\n", sesion.getFecha(), sesion.getRendimiento()));
    }

    @Override
    public void compararAtletas(List<Atleta> atletas) {
        Map<String, List<Atleta>> atletasPorDisciplina = atletas.stream()
                .collect(Collectors.groupingBy(Atleta::getDisciplina));

        System.out.println("\n--- Comparación de atletas por disciplina ---");
        atletasPorDisciplina.forEach((disciplina, listaAtletas) -> {
            if (listaAtletas.size() > 1) {
                System.out.println("\n*** Disciplina: " + disciplina + " ***");
                listaAtletas.forEach(atleta -> {
                    double promedio = calcularPromedio(atleta.getHistorial());
                    if (promedio > 0) {
                        System.out.printf("  - %s (Promedio: %.2f)\n", atleta.getNombre(), promedio);
                    }
                });
            }
        });
    }

    @Override
    public void resumenMensual(Atleta atleta) {
        Map<YearMonth, List<SesionEntrenamiento>> sesionesPorMes = atleta.getHistorial().stream()
                .collect(Collectors.groupingBy(sesion -> YearMonth.from(sesion.getFecha())));

        System.out.println("\n--- Resumen Mensual de " + atleta.getNombre() + " ---");
        sesionesPorMes.forEach((mes, sesionesDelMes) -> {
            double promedio = calcularPromedio(sesionesDelMes);
            double mejorMarca = obtenerMejorMarca(sesionesDelMes);
            System.out.printf("  - %s: Promedio: %.2f | Mejor Marca: %.2f\n", mes, promedio, mejorMarca);
        });
    }

    @Override
    public void mejorMarcaPorDisciplina(List<Atleta> atletas) {
        System.out.println("\n--- Mejor Marca por Disciplina ---");
        Map<String, Optional<SesionEntrenamiento>> mejorMarca = atletas.stream()
                .flatMap(atleta -> atleta.getHistorial().stream())
                .collect(Collectors.groupingBy(
                        s -> atletas.stream().filter(a -> a.getHistorial().contains(s)).findFirst().get().getDisciplina(),
                        Collectors.maxBy(Comparator.comparing(SesionEntrenamiento::getRendimiento))
                ));

        mejorMarca.forEach((disciplina, sesionOpt) -> sesionOpt.ifPresent(sesion -> {
            Atleta atleta = atletas.stream()
                    .filter(a -> a.getHistorial().contains(sesion))
                    .findFirst()
                    .orElse(null);
            if (atleta != null) {
                System.out.printf("\n*** %s ***\n", disciplina);
                System.out.printf("  - Atleta: %s\n", atleta.getNombre());
                System.out.printf("  - Rendimiento Máximo: %.2f\n", sesion.getRendimiento());
                System.out.printf("  - Fecha: %s\n", sesion.getFecha());
            }
        }));
    }
}