# El Gusanito Peruano

Juego de consola en Java inspirado en el clásico *Snake* con temática peruana, desarrollado para el curso de Programación Orientada a Objetos.

## Integrantes y Roles
| Integrante | Cuenta GitHub | Rol Principal |
| :--- | :--- | :--- |
| Urquizo Becerra Rafael Jesus | `@rafaeljesusub` | Control del juego, Reflexión, YAML y documentación |
| Rivera Ojeda Joao Matías | `@Joao0701` | Modelo del juego y módulo funcional Scala |
| Meza Sotelo Eduardo Ernesto | `@iwannafeel251225-ed` | Comidas, persistencia JDBC/CSV y pruebas unitarias |

## Enlaces
- **Repositorio GitHub:** `https://github.com/rafaeljesusub/gusanito-peruano`
- **Video Demostración:** `https://youtu.be/ODu1-ISv7mE`
- **Diagrama UML:** `docs/uml.png`

## Controles y Dinámica del Juego
- **Movimiento:** Control de direcciones (`Arriba`, `Abajo`, `Izquierda`, `Derecha`) mediante la entrada de consola gestionada en `Juego.java` y `Entrada.java`.
- **Comidas y efectos:** Subclases selladas de `Comida` (`Aji`, `CuyDorado`, `ChifleQuemado`) instanciadas dinámicamente con `FabricaComidaReflexion.java` y configurables desde `config.yml`.
- **Ranking y persistencia:** Guarda puntajes usando `RankingJDBC.java` cuando hay conexión/driver disponible o recurre automáticamente a `RankingArchivo.java` (CSV).

## Arquitectura y Requisitos Cubiertos
- **POO y Diseño Limpio:** Herencia sellada (`sealed class Comida` con `Aji`, `CuyDorado`, `ChifleQuemado`), interfaces (`Dibujable`, `Persistible<T>`), encapsulamiento (`Serpiente`), inmutabilidad (`record Posicion`, `record Puntaje`) y enumeraciones (`Direccion`, `Dificultad`).
- **Reflexión (`FabricaComidaReflexion.java`):** Instanciación dinámica de subclases de `Comida` mediante `Class.forName()`, `getDeclaredConstructor(Posicion.class)` y `newInstance()`, además de inspección de métodos en tiempo de ejecución.
- **Configuración YAML (`ConfiguracionYAML.java` + `config.yml`):** Carga externa de dimensiones de tablero, cantidad de obstáculos, probabilidades de aparición de comida y modo de persistencia sin recompilar.
- **Persistencia Dual JDBC / CSV (`RankingJDBC.java` y `RankingArchivo.java`):** Implementan `Persistible<Puntaje>`. Utiliza `java.sql` (`Connection`, `PreparedStatement`, `ResultSet`, transacciones con `commit`/`rollback`) con respaldo automático a CSV si no se adjunta driver JDBC en el classpath.
- **Interoperabilidad Java–Scala (`src/scala/EstadisticasScala.scala`):** Módulo funcional en Scala que agrupa y calcula estadísticas sobre las colecciones `Puntaje` de Java usando `scala.jdk.CollectionConverters`.
- **Pruebas Unitarias (`test/Proyecto_Poo_juego/Proyecto_Poo_juegoTest.java`):** Suite de pruebas automatizadas para movimiento, crecimiento/encogimiento de `Serpiente`, ordenamiento en `Ranking`, persistencia CSV, carga YAML y creación de objetos por Reflexión.

## Cómo Compilar y Ejecutar
Desde la carpeta raíz del proyecto (`Proyecto_Poo_juego`):

```bash
# 1. Compilar código fuente y pruebas
mkdir -p build/classes build/test/classes
javac -d build/classes src/Proyecto_Poo_juego/*.java
javac -cp build/classes -d build/test/classes test/Proyecto_Poo_juego/*.java

# 2. Ejecutar el juego
java -cp build/classes Proyecto_Poo_juego.Main

# 3. Ejecutar pruebas unitarias
java -cp build/classes:build/test/classes Proyecto_Poo_juego.Proyecto_Poo_juegoTest
