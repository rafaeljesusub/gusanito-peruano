package Proyecto_Poo_juego;
/** Comida rara y premiada: +30 puntos y el gusano crece 2. */
public final class CuyDorado extends Comida {

    public CuyDorado(Posicion posicion) {
        super(posicion);
    }

    @Override
    public int aplicarEfecto(Serpiente serpiente) {
        serpiente.crecer(2);
        return 30;
    }

    @Override
    public String getMensaje() {
        return "Cuy dorado, que festin! +30";
    }

    @Override
    public char simbolo() {
        return 'C';
    }
}
