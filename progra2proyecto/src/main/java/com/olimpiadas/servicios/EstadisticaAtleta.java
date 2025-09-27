package com.olimpiadas.servicios;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.modelos.SesionEntrenamiento;

import java.util.List;
import java.util.OptionalDouble;
import java.util.ArrayList;

public class EstadisticaAtleta implements Estadistica {
    private Atleta atleta;
    private List<PagoPlanilla> pagos;

    public EstadisticaAtleta(Atleta atleta) {
        this.atleta = atleta;
        this.pagos = new ArrayList<>();
    }

    public Atleta getAtleta() {
        return atleta;
    }

    public void setPagos(List<PagoPlanilla> pagos) {
        this.pagos = pagos;
    }

    public List<PagoPlanilla> getPagos() {
        return pagos;
    }

    @Override
    public double getMejorRendimiento() {
        return atleta.getHistorial().stream()
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .max()
                .orElse(0.0);
    }

    @Override
    public double getPromedioRendimiento() {
        OptionalDouble promedio = atleta.getHistorial().stream()
                .mapToDouble(SesionEntrenamiento::getRendimiento)
                .average();
        return promedio.orElse(0.0);
    }
}