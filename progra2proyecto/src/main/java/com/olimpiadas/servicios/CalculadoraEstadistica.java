package com.olimpiadas.servicios;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public class CalculadoraEstadistica implements Estadistica {
    private List<Atleta> atletas;

    public CalculadoraEstadistica() {}

    public CalculadoraEstadistica(List<Atleta> atletas) {
        this.atletas = atletas;
    }

    public static double calcularMejorRendimiento(List<SesionEntrenamiento> historial) {
        return historial.stream()
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .max()
                .orElse(0.0);
    }

    @Override
    public double getMejorRendimiento() {
        if (atletas == null || atletas.isEmpty()) return 0.0;
        return atletas.stream()
                .flatMap(atleta -> atleta.getHistorial().stream())
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .max()
                .orElse(0.0);
    }

    @Override
    public double getPromedioRendimiento() {
        if (atletas == null || atletas.isEmpty()) return 0.0;
        OptionalDouble promedio = atletas.stream()
                .flatMap(atleta -> atleta.getHistorial().stream())
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .average();
        return promedio.orElse(0.0);
    }

    public List<Atleta> compararAtletas(List<Atleta> atletas) {
        if (atletas == null || atletas.isEmpty()) {
            return new ArrayList<>();
        }

        return atletas.stream()
                .sorted(Comparator.comparingDouble((Atleta a) ->
                        new EstadisticaAtleta(a).getMejorRendimiento()
                ).reversed())
                .collect(Collectors.toList());
    }
}