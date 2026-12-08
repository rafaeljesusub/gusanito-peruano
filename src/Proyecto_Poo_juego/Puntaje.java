package Proyecto_Poo_juego;
/**
 * Un registro del ranking. Es un record porque solo guarda datos.
 * Implementa Comparable para poder ordenar por puntos.
 */
public record Puntaje(String nombre, int puntos) implements Comparable<Puntaje> {

    @Override
    public int compareTo(Puntaje otro) {
        return Integer.compare(this.puntos, otro.puntos);
    }
}