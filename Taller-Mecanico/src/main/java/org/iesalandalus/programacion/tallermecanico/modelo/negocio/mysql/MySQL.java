package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQL {

    // Completa estos datos con los que facilite el profesor para AWS.
    private static final String HOST = "CAMBIAR_ENDPOINT_AWS";
    private static final String PUERTO = "3306";
    private static final String ESQUEMA = "tallerMecanico";
    private static final String USUARIO = "CAMBIAR_USUARIO";
    private static final String CONTRASENA = "CAMBIAR_CONTRASENA";
    private static Connection conexion;

    private MySQL() {
    }

    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                if (HOST.startsWith("CAMBIAR_") || USUARIO.startsWith("CAMBIAR_")
                        || CONTRASENA.startsWith("CAMBIAR_")) {
                    throw new IllegalStateException(
                            "Configura el endpoint, usuario y contraseña AWS en la clase MySQL.");
                }
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + ESQUEMA;
                conexion = DriverManager.getConnection(url, USUARIO, CONTRASENA);
                System.out.println("Conexión a MySQL realizada correctamente.");
            }
            return conexion;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el driver JDBC de MySQL: " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "No se pudo conectar con la base de datos " + ESQUEMA + ": " + e.getMessage(), e);
        }
    }

    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                conexion = null;
                System.out.println("Conexión a MySQL cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexión MySQL: " + e.getMessage());
        }
    }
}
