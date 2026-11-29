package concesionaria.modelo;

import java.util.Objects;

/**
 * Auto: un vehiculo con carroceria de auto
 * Es un POJO: campos privados, getters/setters y constructor con parametros
 */
public class Auto extends Vehiculo {

    private static final long serialVersionUID = 2L;

    private CarroceriaAuto carroceria;

    /**
     * Arma un auto con todos sus datos
     *
     * @param vin identificador unico del automovil
     * @param marca marca del auto
     * @param modelo modelo del auto
     * @param anio anio de fabricacion
     * @param color color del auto
     * @param kilometraje kilometros recorridos
     * @param estado nuevo o usado
     * @param valorComercial precio del auto
     * @param carroceria carroceria del auto
     */
    public Auto(String vin, String marca, String modelo, Integer anio, String color,
                Integer kilometraje, EstadoVehiculo estado, Double valorComercial,
                CarroceriaAuto carroceria) {
        super(vin, marca, modelo, anio, color, kilometraje, estado, valorComercial);
        this.carroceria = carroceria;
    }

    /** @return la carroceria del auto */
    public CarroceriaAuto getCarroceria() {
        return carroceria;
    }

    /** @param carroceria la carroceria nueva */
    public void setCarroceria(CarroceriaAuto carroceria) {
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
        Auto auto = (Auto) otro;
        return carroceria == auto.carroceria;
    }

    /** Arma el hash con el de la base y la carroceria */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), carroceria);
    }

    /** @return el auto completo en forma de texto */
    @Override
    public String toString() {
        return "Auto [" + super.toString() + ", " + getDetalle() + "]";
    }
}
