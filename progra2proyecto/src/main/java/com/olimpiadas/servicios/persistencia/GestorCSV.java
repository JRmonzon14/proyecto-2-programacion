package com.olimpiadas.servicios.persistencia;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class GestorCSV {

    public void exportarReporte(List<Atleta> atletas, String nombreArchivo) {
        String archivo = nombreArchivo + ".csv";
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.append("Nombre,Disciplina,Departamento,Mejor Marca,Unidad,Total Sesiones\n");

            for (Atleta atleta : atletas) {
                double mejorMarca = atleta.getHistorial().stream()
                        .mapToDouble(SesionEntrenamiento::getRendimiento)
                        .max()
                        .orElse(0.0);

                String unidadPlaceholder = obtenerUnidad(atleta.getDisciplina());
                int totalSesiones = atleta.getHistorial().size();

                writer.append(String.format("%s,%s,%s,%.2f,%s,%d\n",
                        atleta.getNombre(),
                        atleta.getDisciplina(),
                        atleta.getDepartamento(),
                        mejorMarca,
                        unidadPlaceholder,
                        totalSesiones));
            }
            System.out.println("Reporte exportado con éxito a " + archivo);

        } catch (IOException e) {
            System.err.println("Error al exportar a CSV: " + e.getMessage());
        }
    }

    private String obtenerUnidad(String disciplina) {
        if (disciplina.contains("Atletismo") || disciplina.contains("Marcha")) return "km";
        if (disciplina.contains("Natacion")) return "metros";
        if (disciplina.contains("Pesas") || disciplina.contains("Muerto")) return "kg";
        return "unidades";
    }
}