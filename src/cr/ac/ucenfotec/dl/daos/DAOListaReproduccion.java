package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class DAOListaReproduccion {

    public record ListaGuardada(int id, String nombre) {
        @Override
        public String toString() {
            return nombre;
        }
    }

    public List<ListaGuardada> listar(String nombreUsuario) throws Exception {
        String sql = """
                SELECT l.id, l.nombre
                FROM t_listas_reproduccion l
                JOIN t_usuarios u ON u.id = l.id_usuario
                WHERE u.nombre_usuario = ?
                ORDER BY l.fecha_creacion, l.id
                """;

        List<ListaGuardada> listas = new ArrayList<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    listas.add(new ListaGuardada(resultado.getInt("id"), resultado.getString("nombre")));
                }
            }
        }
        return listas;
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
