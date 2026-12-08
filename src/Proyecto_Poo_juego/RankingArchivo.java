package Proyecto_Poo_juego;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistencia: guarda el ranking en un archivo CSV (nombre,puntos)
 * y lo vuelve a leer cuando se abre el juego.
 */
public class RankingArchivo implements Persistible<Puntaje> {

    private final Path ruta;

    public RankingArchivo(String nombreArchivo) {
        this.ruta = Path.of(nombreArchivo);
    }

    @Override
    public void guardar(List<Puntaje> datos) throws IOException {
        List<String> lineas = datos.stream()
                .map(p -> p.nombre() + "," + p.puntos())
                .toList();
        Files.write(ruta, lineas, StandardCharsets.UTF_8);
    }

    @Override
    public List<Puntaje> cargar() throws IOException {
        List<Puntaje> lista = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return lista; // primera vez: todavia no hay archivo
        }
        for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
            // lastIndexOf por si el nombre del jugador tiene una coma
            int coma = linea.lastIndexOf(',');
            if (coma <= 0) {
                continue;
            }
            try {
                String nombre = linea.substring(0, coma);
                int puntos = Integer.parseInt(linea.substring(coma + 1).trim());
                lista.add(new Puntaje(nombre, puntos));
            } catch (NumberFormatException e) {
                // linea malograda: se ignora y seguimos con las demas
            }
        }
        return lista;
    }
}