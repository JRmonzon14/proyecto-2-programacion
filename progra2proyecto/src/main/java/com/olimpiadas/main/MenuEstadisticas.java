package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.servicios.Estadistica;
import com.olimpiadas.servicios.EstadisticaAtleta;
import com.olimpiadas.servicios.CalculadoraEstadistica;
import java.util.List;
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
            System.out.println("1. Ver Estadísticas Globales");
            System.out.println("2. Comparar Atletas (Ranking por Mejor Rendimiento)");
            System.out.println("3. Regresar al menú anterior");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    verEstadisticasGlobales();
                    break;
                case 2:
                    compararAtletas();
                    break;
                case 3:
                    System.out.println("Regresando...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        } while (opcion != 3);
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


    private void compararAtletas() {
        if (atletas.isEmpty()) {
            System.out.println("No hay atletas para comparar.");
            return;
        }


        if (calculadoraEstadistica instanceof CalculadoraEstadistica) {
            CalculadoraEstadistica calc = (CalculadoraEstadistica) calculadoraEstadistica;


            List<Atleta> ranking = calc.compararAtletas(this.atletas);

            System.out.println("\n--- Ranking de Atletas por Mejor Rendimiento ---");
            int posicion = 1;
            for (Atleta atleta : ranking) {
                EstadisticaAtleta estadistica = new EstadisticaAtleta(atleta);
                System.out.printf("%d. %s (%s) - Mejor Marca: %.2f\n",
                        posicion++,
                        atleta.getNombre(),
                        atleta.getDisciplina(),
                        estadistica.getMejorRendimiento());
            }
        } else {
            System.out.println("Error interno: La calculadora no soporta la comparación de atletas.");
        }
    }
}