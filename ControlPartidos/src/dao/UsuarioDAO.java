package dao;

import db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public int insertar(String nombre) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre) VALUES (?) RETURNING id";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                crearCuenta(conn, id);
                return id;
            }
        }
        return -1;
    }

    private void crearCuenta(Connection conn, int usuarioId) throws SQLException {
        String sql = "INSERT INTO cuentas (usuario_id, saldo) VALUES (?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.executeUpdate();
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT u.id, u.nombre, COALESCE(c.saldo, 0) FROM usuarios u " +
                "LEFT JOIN cuentas c ON c.usuario_id = u.id WHERE u.id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Usuario(rs.getInt(1), rs.getString(2), rs.getDouble(3));
            }
        }
        return null;
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.nombre, COALESCE(c.saldo, 0) FROM usuarios u " +
                "LEFT JOIN cuentas c ON c.usuario_id = u.id ORDER BY u.nombre";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Usuario(rs.getInt(1), rs.getString(2), rs.getDouble(3)));
            }
        }
        return lista;
    }

    public boolean actualizar(int id, String nombre) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public static class Usuario {
        public final int id;
        public final String nombre;
        public final double saldo;

        public Usuario(int id, String nombre, double saldo) {
            this.id = id;
            this.nombre = nombre;
            this.saldo = saldo;
        }
    }
}
