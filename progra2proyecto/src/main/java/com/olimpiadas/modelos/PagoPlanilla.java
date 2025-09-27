package com.olimpiadas.modelos;

import java.time.LocalDate;

public class PagoPlanilla {
    private String nombreAtleta;
    private LocalDate fechaPago;
    private double montoBase;
    private double bonificacionInternacional;
    private double bonificacionMejorMarca;
    private double montoTotal;

    public PagoPlanilla(String nombreAtleta, LocalDate fechaPago, double montoBase, double bonificacionInternacional, double bonificacionMejorMarca, double montoTotal) {
        this.nombreAtleta = nombreAtleta;
        this.fechaPago = fechaPago;
        this.montoBase = montoBase;
        this.bonificacionInternacional = bonificacionInternacional;
        this.bonificacionMejorMarca = bonificacionMejorMarca;
        this.montoTotal = montoTotal;
    }

    public String getNombreAtleta() {
        return nombreAtleta;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public double getMontoBase() {
        return montoBase;
    }

    public double getBonificacionInternacional() {
        return bonificacionInternacional;
    }

    public double getBonificacionMejorMarca() {
        return bonificacionMejorMarca;
    }

    public double getMontoTotal() {
        return montoTotal;
    }
}