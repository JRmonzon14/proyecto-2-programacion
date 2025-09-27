package com.olimpiadas.servicios.planilla;

import com.olimpiadas.modelos.Atleta;

public class BonifEntrenamientos implements ReglaBonificacion {

    private static final int UMBRAL_SESIONES = 10;
    private static final double MONTO_BONIFICACION = 250.00;

    @Override
    public double calcularBonificacion(Atleta atleta) {

        int numSesiones = atleta.getHistorial().size();

        if (numSesiones >= UMBRAL_SESIONES) {
            return MONTO_BONIFICACION;
        }

        return 0.0;
    }
}