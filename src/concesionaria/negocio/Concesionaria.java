package concesionaria.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import concesionaria.excepciones.DatosInvalidosException;
import concesionaria.modelo.Vehiculo;
import concesionaria.persistencia.RepositorioGenerico;

/**
 * Capa de negocio: guarda los vehiculos y valida, sin vueltas
 * No conoce la consola ni muestra mensajes: se los guarda para si
 */
public class Concesionaria {

    // Una sola lista para los tres tipos de vehiculos
    private List<Vehiculo> vehiculos;

    // El repositorio generico guarda una ArrayList de Vehiculo en stock.dat
    private RepositorioGenerico<ArrayList<Vehiculo>> repositorio;

    /** Crea la concesionaria con su lista vacia y su repositorio */
    public Concesionaria() {
        this.vehiculos = new ArrayList<Vehiculo>();
        this.repositorio = new RepositorioGenerico<ArrayList<Vehiculo>>("stock.dat");
    }

    /**
     * Valida un vehiculo y lo mete en la lista
     *
     * @param vehiculo vehiculo a registrar
     * @throws DatosInvalidosException si falta algun dato obligatorio
     */
    public void agregar(Vehiculo vehiculo) throws DatosInvalidosException {
        if (vehiculo == null) {
            throw new DatosInvalidosException("No se puede agregar un vehiculo vacio.");
        }
        validarDatos(vehiculo);
        // Dos autos pueden ser clavados, pero no pueden tener el mismo VIN
        if (existeVin(vehiculo.getVin())) {
            throw new DatosInvalidosException("Ya existe un vehiculo con ese VIN.");
        }
        vehiculos.add(vehiculo);
    }

    /**
     * Revisa lo comun usando la clase Validador
     *
     * @param vehiculo vehiculo a revisar
     * @throws DatosInvalidosException si algun dato no es correcto
     */
    private void validarDatos(Vehiculo vehiculo) throws DatosInvalidosException {
        if (vehiculo.getEstado() == null) {
            throw new DatosInvalidosException("Debe indicar si el vehiculo es nuevo o usado.");
        }
        // Se guardan los valores ya limpios, sin espacios de mas
        vehiculo.setVin(Validador.validarVin(vehiculo.getVin()));
        vehiculo.setMarca(Validador.validarTexto(vehiculo.getMarca(), "marca"));
        vehiculo.setModelo(Validador.validarTexto(vehiculo.getModelo(), "modelo"));
        vehiculo.setColor(Validador.validarTexto(vehiculo.getColor(), "color"));
        vehiculo.setAnio(Validador.validarAnio(vehiculo.getAnio()));
        vehiculo.setKilometraje(Validador.validarKilometraje(vehiculo.getKilometraje(), vehiculo.getEstado()));
        vehiculo.setValorComercial(Validador.validarValorComercial(vehiculo.getValorComercial()));
    }

    /**
     * Dice si ya hay un vehiculo con ese VIN
     *
     * @param vin VIN a buscar
     * @return true si el VIN ya existe
     */
    public boolean existeVin(String vin) {
        for (Vehiculo vehiculo : vehiculos) {
            // Se compara por VIN, no por contenido: dos autos clavados son permitidos
            if (vin.equals(vehiculo.getVin())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve todos los vehiculos cargados
     *
     * @return la lista de vehiculos
     */
    public List<Vehiculo> listar() {
        // Vista de solo lectura: nadie toca la lista interna
        return Collections.unmodifiableList(vehiculos);
    }

    /**
     * Devuelve cuantos vehiculos hay cargados
     *
     * @return cantidad de vehiculos
     */
    public int contar() {
        return vehiculos.size();
    }

    /**
     * Guarda el stock en el archivo usando el repositorio generico
     *
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardar() throws IOException {
        // Copia: la lista interna no sale de la capa de negocio
        repositorio.guardar(new ArrayList<Vehiculo>(vehiculos));
    }

    /**
     * Carga el stock guardado al arrancar
     *
     * @throws IOException si no se puede leer el archivo
     * @throws ClassNotFoundException si falta alguna clase guardada
     */
    public void cargar() throws IOException, ClassNotFoundException {
        ArrayList<Vehiculo> guardados = repositorio.leer();
        if (guardados == null) {
            return;
        }
        // Ya pasaron por validarDatos() cuando se registraron
        for (Vehiculo vehiculo : guardados) {
            vehiculos.add(vehiculo);
        }
    }
}
