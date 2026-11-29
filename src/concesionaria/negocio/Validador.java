package concesionaria.negocio;

import concesionaria.excepciones.DatosInvalidosException;
import concesionaria.modelo.EstadoVehiculo;
import java.time.Year;

/**
 * Reglas de validacion de la concesionaria
 * No muestra mensajes: nomas avisa con una excepcion propia
 */
public class Validador {

    private static final int ANIO_MINIMO = 1886;
    private static final int ANIO_MAXIMO = Year.now().getValue() + 1;

    /**
     * Fijate que el texto no este vacio
     *
     * @param texto texto a revisar
     * @param nombreCampo nombre del campo para el mensaje
     * @return el texto sin espacios a los lados
     * @throws DatosInvalidosException si el texto esta vacio
     */
    public static String validarTexto(String texto, String nombreCampo)
            throws DatosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatosInvalidosException("El " + nombreCampo + " no puede estar vacio.");
        }
        // Va sin espacios de mas para no guardar basura
        return texto.trim();
    }

    /**
     * Fijate que el VIN tenga 17 caracteres alfanumericos
     *
     * @param vin VIN a revisar
     * @return el VIN en mayusculas y sin espacios
     * @throws DatosInvalidosException si el VIN no tiene el formato correcto
     */
    public static String validarVin(String vin) throws DatosInvalidosException {
        // 17 caracteres: el formato real del VIN segun ISO 3779
        String normalizado = validarTexto(vin, "VIN").toUpperCase();
        if (normalizado.length() != 17 || !normalizado.matches("[A-Z0-9]+")) {
            throw new DatosInvalidosException("El VIN debe tener 17 caracteres alfanumericos.");
        }
        return normalizado;
    }

    /**
     * Fijate que el anio tenga 4 digitos y este entre 1886 y el anio que viene
     *
     * @param anio anio a revisar
     * @return el anio validado
     * @throws DatosInvalidosException si el anio no es valido
     */
    public static Integer validarAnio(Integer anio) throws DatosInvalidosException {
        if (anio == null || anio.toString().length() != 4
                || anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new DatosInvalidosException("El anio debe estar entre "
                    + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
        }
        return anio;
    }

    /**
     * Aplica lo del enunciado: nuevo = 0 km, usado = entero positivo
     *
     * @param kilometraje kilometros a revisar
     * @param estado nuevo o usado
     * @return el kilometraje validado
     * @throws DatosInvalidosException si no cumple la regla
     */
    public static Integer validarKilometraje(Integer kilometraje, EstadoVehiculo estado)
            throws DatosInvalidosException {
        if (estado == EstadoVehiculo.NUEVO) {
            if (kilometraje == null || kilometraje.intValue() != 0) {
                throw new DatosInvalidosException("Un vehiculo nuevo debe tener 0 km.");
            }
            return kilometraje;
        }
        if (estado == EstadoVehiculo.USADO) {
            // intValue() saca el primitivo del Wrapper para comparar con cero
            if (kilometraje == null || kilometraje.intValue() <= 0) {
                throw new DatosInvalidosException("Un vehiculo usado debe tener kilometros enteros positivos.");
            }
            return kilometraje;
        }
        throw new DatosInvalidosException("Debe indicar si el vehiculo es nuevo o usado.");
    }

    /**
     * Fijate que el valor comercial sea finito y positivo
     *
     * @param valorComercial precio a revisar
     * @return el valor validado
     * @throws DatosInvalidosException si no es finito o positivo
     */
    public static Double validarValorComercial(Double valorComercial)
            throws DatosInvalidosException {
        // Con > 0 cae NaN, pero Infinity pasa: lo cortamos aparte
        if (valorComercial == null || Double.isInfinite(valorComercial)
                || !(valorComercial.doubleValue() > 0)) {
            throw new DatosInvalidosException("El valor comercial debe ser un numero positivo.");
        }
        return valorComercial;
    }
}
