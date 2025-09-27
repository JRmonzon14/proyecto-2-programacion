package com.olimpiadas.servicios;

import com.olimpiadas.servicios.persistencia.PersistenciaDatos;
import com.olimpiadas.servicios.persistencia.GestorBaseDatos;
import com.olimpiadas.servicios.persistencia.GestorJson;

public class FabricaGestores {

    public static PersistenciaDatos obtenerGestorPersistencia(String tipo) {

        return GestorBaseDatos.getInstance();
    }

    public static GestorJson obtenerGestorReporteJson() {
        return new GestorJson();
    }

}