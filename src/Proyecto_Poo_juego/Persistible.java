package Proyecto_Poo_juego;
import java.io.IOException;
import java.util.List;

/**
 * Contrato para cualquier clase que guarde y cargue datos.
 * Hoy lo usamos con un archivo CSV, pero mañana podria ser una base de datos
 * sin tocar el resto del juego.
 */
public interface Persistible<T> {
    void guardar(List<T> datos) throws IOException;

    List<T> cargar() throws IOException;
}