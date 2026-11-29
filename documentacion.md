# Documentación general del Trabajo Final Integrador

Este documento describe el proyecto completo: cómo está organizado, cómo se compila, qué hace cada capa, dónde están las reglas y qué verificaciones se hicieron. Corresponde al enunciado v4 del TFI de Programación II, con sus 14 requerimientos técnicos.

## 1. Descripción general

El sistema gestiona el stock de una concesionaria multimarcas por consola. Permite:

- dar de alta autos, camionetas y motocicletas;
- registrar marca, modelo, año, color, estado, kilometraje y valor comercial;
- listar todos los vehículos guardados;
- conservar el stock entre ejecuciones mediante un archivo.

El programa es de nivel básico: no usa bases de datos, frameworks ni librerías externas. Todo el código es Java estándar.

## 2. Estructura de carpetas

```text
trabajo/
├── .gitignore
├── diagrama-clases.md
├── documentacion.md
├── informe-iag.md
└── src/
    └── concesionaria/
        ├── Main.java
        ├── excepciones/
        │   └── DatosInvalidosException.java
        ├── modelo/
        │   ├── Auto.java
        │   ├── Camioneta.java
        │   ├── CarroceriaAuto.java
        │   ├── CarroceriaCamioneta.java
        │   ├── Describible.java
        │   ├── EstadoVehiculo.java
        │   ├── Motocicleta.java
        │   ├── TipoMotocicleta.java
        │   └── Vehiculo.java
        ├── negocio/
        │   ├── Concesionaria.java
        │   └── Validador.java
        ├── persistencia/
        │   └── RepositorioGenerico.java
        └── presentacion/
            └── Consola.java
```

### Compilación y ejecución

Desde la raíz de esta carpeta:

```bash
javac -d bin src/concesionaria/*.java src/concesionaria/*/*.java
java -cp bin concesionaria.Main
```

También se verificó con:

```bash
javac -Xlint:all -d bin src/concesionaria/*.java src/concesionaria/*/*.java
```

No hay archivos `.bat` ni `.sh`. Cada integrante realizó sus propios commits y subió los cambios a GitHub.

## 3. Arquitectura y flujo de datos

La arquitectura es:

```text
Main → Consola → Concesionaria / Validador → RepositorioGenerico → modelo
```

- **`Main`** crea la `Consola` y le pasa el control.
- **`Consola`** es la única capa que habla con el usuario. Muestra el menú, pide datos y convierte las excepciones en mensajes.
- **`Concesionaria`** guarda la lista de vehículos, aplica las reglas de negocio y coordina la persistencia. No imprime por pantalla.
- **`Validador`** concentra las reglas de los datos y lanza excepciones propias.
- **`RepositorioGenerico`** es el único que lee y escribe el archivo.
- **`modelo`** contiene las entidades y los enums.

Dos apoyos atraviesan el diseño:

- **`Describible`**: interfaz de comportamiento. `getDescripcion()` se implementa una sola vez en `Vehiculo`.
- **`DatosInvalidosException`**: excepción propia del dominio. El negocio la lanza y la consola la captura.

### Recorrido de un alta

```text
TECLADO
  → Consola.darDeAlta()
  → pedirTipo(), pedirVin(), pedirTexto(), pedirAnio(), pedirValorComercial(), pedirEstado()
  → new Auto / Camioneta / Motocicleta
  → super(...) hacia Vehiculo
  → Concesionaria.agregar(Vehiculo)
  → Validador.validar...
  → lista interna
  → Concesionaria.guardar()
  → RepositorioGenerico.guardar(ArrayList<Vehiculo>)
  → stock.dat
```

### Recorrido de un listado

```text
stock.dat → RepositorioGenerico.leer() → Concesionaria.cargar() → lista interna
lista interna → Concesionaria.listar() → Consola.listar()
→ for (Describible describible : vehiculos)
→ getDescripcion() → toString() → getDetalle()
→ PANTALLA
```

La consola recorre por la interfaz y no pregunta el tipo concreto. Ahí está el polimorfismo usado en este trabajo.

## 4. Modelo de dominio

### `Vehiculo`

Es una clase abstracta y JavaBean:

