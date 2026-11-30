package concesionaria.presentacion;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import concesionaria.excepciones.DatosInvalidosException;
import concesionaria.modelo.Auto;
import concesionaria.modelo.Camioneta;
import concesionaria.modelo.CarroceriaAuto;
import concesionaria.modelo.CarroceriaCamioneta;
import concesionaria.modelo.Describible;
import concesionaria.modelo.EstadoVehiculo;
import concesionaria.modelo.Motocicleta;
import concesionaria.modelo.TipoMotocicleta;
import concesionaria.modelo.Vehiculo;
import concesionaria.negocio.Concesionaria;
import concesionaria.negocio.Validador;

/**
 * Capa de diseno: menu de consola, entrada de datos y mensajes
 * No mete reglas de negocio: se las pide a Concesionaria y Validador
 */
public class Consola {

    private Scanner lector;
    private Concesionaria concesionaria;

    /** Prepara el lector de teclado y la capa de negocio */
    public Consola() {
        this.lector = new Scanner(System.in);
        this.concesionaria = new Concesionaria();
    }

    /** Carga el stock guardado y muestra el menu hasta que el usuario dice de salir */
    public void iniciar() {
        cargarStock();
        int opcion;
        // El menu se repite hasta que el usuario dice de salir (opcion 3)
        do {
            mostrarMenu();
            opcion = leerOpcion();
            if (opcion == 1) {
                darDeAlta();
            } else if (opcion == 2) {
                listar();
            } else if (opcion == 3) {
                imprimirMensaje("Hasta luego.");
            } else {
                imprimirMensaje("Opcion no valida. Elija 1, 2 o 3.");
            }
        } while (opcion != 3);
    }

    /** Trae el stock del archivo; si no hay archivo, arranca vacio */
    private void cargarStock() {
        try {
            concesionaria.cargar();
        } catch (IOException | ClassNotFoundException e) {
            imprimirMensaje("No se pudo cargar el stock guardado.");
        }
    }

    /** Escribe el stock al archivo despues de cada alta */
    private void guardarStock() {
        try {
            concesionaria.guardar();
        } catch (IOException e) {
            imprimirMensaje("No se pudo guardar el stock.");
        }
    }

    /** Escribe las opciones del menu */
    private void mostrarMenu() {
        System.out.println();
        System.out.println("=== CONCESIONARIA MULTIMARCAS ===");
        System.out.println("1. Agregar vehiculo");
        System.out.println("2. Listar vehiculos");
        System.out.println("3. Salir");
    }

    /** Lee la opcion del menu; si no es numero, vuelve a pedirla */
    private int leerOpcion() {
        // pedirEntero ya controla que sea numero
        return pedirEntero("opcion");
    }

    /**
     * Pide los datos, arma el vehiculo que toca y lo registra
     * Atrapa la excepcion propia y muestra un mensaje bien claro
     */
    private void darDeAlta() {
        try {
            int tipo = pedirTipo();
            String vin = pedirVin();
            String marca = pedirTexto("marca");
            String modelo = pedirTexto("modelo");
            Integer anio = pedirAnio();
            String color = pedirTexto("color");
            Double valorComercial = pedirValorComercial();
            EstadoVehiculo estado = pedirEstado();
            // Si es nuevo va con 0 km de una; si es usado, se pide
            Integer kilometraje;
            if (estado == EstadoVehiculo.NUEVO) {
                kilometraje = 0;
                System.out.println("Kilometraje: 0 (vehiculo nuevo).");
            } else {
                kilometraje = pedirKilometraje();
            }

            Vehiculo vehiculo;
            if (tipo == 1) {
                vehiculo = new Auto(vin, marca, modelo, anio, color, kilometraje,
                        estado, valorComercial, pedirCarroceriaAuto());
            } else if (tipo == 2) {
                vehiculo = new Camioneta(vin, marca, modelo, anio, color, kilometraje,
                        estado, valorComercial, pedirCarroceriaCamioneta());
            } else {
                vehiculo = new Motocicleta(vin, marca, modelo, anio, color, kilometraje,
                        estado, valorComercial, pedirTipoMotocicleta());
            }

            concesionaria.agregar(vehiculo);
            guardarStock();
            imprimirMensaje("Vehiculo agregado correctamente.");
        } catch (DatosInvalidosException e) {
            imprimirMensaje("Error: " + e.getMessage());
        }
    }

