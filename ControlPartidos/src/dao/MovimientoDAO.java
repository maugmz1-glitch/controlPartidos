package dao;

import db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para movimientos de cuenta (pagos, cobros).
 */
public class MovimientoDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public int obtenerCuentaId(int usuarioId) throws SQLException {
        String sql = "SELECT id FROM cuentas WHERE usuario_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    public void registrarMovimiento(int usuarioId, double monto, LocalDate fecha, String descripcion, String tipo) throws SQLException {
        int cuentaId = obtenerCuentaId(usuarioId);
        if (cuentaId < 0) return;
        double signo = "PAGO_ANTICIPADO".equals(tipo) ? 1 : -1;
        double delta = signo * Math.abs(monto);

        Connection conn = db.getConnection();
        try {
            conn.setAutoCommit(false);
            String sqlMov = "INSERT INTO movimientos (cuenta_id, monto, fecha, descripcion, tipo) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlMov)) {
                ps.setInt(1, cuentaId);
                ps.setDouble(2, monto * signo);
                ps.setDate(3, Date.valueOf(fecha));
                ps.setString(4, descripcion);
                ps.setString(5, tipo);
                ps.executeUpdate();
            }
            String sqlSaldo = "UPDATE cuentas SET saldo = saldo + ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlSaldo)) {
                ps.setDouble(1, delta);
                ps.setInt(2, cuentaId);
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public List<MovimientoRegistro> listarPorUsuario(int usuarioId) throws SQLException {
        List<MovimientoRegistro> lista = new ArrayList<>();
        String sql = "SELECT m.id, m.monto, m.fecha, m.descripcion, m.tipo FROM movimientos m " +
                "JOIN cuentas c ON c.id = m.cuenta_id WHERE c.usuario_id = ? ORDER BY m.fecha DESC";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new MovimientoRegistro(
                        rs.getInt("id"),
                        rs.getDouble("monto"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getString("descripcion"),
                        rs.getString("tipo")
                ));
            }
        }
        return lista;
    }

    public static class MovimientoRegistro {
        public final int id;
        public final double monto;
        public final LocalDate fecha;
        public final String descripcion;
        public final String tipo;

        public MovimientoRegistro(int id, double monto, LocalDate fecha, String descripcion, String tipo) {
            this.id = id;
            this.monto = monto;
            this.fecha = fecha;
            this.descripcion = descripcion;
            this.tipo = tipo;
        }
    }
}
