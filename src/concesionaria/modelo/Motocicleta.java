package concesionaria.modelo;

import java.util.Objects;

/**
 * Motocicleta: un vehiculo con su tipo de moto
 * Es un POJO: campos privados, getters/setters y constructor con parametros
 */
public class Motocicleta extends Vehiculo {

    private static final long serialVersionUID = 4L;

    private TipoMotocicleta tipo;

    /**
     * Arma una motocicleta con todos sus datos
     *
     * @param vin identificador unico de la motocicleta
     * @param marca marca de la motocicleta
     * @param modelo modelo de la motocicleta
     * @param anio anio de fabricacion
     * @param color color de la motocicleta
     * @param kilometraje kilometros recorridos
     * @param estado nuevo o usado
     * @param valorComercial precio de la motocicleta
     * @param tipo tipo de motocicleta
     */
    public Motocicleta(String vin, String marca, String modelo, Integer anio, String color,
                       Integer kilometraje, EstadoVehiculo estado, Double valorComercial,
                       TipoMotocicleta tipo) {
        super(vin, marca, modelo, anio, color, kilometraje, estado, valorComercial);
        this.tipo = tipo;
    }

    /** @return el tipo de moto */
    public TipoMotocicleta getTipo() {
        return tipo;
    }

    /** @param tipo el tipo de moto nuevo */
    public void setTipo(TipoMotocicleta tipo) {
        this.tipo = tipo;
    }

    /** @return el tipo de moto como texto */
    @Override
    public String getDetalle() {
        return "Tipo: " + (tipo == null ? "sin definir" : tipo.name());
    }

    /** Compara tambien el tipo de moto, ademas de lo comun */
    @Override
    public boolean equals(Object otro) {
        // Compara lo comun y ademas el tipo de moto
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        if (!super.equals(otro)) {
            return false;
        }
        Motocicleta moto = (Motocicleta) otro;
        return tipo == moto.tipo;
    }

    /** Arma el hash con el de la base y el tipo de moto */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), tipo);
    }

    /** @return la moto completa en forma de texto */
    @Override
    public String toString() {
        return "Motocicleta [" + super.toString() + ", " + getDetalle() + "]";
    }
}
