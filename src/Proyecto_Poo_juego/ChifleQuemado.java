package Proyecto_Poo_juego;
/** Comida mala: -5 puntos y el gusano se achica 1 segmento. */
public final class ChifleQuemado extends Comida {

    public ChifleQuemado(Posicion posicion) {
        super(posicion);
    }

    @Override
    public int aplicarEfecto(Serpiente serpiente) {
        serpiente.encoger(1);
        return -5;
    }

    @Override
    public String getMensaje() {
        return "Chifle quemado... puaj! -5";
    }

    @Override
    public char simbolo() {
        return 'X';
    }
}