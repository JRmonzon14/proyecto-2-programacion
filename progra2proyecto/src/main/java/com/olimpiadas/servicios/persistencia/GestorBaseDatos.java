package com.olimpiadas.servicios.persistencia;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.PagoPlanilla;
import com.olimpiadas.modelos.SesionEntrenamiento;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorBaseDatos implements PersistenciaDatos {
    private static GestorBaseDatos instance;
    private Connection connection;

    private static final String URL = "jdbc:mariadb://localhost:3306/olimpiadas";
    private static final String USER = "roque_con_Q";
    private static final String PASSWORD = "roque";

    private GestorBaseDatos() {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexión a MariaDB exitosa: olimpiadas");
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
            this.connection = null;
        }
    }

    public static GestorBaseDatos getInstance() {
        if (instance == null) {
            instance = new GestorBaseDatos();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    @Override
    public void guardarAtletas(List<Atleta> atletas) {
        if (connection == null) {
            System.err.println("No se puede guardar, la conexión a la base de datos no está disponible.");
            return;
        }

        try {
            connection.setAutoCommit(false);

            String checkIfExistsSql = "SELECT id_atleta FROM atletas WHERE nombre_completo = ?";
            String insertAtletaSql = "INSERT INTO atletas (nombre_completo, edad, disciplina, departamento, nacionalidad, fecha_ingreso) VALUES (?, ?, ?, ?, ?, ?)";
            String updateAtletaSql = "UPDATE atletas SET edad = ?, disciplina = ?, departamento = ?, nacionalidad = ?, fecha_ingreso = ? WHERE nombre_completo = ?";
            String insertSesionSql = "INSERT INTO entrenamientos (id_atleta, fecha, tipo_entrenamiento, valor_rendimiento, ubicacion, pais_extranjero) VALUES (?, ?, ?, ?, ?, ?)";
            String deleteSesionesSql = "DELETE FROM entrenamientos WHERE id_atleta = ?";

            for (Atleta atleta : atletas) {
                int idAtleta;

                try (PreparedStatement checkStmt = connection.prepareStatement(checkIfExistsSql)) {
                    checkStmt.setString(1, atleta.getNombre());
                    ResultSet rs = checkStmt.executeQuery();

                    if (rs.next()) {
                        idAtleta = rs.getInt("id_atleta");
                        try (PreparedStatement updateStmt = connection.prepareStatement(updateAtletaSql)) {
                            updateStmt.setInt(1, atleta.getEdad());
                            updateStmt.setString(2, atleta.getDisciplina());
                            updateStmt.setString(3, atleta.getDepartamento());
                            updateStmt.setString(4, atleta.getNacionalidad());
                            updateStmt.setDate(5, Date.valueOf(atleta.getFechaIngreso()));
                            updateStmt.setString(6, atleta.getNombre());
                            updateStmt.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement insertStmt = connection.prepareStatement(insertAtletaSql, Statement.RETURN_GENERATED_KEYS)) {
                            insertStmt.setString(1, atleta.getNombre());
                            insertStmt.setInt(2, atleta.getEdad());
                            insertStmt.setString(3, atleta.getDisciplina());
                            insertStmt.setString(4, atleta.getDepartamento());
                            insertStmt.setString(5, atleta.getNacionalidad());
                            insertStmt.setDate(6, Date.valueOf(atleta.getFechaIngreso()));
                            insertStmt.executeUpdate();

                            ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                            if (generatedKeys.next()) {
                                idAtleta = generatedKeys.getInt(1);
                            } else {
                                throw new SQLException("Fallo al obtener el ID del atleta, no se generó ninguna clave.");
                            }
                        }
                    }
                }

                try (PreparedStatement deleteSesionesStmt = connection.prepareStatement(deleteSesionesSql)) {
                    deleteSesionesStmt.setInt(1, idAtleta);
                    deleteSesionesStmt.executeUpdate();
                }

                try (PreparedStatement insertSesionStmt = connection.prepareStatement(insertSesionSql)) {
                    for (SesionEntrenamiento sesion : atleta.getHistorial()) {
                        insertSesionStmt.setInt(1, idAtleta);
                        insertSesionStmt.setDate(2, Date.valueOf(sesion.getFecha()));
                        insertSesionStmt.setString(3, sesion.getTipoEntrenamiento());
                        insertSesionStmt.setDouble(4, sesion.getRendimiento());
                        insertSesionStmt.setString(5, sesion.getUbicacion());
                        insertSesionStmt.setString(6, sesion.getPaisExtranjero());
                        insertSesionStmt.addBatch();
                    }
                    insertSesionStmt.executeBatch();
                }
            }

            connection.commit();
            System.out.println("Atletas y sus sesiones guardados en MariaDB con éxito.");
        } catch (SQLException e) {
            try {
                connection.rollback();
                System.err.println("Transacción revertida debido a un error: " + e.getMessage());
            } catch (SQLException rollbackException) {
                System.err.println("Error al revertir la transacción: " + rollbackException.getMessage());
            }
            System.err.println("Error al guardar atletas en la base de datos: " + e.getMessage());
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error al restaurar autocommit: " + e.getMessage());
            }
        }
    }

    public void guardarTodosLosPagos(List<PagoPlanilla> pagos) {
        if (connection == null) {
            System.err.println("No se puede guardar, la conexión a la base de datos no está disponible.");
            return;
        }

        String sqlId = "SELECT id_atleta FROM atletas WHERE nombre_completo = ?";
        String sqlInsert = "INSERT INTO pagos_planilla (id_atleta, fecha_pago, monto_base, bonificacion_internacional, bonificacion_mejor_marca, monto_total) VALUES (?, ?, ?, ?, ?, ?)";
        int pagosGuardados = 0;

        try {
            connection.setAutoCommit(false);

            try (PreparedStatement psId = connection.prepareStatement(sqlId);
                 PreparedStatement psInsert = connection.prepareStatement(sqlInsert)) {

                for (PagoPlanilla pago : pagos) {
                    psId.setString(1, pago.getNombreAtleta());
                    ResultSet rs = psId.executeQuery();

                    if (rs.next()) {
                        int idAtleta = rs.getInt("id_atleta");

                        psInsert.setInt(1, idAtleta);
                        psInsert.setDate(2, Date.valueOf(pago.getFechaPago()));
                        psInsert.setDouble(3, pago.getMontoBase());
                        psInsert.setDouble(4, pago.getBonificacionInternacional());
                        psInsert.setDouble(5, pago.getBonificacionMejorMarca());
                        psInsert.setDouble(6, pago.getMontoTotal());
                        psInsert.addBatch();
                        pagosGuardados++;
                    } else {
                        System.err.println("Advertencia: Atleta " + pago.getNombreAtleta() + " no encontrado para guardar el pago.");
                    }
                }

                psInsert.executeBatch();
            }

            connection.commit();
            System.out.println(pagosGuardados + " pagos de planilla guardados con éxito.");

        } catch (SQLException e) {
            try {
                connection.rollback();
                System.err.println("Transacción de pagos revertida: " + e.getMessage());
            } catch (SQLException rollbackException) {
                System.err.println("Error al revertir la transacción de pagos: " + rollbackException.getMessage());
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error al restaurar autocommit: " + e.getMessage());
            }
        }
    }

    @Override
    public List<Atleta> cargarAtletas() {
        List<Atleta> atletas = new ArrayList<>();
        if (connection == null) return atletas;

        String sql = "SELECT * FROM atletas";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nombre = rs.getString("nombre_completo");
                int edad = rs.getInt("edad");
                String disciplina = rs.getString("disciplina");
                String departamento = rs.getString("departamento");
                String nacionalidad = rs.getString("nacionalidad");
                LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();

                Atleta atleta = new Atleta(nombre, edad, disciplina, departamento, nacionalidad, fechaIngreso);
                atleta.getHistorial().addAll(cargarSesionesPorAtleta(rs.getInt("id_atleta")));
                atletas.add(atleta);
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar atletas desde MariaDB: " + e.getMessage());
        }
        return atletas;
    }

    private List<SesionEntrenamiento> cargarSesionesPorAtleta(int idAtleta) throws SQLException {
        List<SesionEntrenamiento> sesiones = new ArrayList<>();
        String sql = "SELECT * FROM entrenamientos WHERE id_atleta = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idAtleta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate fecha = rs.getDate("fecha").toLocalDate();
                    String tipo = rs.getString("tipo_entrenamiento");
                    double rendimiento = rs.getDouble("valor_rendimiento");
                    String ubicacion = rs.getString("ubicacion");
                    String pais = rs.getString("pais_extranjero");

                    sesiones.add(new SesionEntrenamiento(fecha, tipo, rendimiento, ubicacion, pais));
                }
            }
        }
        return sesiones;
    }

    @Override
    public void exportarReporte(List<Atleta> atletas, String nombreArchivo) {
        System.out.println("Exportación de reportes a BD no aplica. Use GestorJson para JSON/CSV.");
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Conexión a MariaDB cerrada.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
}