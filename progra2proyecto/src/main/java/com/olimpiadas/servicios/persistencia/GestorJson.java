package com.olimpiadas.servicios.persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.servicios.Estadistica;
import com.olimpiadas.servicios.EstadisticaAtleta;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestorJson {
    private static final String RUTA_REPORTES = "reportes/";

    public void generarReporte(List<Atleta> atletas, GestorBaseDatos gestorBD) {
        if (atletas.isEmpty()) {
            System.out.println("No hay atletas para generar el reporte.");
            return;
        }

        List<EstadisticaAtleta> atletasEstadisticas = new ArrayList<>();
        for (Atleta atleta : atletas) {
            Estadistica estadistica = new EstadisticaAtleta(atleta);
            atletasEstadisticas.add((EstadisticaAtleta) estadistica);
        }

        atletasEstadisticas.sort(Comparator.comparingDouble(EstadisticaAtleta::getMejorRendimiento).reversed());

        try {
            Connection connection = gestorBD.getConnection();
            if (connection == null) {
                System.err.println("No se pudo establecer la conexión para generar el reporte.");
                return;
            }

            for (EstadisticaAtleta estadisticaAtleta : atletasEstadisticas) {
                List<PagoPlanilla> pagos = cargarPagosPorAtleta(estadisticaAtleta.getAtleta().getNombre(), connection);
                estadisticaAtleta.setPagos(pagos);
            }

            // --- CORRECCIÓN Gson: Adaptador para LocalDate ---
            JsonSerializer<LocalDate> localDateSerializer = (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE));

            JsonDeserializer<LocalDate> localDateDeserializer = (json, typeOfT, context) ->
                    LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);

            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .registerTypeAdapter(LocalDate.class, localDateSerializer)
                    .registerTypeAdapter(LocalDate.class, localDateDeserializer)
                    .create();
            // --------------------------------------------------

            String jsonOutput = gson.toJson(atletasEstadisticas);

            String nombreArchivo = RUTA_REPORTES + "reporte_mejores_marcas_y_pagos.json";

            new java.io.File(RUTA_REPORTES).mkdirs();

            try (FileWriter writer = new FileWriter(nombreArchivo)) {
                writer.write(jsonOutput);
                System.out.println("Reporte JSON generado exitosamente en: " + nombreArchivo);
            }

        } catch (IOException e) {
            System.err.println("Error al escribir el archivo JSON: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al cargar pagos desde la base de datos: " + e.getMessage());
        }
    }

    private List<PagoPlanilla> cargarPagosPorAtleta(String nombreAtleta, Connection connection) throws SQLException {
        List<PagoPlanilla> pagos = new ArrayList<>();

        String sqlId = "SELECT id_atleta FROM atletas WHERE nombre_completo = ?";
        String sqlPagos = "SELECT * FROM pagos_planilla WHERE id_atleta = ? ORDER BY fecha_pago DESC";

        try (PreparedStatement psId = connection.prepareStatement(sqlId);
             PreparedStatement psPagos = connection.prepareStatement(sqlPagos)) {

            psId.setString(1, nombreAtleta);
            ResultSet rsId = psId.executeQuery();

            if (rsId.next()) {
                int idAtleta = rsId.getInt("id_atleta");

                psPagos.setInt(1, idAtleta);
                ResultSet rsPagos = psPagos.executeQuery();

                while (rsPagos.next()) {
                    pagos.add(new PagoPlanilla(
                            nombreAtleta,
                            rsPagos.getDate("fecha_pago").toLocalDate(),
                            rsPagos.getDouble("monto_base"),
                            rsPagos.getDouble("bonificacion_internacional"),
                            rsPagos.getDouble("bonificacion_mejor_marca"),
                            rsPagos.getDouble("monto_total")
                    ));
                }
            }
        }
        return pagos;
    }
}