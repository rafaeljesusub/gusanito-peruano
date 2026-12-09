import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class RankingJDBC {

    public static class EntradaRanking {
        private final String jugador;
        private final int puntaje;

        public EntradaRanking(String jugador, int puntaje) {
            this.jugador = Objects.requireNonNullElse(jugador, "Anonimo").trim();
            this.puntaje = puntaje;
        }

        public String getJugador() {
            return jugador;
        }

        public int getPuntaje() {
            return puntaje;
        }
    }

    private final String jdbcUrl;
    private final String usuario;
    private final String clave;
    private final Path rutaCsv;

    public RankingJDBC(String jdbcUrl, String usuario, String clave, String rutaCsv) {
        this.jdbcUrl = jdbcUrl;
        this.usuario = usuario;
        this.clave = clave;
        this.rutaCsv = Paths.get(Objects.requireNonNullElse(rutaCsv, "ranking_fallback.csv"));
    }

    public void guardarPuntaje(String jugador, int puntaje) {
        EntradaRanking entrada = new EntradaRanking(jugador, puntaje);
        try {
            guardarEnJdbc(entrada);
        } catch (SQLException ex) {
            guardarEnCsv(entrada);
        }
    }

    public List<EntradaRanking> obtenerTopRanking(int limite) {
        int max = Math.max(1, limite);
        List<EntradaRanking> resultado;
        try {
            resultado = leerDesdeJdbc(max);
        } catch (SQLException ex) {
            resultado = leerDesdeCsv(max);
        }
        resultado.sort(Comparator.comparingInt(EntradaRanking::getPuntaje).reversed());
        return resultado.size() > max ? resultado.subList(0, max) : resultado;
    }

    private void guardarEnJdbc(EntradaRanking entrada) throws SQLException {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new SQLException("URL JDBC no configurada");
        }
        String crearTabla = "CREATE TABLE IF NOT EXISTS ranking ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "jugador VARCHAR(100) NOT NULL, "
                + "puntaje INTEGER NOT NULL)";
        String insertar = "INSERT INTO ranking (jugador, puntaje) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, usuario, clave);
             Statement stmt = conn.createStatement();
             PreparedStatement ps = conn.prepareStatement(insertar)) {
            stmt.execute(crearTabla);
            ps.setString(1, entrada.getJugador());
            ps.setInt(2, entrada.getPuntaje());
            ps.executeUpdate();
        }
    }

    private List<EntradaRanking> leerDesdeJdbc(int limite) throws SQLException {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new SQLException("URL JDBC no configurada");
        }
        String consulta = "SELECT jugador, puntaje FROM ranking ORDER BY puntaje DESC LIMIT ?";
        List<EntradaRanking> lista = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(jdbcUrl, usuario, clave);
             PreparedStatement ps = conn.prepareStatement(consulta)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new EntradaRanking(rs.getString("jugador"), rs.getInt("puntaje")));
                }
            }
        }
        return lista;
    }

    private void guardarEnCsv(EntradaRanking entrada) {
        try {
            if (rutaCsv.getParent() != null) {
                Files.createDirectories(rutaCsv.getParent());
            }
            boolean existe = Files.exists(rutaCsv);
            try (BufferedWriter writer = Files.newBufferedWriter(
                    rutaCsv,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                if (!existe) {
                    writer.write("jugador,puntaje");
                    writer.newLine();
                }
                writer.write(escaparCsv(entrada.getJugador()) + "," + entrada.getPuntaje());
                writer.newLine();
            }
        } catch (IOException ioEx) {
            throw new IllegalStateException("Error al escribir respaldo CSV en " + rutaCsv, ioEx);
        }
    }

    private List<EntradaRanking> leerDesdeCsv(int limite) {
        List<EntradaRanking> lista = new ArrayList<>();
        if (!Files.exists(rutaCsv)) {
            return lista;
        }
        try (BufferedReader reader = Files.newBufferedReader(rutaCsv, StandardCharsets.UTF_8)) {
            String linea;
            boolean primeraLinea = true;
            while ((linea = reader.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().startsWith("jugador,puntaje")) {
                        continue;
                    }
                }
                String[] partes = linea.split(",", 2);
                if (partes.length == 2) {
                    try {
                        String jugador = desescaparCsv(partes[0]);
                        int puntaje = Integer.parseInt(partes[1].trim());
                        lista.add(new EntradaRanking(jugador, puntaje));
                    } catch (NumberFormatException ignored) {
                        // Ignora líneas con puntaje inválido
                    }
                }
            }
        } catch (IOException ioEx) {
            throw new IllegalStateException("Error al leer respaldo CSV desde " + rutaCsv, ioEx);
        }
        lista.sort(Comparator.comparingInt(EntradaRanking::getPuntaje).reversed());
        return lista.size() > limite ? lista.subList(0, limite) : lista;
    }

    private String escaparCsv(String valor) {
        String limpio = valor.replace("\"", "\"\"");
        if (limpio.contains(",") || limpio.contains("\"") || limpio.contains("\n")) {
            return "\"" + limpio + "\"";
        }
        return limpio;
    }

    private String desescaparCsv(String valor) {
        String t = valor.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            return t.substring(1, t.length() - 1).replace("\"\"", "\"");
        }
        return t;
    }
}
