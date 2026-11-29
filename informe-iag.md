# Informe de uso de Inteligencia Artificial Generativa (IAG)

Trabajo Final Integrador — Concesionaria Multimarcas en Java

## 1. IAG seleccionada

Se utilizó un asistente de codificación basado en LLM integrado en el entorno de edición OpenCode (modelo Big Pickle), en su modalidad de asistente conversacional dentro del editor. Se trata de una IAG tipo LLM, encuadrada en la categoría "o similares" de la guía de la cátedra.

## 2. Justificación técnica de la elección

La elección se fundamenta en cuatro razones técnicas concretas:

1. **Trabaja sobre el repositorio real.** Al estar integrada en el editor, puede leer los quince archivos `.java` y las carpetas del proyecto sin copiar y pegar fragmentos. Eso evita perder contexto entre archivos: por ejemplo, al agregar `valorComercial` hubo que tocar `Vehiculo`, las tres subclases, `Validador`, `Concesionaria` y `Consola` a la vez.
2. **Permite verificación inmediata.** En la misma sesión se pudo compilar con `javac -Xlint:all` y ejecutar pruebas de alta, listado, salida y reapertura. Cada cambio se validó antes de darlo por terminado; la compilación final no dio errores ni advertencias.
3. **Respeta las convenciones del curso.** Se le indicó que los `.java` van en ASCII sin tildes ni ñ, que los comentarios van en tono coloquial y sin punto final, y que la documentación en `.md` va en español con acentos. La IAG adaptó el texto a esas reglas en lugar de imponer su estilo.
4. **Sirve como "copiloto socrático".** No se tomó el primer resultado como definitivo: se pidió la explicación de cada decisión (por qué `Serializable`, por qué `ArrayList` y no `List` como parámetro del repositorio, por qué `Double` y no `BigDecimal`) y se contrastó con el enunciado.

Frente a un LLM en versión web, la ventaja principal fue el contexto directo del código; frente a un autocompletado tipo Copilot, la ventaja fue poder revisar un archivo completo y explicar el diseño, no solo sugerir la línea siguiente.

## 3. Ámbito de aplicación en el proyecto

La IAG se empleó en estas tareas, todas revisadas y comprendidas antes de incorporarlas:

- Diseño y refactorización de la jerarquía POO: `Vehiculo` abstracta, `Auto`, `Camioneta`, `Motocicleta` e `Describible`.
- Implementación de la persistencia con archivos: `ObjectOutputStream`, `ObjectInputStream` y el repositorio genérico.
- Esquema de excepciones propias (`DatosInvalidosException`) y controles de entrada en `Consola`.
- Documentación interna: JavaDoc y comentarios técnicos de los quince archivos Java.
- Diagrama de clases en Mermaid y material de estudio.

La guía de la cátedra exige poder explicar cada fragmento y modificarlo en vivo; por eso el informe se apoya en decisiones verificables en el código y en las pruebas realizadas.

## 4. Documentación de errores e inexactitudes (casos reales)

### Caso 1: error de restricción de tipo en el repositorio genérico

Al implementar el requerimiento 12 se propuso declarar el repositorio con la interfaz de la colección:

```java
RepositorioGenerico<List<Vehiculo>> repositorio =
        new RepositorioGenerico<List<Vehiculo>>("stock.dat");
```

Como el repositorio declara `T extends Serializable`, Java rechazó ese tipo de argumento. El error exacto de `javac` fue:

```text
error: type argument List<Vehiculo> is not within bounds of type-variable T
  where T is a type-variable:
    T extends Serializable declared in class RepositorioGenerico
```

**Causa:** la interfaz `List` no declara `implements Serializable`, aunque su implementación `ArrayList` sí lo haga. El compilador comprueba el límite sobre el **tipo declarado**, no sobre la clase concreta que se asigna después.

**Corrección aplicada:** usar la clase concreta como argumento de tipo:

```java
private RepositorioGenerico<ArrayList<Vehiculo>> repositorio;
this.repositorio = new RepositorioGenerico<ArrayList<Vehiculo>>("stock.dat");
```

Con ese cambio el código compila y la persistencia funciona. El caso se conserva porque muestra una diferencia real entre un tipo y su implementación, y porque la solución se verificó con el compilador, no por intuición.

### Caso 2: pérdida de indentación en una reescritura masiva de comentarios

Durante la normalización del tono de los comentarios (texto ASCII, tono criollo, sin punto final), la IAG reescribió varios archivos Java de una sola pasada y desindentó los cierres `*/` de aproximadamente 25 bloques JavaDoc. El código seguía compilando, pero el formato quedó incoherente y la documentación difícil de leer.

**Detección:** al releer los archivos y compararlos con la copia anterior se vio el cambio de indentación. **Corrección:** se revisaron los cierres afectados y se restauró el formato antes de compilar. **Aprendizaje:** los cambios masivos de texto generados por IAG hay que auditarlos como cualquier otro diff; compilar no detecta un problema de formato.

## 5. Valoración crítica personal

El uso de la IAG aceleró sobre todo las partes mecánicas: repetir getters y setters en las tres subclases, mantener `equals()` y `hashCode()` consistentes y escribir el JavaDoc de los métodos públicos. También sirvió como revisora al pedirle que justificara por qué `List<Vehiculo>` no servía como argumento del repositorio; ese cuestionamiento terminó en un error de compilación real que permitió aprender el tema.

Como contrapartida, la herramienta tiende a producir respuestas plausibles que no siempre respetan las restricciones del enunciado: en el caso 2 cambió el formato sin que nadie se lo pidiera, y en el caso 1 eligió el tipo "bonito" en vez del que compila. Si se acepta el primer resultado sin verificación, el error llega al entrega. Por eso la rutina fue siempre la misma: pedir el cambio, leer el diff, compilar y probar.

En síntesis: la IAG fue una herramienta de apoyo a la productividad, no un reemplazo del análisis; las decisiones de diseño se apoyan en el código y en las verificaciones hechas durante el desarrollo.

## 6. Condiciones para el coloquio individual

La guía hace dos exigencias ineludibles, independientes de que el programa funcione:

1. **Explicación exhaustiva del código fuente.** Poder describir la sintaxis, el diseño y la lógica de cualquier clase o método, haya sido escrito a mano o con IAG.
2. **Capacidad de modificación en vivo.** Poder incorporar un atributo, cambiar un criterio, agregar una validación o alterar la persistencia en tiempo real.

Para practicar, conviene repasar los archivos `01` a `14` del material de estudio, el `diagrama-clases.md` de este repositorio y las rutas indicadas en la tabla de "Si piden codear en vivo" del guion oral.

## 7. Datos de entrega

Estudiantes:
- Ganzitti Salazar Valentino — Comisión 2, legajo 31151
- Franco Bellini — Comisión 2, legajo 31136
