package Proyecto_Poo_juego;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Issue3PruebasUnitarias {

    public static void main(String[] args) throws Exception {
        probarAlimentoSinSello();
        probarAlimentoSelladoConOctogonos();
        probarRankingFallbackCsv();
        System.out.println("Todas las pruebas unitarias del Issue #3 pasaron correctamente.");
    }

    private static void probarAlimentoSinSello() {
        AlimentoSellado fruta = new AlimentoSellado("Mandarina", 20, 0, false, 0);
        assertEquals(20, fruta.calcularPuntajeEfectivo(), "Alimento sin sello debe mantener puntos base");
    }

    private static void probarAlimentoSelladoConOctogonos() {
        AlimentoSellado snack = new AlimentoSellado("Galleta con octogonos", 30, 2, true, 0);
        assertEquals(20, snack.calcularPuntajeEfectivo(), "2 octogonos con penalizacion por defecto restan 10 puntos");
    }

    private static void probarRankingFallbackCsv() throws Exception {
        Path csvTemporal = Files.createTempFile("ranking_test_", ".csv");
        Files.deleteIfExists(csvTemporal);

        RankingJDBC ranking = new RankingJDBC(
                "jdbc:invalid://localhost:9999/no_existe",
                "usuario",
                "clave",
                csvTemporal.toString()
        );

        ranking.guardarPuntaje("JugadorA", 150);
        ranking.guardarPuntaje("JugadorB", 240);

        List<RankingJDBC.EntradaRanking> top = ranking.obtenerTopRanking(5);
        assertEquals(2, top.size(), "Debe leer 2 registros desde el CSV de respaldo");
        assertEquals("JugadorB", top.get(0).getJugador(), "El mayor puntaje debe quedar primero");
        assertEquals(240, top.get(0).getPuntaje(), "El puntaje mayor debe ser 240");

        Files.deleteIfExists(csvTemporal);
    }

    private static void assertEquals(Object esperado, Object actual, String mensaje) {
        if (!esperado.equals(actual)) {
            throw new AssertionError(mensaje + " | esperado: " + esperado + ", actual: " + actual);
        }
    }
}
