package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;
import com.olimpiadas.servicios.Estadistica;
import com.olimpiadas.servicios.CalculadoraEstadistica;
import com.olimpiadas.servicios.EstadisticaAtleta;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuAtletas {
    private final List<Atleta> atletas;
    private final Estadistica calculadoraEstadistica;
    private final Scanner scanner;

    public MenuAtletas(List<Atleta> atletas, Estadistica calculadoraEstadistica, Scanner scanner) {
        this.atletas = atletas;
        this.calculadoraEstadistica = calculadoraEstadistica;
        this.scanner = scanner;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- Menú de Atletas y Entrenamientos ---");
            System.out.println("1. Registrar nuevo Atleta");
            System.out.println("2. Registrar Sesión de Entrenamiento");
            System.out.println("3. Ver Historial y Estadísticas de Atleta");
            System.out.println("4. Ver Estadísticas Globales");
            System.out.println("5. Regresar al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    registrarAtleta();
                    break;
                case 2:
                    registrarSesionEntrenamiento();
                    break;
                case 3:
                    verEstadisticasAtleta();
                    break;
                case 4:
                    verEstadisticasGlobales();
                    break;
                case 5:
                    System.out.println("Regresando al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        } while (opcion != 5);
    }

    private void registrarAtleta() {
        System.out.println("\n--- Registro de Atleta ---");
        System.out.print("Nombre completo: ");
        String nombre = scanner.nextLine();

        if (atletas.stream().anyMatch(a -> a.getNombre().equalsIgnoreCase(nombre))) {
            System.out.println("ERROR: Ya existe un atleta con ese nombre.");
            return;
        }

        int edad = -1;
        while (edad <= 0) {
            System.out.print("Edad: ");
            try {
                edad = Integer.parseInt(scanner.nextLine());
                if (edad <= 0) System.out.println("La edad debe ser un número positivo.");
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Por favor, ingrese un número.");
            }
        }

        System.out.print("Disciplina: ");
        String disciplina = scanner.nextLine();
        System.out.print("Departamento de origen: ");
        String departamento = scanner.nextLine();
        System.out.print("Nacionalidad: ");
        String nacionalidad = scanner.nextLine();

        LocalDate fechaIngreso = LocalDate.now();

        Atleta nuevoAtleta = new Atleta(nombre, edad, disciplina, departamento, nacionalidad, fechaIngreso);
        atletas.add(nuevoAtleta);
        System.out.println("Atleta " + nombre + " registrado exitosamente.");
    }

    private void registrarSesionEntrenamiento() {
        System.out.print("Ingrese el nombre del atleta para registrar la sesión: ");
        String nombre = scanner.nextLine();

        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombre))
                .findFirst();

        if (atletaOptional.isPresent()) {
            Atleta atleta = atletaOptional.get();
            System.out.println("Atleta encontrado: " + atleta.getNombre());

            LocalDate fecha = null;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            boolean fechaValida = false;
            while (!fechaValida) {
                System.out.print("Fecha de la sesión (dd/MM/yyyy): ");
                String fechaStr = scanner.nextLine();
                try {
                    fecha = LocalDate.parse(fechaStr, formatter);
                    fechaValida = true;
                } catch (DateTimeParseException e) {
                    System.out.println("Formato de fecha incorrecto. Use dd/MM/yyyy.");
                }
            }

            System.out.print("Tipo de entrenamiento: ");
            String tipo = scanner.nextLine();

            double rendimiento = -1.0;
            while (rendimiento < 0.0 || rendimiento > 100.0) {
                System.out.print("Valor de Rendimiento (0.0 a 100.0): ");
                try {
                    rendimiento = Double.parseDouble(scanner.nextLine());
                    if (rendimiento < 0.0 || rendimiento > 100.0) {
                        System.out.println("El rendimiento debe estar entre 0.0 y 100.0.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Entrada no válida. Por favor, ingrese un número.");
                }
            }

            System.out.print("Ubicación (Nacional/Extranjero): ");
            String ubicacion = scanner.nextLine();

            String paisExtranjero = ubicacion.equalsIgnoreCase("Extranjero") ?
                    promptPaisExtranjero() : "N/A";

            SesionEntrenamiento sesion = new SesionEntrenamiento(fecha, tipo, rendimiento, ubicacion, paisExtranjero);
            atleta.getHistorial().add(sesion);
            System.out.println("Sesión registrada exitosamente para " + atleta.getNombre());

        } else {
            System.out.println("Atleta no encontrado.");
        }
    }

    private String promptPaisExtranjero() {
        System.out.print("País extranjero (si aplica, N/A si no aplica): ");
        return scanner.nextLine();
    }

    private void verEstadisticasAtleta() {
        System.out.print("Ingrese el nombre del atleta para ver estadísticas: ");
        String nombre = scanner.nextLine();

        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombre))
                .findFirst();

        if (atletaOptional.isPresent()) {
            Atleta atleta = atletaOptional.get();

            EstadisticaAtleta estadisticaAtleta = new EstadisticaAtleta(atleta);

            System.out.println("\n--- Estadísticas de " + atleta.getNombre() + " ---");
            System.out.println("Disciplina: " + atleta.getDisciplina());
            System.out.println("Sesiones registradas: " + atleta.getHistorial().size());
            System.out.printf("Mejor Rendimiento Personal: %.2f\n", estadisticaAtleta.getMejorRendimiento());
            System.out.printf("Promedio de Rendimiento: %.2f\n", estadisticaAtleta.getPromedioRendimiento());

            System.out.println("\n--- Historial de Sesiones ---");
            if (atleta.getHistorial().isEmpty()) {
                System.out.println("No hay sesiones registradas.");
            } else {
                atleta.getHistorial().forEach(s ->
                        System.out.printf("  [%s] %s - Rendimiento: %.2f (%s)\n",
                                s.getFecha().toString(), s.getTipoEntrenamiento(), s.getRendimiento(), s.getUbicacion())
                );
            }

        } else {
            System.out.println("Atleta no encontrado.");
        }
    }

    private void verEstadisticasGlobales() {
        if (atletas.isEmpty()) {
            System.out.println("No hay atletas registrados para calcular estadísticas globales.");
            return;
        }

        CalculadoraEstadistica calcGlobal = new CalculadoraEstadistica(atletas);

        System.out.println("\n--- Estadísticas Globales de la Delegación ---");
        System.out.println("Total de Atletas Registrados: " + atletas.size());
        System.out.printf("Mejor Rendimiento Histórico: %.2f\n", calcGlobal.getMejorRendimiento());
        System.out.printf("Promedio Global de Rendimiento: %.2f\n", calcGlobal.getPromedioRendimiento());
    }
}