# Diagrama de clases UML

Este diagrama representa el codigo real del proyecto. Esta escrito en Mermaid, asi que se ve directamente en GitHub sin herramientas extra.

```mermaid
classDiagram
    direction LR

    class Main {
        +main(String[] args) void
    }

    class Consola {
        -lector: Scanner
        -concesionaria: Concesionaria
        +iniciar() void
        -cargarStock() void
        -guardarStock() void
        -mostrarMenu() void
        -leerOpcion() int
        -darDeAlta() void
        -listar() void
        -pedirTexto(String) String
        -pedirEntero(String) Integer
        -pedirDouble(String) Double
        -pedirValorComercial() Double
        -pedirVin() String
        -pedirAnio() Integer
        -pedirKilometraje() Integer
        -pedirTipo() int
        -pedirEstado() EstadoVehiculo
        -pedirCarroceriaAuto() CarroceriaAuto
        -pedirCarroceriaCamioneta() CarroceriaCamioneta
        -pedirTipoMotocicleta() TipoMotocicleta
        -imprimirMensaje(String) void
    }

    class Concesionaria {
        -vehiculos: List~Vehiculo~
        -repositorio: RepositorioGenerico
        +agregar(Vehiculo) void
        -validarDatos(Vehiculo) void
        +existeVin(String) boolean
        +listar() List~Vehiculo~
        +contar() int
        +guardar() void
        +cargar() void
    }

    class Validador {
        -ANIO_MINIMO: int
        -ANIO_MAXIMO: int
        +validarTexto(String, String) String
        +validarVin(String) String
        +validarAnio(Integer) Integer
        +validarKilometraje(Integer, EstadoVehiculo) Integer
        +validarValorComercial(Double) Double
    }

    class RepositorioGenerico~T~ {
        -rutaArchivo: String
        +RepositorioGenerico(String rutaArchivo)
        +guardar(T objeto) void
        +leer() T
    }

    class Describible {
        <<interface>>
        +getDescripcion() String
    }

    class Vehiculo {
        <<abstract>>
        -serialVersionUID: long
        -vin: String
        -marca: String
        -modelo: String
        -anio: Integer
        -color: String
        -kilometraje: Integer
        -estado: EstadoVehiculo
        -valorComercial: Double
        +Vehiculo()
        +getDetalle() String
        +getDescripcion() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    class Auto {
        -serialVersionUID: long
        -carroceria: CarroceriaAuto
        +Auto(String, String, String, Integer, String, Integer, EstadoVehiculo, Double, CarroceriaAuto)
        +getDetalle() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    class Camioneta {
        -serialVersionUID: long
        -carroceria: CarroceriaCamioneta
        +Camioneta(String, String, String, Integer, String, Integer, EstadoVehiculo, Double, CarroceriaCamioneta)
        +getDetalle() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    class Motocicleta {
        -serialVersionUID: long
        -tipo: TipoMotocicleta
        +Motocicleta(String, String, String, Integer, String, Integer, EstadoVehiculo, Double, TipoMotocicleta)
        +getDetalle() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    class EstadoVehiculo {
        <<enumeration>>
        NUEVO
        USADO
    }

    class CarroceriaAuto {
        <<enumeration>>
        SEDAN
        HATCHBACK
        COUPE
    }

    class CarroceriaCamioneta {
        <<enumeration>>
        SUV
        PICKUP
        FURGONETA
    }

    class TipoMotocicleta {
        <<enumeration>>
        URBANA
        DEPORTIVA
        TOURING
    }

    class DatosInvalidosException {
        -serialVersionUID: long
        +DatosInvalidosException(String mensaje)
    }

    Main --> Consola : crea y llama
    Consola --> Concesionaria : alta, listado y stock
    Consola --> Validador : valida en el data-entry
    Consola ..> DatosInvalidosException : captura
    Concesionaria --> Validador : valida
    Concesionaria --> RepositorioGenerico : guarda y lee
    Concesionaria o-- Vehiculo : stock
    Concesionaria ..> DatosInvalidosException : lanza
    Validador ..> DatosInvalidosException : lanza
    Vehiculo <|-- Auto
    Vehiculo <|-- Camioneta
    Vehiculo <|-- Motocicleta
    Describible <|.. Vehiculo
    Vehiculo --> EstadoVehiculo : estado
    Auto --> CarroceriaAuto : carroceria
    Camioneta --> CarroceriaCamioneta : carroceria
    Motocicleta --> TipoMotocicleta : tipo
```

## Cómo se lee

- **`Main`** es el punto de entrada: crea `Consola` y le pasa el control.
- **`Consola`** es la capa de diseño. Muestra el menú, pide los datos y traduce las excepciones a mensajes. No guarda nada directamente.
- **`Concesionaria`** es la capa de negocio. Tiene la lista de vehículos, delega las validaciones en `Validador` y delega la persistencia en `RepositorioGenerico`.
- **`RepositorioGenerico<T>`** es el genérico propio. Se instancia como `RepositorioGenerico<ArrayList<Vehiculo>>` y escribe/lee `stock.dat` con `ObjectOutputStream` y `ObjectInputStream`.
- **`Vehiculo`** es la clase abstracta: guarda los ocho campos comunes, declara `getDetalle()` sin cuerpo e implementa `Describible` con `getDescripcion()`.
- **`Auto`, `Camioneta` y `Motocicleta`** heredan de `Vehiculo`, completan `getDetalle()` y suman su enum propio.
- **`Describible`** es la interfaz de comportamiento. `Consola.listar()` recorre la lista por esa interfaz: ahí está el polimorfismo.
- **`DatosInvalidosException`** es la excepción propia del dominio. El negocio la lanza y la consola la captura.

Los getters y setters de los ocho campos de `Vehiculo` y del campo propio de cada subclase no se dibujan para no recargar el esquema, pero están en el código fuente.