- constructor vacío;
- constructor con los 8 datos comunes;
- getters y setters;
- `implements Describible, Serializable`;
- `serialVersionUID = 1L`.

Campos comunes:

```java
private String vin;
private String marca;
private String modelo;
private Integer anio;
private String color;
private Integer kilometraje;
private EstadoVehiculo estado;
private Double valorComercial;
```

`getDetalle()` está declarado abstracto. `getDescripcion()` está implementado una vez:

```java
@Override
public String getDescripcion() {
    return toString();
}
```

### Subclases

| Clase | Campo propio | `serialVersionUID` |
|---|---|---|
| `Auto` | `CarroceriaAuto carroceria` | `2L` |
| `Camioneta` | `CarroceriaCamioneta carroceria` | `3L` |
| `Motocicleta` | `TipoMotocicleta tipo` | `4L` |

Cada una:

- llama a `super(...)` con los 8 datos comunes;
- guarda su campo propio;
- implementa `getDetalle()`;
- sobrescribe `equals()`, `hashCode()` y `toString()`.

Los `serialVersionUID` no se cambian: hacerlo invalidaría un `stock.dat` guardado con la versión anterior.

### Enums

- `EstadoVehiculo`: `NUEVO`, `USADO`.
- `CarroceriaAuto`: `SEDAN`, `HATCHBACK`, `COUPE`.
- `CarroceriaCamioneta`: `SUV`, `PICKUP`, `FURGONETA`.
- `TipoMotocicleta`: `URBANA`, `DEPORTIVA`, `TOURING`.

### `equals()` y `hashCode()`

`Vehiculo` compara los 8 campos comunes con `Objects.equals(...)` y usa `getClass()` para evitar que un auto sea igual a una camioneta con los mismos datos. `hashCode()` usa `Objects.hash(...)` con esos mismos campos.

Las subclases suman su campo propio con:

```java
super.equals(otro)
Objects.hash(super.hashCode(), campoPropio)
```

Los duplicados, sin embargo, se controlan por VIN en `Concesionaria.existeVin()`, no por contenido. Dos vehículos con datos iguales pueden existir; dos VIN repetidos, no.

`listar()` devuelve `Collections.unmodifiableList(vehiculos)` para que nadie modifique la lista interna desde fuera.

### Wrapper frente a primitivo

- `Integer` y `Double` aparecen en los campos del modelo y en los `pedir...()` porque vienen de convertir texto con `Integer.valueOf()` y `Double.valueOf()`, y porque pueden ser `null` cuando todavía no se cargaron.
- `int` aparece en valores de control que siempre existen: opción del menú, tipo de vehículo, constantes `ANIO_MINIMO` y `ANIO_MAXIMO`, y el resultado de `contar()`.
- Java convierte automáticamente entre ellos con boxing y unboxing.

Se usó `Double` y no `BigDecimal` porque el enunciado es de nivel básico. Con `> 0` se descarta `NaN`; como `Infinity > 0` es verdadero, se agregó `Double.isInfinite()` para rechazar también los infinitos.

## 5. Reglas de negocio y validación

Las reglas están en `Validador.java` y se aplican desde `Concesionaria.validarDatos()`:

| Dato | Regla | Mensaje |
|---|---|---|
| VIN | 17 caracteres alfanuméricos, se normaliza a mayúsculas y es único | `El VIN debe tener 17 caracteres alfanumericos.` |
| VIN repetido | No puede haber dos vehículos con el mismo VIN | `Ya existe un vehiculo con ese VIN.` |
| Año | 4 dígitos, entre 1886 y el año siguiente al actual (`Year.now().getValue() + 1`) | `El anio debe estar entre 1886 y <tope>.` |
| Kilometraje nuevo | Debe ser 0 | `Un vehiculo nuevo debe tener 0 km.` |
| Kilometraje usado | Entero positivo | `Un vehiculo usado debe tener kilometros enteros positivos.` |
| Valor comercial | Número finito y positivo: `> 0` descarta `NaN` y `Double.isInfinite()` descarta `Infinity` | `El valor comercial debe ser un numero positivo.` |
| Texto | No puede estar vacío | `El <campo> no puede estar vacio.` |

