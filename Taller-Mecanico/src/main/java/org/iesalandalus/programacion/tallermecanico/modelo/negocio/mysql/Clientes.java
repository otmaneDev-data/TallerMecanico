package org.iesalandalus.programacion.tallermecanico.modelo.negocio.mysql;

import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Cliente;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IClientes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Clientes implements IClientes {

    private static Clientes instancia;
    private Connection conexion;

    private Clientes() {
    }

    static Clientes getInstancia() {
        if (instancia == null) instancia = new Clientes();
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
    public List<Cliente> get() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT nombre, dni, telefono FROM clientes";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(new Cliente(resultado.getString("nombre"),
                        resultado.getString("dni"), resultado.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar la lista de clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede insertar un cliente nulo.");
        String sql = "INSERT INTO clientes (nombre, dni, telefono) VALUES (?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getDni());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new TallerMecanicoExcepcion("No se pudo insertar el cliente " + cliente.getDni() + ": " + e.getMessage());
        }
    }

    @Override
    public Cliente modificar(Cliente cliente, String nombre, String telefono)
            throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede modificar un cliente nulo.");
        Cliente encontrado = buscar(cliente);
        if (encontrado == null) throw new TallerMecanicoExcepcion("No existe ningún cliente con DNI " + cliente.getDni() + ".");
        if (nombre != null && !nombre.isBlank()) encontrado.setNombre(nombre);
        if (telefono != null && !telefono.isBlank()) encontrado.setTelefono(telefono);

        String sql = "UPDATE clientes SET nombre = ?, telefono = ? WHERE dni = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, encontrado.getNombre());
            sentencia.setString(2, encontrado.getTelefono());
            sentencia.setString(3, encontrado.getDni());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new TallerMecanicoExcepcion("No se pudo modificar el cliente " + cliente.getDni() + ": " + e.getMessage());
        }
        return encontrado;
    }

    @Override
    public Cliente buscar(Cliente cliente) {
        Objects.requireNonNull(cliente, "No se puede buscar un cliente nulo.");
        String sql = "SELECT nombre, dni, telefono FROM clientes WHERE dni = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getDni());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) return new Cliente(resultado.getString("nombre"),
                        resultado.getString("dni"), resultado.getString("telefono"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el cliente " + cliente.getDni() + ": " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void borrar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede borrar un cliente nulo.");
        String sqlTrabajos = "SELECT COUNT(*) FROM trabajos WHERE cliente = ?";
        String sqlBorrar = "DELETE FROM clientes WHERE dni = ?";
        try (PreparedStatement comprobar = conexion.prepareStatement(sqlTrabajos)) {
            comprobar.setString(1, cliente.getDni());
            try (ResultSet resultado = comprobar.executeQuery()) {
                resultado.next();
                if (resultado.getInt(1) > 0) {
                    throw new TallerMecanicoExcepcion("No se puede borrar el cliente " + cliente.getDni() + " porque tiene trabajos.");
                }
            }
            try (PreparedStatement borrar = conexion.prepareStatement(sqlBorrar)) {
                borrar.setString(1, cliente.getDni());
                if (borrar.executeUpdate() == 0) throw new TallerMecanicoExcepcion("No existe ningún cliente con DNI " + cliente.getDni() + ".");
            }
        } catch (SQLException e) {
            throw new TallerMecanicoExcepcion("No se pudo borrar el cliente " + cliente.getDni() + ": " + e.getMessage());
        }
    }
}
