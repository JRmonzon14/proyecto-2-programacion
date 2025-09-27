package com.olimpiadas.modelos;

import java.time.LocalDate;

public class SesionEntrenamiento {
    private LocalDate fecha;
    private String tipoEntrenamiento;
    private double rendimiento;
    private String ubicacion;
    private String paisExtranjero;

    public SesionEntrenamiento(LocalDate fecha, String tipoEntrenamiento, double rendimiento, String ubicacion, String paisExtranjero) {
        this.fecha = fecha;
        this.tipoEntrenamiento = tipoEntrenamiento;
        this.rendimiento = rendimiento;
        this.ubicacion = ubicacion;
        this.paisExtranjero = paisExtranjero;
    }

    public LocalDate getFecha() { return fecha; }
    public String getTipoEntrenamiento() { return tipoEntrenamiento; }
    public double getRendimiento() { return rendimiento; }
    public String getUbicacion() { return ubicacion; }
    public String getPaisExtranjero() { return paisExtranjero; }
}