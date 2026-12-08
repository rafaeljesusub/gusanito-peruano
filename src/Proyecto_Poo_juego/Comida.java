package Proyecto_Poo_juego;
/**
 * Clase abstracta: no existe "comida a secas", siempre es una comida concreta.
 * Es sealed: solo las 3 clases de abajo pueden heredar de ella.
 * Cada tipo de comida redefine aplicarEfecto() a su manera (polimorfismo).
 */
public abstract sealed class Comida implements Dibujable
        permits Aji, CuyDorado, ChifleQuemado {

    private final Posicion posicion;

    protected Comida(Posicion posicion) {
        this.posicion = posicion;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    /** Aplica el efecto sobre el gusano y devuelve los puntos que gana (o pierde). */
    public abstract int aplicarEfecto(Serpiente serpiente);

    public abstract String getMensaje();
}