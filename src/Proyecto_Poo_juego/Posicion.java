package Proyecto_Poo_juego;
/**
 * Una casilla del tablero (fila, columna).
 * Es un record: inmutable y con equals() automatico, asi podemos
 * comparar posiciones directamente y usarlas en un Set.
 */
public record Posicion(int fila, int columna) {

    // No modifica la posicion actual: devuelve una nueva
    public Posicion mover(Direccion direccion) {
        return new Posicion(fila + direccion.getDFila(), columna + direccion.getDColumna());
    }
}