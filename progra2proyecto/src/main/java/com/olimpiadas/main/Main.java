package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.servicios.CalculadoraEstadistica;
import com.olimpiadas.servicios.Estadistica;
import com.olimpiadas.servicios.persistencia.GestorBaseDatos;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GestorBaseDatos gestorDatos = GestorBaseDatos.getInstance();

        List<Atleta> atletas = gestorDatos.cargarAtletas();

        List<PagoPlanilla> pagosPlanilla = new ArrayList<>();

        Estadistica calculadoraEstadistica = new CalculadoraEstadistica();

        int opcion;
        do {
            System.out.println("\n--- Menú Principal ---");
            System.out.println("1. Gestión de Atletas y Entrenamientos");
            System.out.println("2. Gestión de Planilla (Pagos)");
            System.out.println("3. Salir y Guardar");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    MenuAtletas menuAtletas = new MenuAtletas(atletas, calculadoraEstadistica, scanner);
                    menuAtletas.mostrarMenu();
                    break;
                case 2:
                    MenuPlanilla menuPlanilla = new MenuPlanilla(atletas, calculadoraEstadistica, scanner, pagosPlanilla, gestorDatos);
                    menuPlanilla.mostrarMenu();
                    break;
                case 3:
                    gestorDatos.guardarAtletas(atletas);
                    gestorDatos.guardarTodosLosPagos(pagosPlanilla);
                    System.out.println("Datos guardados. Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        } while (opcion != 3);

        gestorDatos.closeConnection();
        scanner.close();
    }
}