package Proyecto_Poo_juego;

/** Cada nivel cambia el tamaño del tablero y la cantidad de piedras, configurable por YAML. */
public enum Dificultad {
    FACIL("Facil", 10, 10, 0),
    NORMAL("Normal", 12, 12, 4),
    DIFICIL("Dificil", 15, 15, 8);

    private String nombre;
    private int filas;
    private int columnas;
    private int obstaculos;

    Dificultad(String nombre, int filas, int columnas, int obstaculos) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
        this.obstaculos = obstaculos;
    }

    public static void aplicarConfiguracion(ConfiguracionYAML config) {
        for (Dificultad d : values()) {
            String prefijo = "dificultades." + d.name() + ".";
            d.nombre = config.getString(prefijo + "nombre", d.nombre);
            d.filas = config.getInt(prefijo + "filas", d.filas);
            d.columnas = config.getInt(prefijo + "columnas", d.columnas);
            d.obstaculos = config.getInt(prefijo + "obstaculos", d.obstaculos);
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getObstaculos() {
        return obstaculos;
    }
}
