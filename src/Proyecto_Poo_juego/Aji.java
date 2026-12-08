package Proyecto_Poo_juego;
/** Comida normal: +10 puntos y el gusano crece 1. */
public final class Aji extends Comida {

    public Aji(Posicion posicion) {
        super(posicion);
    }

    @Override
    public int aplicarEfecto(Serpiente serpiente) {
        serpiente.crecer(1);
        return 10;
    }

    @Override
    public String getMensaje() {
        return "Rico aji! +10";
    }

    @Override
    public char simbolo() {
        return 'A';
    }
}