    /** Muestra todos los vehiculos cargados */
    private void listar() {
        List<Vehiculo> vehiculos = concesionaria.listar();
        if (vehiculos.isEmpty()) {
            imprimirMensaje("No hay vehiculos cargados.");
            return;
        }
        System.out.println("Vehiculos cargados: " + concesionaria.contar());
        int numero = 1;
        for (Describible describible : vehiculos) {
            // Polimorfismo: cada objeto se describe solito
            System.out.println("Vehiculo " + numero + ": " + describible.getDescripcion());
            numero++;
        }
    }

    /**
     * Pide un texto y no lo deja vacio
     *
     * @param nombreCampo nombre del dato que se pide
     * @return texto escrito por el usuario
     */
    private String pedirTexto(String nombreCampo) {
        while (true) {
            System.out.print("Ingrese " + nombreCampo + ": ");
            String texto = lector.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            imprimirMensaje("El " + nombreCampo + " no puede estar vacio.");
        }
    }

    /**
     * Pide un entero usando el Wrapper Integer
     * Si el usuario escribe letras, atrapa NumberFormatException y vuelve a pedir
     *
     * @param nombreCampo nombre del dato que se pide
     * @return el numero escrito por el usuario
     */
    private Integer pedirEntero(String nombreCampo) {
        while (true) {
            System.out.print("Ingrese " + nombreCampo + ": ");
            String texto = lector.nextLine().trim();
            try {
                // Wrapper: de texto a Integer. Despues lo pasamos a int para comparar
                return Integer.valueOf(texto);
            } catch (NumberFormatException e) {
                imprimirMensaje("Debe ingresar un numero entero.");
            }
        }
    }

    /**
     * Pide un numero decimal usando el Wrapper Double
     * Si el usuario escribe letras, atrapa NumberFormatException y vuelve a pedir
     *
     * @param nombreCampo nombre del dato que se pide
     * @return el numero escrito por el usuario
     */
    private Double pedirDouble(String nombreCampo) {
        while (true) {
            System.out.print("Ingrese " + nombreCampo + ": ");
            String texto = lector.nextLine().trim();
            try {
                return Double.valueOf(texto);
            } catch (NumberFormatException e) {
                imprimirMensaje("Debe ingresar un numero decimal.");
            }
        }
    }

    /**
     * Pide el precio y vuelve a preguntar hasta que pase la regla de negocio
     *
     * @return el valor comercial validado
     */
    private Double pedirValorComercial() {
        while (true) {
            Double valor = pedirDouble("valor comercial");
            try {
                return Validador.validarValorComercial(valor);
            } catch (DatosInvalidosException e) {
                imprimirMensaje(e.getMessage());
            }
        }
    }

    /**
     * Pide el VIN: 17 caracteres alfanumericos, que no este repetido
     *
     * @return el VIN validado, en mayusculas
     */
    private String pedirVin() {
        while (true) {
            try {
                String vin = Validador.validarVin(pedirTexto("VIN (17 caracteres)"));
                if (!concesionaria.existeVin(vin)) {
                    return vin;
                }
                imprimirMensaje("Ya existe un vehiculo con ese VIN.");
            } catch (DatosInvalidosException e) {
                imprimirMensaje(e.getMessage());
            }
        }
    }