El VIN tiene 17 caracteres, que es el formato real definido por ISO 3779. El enunciado v4 no fija una longitud, pero se eligió el formato real para que el sistema sea fiel a un VIN de verdad. La validación está en `validarVin()` y `pedirVin()` la reutiliza, así que el reingreso muestra siempre el mismo mensaje.

Cuando un dato falla en el data-entry, la consola muestra el mensaje y vuelve a pedir **solo ese dato**. Los datos ya cargados no se pierden.

## 6. Consola y data-entry

El menú tiene tres opciones:

```text
1. Agregar vehiculo
2. Listar vehiculos
3. Salir
```

Métodos principales de `Consola`:

- `iniciar()`: carga el stock y repite el menú hasta la opción 3.
- `darDeAlta()`: pide los datos, crea el vehículo y guarda.
- `listar()`: muestra la cantidad y cada descripción.
- `pedirTexto(String nombreCampo)`: no deja vacío; recibe el nombre del campo solo para el mensaje.
- `pedirEntero(String nombreCampo)`: convierte con `Integer.valueOf()` y atrapa `NumberFormatException`.
- `pedirDouble(String nombreCampo)`: convierte con `Double.valueOf()` y atrapa `NumberFormatException`.
- `pedirVin()`, `pedirAnio()`, `pedirValorComercial()`: validan y reingresan en el momento.
- `pedirEstado()`, `pedirCarroceriaAuto()`, `pedirCarroceriaCamioneta()`, `pedirTipoMotocicleta()`: devuelven la constante del enum elegida.
- `imprimirMensaje(String mensaje)`: agrega el prefijo `>>` a los avisos.

El listado usa `System.out.println` directo porque son datos, no avisos.

## 7. Persistencia

`RepositorioGenerico<T extends Serializable>` tiene dos operaciones:

```java
public void guardar(T objeto) throws IOException
public T leer() throws IOException, ClassNotFoundException
```

Usa `ObjectOutputStream` y `ObjectInputStream` sobre `stock.dat`:

- `Concesionaria.cargar()` se llama al arrancar. Si no hay archivo, `leer()` devuelve `null` y el programa sigue con la lista vacía.
- `Concesionaria.guardar()` se llama después de cada alta y escribe una copia de la lista.
- La capa de negocio no imprime mensajes de archivo; `Consola.guardarStock()` y `Consola.cargarStock()` muestran los avisos si falla.

### Sobre el archivo `.dat`

`stock.dat` es **Java serialization data**, no texto. Si se abre con nano o con doble clic aparecen símbolos raros porque contiene bytes de cabecera, nombres de clases y campos. No se edita manualmente, no se convierte a `.md` y se consulta con la opción 2 del menú.

El `.gitignore` incluye:

```text
*.dat
bin/
out/
build/
*.class
.idea/
*.iml
*.ipr
*.iws
.classpath
.project
.settings/
.vscode/
nbproject/private/
nbbuild/
nbdist/
```

Estas reglas son preventivas: aunque hoy no existan esas carpetas, evitan que se suban cuando aparezcan después de compilar o de abrir el proyecto con un IDE.

### Error real documentado

No compila:

```java
RepositorioGenerico<List<Vehiculo>> repositorio =
        new RepositorioGenerico<List<Vehiculo>>("stock.dat");
```

El compilador dice:

```text
error: type argument List<Vehiculo> is not within bounds of type-variable T
```

`List` no declara `implements Serializable`, aunque `ArrayList` sí. La solución fue:

```java
private RepositorioGenerico<ArrayList<Vehiculo>> repositorio;
```

## 8. Excepciones, genéricos y colecciones

- `DatosInvalidosException` es la excepción propia. Lleva un mensaje y un `serialVersionUID`.
- `throw` entrega un problema a quien llama; `return` entrega un resultado y termina el método.
- En `pedirAnio()`, el `return` dentro de `while (true)` es la salida: si el dato es válido devuelve y termina; si falla, salta al `catch` y vuelve a pedir.
- En `RepositorioGenerico.leer()`, `return null;` es un retorno temprano para el primer arranque.
- En `Concesionaria.cargar()`, `return;` solo corta un método `void`.
- `@return` es JavaDoc: documenta, no se ejecuta. Frase clave: **return ejecuta, @return explica, throw avisa**.
- `@Override` avisa que se reemplaza un método; `@SuppressWarnings("unchecked")` suprime la advertencia de la conversión `(T)`; `try (...)` cierra el archivo solo al terminar.
- `T` es un tipo parametrizado, no un dato. Se define al crear el repositorio.
- Se usa `List<Vehiculo>` para el stock y `ArrayList<Vehiculo>` como argumento concreto del repositorio.

