package com.olimpiadas.servicios.planilla;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.servicios.CalculadoraEstadistica;

public class BonifMejorMarca implements ReglaBonificacion {

    private final CalculadoraEstadistica calculadora;
    private static final double UMBRAL_RENDIMIENTO = 50.0;
    private static final double MONTO_BONIFICACION = 500.00;

    public BonifMejorMarca(CalculadoraEstadistica calculadora) {
        this.calculadora = calculadora;
    }

    @Override
    public double calcularBonificacion(Atleta atleta) {

        double mejorRendimiento = CalculadoraEstadistica.calcularMejorRendimiento(atleta.getHistorial());

        if (mejorRendimiento > UMBRAL_RENDIMIENTO) {
            return MONTO_BONIFICACION;
        }
        return 0.0;
    }
}