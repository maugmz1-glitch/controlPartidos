package dao;

import db.DatabaseConnection;
import model.Gol;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GolDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public int insertar(Gol g) throws SQLException {
        String sql = "INSERT INTO goles (partido_id, usuario_id, minuto, es_local) VALUES (?,?,?,?) RETURNING id";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, g.getPartidoId());
            ps.setObject(2, g.getUsuarioId());
            ps.setInt(3, g.getMinuto());
            ps.setBoolean(4, g.isEsLocal());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                actualizarGolesPartido(conn, g.getPartidoId(), g.isEsLocal(), 1);
                return id;
            }
        }
        return -1;
    }

    private void actualizarGolesPartido(Connection conn, int partidoId, boolean esLocal, int delta) throws SQLException {
        String col = esLocal ? "goles_local" : "goles_visitante";
        String sql = "UPDATE partidos SET " + col + " = " + col + " + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, partidoId);
            ps.executeUpdate();
        }
    }

    public List<Gol> listarPorPartido(int partidoId) throws SQLException {
        List<Gol> lista = new ArrayList<>();
        String sql = "SELECT id, partido_id, usuario_id, minuto, es_local FROM goles WHERE partido_id = ? ORDER BY minuto";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partidoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Gol(
                        rs.getInt("id"),
                        rs.getInt("partido_id"),
                        (Integer) rs.getObject("usuario_id"),
                        rs.getInt("minuto"),
                        rs.getBoolean("es_local")
                ));
            }
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        Gol g = buscarPorId(id);
        if (g == null) return false;
        String sql = "DELETE FROM goles WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                actualizarGolesPartido(conn, g.getPartidoId(), g.isEsLocal(), -1);
            }
            return ok;
        }
    }

    public Gol buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, partido_id, usuario_id, minuto, es_local FROM goles WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Gol(
                        rs.getInt("id"),
                        rs.getInt("partido_id"),
                        (Integer) rs.getObject("usuario_id"),
                        rs.getInt("minuto"),
                        rs.getBoolean("es_local")
                );
            }
        }
        return null;
    }
}
