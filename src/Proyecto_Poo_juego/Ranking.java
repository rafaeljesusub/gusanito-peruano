package Proyecto_Poo_juego;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Clase generica: funciona con cualquier T que se pueda comparar.
 * Aqui la usamos con Puntaje, pero serviria igual con otra cosa.
 */
public class Ranking<T extends Comparable<T>> {

    private final List<T> registros = new ArrayList<>();

    public void agregar(T item) {
        registros.add(item);
    }

    public void agregarTodos(List<T> items) {
        registros.addAll(items);
    }

    // Stream: ordena de mayor a menor y se queda con los primeros n
    public List<T> top(int n) {
        return registros.stream()
                .sorted(Comparator.reverseOrder())
                .limit(n)
                .toList();
    }

    public List<T> getRegistros() {
        return List.copyOf(registros);
    }

    public boolean estaVacio() {
        return registros.isEmpty();
    }
}