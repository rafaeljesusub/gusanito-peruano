package Proyecto_Poo_juego;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

/** Menu principal del juego. */
public class Main {

    private static final String ARCHIVO_CONFIG = "config.yml";

    public static void main(String[] args) {
        ConfiguracionYAML config = new ConfiguracionYAML(ARCHIVO_CONFIG);
        Dificultad.aplicarConfiguracion(config);

        FabricaComidaReflexion fabricaComida = new FabricaComidaReflexion(
                config.getClasesComida(), config.getPesosComida());

        Persistible<Puntaje> persistencia = crearPersistencia(config);
        Entrada entrada = new Entrada();
        Ranking<Puntaje> ranking = new Ranking<>();

        // Al abrir el juego se cargan los puntajes guardados
        try {
            ranking.agregarTodos(persistencia.cargar());
        } catch (IOException e) {
            System.out.println("No pude leer el ranking: " + e.getMessage());
        }

        try {
            boolean salir = false;
            while (!salir) {
                mostrarMenu(config);
                int opcion = entrada.leerEntero("Opcion: ", 1, 4);
                switch (opcion) {
                    case 1 -> jugarPartida(entrada, ranking, persistencia, fabricaComida);
                    case 2 -> mostrarRanking(ranking, config.getInt("juego.top_ranking", 5));
                    case 3 -> mostrarInfoTecnica(config, fabricaComida, persistencia);
                    case 4 -> salir = true;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nSe cerro la entrada de datos.");
        }
        System.out.println("Hasta la proxima, gusanito!");
    }

    private static Persistible<Puntaje> crearPersistencia(ConfiguracionYAML config) {
        String modo = config.getString("persistencia.modo", "jdbc");
        String csv = config.getString("persistencia.archivo_csv", "ranking.csv");
        if ("jdbc".equalsIgnoreCase(modo)) {
            return new RankingJDBC(
                    config.getString("persistencia.jdbc_url", "jdbc:h2:./ranking_db;AUTO_SERVER=TRUE"),
                    config.getString("persistencia.jdbc_usuario", "sa"),
                    config.getString("persistencia.jdbc_password", ""),
                    csv
            );
        }
        return new RankingArchivo(csv);
    }

    private static void mostrarMenu(ConfiguracionYAML config) {
        System.out.println("\n=== " + config.getString("juego.titulo", "EL GUSANITO PERUANO") + " ===");
        System.out.println("1. Jugar");
        System.out.println("2. Ver ranking");
        System.out.println("3. Inspeccionar modulos (YAML / Reflexion / JDBC)");
        System.out.println("4. Salir");
    }

    private static void jugarPartida(Entrada entrada, Ranking<Puntaje> ranking,
                                     Persistible<Puntaje> persistencia,
                                     FabricaComidaReflexion fabricaComida) {
        String nombre = entrada.leerNombre();
        Dificultad dificultad = elegirDificultad(entrada);

        int puntos = new Juego(entrada, dificultad, fabricaComida).jugar();
        System.out.println("\nFin del juego, " + nombre + ". Puntos: " + puntos);

        ranking.agregar(new Puntaje(nombre, puntos));
        try {
            persistencia.guardar(ranking.getRegistros());
        } catch (IOException e) {
            System.out.println("No se pudo guardar el puntaje: " + e.getMessage());
        }
    }

    private static Dificultad elegirDificultad(Entrada entrada) {
        Dificultad[] niveles = Dificultad.values();
        System.out.println("\nElige la dificultad:");
        for (int i = 0; i < niveles.length; i++) {
            Dificultad d = niveles[i];
            System.out.println((i + 1) + ". " + d.getNombre() + " (" + d.getFilas() + "x"
                    + d.getColumnas() + ", " + d.getObstaculos() + " piedras)");
        }
        int opcion = entrada.leerEntero("Nivel: ", 1, niveles.length);
        return niveles[opcion - 1];
    }

    private static void mostrarRanking(Ranking<Puntaje> ranking, int limiteTop) {
        if (ranking.estaVacio()) {
            System.out.println("\nTodavia no hay puntajes. Se el primero!");
            return;
        }
        System.out.println("\n--- TOP " + limiteTop + " ---");
        List<Puntaje> top = ranking.top(limiteTop);
        for (int i = 0; i < top.size(); i++) {
            System.out.println((i + 1) + ". " + top.get(i).nombre() + " - " + top.get(i).puntos());
        }
        double promedio = ranking.getRegistros().stream()
                .mapToInt(Puntaje::puntos)
                .average()
                .orElse(0);
        System.out.printf("Promedio de todas las partidas: %.1f%n", promedio);
    }

    private static void mostrarInfoTecnica(ConfiguracionYAML config,
                                           FabricaComidaReflexion fabrica,
                                           Persistible<Puntaje> persistencia) {
        System.out.println("\n--- ESTADO DE MODULOS ---");
        System.out.println("Configuracion YAML cargada: " + ARCHIVO_CONFIG);
        System.out.println("Comidas registradas por Reflexion:");
        fabrica.describirComidasRegistradas().forEach(desc -> System.out.println("  * " + desc));
        if (persistencia instanceof RankingJDBC jdbc) {
            System.out.println("Persistencia JDBC activa: " + jdbc.isJdbcDisponible()
                    + " (respaldo CSV automatico si no hay driver en classpath)");
        } else {
            System.out.println("Persistencia CSV activa.");
        }
    }
}
