package org.iesalandalus.programacion.tallermecanico.modelo.negocio.ficheros.json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;
import org.iesalandalus.programacion.tallermecanico.modelo.dominio.Cliente;
import org.iesalandalus.programacion.tallermecanico.modelo.negocio.IClientes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Clientes implements IClientes {

    private static final String FICHERO_CLIENTES = String.format("%s%s%s%s%s%s%s",
            "datos", File.separator, "ficheros", File.separator, "json", File.separator, "clientes.json");

    private static Clientes instancia;
    private final ObjectMapper mapper;

    private Clientes() {
        mapper = new ObjectMapper();
    }

    // Devuelve la única instancia de la clase
    static Clientes getInstancia() {
        if (instancia == null) {
            instancia = new Clientes();
        }
        return instancia;
    }

    @Override
    public void comenzar() {
        // Los datos se leen cuando los solicita el usuario
    }

    @Override
    public void terminar() {
        // Los datos se escriben cada vez que hay una modificación
    }

    // Lee los clientes del fichero JSON
    private List<Cliente> leer() {
        List<Cliente> clientes = new ArrayList<>();
        File fichero = new File(FICHERO_CLIENTES);
        if (fichero.exists()) {
            try {
                clientes = mapper.readValue(fichero, new TypeReference<List<Cliente>>() {});
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer el fichero " + fichero.getPath()
                        + "; el original se conserva: " + e.getMessage(), e);
            }
        }
        return clientes;
    }

    // Escribe los clientes en el fichero JSON
    private void escribir(List<Cliente> clientes) throws TallerMecanicoExcepcion {
        UtilidadesFicherosJSON.escribir(new File(FICHERO_CLIENTES),
                mapper.writerWithDefaultPrettyPrinter(), clientes, "clientes");
    }

    // Devuelve la lista de clientes del fichero JSON
    @Override
    public List<Cliente> get() {
        return leer();
    }

    // Añade un nuevo cliente al fichero JSON
    @Override
    public void insertar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede insertar un cliente nulo.");
        List<Cliente> clientes = leer();
        if (clientes.contains(cliente)) {
            throw new TallerMecanicoExcepcion("Ya existe un cliente con ese DNI.");
        }
        clientes.add(cliente);
        escribir(clientes);
    }

    // Modifica el nombre y/o teléfono de un cliente en el fichero JSON
    @Override
    public Cliente modificar(Cliente cliente, String nombre, String telefono) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede modificar un cliente nulo.");
        List<Cliente> clientes = leer();
        int indice = clientes.indexOf(cliente);
        if (indice == -1) {
            throw new TallerMecanicoExcepcion("No existe ningún cliente con ese DNI.");
        }
        Cliente clienteEncontrado = clientes.get(indice);
        if (nombre != null && !nombre.isBlank()) {
            clienteEncontrado.setNombre(nombre);
        }
        if (telefono != null && !telefono.isBlank()) {
            clienteEncontrado.setTelefono(telefono);
        }
        escribir(clientes);
        return clienteEncontrado;
    }

    // Busca un cliente en el fichero JSON
    @Override
    public Cliente buscar(Cliente cliente) {
        Objects.requireNonNull(cliente, "No se puede buscar un cliente nulo.");
        List<Cliente> clientes = leer();
        int indice = clientes.indexOf(cliente);
        return (indice == -1) ? null : clientes.get(indice);
    }

    // Borra un cliente del fichero JSON
    @Override
    public void borrar(Cliente cliente) throws TallerMecanicoExcepcion {
        Objects.requireNonNull(cliente, "No se puede borrar un cliente nulo.");
        List<Cliente> clientes = leer();
        if (!clientes.contains(cliente)) {
            throw new TallerMecanicoExcepcion("No existe ningún cliente con ese DNI.");
        }
        clientes.remove(cliente);
        escribir(clientes);
    }
}
