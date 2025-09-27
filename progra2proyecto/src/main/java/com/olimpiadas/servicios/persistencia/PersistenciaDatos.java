package com.olimpiadas.servicios.persistencia;

import com.olimpiadas.modelos.Atleta;
import java.util.List;

public interface PersistenciaDatos {
    void guardarAtletas(List<Atleta> atletas);
    List<Atleta> cargarAtletas();
    void exportarReporte(List<Atleta> atletas, String nombreArchivo);
}