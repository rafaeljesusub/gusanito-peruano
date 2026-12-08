package Proyecto_Poo_juego;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lee la configuracion del juego desde un archivo YAML (config.yml).
 * Permite ajustar dificultades, probabilidades de comida y rutas de persistencia
 * sin recompilar el codigo Java.
 */
public class ConfiguracionYAML {

    private final Map<String, String> propiedades = new LinkedHashMap<>();
    private final List<String> clasesComida = new ArrayList<>();
    private final List<Integer> pesosComida = new ArrayList<>();

    public ConfiguracionYAML(String rutaArchivo) {
        cargarPorDefecto();
        Path path = Path.of(rutaArchivo);
        if (Files.exists(path)) {
            try {
                parsearYaml(Files.readAllLines(path, StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.out.println("Aviso: No se pudo leer " + rutaArchivo + ", usando valores por defecto.");
            }
        }
    }

    private void cargarPorDefecto() {
        propiedades.put("juego.titulo", "EL GUSANITO PERUANO");
        propiedades.put("juego.top_ranking", "5");
        propiedades.put("persistencia.modo", "jdbc");
        propiedades.put("persistencia.archivo_csv", "ranking.csv");
        propiedades.put("persistencia.jdbc_url", "jdbc:h2:./ranking_db;AUTO_SERVER=TRUE");
        propiedades.put("persistencia.jdbc_usuario", "sa");
        propiedades.put("persistencia.jdbc_password", "");

        propiedades.put("dificultades.FACIL.nombre", "Facil");
        propiedades.put("dificultades.FACIL.filas", "10");
        propiedades.put("dificultades.FACIL.columnas", "10");
        propiedades.put("dificultades.FACIL.obstaculos", "0");

        propiedades.put("dificultades.NORMAL.nombre", "Normal");
        propiedades.put("dificultades.NORMAL.filas", "12");
        propiedades.put("dificultades.NORMAL.columnas", "12");
        propiedades.put("dificultades.NORMAL.obstaculos", "4");

        propiedades.put("dificultades.DIFICIL.nombre", "Dificil");
        propiedades.put("dificultades.DIFICIL.filas", "15");
        propiedades.put("dificultades.DIFICIL.columnas", "15");
        propiedades.put("dificultades.DIFICIL.obstaculos", "8");

        clasesComida.add("Proyecto_Poo_juego.Aji");
        pesosComida.add(65);
        clasesComida.add("Proyecto_Poo_juego.CuyDorado");
        pesosComida.add(20);
        clasesComida.add("Proyecto_Poo_juego.ChifleQuemado");
        pesosComida.add(15);
    }

    private void parsearYaml(List<String> lineas) {
        String seccion = "";
        String subseccion = "";
        List<String> clasesLeidas = new ArrayList<>();
        List<Integer> pesosLeidos = new ArrayList<>();
        String claseActual = null;
        int pesoActual = 0;
        boolean enListaComidas = false;

        for (String raw : lineas) {
            String linea = raw.replaceAll("#.*$", "").stripTrailing();
            if (linea.isBlank()) {
                continue;
            }
            int indent = 0;
            while (indent < linea.length() && linea.charAt(indent) == ' ') {
                indent++;
            }
            String contenido = linea.trim();

            if (contenido.startsWith("- ")) {
                enListaComidas = true;
                if (claseActual != null) {
                    clasesLeidas.add(claseActual);
                    pesosLeidos.add(pesoActual);
                }
                claseActual = null;
                pesoActual = 10;
                contenido = contenido.substring(2).trim();
            }

            int dosPuntos = contenido.indexOf(':');
            if (dosPuntos <= 0) {
                continue;
            }
            String clave = contenido.substring(0, dosPuntos).trim();
            String valor = quitarComillas(contenido.substring(dosPuntos + 1).trim());

            if (enListaComidas && indent >= 2) {
                if (clave.equals("clase")) {
                    claseActual = valor;
                } else if (clave.equals("peso")) {
                    pesoActual = Integer.parseInt(valor);
                }
                continue;
            }

            if (valor.isEmpty()) {
                if (indent == 0) {
                    seccion = clave;
                    subseccion = "";
                    enListaComidas = clave.equals("comidas");
                } else if (indent == 2) {
                    subseccion = clave;
                }
            } else {
                enListaComidas = false;
                String llaveCompleta = subseccion.isEmpty()
                        ? seccion + "." + clave
                        : seccion + "." + subseccion + "." + clave;
                propiedades.put(llaveCompleta, valor);
            }
        }

        if (claseActual != null) {
            clasesLeidas.add(claseActual);
            pesosLeidos.add(pesoActual);
        }
        if (!clasesLeidas.isEmpty()) {
            clasesComida.clear();
            clasesComida.addAll(clasesLeidas);
            pesosComida.clear();
            pesosComida.addAll(pesosLeidos);
        }
    }

    private String quitarComillas(String s) {
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    public String getString(String clave, String defecto) {
        return propiedades.getOrDefault(clave, defecto);
    }

    public int getInt(String clave, int defecto) {
        String val = propiedades.get(clave);
        if (val == null) {
            return defecto;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    public List<String> getClasesComida() {
        return List.copyOf(clasesComida);
    }

    public List<Integer> getPesosComida() {
        return List.copyOf(pesosComida);
    }
}
