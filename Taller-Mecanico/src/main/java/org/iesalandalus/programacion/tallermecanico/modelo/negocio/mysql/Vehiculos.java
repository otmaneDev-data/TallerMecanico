package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Vehiculo;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IVehiculos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Vehiculos implements IVehiculos {

    private static Vehiculos instancia;
    private Connection conexion;

    private Vehiculos() {
    }

    static Vehiculos getInstancia() {
        if (instancia == null) instancia = new Vehiculos();
        return instancia;
    }

    @Override
    public void comenzar() {
        conexion = MySQL.getConexion();
    }

    @Override
    public void terminar() {
        MySQL.cerrarConexion();
        conexion = null;
    }

    @Override
    public List<Vehiculo> get() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT marca, modelo, matricula FROM vehiculos";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                vehiculos.add(new Vehiculo(resultado.getString("marca"),
                        resultado.getString("modelo"), resultado.getString("matricula")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar la lista de vehículos: " + e.getMessage(), e);
        }
        return vehiculos;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(vehiculo, "No se puede insertar un vehículo nulo.");
        String sql = "INSERT INTO vehiculos (marca, modelo, matricula) VALUES (?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, vehiculo.marca());
            sentencia.setString(2, vehiculo.modelo());
            sentencia.setString(3, vehiculo.matricula());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new TallerMecanicoExcepcion("No se pudo insertar el vehículo " + vehiculo.matricula() + ": " + e.getMessage());
        }
    }

    @Override
    public Vehiculo buscar(Vehiculo vehiculo) {
        Objects.requireNonNull(vehiculo, "No se puede buscar un vehículo nulo.");
        String sql = "SELECT marca, modelo, matricula FROM vehiculos WHERE matricula = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, vehiculo.matricula());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) return new Vehiculo(resultado.getString("marca"),
                        resultado.getString("modelo"), resultado.getString("matricula"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el vehículo " + vehiculo.matricula() + ": " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void borrar(Vehiculo vehiculo) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(vehiculo, "No se puede borrar un vehículo nulo.");
        String sqlTrabajos = "SELECT COUNT(*) FROM trabajos WHERE vehiculo = ?";
        String sqlBorrar = "DELETE FROM vehiculos WHERE matricula = ?";
        try (PreparedStatement comprobar = conexion.prepareStatement(sqlTrabajos)) {
            comprobar.setString(1, vehiculo.matricula());
            try (ResultSet resultado = comprobar.executeQuery()) {
                resultado.next();
                if (resultado.getInt(1) > 0) {
                    throw new TallerMecanicoExcepcion("No se puede borrar el vehículo " + vehiculo.matricula() + " porque tiene trabajos.");
                }
            }
            try (PreparedStatement borrar = conexion.prepareStatement(sqlBorrar)) {
                borrar.setString(1, vehiculo.matricula());
                if (borrar.executeUpdate() == 0) throw new TallerMecanicoExcepcion("No existe ningún vehículo con matrícula " + vehiculo.matricula() + ".");
            }
        } catch (SQLException e) {
            throw new TallerMecanicoExcepcion("No se pudo borrar el vehículo " + vehiculo.matricula() + ": " + e.getMessage());
        }
    }
}
