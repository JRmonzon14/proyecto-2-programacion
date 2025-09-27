package com.olimpiadas.main;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.servicios.CalculadoraEstadistica;
import com.olimpiadas.servicios.Estadistica;
import com.olimpiadas.servicios.persistencia.GestorCSV;
import com.olimpiadas.servicios.persistencia.GestorJson;
import com.olimpiadas.servicios.persistencia.GestorBaseDatos;
import com.olimpiadas.servicios.planilla.CalculadoraPago;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuPlanilla {
    private final List<Atleta> atletas;
    private final Estadistica calculadoraEstadistica;
    private final CalculadoraPago calculadoraPago;
    private final GestorCSV gestorCSV;
    private final GestorJson gestorJson;
    private final Scanner scanner;
    private final List<PagoPlanilla> pagosPlanilla;
    private final GestorBaseDatos gestorBD;

    private static final double PAGO_BASE_SESION = 100.00;
    private static final double BONIF_INTERNACIONAL_FIJA = 250.00;

    public MenuPlanilla(List<Atleta> atletas, Estadistica calculadoraEstadistica, Scanner scanner, List<PagoPlanilla> pagosPlanilla, GestorBaseDatos gestorBD) {
        this.atletas = atletas;
        this.calculadoraEstadistica = calculadoraEstadistica;
        this.scanner = scanner;
        this.calculadoraPago = new CalculadoraPago((CalculadoraEstadistica) calculadoraEstadistica);
        this.gestorCSV = new GestorCSV();
        this.gestorJson = new GestorJson();
        this.pagosPlanilla = pagosPlanilla;
        this.gestorBD = gestorBD;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            System.out.println("\n--- Gestión de Planilla ---");
            System.out.println("1. Procesar Pago Mensual de Atleta");
            System.out.println("2. Generar Reporte CSV de Entrenamientos");
            System.out.println("3. Generar Reporte JSON de Mejores Atletas y Pagos");
            System.out.println("4. Regresar al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1:
                    procesarPagoMensual();
                    break;
                case 2:
                    exportarReporteCSV();
                    break;
                case 3:
                    gestorJson.generarReporte(atletas, gestorBD);
                    break;
                case 4:
                    System.out.println("Regresando al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        } while (opcion != 4);
    }

    private void procesarPagoMensual() {
        System.out.print("Ingrese el nombre del atleta para procesar el pago: ");
        String nombre = scanner.nextLine();

        Optional<Atleta> atletaOptional = atletas.stream()
                .filter(a -> a.getNombre().equalsIgnoreCase(nombre))
                .findFirst();

        if (atletaOptional.isPresent()) {
            Atleta atleta = atletaOptional.get();
            PagoPlanilla pago = calculadoraPago.calcularPagoMensual(atleta, PAGO_BASE_SESION, BONIF_INTERNACIONAL_FIJA);

            System.out.println("\n--- RECIBO DE PAGO MENSUAL ---");
            System.out.printf("Atleta: %s\n", pago.getNombreAtleta());
            System.out.printf("Fecha de Proceso: %s\n", pago.getFechaPago());
            System.out.printf("Pago por Entrenamientos (%.2f x %d): Q. %.2f\n", PAGO_BASE_SESION, atleta.getHistorial().size(), pago.getMontoBase());
            System.out.printf("Bonificación Internacional: Q. %.2f\n", pago.getBonificacionInternacional());
            System.out.printf("Bonificación por Mejor Marca: Q. %.2f\n", pago.getBonificacionMejorMarca());
            System.out.printf("----------------------------------------\n");
            System.out.printf("MONTO TOTAL A PAGAR: Q. %.2f\n", pago.getMontoTotal());

            pagosPlanilla.add(pago);
            System.out.println("Pago registrado para ser guardado al salir del programa.");

        } else {
            System.out.println("Atleta no encontrado.");
        }
    }

    private void exportarReporteCSV() {
        if (atletas.isEmpty()) {
            System.out.println("No hay datos para exportar.");
            return;
        }
        System.out.print("Ingrese el nombre del archivo para exportar (sin .csv): ");
        String nombreArchivo = scanner.nextLine();
        gestorCSV.exportarReporte(atletas, nombreArchivo);
    }
}