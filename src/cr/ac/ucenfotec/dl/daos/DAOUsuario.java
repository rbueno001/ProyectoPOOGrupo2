package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;
import cr.ac.ucenfotec.dl.DBAccess;
import modelo.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;

public class DAOUsuario {

    public boolean existePorCedula(String cedula) throws Exception {
        return existePorCedula(cedula, null);
    }

    public boolean existePorCedula(String cedula, String usuarioActual) throws Exception {
        String sql = """
                SELECT 1 FROM t_usuarios
                WHERE cedula = ? AND (? IS NULL OR nombre_usuario <> ?)
                LIMIT 1
                """;
        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, cedula);
            statement.setString(2, usuarioActual);
            statement.setString(3, usuarioActual);

            try (ResultSet resultado = statement.executeQuery()) {
                return resultado.next();
            }
        }
    }

    public void insertarUsuario(Usuario usuario, String contraseniaHash) throws Exception {
        String sql = """
                INSERT INTO t_usuarios (
                    nombre_completo, fecha_nacimiento, nacionalidad, cedula,
                    avatar, correo_electronico, nombre_usuario, contrasenia
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, usuario.getNombreCompleto());
            statement.setObject(2, usuario.getFechaNacimiento());
            statement.setString(3, usuario.getNacionalidad());
            statement.setString(4, usuario.getCedula());
            statement.setString(5, usuario.getAvatar());
            statement.setString(6, usuario.getCorreoElectronico());
            statement.setString(7, usuario.getNombreUsuario());
            statement.setString(8, contraseniaHash);
            statement.executeUpdate();
        }
    }

    public ArrayList<Usuario> listarUsuarios() throws Exception {
        String sql = """
                SELECT nombre_completo, fecha_nacimiento, nacionalidad, cedula,
                       avatar, correo_electronico, nombre_usuario, contrasenia
                FROM t_usuarios
                ORDER BY id
                """;

        ArrayList<Usuario> usuarios = new ArrayList<>();
        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(new Usuario(
                        resultado.getString("nombre_completo"),
                        resultado.getObject("fecha_nacimiento", LocalDate.class),
                        resultado.getString("nacionalidad"),
                        resultado.getString("cedula"),
                        resultado.getString("avatar"),
                        resultado.getString("correo_electronico"),
                        resultado.getString("nombre_usuario"),
                        resultado.getString("contrasenia")));
            }
        }

        return usuarios;
    }

    public void actualizarPerfil(Usuario usuario, String nombreCompleto, String avatar)
            throws Exception {
        String sql = """
                UPDATE t_usuarios
                SET nombre_completo = ?, avatar = ?
                WHERE cedula = ? AND nombre_usuario = ?
                """;

        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, nombreCompleto);
            statement.setString(2, avatar);
            statement.setString(3, usuario.getCedula());
            statement.setString(4, usuario.getNombreUsuario());
            statement.executeUpdate();
        }
    }

    public void actualizarPerfil(Usuario actual, Usuario editado) throws Exception {
        String sql = """
                UPDATE t_usuarios
                SET nombre_completo = ?, fecha_nacimiento = ?, nacionalidad = ?, cedula = ?,
                    avatar = ?, correo_electronico = ?, nombre_usuario = ?, contrasenia = ?
                WHERE nombre_usuario = ? AND BINARY contrasenia = BINARY ?
                """;

        DBAccess conexion = Connector.getConnection();
        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, editado.getNombreCompleto());
            statement.setObject(2, editado.getFechaNacimiento());
            statement.setString(3, editado.getNacionalidad());
            statement.setString(4, editado.getCedula());
            statement.setString(5, editado.getAvatar());
            statement.setString(6, editado.getCorreoElectronico());
            statement.setString(7, editado.getNombreUsuario());
            statement.setString(8, editado.getContrasenia());
            statement.setString(9, actual.getNombreUsuario());
            statement.setString(10, actual.getContrasenia());
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("La cuenta cambió. Vuelva a iniciar sesión.");
            }
        }
    }
}
