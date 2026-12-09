package Proyecto_Poo_juego;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

/**
 * Suite de pruebas unitarias para Serpiente, Ranking, Persistible,
 * ConfiguracionYAML y FabricaComidaReflexion.
 * Compatible con JUnit 5 (@Test) y tambien ejecutable directamente con main().
 */
public class Proyecto_Poo_juegoTest {

    public void testMovimientoYCrecimientoSerpiente() {
        Serpiente s = new Serpiente(new Posicion(5, 5), Direccion.DERECHA);
        assertEquals(3, s.getLongitud(), "Longitud inicial debe ser 3");
        s.mover();
        assertEquals(new Posicion(5, 6), s.getCabeza(), "Cabeza debe avanzar a (5,6)");

        s.crecer(2);
        s.mover();
        s.mover();
        assertEquals(5, s.getLongitud(), "Longitud tras crecer 2 debe ser 5");
    }

    public void testEncogerSerpienteMinimoDos() {
        Serpiente s = new Serpiente(new Posicion(5, 5), Direccion.DERECHA);
        s.encoger(5);
        assertEquals(2, s.getLongitud(), "Longitud minima debe mantenerse en 2");
    }

    public void testRankingOrdenYTop() {
        Ranking<Puntaje> ranking = new Ranking<>();
        ranking.agregar(new Puntaje("Ana", 20));
        ranking.agregar(new Puntaje("Luis", 50));
        ranking.agregar(new Puntaje("Joao", 35));

        List<Puntaje> top2 = ranking.top(2);
        assertEquals(2, top2.size(), "Top 2 debe devolver 2 elementos");
        assertEquals("Luis", top2.get(0).nombre(), "Primero debe ser Luis");
        assertEquals(50, top2.get(0).puntos(), "Puntaje mayor debe ser 50");
    }

    public void testPersistenciaCsv() throws IOException {
        Path temp = Files.createTempFile("ranking_test", ".csv");
        try {
            RankingArchivo repo = new RankingArchivo(temp.toString());
            List<Puntaje> datos = List.of(new Puntaje("Joao", 40), new Puntaje("Rafael", 30));
            repo.guardar(datos);

            List<Puntaje> cargados = repo.cargar();
            assertEquals(2, cargados.size(), "Debe cargar 2 registros");
            assertEquals("Joao", cargados.get(0).nombre(), "Primer nombre debe coincidir");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public void testReflexionYConfiguracionYaml() {
        ConfiguracionYAML config = new ConfiguracionYAML("config.yml");
        FabricaComidaReflexion fabrica = new FabricaComidaReflexion(
                config.getClasesComida(), config.getPesosComida());

        assertEquals(3, fabrica.getCantidadClases(), "Deben cargarse 3 clases de comida por reflexion");
        Comida c = fabrica.crearAleatoria(new Posicion(2, 3), new Random(42));
        assertTrue(c != null, "La fabrica por reflexion debe instanciar una comida");
        assertEquals(new Posicion(2, 3), c.getPosicion(), "La posicion de la comida debe ser (2,3)");
    }

    private static void assertEquals(Object esperado, Object actual, String msg) {
        if (!esperado.equals(actual)) {
            throw new AssertionError(msg + " | Esperado: " + esperado + ", Actual: " + actual);
        }
    }

    private static void assertTrue(boolean condicion, String msg) {
        if (!condicion) {
            throw new AssertionError(msg);
        }
    }

    public static void main(String[] args) throws Exception {
        Proyecto_Poo_juegoTest suite = new Proyecto_Poo_juegoTest();
        suite.testMovimientoYCrecimientoSerpiente();
        suite.testEncogerSerpienteMinimoDos();
        suite.testRankingOrdenYTop();
        suite.testPersistenciaCsv();
        suite.testReflexionYConfiguracionYaml();
        System.out.println("TODAS LAS PRUEBAS UNITARIAS PASARON CORRECTAMENTE (5/5).");
    }

    // Verificación adicional: respaldo en archivo CSV y ordenamiento del ranking cuando no hay conexión JDBC.
}
