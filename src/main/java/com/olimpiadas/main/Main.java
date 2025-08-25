package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;
import com.olimpiadas.servicios.CalculadoraEstadistica;
import com.olimpiadas.servicios.FabricaGestores;
import com.olimpiadas.servicios.PersistenciaDatos;
import com.olimpiadas.servicios.Estadistica;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    private static List<Atleta> atletas;
    private static PersistenciaDatos gestorDatos;
    private static Estadistica calculadoraEstadistica;
    private static MenuEstadisticas menuEstadisticas;
    private static Scanner scanner = new Scanner(System.in);
    private static final List<String> DISCIPLINAS = Arrays.asList(
            "Atletismo", "Natacion", "Levantamiento de Pesas", "Peso Muerto", "Marcha Atletica"
    );
    private static final Map<String, String> UNIDADES_RENDIMIENTO;

    static {
        UNIDADES_RENDIMIENTO = new HashMap<>();
        UNIDADES_RENDIMIENTO.put("Atletismo", "kilómetros");
        UNIDADES_RENDIMIENTO.put("Natacion", "metros");
        UNIDADES_RENDIMIENTO.put("Levantamiento de Pesas", "kilogramos");
        UNIDADES_RENDIMIENTO.put("Peso Muerto", "kilogramos");
        UNIDADES_RENDIMIENTO.put("Marcha Atletica", "kilómetros");
    }

    public static void main(String[] args) {
        gestorDatos = FabricaGestores.crearGestorJson();
        calculadoraEstadistica = new CalculadoraEstadistica();
        atletas = gestorDatos.cargarDatos();
        menuEstadisticas = new MenuEstadisticas(atletas, calculadoraEstadistica, scanner);

        System.out.println("Sistema de Monitoreo de Rendimiento de Atletas de Alto Nivel - Guatemala");

        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerOpcion();
            switch (opcion) {
                case 1:
                    registrarAtleta();
                    break;
                case 2:
                    registrarSesionEntrenamiento();
                    break;
                case 3:
                    mostrarHistorialAtleta();
                    break;
                case 4:
                    menuEstadisticas.mostrarMenu();
                    break;
                case 5:
                    System.out.println("Saliendo del sistema...");
                    gestorDatos.guardarDatos(atletas);
                    break;
                default:
                    System.out.println("Opción no válida. Por favor, intente de nuevo.");
            }
        } while (opcion != 5);

        scanner.close();
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n--- Menú Principal ---");
        System.out.println("1. Registrar nuevo atleta");
        System.out.println("2. Registrar sesión de entrenamiento");
        System.out.println("3. Ver historial y estadísticas de un atleta");
        System.out.println("4. Cálculos estadísticos");
        System.out.println("5. Salir y guardar");
        System.out.print("Seleccione una opción: ");
    }

    private static int leerOpcion() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void registrarAtleta() {
        System.out.println("\n--- Registrar Nuevo Atleta ---");
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Edad: ");
        int edad = Integer.parseInt(scanner.nextLine());

        System.out.println("Seleccione la disciplina:");
        for (int i = 0; i < DISCIPLINAS.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, DISCIPLINAS.get(i));
        }
        System.out.print("Opción: ");
        int opcionDisciplina = Integer.parseInt(scanner.nextLine());
        String disciplina = DISCIPLINAS.get(opcionDisciplina - 1);

        System.out.print("Departamento de Guatemala: ");
        String departamento = scanner.nextLine();

        Atleta nuevoAtleta = new Atleta(nombre, edad, disciplina, departamento);
        atletas.add(nuevoAtleta);
        System.out.println("Atleta " + nombre + " registrado con éxito.");
    }

    private static void registrarSesionEntrenamiento() {
        System.out.println("\n--- Registrar Sesión de Entrenamiento ---");
        System.out.print("Nombre del atleta: ");
        String nombreAtleta = scanner.nextLine();

        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombreAtleta))
                .findFirst();

        if (atletaOptional.isPresent()) {
            Atleta atleta = atletaOptional.get();
            String unidad = UNIDADES_RENDIMIENTO.getOrDefault(atleta.getDisciplina(), "unidades");
            System.out.println("Disciplina: " + atleta.getDisciplina());
            System.out.print("Fecha (AAAA-MM-DD): ");
            LocalDate fecha = LocalDate.parse(scanner.nextLine());
            System.out.printf("Valor de rendimiento (%s): ", unidad);
            double rendimiento = Double.parseDouble(scanner.nextLine());

            SesionEntrenamiento nuevaSesion = new SesionEntrenamiento(fecha, rendimiento);
            atleta.agregarSesion(nuevaSesion);
            System.out.println("Sesión de entrenamiento registrada para " + atleta.getNombre() + ".");
        } else {
            System.out.println("Atleta no encontrado.");
        }
    }

    private static void mostrarHistorialAtleta() {
        System.out.println("\n--- Ver Historial y Estadísticas ---");
        System.out.print("Nombre del atleta: ");
        String nombreAtleta = scanner.nextLine();

        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombreAtleta))
                .findFirst();

        if (atletaOptional.isPresent()) {
            Atleta atleta = atletaOptional.get();
            if (atleta.getHistorial().isEmpty()) {
                System.out.println("No hay sesiones de entrenamiento registradas para este atleta.");
                return;
            }

            String unidad = UNIDADES_RENDIMIENTO.getOrDefault(atleta.getDisciplina(), "unidades");
            System.out.println("\nHistorial de " + atleta.getNombre() + ":");
            atleta.getHistorial().forEach(sesion ->
                    System.out.printf("Fecha: %s | Rendimiento: %.2f %s\n",
                            sesion.getFecha(), sesion.getRendimiento(), unidad)
            );

            System.out.println("\n--- Estadísticas ---");
            System.out.printf("Promedio de rendimiento: %.2f %s\n", calculadoraEstadistica.calcularPromedio(atleta.getHistorial()), unidad);
            System.out.printf("Mejor marca: %.2f %s\n", calculadoraEstadistica.obtenerMejorMarca(atleta.getHistorial()), unidad);
            calculadoraEstadistica.mostrarEvolucion(atleta.getHistorial());
        } else {
            System.out.println("Atleta no encontrado.");
        }
    }
}