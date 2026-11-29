package concesionaria.modelo;

/**
 * Contrato para los objetos que saben explicarse en una sola linea
 */
public interface Describible {

    /**
     * Devuelve una descripcion cortita del objeto
     *
     * @return texto que describe al objeto
     */
    String getDescripcion();
}
