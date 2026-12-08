package Proyecto_Poo_juego;
/**
 * Las cuatro direcciones en las que se puede mover el gusano.
 * Cada una guarda cuanto cambia la fila y la columna al avanzar.
 */
public enum Direccion {
    ARRIBA(-1, 0),
    ABAJO(1, 0),
    IZQUIERDA(0, -1),
    DERECHA(0, 1);

    private final int dFila;
    private final int dColumna;

    Direccion(int dFila, int dColumna) {
        this.dFila = dFila;
        this.dColumna = dColumna;
    }

    public int getDFila() {
        return dFila;
    }

    public int getDColumna() {
        return dColumna;
    }

    // Sirve para impedir que el gusano se de la vuelta sobre si mismo
    public Direccion opuesta() {
        return switch (this) {
            case ARRIBA -> ABAJO;
            case ABAJO -> ARRIBA;
            case IZQUIERDA -> DERECHA;
            case DERECHA -> IZQUIERDA;
        };
    }

    public static Direccion desdeTecla(char tecla) {
        return switch (tecla) {
            case 'w' -> ARRIBA;
            case 's' -> ABAJO;
            case 'a' -> IZQUIERDA;
            case 'd' -> DERECHA;
            default -> throw new IllegalArgumentException("Tecla no valida: " + tecla);
        };
    }
}