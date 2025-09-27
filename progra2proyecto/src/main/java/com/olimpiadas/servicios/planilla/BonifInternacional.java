package com.olimpiadas.servicios.planilla;

import com.olimpiadas.modelos.Atleta;

public class BonifInternacional implements ReglaBonificacion {

    private final double montoBonificacionFija;

    public BonifInternacional(double montoBonificacionFija) {
        this.montoBonificacionFija = montoBonificacionFija;
    }

    @Override
    public double calcularBonificacion(Atleta atleta) {

        boolean haViajado = atleta.getHistorial().stream()
                .anyMatch(s -> s.getUbicacion().equalsIgnoreCase("Extranjero"));

        if (haViajado) {
            return this.montoBonificacionFija;
        }

        return 0.0;
    }
}