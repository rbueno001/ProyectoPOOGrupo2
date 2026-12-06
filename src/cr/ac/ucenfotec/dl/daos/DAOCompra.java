package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.dl.Connector;
import excepciones.CompraDuplicadaException;
import excepciones.SaldoInsuficienteException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class DAOCompra {

    public Set<String> listarRutasCompradas(String nombreUsuario) throws Exception {
        String sql = """
                SELECT c.ruta_audio
                FROM t_compras co
                JOIN t_usuarios u ON u.id = co.id_usuario
                JOIN t_canciones c ON c.id = co.id_cancion
                WHERE u.nombre_usuario = ?
                """;

        Set<String> rutas = new HashSet<>();
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    rutas.add(resultado.getString("ruta_audio"));
                }
            }
        }

        return rutas;
    }

    public BigDecimal comprarCancion(String nombreUsuario, String rutaAudio) throws Exception {
        try (Connection conexion = Connector.abrirConexion()) {
            conexion.setAutoCommit(false);

            try {
                int idUsuario;
                BigDecimal saldo;

                String sqlUsuario = """
                        SELECT id, saldo
                        FROM t_usuarios
                        WHERE nombre_usuario = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement consulta = conexion.prepareStatement(sqlUsuario)) {
                    consulta.setString(1, nombreUsuario);

                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException("No se encontró el usuario.");
                        }

                        idUsuario = resultado.getInt("id");
                        saldo = resultado.getBigDecimal("saldo");
                    }

                }

                int idCancion;
                BigDecimal precio;

                String sqlCancion = """
                        SELECT id, precio
                        FROM t_canciones
                        WHERE ruta_audio = ?
                        """;

                try (PreparedStatement consulta = conexion.prepareStatement(sqlCancion)) {
                    consulta.setString(1, rutaAudio);

                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException(
                                    "Esta canción todavía no está disponible para compra.");
                        }

                        idCancion = resultado.getInt("id");
                        precio = resultado.getBigDecimal("precio");
                    }
                }

                String sqlCompraExistente = """
                        SELECT 1
                        FROM t_compras
                        WHERE id_usuario = ? AND id_cancion = ?
                        """;

                try (PreparedStatement consulta = conexion.prepareStatement(sqlCompraExistente)) {
                    consulta.setInt(1, idUsuario);
                    consulta.setInt(2, idCancion);

                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (resultado.next()) {
                            throw new CompraDuplicadaException();
                        }
                    }
                }

                if (saldo.compareTo(precio) < 0) {
                    throw new SaldoInsuficienteException();
                }

                BigDecimal saldoNuevo = saldo.subtract(precio);

                String sqlCompra = """
                        INSERT INTO t_compras (id_usuario, id_cancion, precio_pagado)
                        VALUES (?, ?, ?)
                        """;

                try (PreparedStatement insercion = conexion.prepareStatement(sqlCompra)) {
                    insercion.setInt(1, idUsuario);
                    insercion.setInt(2, idCancion);
                    insercion.setBigDecimal(3, precio);
                    insercion.executeUpdate();
                }

                String sqlSaldo = "UPDATE t_usuarios SET saldo = ? WHERE id = ?";

                try (PreparedStatement actualizacion = conexion.prepareStatement(sqlSaldo)) {
                    actualizacion.setBigDecimal(1, saldoNuevo);
                    actualizacion.setInt(2, idUsuario);
                    actualizacion.executeUpdate();
                }

                conexion.commit();
                return saldoNuevo;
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

    public BigDecimal obtenerSaldo(String nombreUsuario) throws Exception {
        String sql = "SELECT saldo FROM t_usuarios WHERE nombre_usuario = ?";
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalStateException("No se encontró el usuario.");
                }
                return resultado.getBigDecimal("saldo");
            }
        }
    }

    public BigDecimal recargarSaldo(String nombreUsuario, BigDecimal monto) throws Exception {
        try (Connection conexion = Connector.abrirConexion()) {
            conexion.setAutoCommit(false);
            try {
                BigDecimal saldo;
                try (PreparedStatement consulta = conexion.prepareStatement(
                        "SELECT saldo FROM t_usuarios WHERE nombre_usuario = ? FOR UPDATE")) {
                    consulta.setString(1, nombreUsuario);
                    try (ResultSet resultado = consulta.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalStateException("No se encontró el usuario.");
                        }
                        saldo = resultado.getBigDecimal("saldo");
                    }
                }

                BigDecimal saldoNuevo = saldo.add(monto);
                try (PreparedStatement actualizacion = conexion.prepareStatement(
                        "UPDATE t_usuarios SET saldo = ? WHERE nombre_usuario = ?")) {
                    actualizacion.setBigDecimal(1, saldoNuevo);
                    actualizacion.setString(2, nombreUsuario);
                    actualizacion.executeUpdate();
                }
                conexion.commit();
                return saldoNuevo;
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

    public boolean estaComprada(String nombreUsuario, String rutaAudio) throws Exception {
        String sql = """
                SELECT 1
                FROM t_compras co
                JOIN t_usuarios u ON u.id = co.id_usuario
                JOIN t_canciones c ON c.id = co.id_cancion
                WHERE u.nombre_usuario = ? AND c.ruta_audio = ?
                """;
        try (Connection conexion = Connector.abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, nombreUsuario);
            consulta.setString(2, rutaAudio);
            try (ResultSet resultado = consulta.executeQuery()) {
                return resultado.next();
            }
        }
    }
}