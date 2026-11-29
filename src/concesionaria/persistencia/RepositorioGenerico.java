package concesionaria.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Repositorio generico para guardar y leer objetos serializables
 * El tipo T se pone al usarlo: aca se usa con una ArrayList de Vehiculo
 * Es generico propio, no uno de los que vienen en el JDK
 *
 * @param <T> tipo de objeto que se guarda en el archivo
 */
public class RepositorioGenerico<T extends Serializable> {

    private final String rutaArchivo;

    /**
     * Arma el repositorio con el archivo donde va a escribir
     *
     * @param rutaArchivo ruta del archivo de datos
     */
    public RepositorioGenerico(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /**
     * Escribe el objeto al archivo, reemplazando lo que habia antes
     *
     * @param objeto objeto a guardar
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardar(T objeto) throws IOException {
        // try-with-resources: el archivo se cierra solo, incluso si algo falla
        try (ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(rutaArchivo))) {
            salida.writeObject(objeto);
        }
    }

    /**
     * Lee el objeto del archivo
     *
     * @return el objeto guardado, o null si todavia no existe el archivo
     * @throws IOException si no se puede leer el archivo
     * @throws ClassNotFoundException si no se encuentra la clase guardada
     */
    @SuppressWarnings("unchecked")
    public T leer() throws IOException, ClassNotFoundException {
        File archivo = new File(rutaArchivo);
        // Primer arranque: no hay archivo, devolvemos null y seguimos
        if (!archivo.exists()) {
            return null;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(archivo))) {
            // El compilador avisa; el repositorio solo se usa con el tipo correcto
            return (T) entrada.readObject();
        }
    }
}
