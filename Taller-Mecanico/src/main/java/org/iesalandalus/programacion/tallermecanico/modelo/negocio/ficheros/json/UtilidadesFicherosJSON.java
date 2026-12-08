package org.iesalandalus.programacion.tallermecanico.modelo.negocio.ficheros.json;

import com.fasterxml.jackson.databind.ObjectWriter;
import org.iesalandalus.programacion.tallermecanico.modelo.TallerMecanicoExcepcion;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/** Operaciones de escritura que conservan una copia recuperable del JSON. */
final class UtilidadesFicherosJSON {

    private UtilidadesFicherosJSON() {
    }

    static void escribir(File fichero, ObjectWriter escritor, Object datos, String entidad)
            throws TallerMecanicoExcepcion {
        File carpeta = fichero.getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new TallerMecanicoExcepcion("No se pudo crear la carpeta de " + entidad + ".");
        }

        File copia = new File(fichero.getPath() + ".bak");
        boolean copiaCompleta = false;
        try {
            if (fichero.exists()) {
                copiar(fichero, copia);
                copiaCompleta = true;
            }
            escritor.writeValue(fichero, datos);
            if (copiaCompleta) copia.delete();
        } catch (IOException e) {
            if (copiaCompleta) {
                try {
                    copiar(copia, fichero);
                } catch (IOException errorRestauracion) {
                    throw new TallerMecanicoExcepcion("Falló la escritura del fichero de " + entidad
                            + " y no se pudo restaurar. Conserva la copia " + copia.getPath()
                            + ". Error: " + errorRestauracion.getMessage());
                }
            }
            throw new TallerMecanicoExcepcion("No se pudo escribir el fichero de " + entidad
                    + (copia.exists() ? "; se restauró el original y se conserva " + copia.getPath() : "")
                    + ": " + e.getMessage());
        }
    }

    private static void copiar(File origen, File destino) throws IOException {
        try (FileInputStream entrada = new FileInputStream(origen);
             FileOutputStream salida = new FileOutputStream(destino)) {
            byte[] bloque = new byte[4096];
            int bytesLeidos;
            while ((bytesLeidos = entrada.read(bloque)) != -1) {
                salida.write(bloque, 0, bytesLeidos);
            }
        }
    }
}
