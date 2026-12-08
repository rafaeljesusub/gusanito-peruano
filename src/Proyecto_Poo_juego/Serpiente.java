package Proyecto_Poo_juego;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;

/**
 * El gusano. Su cuerpo es una Deque de posiciones: la cabeza esta al inicio
 * y la cola al final. Avanzar = agregar una cabeza nueva y quitar la cola
 * (si esta creciendo, no se quita la cola y por eso el gusano se alarga).
 * El cuerpo es privado: solo se modifica con los metodos de esta clase (encapsulamiento).
 */
public class Serpiente {

    private final Deque<Posicion> cuerpo = new ArrayDeque<>();
    private Direccion direccion;
    private int crecimientoPendiente = 0;

    public Serpiente(Posicion inicio, Direccion direccion) {
        this.direccion = direccion;
        cuerpo.addFirst(inicio);

        // El gusano empieza con 3 segmentos: la cabeza y 2 detras
        Posicion actual = inicio;
        for (int i = 0; i < 2; i++) {
            actual = actual.mover(direccion.opuesta());
            cuerpo.addLast(actual);
        }
    }

    public void cambiarDireccion(Direccion nueva) {
        // No se puede ir directo hacia atras
        if (nueva != direccion.opuesta()) {
            direccion = nueva;
        }
    }

    public void mover() {
        Posicion nuevaCabeza = getCabeza().mover(direccion);
        cuerpo.addFirst(nuevaCabeza);

        if (crecimientoPendiente > 0) {
            crecimientoPendiente--;
        } else {
            cuerpo.removeLast();
        }
    }

    public void crecer(int segmentos) {
        crecimientoPendiente += segmentos;
    }

    public void encoger(int segmentos) {
        // Minimo 2 segmentos para que el gusano no desaparezca
        for (int i = 0; i < segmentos && cuerpo.size() > 2; i++) {
            cuerpo.removeLast();
        }
    }

    public boolean ocupa(Posicion posicion) {
        return cuerpo.contains(posicion);
    }

    // Si la cabeza aparece mas de una vez en el cuerpo, se mordio
    public boolean chocaConsigo() {
        Posicion cabeza = getCabeza();
        return cuerpo.stream().filter(p -> p.equals(cabeza)).count() > 1;
    }

    public Posicion getCabeza() {
        return cuerpo.peekFirst();
    }

    public int getLongitud() {
        return cuerpo.size();
    }

    public Collection<Posicion> getCuerpo() {
        return Collections.unmodifiableCollection(cuerpo);
    }
}