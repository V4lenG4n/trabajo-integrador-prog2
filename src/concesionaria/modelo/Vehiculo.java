package concesionaria.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clase base abstracta con lo que tienen todos los vehiculos
 * Es un JavaBean: constructor vacio publico, getters/setters y Serializable
 */
public abstract class Vehiculo implements Describible, Serializable {

    private static final long serialVersionUID = 1L;

    // El VIN es la huella de cada vehiculo: dos autos clavados pueden tener distinto VIN
    private String vin;
    private String marca;
    private String modelo;
    private Integer anio;
    private String color;
    private Integer kilometraje;
    private EstadoVehiculo estado;
    private Double valorComercial;

    /** Constructor vacio que pide el patron JavaBean */
    public Vehiculo() {
    }

    /**
     * Constructor con lo que comparten todos los vehiculos
     *
     * @param vin identificador unico del vehiculo
     * @param marca marca del vehiculo
     * @param modelo modelo del vehiculo
     * @param anio anio de fabricacion
     * @param color color del vehiculo
     * @param kilometraje kilometros recorridos
     * @param estado nuevo o usado
     * @param valorComercial precio del vehiculo
     */
    public Vehiculo(String vin, String marca, String modelo, Integer anio, String color,
                    Integer kilometraje, EstadoVehiculo estado, Double valorComercial) {
        this.vin = vin;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.kilometraje = kilometraje;
        this.estado = estado;
        this.valorComercial = valorComercial;
    }

    /** @return el VIN del vehiculo */
    public String getVin() {
        return vin;
    }

    /** @param vin el VIN nuevo */
    public void setVin(String vin) {
        this.vin = vin;
    }

    /** @return la marca */
    public String getMarca() {
        return marca;
    }

    /** @param marca la marca nueva */
    public void setMarca(String marca) {
        this.marca = marca;
    }

    /** @return el modelo */
    public String getModelo() {
        return modelo;
    }

    /** @param modelo el modelo nuevo */
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    /** @return el anio de fabricacion */
    public Integer getAnio() {
        return anio;
    }

    /** @param anio el anio nuevo */
    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    /** @return el color */
    public String getColor() {
        return color;
    }

    /** @param color el nuevo color */
    public void setColor(String color) {
        this.color = color;
    }

    /** @return los kilometros recorridos */
    public Integer getKilometraje() {
        return kilometraje;
    }

    /** @param kilometraje los kilometros nuevos */
    public void setKilometraje(Integer kilometraje) {
        this.kilometraje = kilometraje;
    }

    /** @return el estado: nuevo o usado */
    public EstadoVehiculo getEstado() {
        return estado;
    }

    /** @param estado el estado nuevo */
    public void setEstado(EstadoVehiculo estado) {
        this.estado = estado;
    }

    /** @return el precio del vehiculo */
    public Double getValorComercial() {
        return valorComercial;
    }

    /** @param valorComercial el precio nuevo */
    public void setValorComercial(Double valorComercial) {
        this.valorComercial = valorComercial;
    }

    /**
     * Cada subclase dice que carroceria o que moto tiene
     *
     * @return la carroceria o el tipo de moto
     */
    public abstract String getDetalle();

    /**
     * Implementacion de la interfaz Describible
     * Las subclases heredan este metodo; al llamar a toString entra
     * la version que sobreescribio cada una
     *
     * @return la descripcion completa del vehiculo
     */
    @Override
    public String getDescripcion() {
        return toString();
    }

    /**
     * Compara el VIN y lo comun. El VIN hace que dos vehiculos
     * con los mismos datos sean distintos. Usamos getClass() para que un
     * auto nunca se iguale con una camioneta, aunque tengan los mismos datos
     */
    @Override
    public boolean equals(Object otro) {
        // Compara contenido; getClass evita igualar tipos distintos
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        Vehiculo vehiculo = (Vehiculo) otro;
        return Objects.equals(vin, vehiculo.vin)
                && Objects.equals(marca, vehiculo.marca)
                && Objects.equals(modelo, vehiculo.modelo)
                && Objects.equals(anio, vehiculo.anio)
                && Objects.equals(color, vehiculo.color)
                && Objects.equals(kilometraje, vehiculo.kilometraje)
                && estado == vehiculo.estado
                && Objects.equals(valorComercial, vehiculo.valorComercial);
    }

    /** Arma el hash con los mismos campos de equals */
    @Override
    public int hashCode() {
        return Objects.hash(vin, marca, modelo, anio, color, kilometraje, estado, valorComercial);
    }

    /** @return los datos comunes en forma de texto */
    @Override
    public String toString() {
        return "vin=" + vin + ", marca=" + marca + ", modelo=" + modelo + ", anio=" + anio
                + ", color=" + color + ", estado=" + estado
                + ", kilometraje=" + kilometraje + ", valorComercial=" + valorComercial;
    }
}
