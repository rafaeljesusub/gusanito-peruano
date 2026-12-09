import java.util.Objects;

public class AlimentoSellado {
    private final String nombre;
    private final int puntosBase;
    private final int octogonos;
    private final boolean sellado;
    private final int penalizacionPuntos;

    public AlimentoSellado(String nombre, int puntosBase, int octogonos, boolean sellado, int penalizacionPuntos) {
        this.nombre = Objects.requireNonNullElse(nombre, "Alimento Sellado").trim();
        this.puntosBase = puntosBase;
        this.octogonos = Math.max(0, octogonos);
        this.sellado = sellado;
        this.penalizacionPuntos = Math.max(0, penalizacionPuntos);
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntosBase() {
        return puntosBase;
    }

    public int getOctogonos() {
        return octogonos;
    }

    public boolean isSellado() {
        return sellado;
    }

    public int getPenalizacionPuntos() {
        return penalizacionPuntos;
    }

    public int calcularPuntajeEfectivo() {
        if (!sellado) {
            return puntosBase;
        }
        int ajuste = penalizacionPuntos > 0 ? penalizacionPuntos : octogonos * 5;
        return Math.max(0, puntosBase - ajuste);
    }

    public String resumenEstado() {
        return sellado
                ? nombre + " [SELLADO - Octogonos: " + octogonos + ", Neto: " + calcularPuntajeEfectivo() + "]"
                : nombre + " [SIN SELLO - Neto: " + calcularPuntajeEfectivo() + "]";
    }
}
