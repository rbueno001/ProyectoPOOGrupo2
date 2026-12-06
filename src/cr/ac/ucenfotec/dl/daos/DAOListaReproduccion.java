package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class DAOListaReproduccion {

    public record ListaGuardada(int id, String nombre, String nombreUsuario, double calificacion) {
        @Override
        public String toString() {
            return nombre + " — " + nombreUsuario + " (★ "
                    + String.format("%.1f", calificacion) + ")";
        }
    }

    public List<ListaGuardada> listar(String nombreUsuario) throws Exception {
        String sql = """
                SELECT l.id, l.nombre, u.nombre_usuario,
                       COALESCE(ROUND(AVG(COALESCE(ca.promedio, 0)), 1), 0) AS calificacion
                FROM t_listas_reproduccion l
                JOIN t_usuarios u ON u.id = l.id_usuario
                LEFT JOIN t_lista_canciones lc ON lc.id_lista = l.id
                LEFT JOIN (
                    SELECT id_cancion, AVG(calificacion) AS promedio
                    FROM t_calificaciones
                    GROUP BY id_cancion
                ) ca ON ca.id_cancion = lc.id_cancion
                WHERE u.nombre_usuario = ?
                GROUP BY l.id, l.nombre, u.nombre_usuario, l.fecha_creacion
                ORDER BY l.fecha_creacion, l.id
                """;

        List<ListaGuardada> listas = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    listas.add(leerLista(resultado));
                }
            }
        }
        return listas;
    }

    public List<ListaGuardada> listarTodas() throws Exception {
        String sql = """
                SELECT l.id, l.nombre, u.nombre_usuario,
                       COALESCE(ROUND(AVG(COALESCE(ca.promedio, 0)), 1), 0) AS calificacion
                FROM t_listas_reproduccion l
                JOIN t_usuarios u ON u.id = l.id_usuario
                LEFT JOIN t_lista_canciones lc ON lc.id_lista = l.id
                LEFT JOIN (
                    SELECT id_cancion, AVG(calificacion) AS promedio
                    FROM t_calificaciones
                    GROUP BY id_cancion
                ) ca ON ca.id_cancion = lc.id_cancion
                GROUP BY l.id, l.nombre, u.nombre_usuario, l.fecha_creacion
                ORDER BY l.fecha_creacion, l.id
                """;
        List<ListaGuardada> listas = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                listas.add(leerLista(resultado));
            }
        }
        return listas;
    }

    private ListaGuardada leerLista(ResultSet resultado) throws Exception {
        return new ListaGuardada(
                resultado.getInt("id"),
                resultado.getString("nombre"),
                resultado.getString("nombre_usuario"),
                resultado.getDouble("calificacion"));
    }

    public List<String> listarRutasPorId(int idLista) throws Exception {
        String sql = """
                SELECT c.ruta_audio
                FROM t_lista_canciones lc
                JOIN t_canciones c ON c.id = lc.id_cancion
                WHERE lc.id_lista = ?
                ORDER BY lc.id_cancion
                """;
        List<String> rutas = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idLista);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    rutas.add(resultado.getString("ruta_audio"));
                }
            }
        }
        return rutas;
    }

    public void crear(String nombreUsuario, String nombreLista) throws Exception {
        String sql = """
                INSERT INTO t_listas_reproduccion (id_usuario, nombre)
                SELECT id, ? FROM t_usuarios WHERE nombre_usuario = ?
                """;

        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement insercion = conexion.prepareStatement(sql)) {
            insercion.setString(1, nombreLista);
            insercion.setString(2, nombreUsuario);
            if (insercion.executeUpdate() != 1) {
                throw new IllegalStateException("No se encontró el usuario.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException("Ya tienes una lista con ese nombre.", e);
            }
            throw e;
        }
    }

    public void agregarCancion(String nombreUsuario, int idLista, String rutaAudio)
            throws Exception {
        String sql = """
                INSERT INTO t_lista_canciones (id_lista, id_usuario, id_cancion)
                SELECT l.id, u.id, c.id
                FROM t_listas_reproduccion l
                JOIN t_usuarios u ON u.id = l.id_usuario
                JOIN t_compras co ON co.id_usuario = u.id
                JOIN t_canciones c ON c.id = co.id_cancion
                WHERE u.nombre_usuario = ? AND l.id = ? AND c.ruta_audio = ?
                """;

        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement insercion = conexion.prepareStatement(sql)) {
            insercion.setString(1, nombreUsuario);
            insercion.setInt(2, idLista);
            insercion.setString(3, rutaAudio);
            if (insercion.executeUpdate() != 1) {
                throw new IllegalStateException("Seleccione una lista propia y una canción comprada.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException("Esa canción ya está en la lista.", e);
            }
            throw e;
        }
    }

    public List<String> listarRutas(String nombreUsuario, int idLista) throws Exception {
        String sql = """
                SELECT c.ruta_audio
                FROM t_lista_canciones lc
                JOIN t_usuarios u ON u.id = lc.id_usuario
                JOIN t_canciones c ON c.id = lc.id_cancion
                WHERE u.nombre_usuario = ? AND lc.id_lista = ?
                ORDER BY lc.id_cancion
                """;

        List<String> rutas = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            consulta.setInt(2, idLista);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    rutas.add(resultado.getString("ruta_audio"));
                }
            }
        }
        return rutas;
    }
}