    /**
     * Pide el anio y vuelve a preguntar hasta que pase la regla de negocio
     *
     * @return el anio validado
     */
    private Integer pedirAnio() {
        while (true) {
            Integer anio = pedirEntero("anio");
            try {
                return Validador.validarAnio(anio);
            } catch (DatosInvalidosException e) {
                imprimirMensaje(e.getMessage());
            }
        }
    }

    /**
     * Pide el kilometraje de un usado: entero mayor que cero
     *
     * @return el kilometraje escrito por el usuario
     */
    private Integer pedirKilometraje() {
        while (true) {
            Integer kilometraje = pedirEntero("kilometraje");
            if (kilometraje > 0) {
                return kilometraje;
            }
            imprimirMensaje("El kilometraje debe ser un numero entero positivo.");
        }
    }

    /** @return el tipo de vehiculo elegido (1, 2 o 3) */
    private int pedirTipo() {
        while (true) {
            System.out.println("Tipo de vehiculo: 1. AUTO  2. CAMIONETA  3. MOTOCICLETA");
            Integer opcion = pedirEntero("tipo de vehiculo");
            if (opcion == 1 || opcion == 2 || opcion == 3) {
                return opcion;
            }
            imprimirMensaje("Tipo de vehiculo no valido. Elija 1, 2 o 3.");
        }
    }

    /** @return el estado elegido */
    private EstadoVehiculo pedirEstado() {
        while (true) {
            System.out.println("Estado: 1. NUEVO  2. USADO");
            Integer opcion = pedirEntero("estado");
            if (opcion == 1) {
                return EstadoVehiculo.NUEVO;
            }
            if (opcion == 2) {
                return EstadoVehiculo.USADO;
            }
            imprimirMensaje("Estado no valido. Elija 1 o 2.");
        }
    }

    /** @return la carroceria elegida para un automovil */
    private CarroceriaAuto pedirCarroceriaAuto() {
        while (true) {
            System.out.println("Carroceria de auto: 1. SEDAN  2. HATCHBACK  3. COUPE");
            Integer opcion = pedirEntero("carroceria");
            if (opcion == 1) {
                return CarroceriaAuto.SEDAN;
            }
            if (opcion == 2) {
                return CarroceriaAuto.HATCHBACK;
            }
            if (opcion == 3) {
                return CarroceriaAuto.COUPE;
            }
            imprimirMensaje("Carroceria de auto no valida. Elija 1, 2 o 3.");
        }
    }

    /** @return la carroceria elegida para una camioneta */
    private CarroceriaCamioneta pedirCarroceriaCamioneta() {
        while (true) {
            System.out.println("Carroceria de camioneta: 1. SUV  2. PICKUP  3. FURGONETA");
            Integer opcion = pedirEntero("carroceria");
            if (opcion == 1) {
                return CarroceriaCamioneta.SUV;
            }
            if (opcion == 2) {
                return CarroceriaCamioneta.PICKUP;
            }
            if (opcion == 3) {
                return CarroceriaCamioneta.FURGONETA;
            }
            imprimirMensaje("Carroceria de camioneta no valida. Elija 1, 2 o 3.");
        }
    }

    /** @return el tipo elegido para una motocicleta */
    private TipoMotocicleta pedirTipoMotocicleta() {
        while (true) {
            System.out.println("Tipo de moto: 1. URBANA  2. DEPORTIVA  3. TOURING");
            Integer opcion = pedirEntero("tipo de moto");
            if (opcion == 1) {
                return TipoMotocicleta.URBANA;
            }
            if (opcion == 2) {
                return TipoMotocicleta.DEPORTIVA;
            }
            if (opcion == 3) {
                return TipoMotocicleta.TOURING;
            }
            imprimirMensaje("Tipo de moto no valido. Elija 1, 2 o 3.");
        }
    }

    /** Escribe el mensaje con el simbolito de aviso adelante */
    private void imprimirMensaje(String mensaje) {
        System.out.println(">> " + mensaje);
    }
}