## 9. Cobertura de los 14 requerimientos

| N.º | Eje | Dónde está |
|---|---|---|
| 1 | Dominio y abstracción | `modelo/Vehiculo.java` y sus subclases |
| 2 | Arquitectura en capas | Paquetes `presentacion`, `negocio`, `persistencia` y `modelo` |
| 3 | POJO / JavaBean | Constructor vacío, getters y setters en `Vehiculo`; POJO en las subclases |
| 4 | Herencia y polimorfismo | `Vehiculo` abstracta, `getDetalle()` y `for (Describible...)` |
| 5 | Interfaces de comportamiento | `modelo/Describible.java` |
| 6 | Excepciones | `DatosInvalidosException`, `throw`, `throws` y `try/catch` |
| 7 | Enums | Los cuatro archivos de enums en `modelo/` |
| 8 | Interfaz de consola | `presentacion/Consola.java` |
| 9 | Wrappers y conversiones | `Integer.valueOf()`, `Double.valueOf()` y campos Wrapper |
| 10 | Colecciones y sobreescritura | `List`, `ArrayList`, `equals()`, `hashCode()`, `toString()` |
| 11 | Persistencia | `persistencia/RepositorioGenerico.java` y `stock.dat` |
| 12 | Genéricos | `RepositorioGenerico<T extends Serializable>` |
| 13 | Diagrama UML | `diagrama-clases.md`, en Mermaid |
| 14 | Documentación | JavaDoc, comentarios y este documento |

Los `.java` están en ASCII, sin tildes ni ñ, con comentarios coloquiales y sin punto final. Los archivos `.md` sí usan acentos.

## 10. Documentación incluida

- **`diagrama-clases.md`**: diagrama Mermaid con clases, herencia, interfaz, enums y relaciones. Se lee directamente en GitHub.
- **`informe-iag.md`**: IAG seleccionada, justificación, ámbito de aplicación, dos errores reales, valoración crítica, condiciones del coloquio y datos de entrega al final.
- **`documentacion.md`**: este archivo.

Los dos errores reales contados en el informe son:

1. `RepositorioGenerico<List<Vehiculo>>` no compila por el límite `T extends Serializable`.
2. Una reescritura masiva desindentó los cierres `*/` de varios bloques JavaDoc; se detectó releyendo los archivos y se corrigió antes de compilar.

## 11. Pruebas realizadas

Verificaciones ejecutadas sobre el código final:

- compilación limpia con `javac -Xlint:all`;
- alta de motocicleta usada, listado, salida y reapertura con persistencia efectiva;
- alta de auto usado con VIN repetido, años `1060` y `9999`, precios `-5` e `Infinity` y kilómetros `0`: todos rechazados con reingreso inmediato;
- alta de camioneta nueva con kilometraje automático `0`;
- persistencia comprobada después de cerrar y volver a abrir el programa.

La comprobación de cambios siempre fue: compilar, probar alta → listar → salir → reabrir.

## 12. Material de estudio relacionado

El material de apoyo quedó fuera del repositorio, en una carpeta `estudio/` local:

- 14 archivos numerados, uno por requerimiento;
- `resumen-arquitectura.md`;
- `defensa-iag.md`;
- `glosario.md`, `preguntas-defensa.md` y `guion-oral.md`;
- `roadmap-flujo-datos.md` y `roadmap-flujo-datos.html`;
- `guion-exposicion-resumido.md`;
- `guion-oral.html`, que enlaza todo el material;
- `posibles-modificaciones-en-vivo.html`;
- `index.html`, página autocontegrada con todas las secciones.

## 13. Datos de entrega

Estudiantes:
- Ganzitti Salazar Valentino — Comisión 2, legajo 31151
- Franco Bellini — Comisión 2, legajo 31136
