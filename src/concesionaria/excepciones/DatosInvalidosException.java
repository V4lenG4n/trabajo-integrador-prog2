package concesionaria.excepciones;

/**
 * Excepcion propia del sistema: avisa cuando un dato no cumple las reglas
 */
public class DatosInvalidosException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Arma la excepcion con el mensajito que ve el usuario
     *
     * @param mensaje explicacion del error
     */
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
