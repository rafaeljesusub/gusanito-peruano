package Proyecto_Poo_juego;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * El tablero sabe sus medidas, donde estan las piedras y como dibujarse.
 * No guarda al gusano ni a la comida: Juego se los pasa cuando los necesita
 * (relacion de dependencia).
 */
public class Tablero {

    private final int filas;
    private final int columnas;
    private final Set<Posicion> obstaculos = new HashSet<>();

    public Tablero(int filas, int columnas) {
        this.filas = filas;
        this.columnas = columnas;
    }

    // Las piedras no se ponen en la fila del gusano para no taparle el inicio
    public void colocarObstaculos(int cantidad, Serpiente serpiente, Random azar) {
        int filaGusano = serpiente.getCabeza().fila();
        while (obstaculos.size() < cantidad) {
            Posicion p = new Posicion(azar.nextInt(filas), azar.nextInt(columnas));
            if (p.fila() != filaGusano) {
                obstaculos.add(p);
            }
        }
    }

    public boolean dentro(Posicion p) {
        return p.fila() >= 0 && p.fila() < filas && p.columna() >= 0 && p.columna() < columnas;
    }

    public boolean esObstaculo(Posicion p) {
        return obstaculos.contains(p);
    }

    /** Elige al azar una casilla vacia. Devuelve null si el tablero esta lleno. */
    public Posicion posicionLibre(Random azar, Serpiente serpiente) {
        List<Posicion> libres = new ArrayList<>();
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Posicion p = new Posicion(f, c);
                if (!esObstaculo(p) && !serpiente.ocupa(p)) {
                    libres.add(p);
                }
            }
        }
        if (libres.isEmpty()) {
            return null;
        }
        return libres.get(azar.nextInt(libres.size()));
    }

    public String dibujar(Serpiente serpiente, Comida comida) {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Posicion p = new Posicion(f, c);
                char simbolo;
                if (p.equals(serpiente.getCabeza())) {
                    simbolo = 'O';
                } else if (serpiente.ocupa(p)) {
                    simbolo = 'o';
                } else if (p.equals(comida.getPosicion())) {
                    simbolo = comida.simbolo();
                } else if (esObstaculo(p)) {
                    simbolo = '#';
                } else {
                    simbolo = '.';
                }
                sb.append(simbolo).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}