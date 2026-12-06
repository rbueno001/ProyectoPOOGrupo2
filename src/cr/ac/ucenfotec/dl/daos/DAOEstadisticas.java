package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;
import excepciones.CancionNoCompradaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class DAOEstadisticas {

    public record Ranking(String categoria, String titulo, String detalle, long total, double promedio) {
        @Override
        public String toString() {
            return titulo + " — " + detalle + " (" + total + ")";
        }
    }

    public double calificar(String nombreUsuario, String rutaAudio, double calificacion) throws Exception {
        try (Connection conexion = Connector.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                String sqlCompra = """
                        SELECT c.id
                        FROM t_compras co
                        JOIN t_usuarios u ON u.id = co.id_usuario
                        JOIN t_canciones c ON c.id = co.id_cancion
                        WHERE u.nombre_usuario = ? AND c.ruta_audio = ?
                        FOR UPDATE
                        """;
                int idCancion;
                int idUsuario;
                try (PreparedStatement consulta = conexion.prepareStatement(sqlCompra)) {
                    consulta.setString(1, nombreUsuario);
                    consulta.setString(2, rutaAudio);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new CancionNoCompradaException();
                        }
                        idCancion = resultado.getInt("id");
                    }
                }

                try (PreparedStatement consulta = conexion.prepareStatement(
                        "SELECT id FROM t_usuarios WHERE nombre_usuario = ?")) {
                    consulta.setString(1, nombreUsuario);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException("No se encontró el usuario.");
                        }
                        idUsuario = resultado.getInt("id");
                    }
                }

                String sqlCalificar = """
                        INSERT INTO t_calificaciones (id_usuario, id_cancion, calificacion)
                        VALUES (?, ?, ?)
                        ON DUPLICATE KEY UPDATE calificacion = VALUES(calificacion)
                        """;
                try (PreparedStatement actualizacion = conexion.prepareStatement(sqlCalificar)) {
                    actualizacion.setInt(1, idUsuario);
                    actualizacion.setInt(2, idCancion);
                    actualizacion.setBigDecimal(3, BigDecimal.valueOf(calificacion));
                    actualizacion.executeUpdate();
                }

                double promedio;
                try (PreparedStatement consulta = conexion.prepareStatement(
                        "SELECT ROUND(AVG(calificacion), 1) FROM t_calificaciones WHERE id_cancion = ?")) {
                    consulta.setInt(1, idCancion);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        resultado.next();
                        promedio = resultado.getDouble(1);
                    }
                }
                conexion.commit();
                return promedio;
            } catch (Exception error) {
                try {
                    conexion.rollback();
                } catch (Exception errorAlRevertir) {
                    error.addSuppressed(errorAlRevertir);
                }
                throw error;
            }
        }
    }

    public void registrarReproduccion(String rutaAudio) throws Exception {
        String sql = "UPDATE t_canciones SET reproducciones = reproducciones + 1 WHERE ruta_audio = ?";
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement actualizacion = conexion.prepareStatement(sql)) {
            actualizacion.setString(1, rutaAudio);
            if (actualizacion.executeUpdate() != 1) {
                throw new IllegalStateException("No se encontró la canción para registrar su reproducción.");
            }
        }
    }

    public List<Ranking> topTres() throws Exception {
        List<Ranking> top = new ArrayList<>();
        top.addAll(consultar("Más compradas", """
                SELECT c.titulo, c.artista, COUNT(*) AS total
                FROM t_compras co
                JOIN t_canciones c ON c.id = co.id_cancion
                GROUP BY c.id, c.titulo, c.artista
                ORDER BY total DESC, c.titulo
                LIMIT 3
                """, false));
        top.addAll(consultar("Mejor calificadas", """
                SELECT c.titulo, c.artista, COUNT(*) AS total, AVG(ca.calificacion) AS promedio
                FROM t_calificaciones ca
                JOIN t_canciones c ON c.id = ca.id_cancion
                GROUP BY c.id, c.titulo, c.artista
                ORDER BY promedio DESC, total DESC, c.titulo
                LIMIT 3
                """, true));
        top.addAll(consultar("Más incluidas en listas", """
                SELECT c.titulo, c.artista, COUNT(*) AS total
                FROM t_lista_canciones lc
                JOIN t_canciones c ON c.id = lc.id_cancion
                GROUP BY c.id, c.titulo, c.artista
                ORDER BY total DESC, c.titulo
                LIMIT 3
                """, false));
        return List.copyOf(top);
    }

    private List<Ranking> consultar(String categoria, String sql, boolean incluirPromedio) throws Exception {
        List<Ranking> resultados = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                double promedio = incluirPromedio
                        ? BigDecimal.valueOf(resultado.getDouble("promedio"))
                                .setScale(1, RoundingMode.HALF_UP).doubleValue()
                        : 0;
                long total = resultado.getLong("total");
                String detalle = resultado.getString("artista");
                String titulo = resultado.getString("titulo");
                resultados.add(new Ranking(categoria, titulo, detalle, total, promedio));
            }
        }
        return resultados;
    }
}
