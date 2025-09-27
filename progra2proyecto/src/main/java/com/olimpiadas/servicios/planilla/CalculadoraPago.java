package com.olimpiadas.servicios.planilla;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.servicios.CalculadoraEstadistica;

import java.time.LocalDate;

public class CalculadoraPago {

    private final CalculadoraEstadistica calculadoraEstadistica;
    private final ReglaBonificacion bonifMejorMarca;
    private final ReglaBonificacion bonifEntrenamientos;

    public CalculadoraPago(CalculadoraEstadistica calculadoraEstadistica) {
        this.calculadoraEstadistica = calculadoraEstadistica;
        this.bonifMejorMarca = new BonifMejorMarca(calculadoraEstadistica);
        this.bonifEntrenamientos = new BonifEntrenamientos();
    }

    public PagoPlanilla calcularPagoMensual(Atleta atleta, double pagoBaseSesion, double bonifInternacionalFija) {

        int numSesiones = atleta.getHistorial().size();
        double montoBase = numSesiones * pagoBaseSesion;

        double bonoPorEntrenamientos = this.bonifEntrenamientos.calcularBonificacion(atleta);
        double montoBaseConBonifEntrenamientos = montoBase + bonoPorEntrenamientos;

        ReglaBonificacion bonifInternacionalRule = new BonifInternacional(bonifInternacionalFija);
        double bonifInternacional = bonifInternacionalRule.calcularBonificacion(atleta);

        double bonifMejorMarca = this.bonifMejorMarca.calcularBonificacion(atleta);

        double montoTotal = montoBaseConBonifEntrenamientos + bonifInternacional + bonifMejorMarca;

        return new PagoPlanilla(
                atleta.getNombre(),
                LocalDate.now(),
                montoBaseConBonifEntrenamientos,
                bonifInternacional,
                bonifMejorMarca,
                montoTotal
        );
    }
}