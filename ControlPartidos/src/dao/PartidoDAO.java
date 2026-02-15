package dao;

import db.DatabaseConnection;
import model.Partido;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PartidoDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    public int insertar(Partido p) throws SQLException {
        String sql = "INSERT INTO partidos (nombre, fecha, costo_total, goles_local, goles_visitante, " +
                "cantidad_jugadores, equipo_local, equipo_visitante) VALUES (?,?,?,?,?,?,?,?) RETURNING id";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDate(2, Date.valueOf(p.getFecha()));
            ps.setDouble(3, p.getCostoTotal());
            ps.setInt(4, p.getGolesLocal());
            ps.setInt(5, p.getGolesVisitante());
            ps.setInt(6, p.getCantidadJugadores());
            ps.setString(7, p.getEquipoLocal());
            ps.setString(8, p.getEquipoVisitante());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    public Partido buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, fecha, costo_total, goles_local, goles_visitante, " +
                "cantidad_jugadores, equipo_local, equipo_visitante FROM partidos WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        }
        return null;
    }

    public List<Partido> listarTodos() throws SQLException {
        List<Partido> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, fecha, costo_total, goles_local, goles_visitante, " +
                "cantidad_jugadores, equipo_local, equipo_visitante FROM partidos ORDER BY fecha DESC";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean actualizar(Partido p) throws SQLException {
        String sql = "UPDATE partidos SET nombre=?, fecha=?, costo_total=?, goles_local=?, " +
                "goles_visitante=?, cantidad_jugadores=?, equipo_local=?, equipo_visitante=? WHERE id=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDate(2, Date.valueOf(p.getFecha()));
            ps.setDouble(3, p.getCostoTotal());
            ps.setInt(4, p.getGolesLocal());
            ps.setInt(5, p.getGolesVisitante());
            ps.setInt(6, p.getCantidadJugadores());
            ps.setString(7, p.getEquipoLocal());
            ps.setString(8, p.getEquipoVisitante());
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarGoles(int partidoId, int golesLocal, int golesVisitante) throws SQLException {
        String sql = "UPDATE partidos SET goles_local = ?, goles_visitante = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, golesLocal);
            ps.setInt(2, golesVisitante);
            ps.setInt(3, partidoId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarCantidadJugadores(int partidoId, int cantidad) throws SQLException {
        String sql = "UPDATE partidos SET cantidad_jugadores = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, partidoId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM partidos WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void agregarParticipante(int partidoId, int usuarioId) throws SQLException {
        String sql = "INSERT INTO partido_participantes (partido_id, usuario_id) VALUES (?,?) ON CONFLICT DO NOTHING";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partidoId);
            ps.setInt(2, usuarioId);
            ps.executeUpdate();
        }
    }

    public int contarParticipantes(int partidoId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM partido_participantes WHERE partido_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partidoId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Partido mapear(ResultSet rs) throws SQLException {
        return new Partido(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDate("fecha").toLocalDate(),
                rs.getDouble("costo_total"),
                rs.getInt("goles_local"),
                rs.getInt("goles_visitante"),
                rs.getInt("cantidad_jugadores"),
                rs.getString("equipo_local"),
                rs.getString("equipo_visitante")
        );
    }
}
