package concesionaria.modelo;

import java.util.Objects;

/**
 * Camioneta: un vehiculo con carroceria de camioneta
 * Es un POJO: campos privados, getters/setters y constructor con parametros
 */
public class Camioneta extends Vehiculo {

    private static final long serialVersionUID = 3L;

    private CarroceriaCamioneta carroceria;

    /**
     * Arma una camioneta con todos sus datos
     *
     * @param vin identificador unico de la camioneta
     * @param marca marca de la camioneta
     * @param modelo modelo de la camioneta
     * @param anio anio de fabricacion
     * @param color color de la camioneta
     * @param kilometraje kilometros recorridos
     * @param estado nuevo o usado
     * @param valorComercial precio de la camioneta
     * @param carroceria carroceria de la camioneta
     */
    public Camioneta(String vin, String marca, String modelo, Integer anio, String color,
                     Integer kilometraje, EstadoVehiculo estado, Double valorComercial,
                     CarroceriaCamioneta carroceria) {
        super(vin, marca, modelo, anio, color, kilometraje, estado, valorComercial);
        this.carroceria = carroceria;
    }

    /** @return la carroceria de la camioneta */
    public CarroceriaCamioneta getCarroceria() {
        return carroceria;
    }

    /** @param carroceria la carroceria nueva */
    public void setCarroceria(CarroceriaCamioneta carroceria) {
        this.carroceria = carroceria;
    }

    /** @return la carroceria como texto */
    @Override
    public String getDetalle() {
        return "Carroceria: " + (carroceria == null ? "sin definir" : carroceria.name());
    }

    /** Compara tambien la carroceria, ademas de lo comun */
    @Override
    public boolean equals(Object otro) {
        // Compara lo comun y ademas la carroceria
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        if (!super.equals(otro)) {
            return false;
        }
        Camioneta camioneta = (Camioneta) otro;
        return carroceria == camioneta.carroceria;
    }

    /** Arma el hash con el de la base y la carroceria */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), carroceria);
    }

    /** @return la camioneta completa en forma de texto */
    @Override
    public String toString() {
        return "Camioneta [" + super.toString() + ", " + getDetalle() + "]";
    }
}
