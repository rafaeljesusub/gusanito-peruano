package Proyecto_Poo_juego;

import java.util.List;
import java.util.Random;

/**
 * Una partida. Junta todas las piezas: tablero, gusano y comida,
 * y repite el ciclo: mostrar -> pedir movimiento -> avanzar -> revisar choques.
 */
public class Juego {

    private final Entrada entrada;
    private final Dificultad dificultad;
    private final FabricaComidaReflexion fabricaComida;
    private final Random azar = new Random();

    private Tablero tablero;
    private Serpiente serpiente;
    private Comida comida;
    private int puntos;

    public Juego(Entrada entrada, Dificultad dificultad) {
        this(entrada, dificultad, new FabricaComidaReflexion(
                List.of("Proyecto_Poo_juego.Aji",
                        "Proyecto_Poo_juego.CuyDorado",
                        "Proyecto_Poo_juego.ChifleQuemado"),
                List.of(65, 20, 15)));
    }

    public Juego(Entrada entrada, Dificultad dificultad, FabricaComidaReflexion fabricaComida) {
        this.entrada = entrada;
        this.dificultad = dificultad;
        this.fabricaComida = fabricaComida;
    }

    /** Juega una partida completa y devuelve los puntos obtenidos. */
    public int jugar() {
        Posicion centro = new Posicion(dificultad.getFilas() / 2, dificultad.getColumnas() / 2);
        serpiente = new Serpiente(centro, Direccion.DERECHA);
        tablero = new Tablero(dificultad.getFilas(), dificultad.getColumnas());
        tablero.colocarObstaculos(dificultad.getObstaculos(), serpiente, azar);
        comida = nuevaComida();
        puntos = 0;

        boolean vivo = true;
        while (vivo) {
            System.out.println();
            System.out.println(tablero.dibujar(serpiente, comida));
            System.out.println("Puntos: " + puntos + " | Largo: " + serpiente.getLongitud());

            String orden = entrada.leerLinea(
                    "Mueve (w/a/s/d, puedes poner varias: ddw | Enter = seguir | q = salir): ")
                    .toLowerCase();

            if (orden.equals("q")) {
                System.out.println("Abandonaste la partida.");
                break;
            }
            if (!orden.matches("[wasd]*")) {
                System.out.println("Tecla no valida. Usa solo w, a, s, d.");
                continue;
            }

            if (orden.isEmpty()) {
                vivo = avanzar(); // sin tecla: un paso en la misma direccion
            } else {
                for (char tecla : orden.toCharArray()) {
                    try {
                        Direccion nuevaDir = Direccion.desdeTecla(tecla);
                        serpiente.cambiarDireccion(nuevaDir);
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        continue;
                    }
                    vivo = avanzar();
                    if (!vivo) {
                        break;
                    }
                }
            }
        }
        return puntos;
    }

    /** Da un paso. Devuelve false si la partida termino. */
    private boolean avanzar() {
        serpiente.mover();
        Posicion cabeza = serpiente.getCabeza();

        if (!tablero.dentro(cabeza)) {
            System.out.println("Te estrellaste con la pared, causa!");
            return false;
        }
        if (tablero.esObstaculo(cabeza)) {
            System.out.println("Chocaste con una piedra!");
            return false;
        }
        if (serpiente.chocaConsigo()) {
            System.out.println("Te mordiste la cola!");
            return false;
        }

        if (cabeza.equals(comida.getPosicion())) {
            // Polimorfismo: no sabemos que comida es, pero cada una sabe que hacer
            puntos = Math.max(0, puntos + comida.aplicarEfecto(serpiente));
            System.out.println(comida.getMensaje());
            comida = nuevaComida();
            if (comida == null) {
                System.out.println("Llenaste todo el tablero. GANASTE!");
                return false;
            }
        }
        return true;
    }

    private Comida nuevaComida() {
        Posicion libre = tablero.posicionLibre(azar, serpiente);
        if (libre == null) {
            return null;
        }
        // Reflexion: instancia la comida dinamicamente segun config.yml
        return fabricaComida.crearAleatoria(libre, azar);
    }
}