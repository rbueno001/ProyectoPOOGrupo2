package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;
import cr.ac.ucenfotec.dl.DBAccess;
import modelo.Album;
import modelo.Cancion;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DAOCancion {

    public void insertarCancion(Cancion cancion) throws Exception {
        String sql = """
                INSERT INTO t_canciones (
                    titulo, genero, artista, tipo_artista, compositor,
                    fecha_lanzamiento, album, precio, ruta_audio, duracion_segundos, ruta_portada
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        DBAccess conexion = Connector.getConnection();
        Album album = cancion.getAlbum();
        String caratula = album == null ? null : album.getCaratula();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, cancion.getTitulo());
            statement.setString(2, cancion.getGenero());
            statement.setString(3, cancion.getArtista());
            statement.setString(4, cancion.getTipoArtista());
            statement.setString(5, cancion.getCompositor());
            statement.setDate(6, Date.valueOf(cancion.getFechaLanzamiento()));
            statement.setString(7, album == null ? null : album.getNombre());
            statement.setBigDecimal(8, BigDecimal.valueOf(cancion.getPrecio()));
            statement.setString(9, cancion.getRutaAudio());
            statement.setInt(10, cancion.getDuracionSegundos());
            statement.setString(11, caratula == null || caratula.isBlank() ? null : caratula);
            statement.executeUpdate();
        }
    }

    public void actualizarCancion(Cancion cancion) throws Exception {
        String sql = """
                UPDATE t_canciones
                SET titulo = ?, genero = ?, artista = ?, tipo_artista = ?, compositor = ?,
                    fecha_lanzamiento = ?, album = ?, precio = ?, ruta_portada = ?
                WHERE ruta_audio = ?
                """;

        DBAccess conexion = Connector.getConnection();
        Album album = cancion.getAlbum();
        String caratula = album == null ? null : album.getCaratula();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, cancion.getTitulo());
            statement.setString(2, cancion.getGenero());
            statement.setString(3, cancion.getArtista());
            statement.setString(4, cancion.getTipoArtista());
            statement.setString(5, cancion.getCompositor());
            statement.setDate(6, Date.valueOf(cancion.getFechaLanzamiento()));
            statement.setString(7, album == null ? null : album.getNombre());
            statement.setBigDecimal(8, BigDecimal.valueOf(cancion.getPrecio()));
            statement.setString(9, caratula == null || caratula.isBlank() ? null : caratula);
            statement.setString(10, cancion.getRutaAudio());
            if (statement.executeUpdate() == 0) {
                try (PreparedStatement consulta = conexion.prepararStatement(
                        "SELECT 1 FROM t_canciones WHERE ruta_audio = ?")) {
                    consulta.setString(1, cancion.getRutaAudio());
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException("No se encontró la canción guardada.");
                        }
                    }
                }
            }
        }
    }

    public List<Cancion> listarCanciones() throws Exception {
        String sql = """
                SELECT c.titulo, c.genero, c.artista, c.tipo_artista, c.compositor,
                       c.fecha_lanzamiento, c.album, c.precio, c.ruta_audio,
                       c.duracion_segundos, c.ruta_portada,
                       COALESCE((SELECT ROUND(AVG(ca.calificacion), 1)
                                 FROM t_calificaciones ca WHERE ca.id_cancion = c.id), 0) AS promedio
                FROM t_canciones c
                ORDER BY c.id
                """;

        List<Cancion> canciones = new ArrayList<>();
        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                String nombreAlbum = resultado.getString("album");
                String rutaPortada = resultado.getString("ruta_portada");
                Album album = nombreAlbum == null ? null
                        : new Album(nombreAlbum, rutaPortada == null ? "" : rutaPortada);

                canciones.add(new Cancion(
                        resultado.getString("titulo"),
                        resultado.getString("genero"),
                        resultado.getString("artista"),
                        resultado.getString("tipo_artista"),
                        resultado.getString("compositor"),
                        resultado.getDate("fecha_lanzamiento").toString(),
                        album,
                        resultado.getDouble("promedio"),
                        resultado.getBigDecimal("precio").doubleValue(),
                        resultado.getInt("duracion_segundos"),
                        resultado.getString("ruta_audio")
                ));
            }
        }

        return canciones;
    }
}
