package Proyecto_Poo_juego;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistencia del ranking mediante JDBC (java.sql).
 * Implementa la misma interfaz Persistible<Puntaje> que RankingArchivo,
 * demostrando polimorfismo e inversion de dependencias.
 * Si el driver JDBC (ej. H2 o SQLite) no esta en el classpath, delega
 * automaticamente al respaldo CSV sin interrumpir el juego.
 */
public class RankingJDBC implements Persistible<Puntaje> {

    private final String url;
    private final String usuario;
    private final String password;
    private final RankingArchivo respaldoCsv;
    private boolean jdbcDisponible;

    public RankingJDBC(String url, String usuario, String password, String archivoRespaldo) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
        this.respaldoCsv = new RankingArchivo(archivoRespaldo);
        this.jdbcDisponible = inicializarTabla();
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    private boolean inicializarTabla() {
        String sql = """
                CREATE TABLE IF NOT EXISTS puntajes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(50) NOT NULL,
                    puntos INT NOT NULL
                )
                """;
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public void guardar(List<Puntaje> datos) throws IOException {
        if (!jdbcDisponible) {
            respaldoCsv.guardar(datos);
            return;
        }
        String limpiarSql = "DELETE FROM puntajes";
        String insertarSql = "INSERT INTO puntajes (nombre, puntos) VALUES (?, ?)";
        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (Statement del = conn.createStatement();
                 PreparedStatement ps = conn.prepareStatement(insertarSql)) {
                del.executeUpdate(limpiarSql);
                for (Puntaje p : datos) {
                    ps.setString(1, p.nombre());
                    ps.setInt(2, p.puntos());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new IOException("Error JDBC al guardar ranking: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Puntaje> cargar() throws IOException {
        if (!jdbcDisponible) {
            return respaldoCsv.cargar();
        }
        List<Puntaje> lista = new ArrayList<>();
        String sql = "SELECT nombre, puntos FROM puntajes ORDER BY puntos DESC";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Puntaje(rs.getString("nombre"), rs.getInt("puntos")));
            }
        } catch (SQLException e) {
            throw new IOException("Error JDBC al cargar ranking: " + e.getMessage(), e);
        }
        return lista;
    }

    public boolean isJdbcDisponible() {
        return jdbcDisponible;
    }
}
