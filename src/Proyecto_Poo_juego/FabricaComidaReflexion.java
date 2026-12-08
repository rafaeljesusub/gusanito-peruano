package Proyecto_Poo_juego;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrica dinamica de comidas usando Java Reflection (java.lang.reflect).
 * Carga las clases de comida por su nombre completo desde config.yml,
 * verifica en tiempo de ejecucion que hereden de Comida e instancia
 * dinamicamente el constructor Comida(Posicion) sin acoplar con 'new'.
 */
public class FabricaComidaReflexion {

    private final List<Class<? extends Comida>> clasesRegistradas = new ArrayList<>();
    private final List<Integer> pesos = new ArrayList<>();
    private int pesoTotal = 0;

    public FabricaComidaReflexion(List<String> nombresClases, List<Integer> pesosConfig) {
        for (int i = 0; i < nombresClases.size(); i++) {
            String nombreClase = nombresClases.get(i);
            int peso = (i < pesosConfig.size()) ? Math.max(0, pesosConfig.get(i)) : 10;
            registrarClase(nombreClase, peso);
        }
    }

    /**
     * Carga e inspecciona dinamicamente una clase usando Class.forName().
     */
    public final void registrarClase(String nombreCompleto, int peso) {
        try {
            Class<?> clazz = Class.forName(nombreCompleto);
            if (!Comida.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException(nombreCompleto + " no hereda de Comida");
            }
            Class<? extends Comida> subclaseComida = clazz.asSubclass(Comida.class);
            // Verifica que exista constructor publico con parametro Posicion
            subclaseComida.getDeclaredConstructor(Posicion.class);

            clasesRegistradas.add(subclaseComida);
            int pesoValido = Math.max(0, peso);
            pesos.add(pesoValido);
            pesoTotal += pesoValido;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            throw new IllegalStateException("Error de reflexion al registrar " + nombreCompleto, e);
        }
    }

    /**
     * Instancia una comida aleatoria invocando su constructor por reflexion.
     */
    public Comida crearAleatoria(Posicion posicion, Random azar) {
        if (clasesRegistradas.isEmpty()) {
            return new Aji(posicion);
        }
        if (pesoTotal <= 0) {
            Class<? extends Comida> elegida = clasesRegistradas.get(azar.nextInt(clasesRegistradas.size()));
            return instanciar(elegida, posicion);
        }
        int sorteo = azar.nextInt(pesoTotal);
        int acumulado = 0;
        Class<? extends Comida> elegida = clasesRegistradas.get(0);
        for (int i = 0; i < clasesRegistradas.size(); i++) {
            acumulado += pesos.get(i);
            if (sorteo < acumulado) {
                elegida = clasesRegistradas.get(i);
                break;
            }
        }
        return instanciar(elegida, posicion);
    }

    public Comida instanciar(Class<? extends Comida> claseComida, Posicion posicion) {
        try {
            Constructor<? extends Comida> ctor = claseComida.getDeclaredConstructor(Posicion.class);
            return ctor.newInstance(posicion);
        } catch (InstantiationException | IllegalAccessException
                | InvocationTargetException | NoSuchMethodException e) {
            throw new IllegalStateException("No se pudo instanciar por reflexion: " + claseComida.getName(), e);
        }
    }

    /**
     * Inspecciona por reflexion los metodos declarados en cada subclase de Comida.
     */
    public List<String> describirComidasRegistradas() {
        List<String> resumen = new ArrayList<>();
        for (int i = 0; i < clasesRegistradas.size(); i++) {
            Class<? extends Comida> c = clasesRegistradas.get(i);
            Method[] metodos = c.getDeclaredMethods();
            resumen.add(c.getSimpleName() + " (peso=" + pesos.get(i)
                    + "%, metodos=" + metodos.length + ")");
        }
        return resumen;
    }

    public int getCantidadClases() {
        return clasesRegistradas.size();
    }
}
