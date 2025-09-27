package com.olimpiadas.modelos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Atleta {
    private String nombre;
    private int edad;
    private String disciplina;
    private String departamento;
    private String nacionalidad;
    private LocalDate fechaIngreso;
    private List<SesionEntrenamiento> historial;

    public Atleta(String nombre, int edad, String disciplina, String departamento, String nacionalidad, LocalDate fechaIngreso) {
        this.nombre = nombre;
        this.edad = edad;
        this.disciplina = disciplina;
        this.departamento = departamento;
        this.nacionalidad = nacionalidad;
        this.fechaIngreso = fechaIngreso;
        this.historial = new ArrayList<>();
    }

    public String getNombre() { return nombre; }
    public int getEdad() { return edad; }
    public String getDisciplina() { return disciplina; }
    public String getDepartamento() { return departamento; }
    public String getNacionalidad() { return nacionalidad; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public List<SesionEntrenamiento> getHistorial() { return historial; }

    public void agregarSesion(SesionEntrenamiento sesion) {
        this.historial.add(sesion);
    }
}