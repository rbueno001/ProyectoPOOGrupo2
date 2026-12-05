package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;
import cr.ac.ucenfotec.dl.DBAccess;
import modelo.Administrador;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DAOAdministrador {

    public void insertarAdministrador(Administrador administrador, String contraseniaHash)
            throws Exception {
        String sql = """
                INSERT INTO t_administradores (
                    id, nombre_completo, correo_electronico, nombre_usuario, contrasenia
                ) VALUES (1, ?, ?, ?, ?)
                """;

        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql)) {
            statement.setString(1, administrador.getNombreCompleto());
            statement.setString(2, administrador.getCorreoElectronico());
            statement.setString(3, administrador.getNombreUsuario());
            statement.setString(4, contraseniaHash);
            statement.executeUpdate();
        }
    }

    public Administrador buscarAdministrador() throws Exception {
        String sql = """
                SELECT nombre_completo, correo_electronico, nombre_usuario, contrasenia
                FROM t_administradores
                WHERE id = 1
                """;

        DBAccess conexion = Connector.getConnection();

        try (PreparedStatement statement = conexion.prepararStatement(sql);
             ResultSet resultado = statement.executeQuery()) {
            if (!resultado.next()) {
                return null;
            }

            return new Administrador(
                    resultado.getString("nombre_completo"),
                    resultado.getString("correo_electronico"),
                    resultado.getString("nombre_usuario"),
                    resultado.getString("contrasenia"));
        }
    }
}