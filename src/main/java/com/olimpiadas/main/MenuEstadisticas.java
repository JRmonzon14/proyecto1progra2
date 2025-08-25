package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.servicios.Estadistica;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuEstadisticas {
    private final List<Atleta> atletas;
    private final Estadistica calculadoraEstadistica;
    private final Scanner scanner;

    public MenuEstadisticas(List<Atleta> atletas, Estadistica calculadoraEstadistica, Scanner scanner) {
        this.atletas = atletas;
        this.calculadoraEstadistica = calculadoraEstadistica;
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- Menú de Estadísticas ---");
            System.out.println("1. Comparar atletas");
            System.out.println("2. Resumen mensual de un atleta");
            System.out.println("3. Mejor marca por disciplina");
            System.out.println("4. Regresar al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    calculadoraEstadistica.compararAtletas(atletas);
                    break;
                case 2:
                    resumenMensualAtleta();
                    break;
                case 3:
                    calculadoraEstadistica.mejorMarcaPorDisciplina(atletas);
                    break;
                case 4:
                    System.out.println("Regresando al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        } while (opcion != 4);
    }

    private void resumenMensualAtleta() {
        System.out.print("Ingrese el nombre del atleta: ");
        String nombre = scanner.nextLine();
        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombre))
                .findFirst();

        if (atletaOptional.isPresent()) {
            calculadoraEstadistica.resumenMensual(atletaOptional.get());
        } else {
            System.out.println("Atleta no encontrado.");
        }
    }
}