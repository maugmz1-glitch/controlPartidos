package admin;

import dao.GolDAO;
import dao.MovimientoDAO;
import dao.PartidoDAO;
import dao.UsuarioDAO;
import db.DatabaseConnection;
import db.SchemaInitializer;
import model.Gol;
import model.Partido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Interfaz de administración por consola para gestionar usuarios, partidos, goles y jugadores.
 */
public class AdminConsola {
    private final Scanner sc = new Scanner(System.in);
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final PartidoDAO partidoDAO = new PartidoDAO();
    private final GolDAO golDAO = new GolDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    public static void main(String[] args) {
        try {
            SchemaInitializer.initialize();
        } catch (RuntimeException e) {
            System.err.println("\n*** Error de conexión a PostgreSQL ***");
            System.err.println(e.getMessage());
            System.err.println("\nVerifica que:");
            System.err.println("  1. PostgreSQL esté instalado y ejecutándose");
            System.err.println("  2. La base de datos 'control_partidos' exista (CREATE DATABASE control_partidos)");
            System.err.println("  3. Las credenciales en src/resources/db.properties sean correctas");
            System.err.println("     o usa variables de entorno: DB_URL, DB_USER, DB_PASSWORD");
            return;
        }
        new AdminConsola().ejecutar();
    }

    public void ejecutar() {
        System.out.println("=== CONTROL DE PARTIDOS - Administración ===\n");
        while (true) {
            System.out.println("\n--- MENÚ PRINCIPAL ---");
            System.out.println("1. Usuarios/Jugadores");
            System.out.println("2. Partidos");
            System.out.println("3. Goles");
            System.out.println("4. Movimientos/Pagos");
            System.out.println("5. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": menuUsuarios(); break;
                case "2": menuPartidos(); break;
                case "3": menuGoles(); break;
                case "4": menuMovimientos(); break;
                case "5":
                    System.out.println("Hasta luego.");
                    return;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private void menuUsuarios() {
        while (true) {
            System.out.println("\n--- USUARIOS / JUGADORES ---");
            System.out.println("1. Listar todos");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("5. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1": listarUsuarios(); break;
                    case "2": crearUsuario(); break;
                    case "3": editarUsuario(); break;
                    case "4": eliminarUsuario(); break;
                    case "5": return;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private void listarUsuarios() throws SQLException {
        List<UsuarioDAO.Usuario> lista = usuarioDAO.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("No hay usuarios.");
            return;
        }
        System.out.println("\nID | Nombre          | Saldo");
        for (UsuarioDAO.Usuario u : lista) {
            System.out.printf("%-3d| %-15s| %.2f%n", u.id, u.nombre, u.saldo);
        }
    }

    private void crearUsuario() throws SQLException {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Nombre requerido.");
            return;
        }
        int id = usuarioDAO.insertar(nombre);
        System.out.println("Usuario creado con ID: " + id);
    }

    private void editarUsuario() throws SQLException {
        System.out.print("ID del usuario: ");
        int id = leerEntero();
        if (id < 0) return;
        UsuarioDAO.Usuario u = usuarioDAO.buscarPorId(id);
        if (u == null) {
            System.out.println("Usuario no encontrado.");
            return;
        }
        System.out.print("Nuevo nombre [" + u.nombre + "]: ");
        String nombre = sc.nextLine().trim();
        if (!nombre.isEmpty() && usuarioDAO.actualizar(id, nombre)) {
            System.out.println("Usuario actualizado.");
        }
    }

    private void eliminarUsuario() throws SQLException {
        System.out.print("ID del usuario: ");
        int id = leerEntero();
        if (id < 0) return;
        if (usuarioDAO.eliminar(id)) {
            System.out.println("Usuario eliminado.");
        } else {
            System.out.println("No se pudo eliminar.");
        }
    }

    private void menuPartidos() {
        while (true) {
            System.out.println("\n--- PARTIDOS ---");
            System.out.println("1. Listar todos");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Registrar goles");
            System.out.println("5. Actualizar cantidad de jugadores");
            System.out.println("6. Agregar participante");
            System.out.println("7. Cobrar participaciones");
            System.out.println("8. Eliminar");
            System.out.println("9. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            try {
                switch (op) {
                    case "1": listarPartidos(); break;
                    case "2": crearPartido(); break;
                    case "3": editarPartido(); break;
                    case "4": registrarGoles(); break;
                    case "5": actualizarCantidadJugadores(); break;
                    case "6": agregarParticipante(); break;
                    case "7": cobrarParticipaciones(); break;
                    case "8": eliminarPartido(); break;
                    case "9": return;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private void listarPartidos() throws SQLException {
        List<Partido> lista = partidoDAO.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("No hay partidos.");
            return;
        }
        System.out.println("\nID | Nombre | Fecha | Local-Visitante | Resultado | Jugadores");
        for (Partido p : lista) {
            String equipos = (p.getEquipoLocal() != null ? p.getEquipoLocal() : "Local") + "-" +
                    (p.getEquipoVisitante() != null ? p.getEquipoVisitante() : "Visitante");
            System.out.printf("%-3d| %-20s| %s | %-15s| %d-%d | %d%n",
                    p.getId(), p.getNombre(), p.getFecha(), equipos,
                    p.getGolesLocal(), p.getGolesVisitante(), p.getCantidadJugadores());
        }
    }

    private void crearPartido() throws SQLException {
        System.out.print("Nombre/descripción: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) nombre = "Partido " + LocalDate.now();
        System.out.print("Fecha (YYYY-MM-DD) [hoy]: ");
        String f = sc.nextLine().trim();
        LocalDate fecha = f.isEmpty() ? LocalDate.now() : LocalDate.parse(f);
        System.out.print("Equipo local: ");
        String local = sc.nextLine().trim();
        System.out.print("Equipo visitante: ");
        String visitante = sc.nextLine().trim();
        System.out.print("Costo total: ");
        double costo = leerDouble();
        System.out.print("Cantidad de jugadores: ");
        int jugadores = leerEntero();
        if (jugadores < 0) jugadores = 0;

        Partido p = new Partido(nombre, fecha);
        p.setEquipoLocal(local.isEmpty() ? null : local);
        p.setEquipoVisitante(visitante.isEmpty() ? null : visitante);
        p.setCostoTotal(costo >= 0 ? costo : 0);
        p.setCantidadJugadores(jugadores);
        int id = partidoDAO.insertar(p);
        System.out.println("Partido creado con ID: " + id);
    }

    private void editarPartido() throws SQLException {
        System.out.print("ID del partido: ");
        int id = leerEntero();
        if (id < 0) return;
        Partido p = partidoDAO.buscarPorId(id);
        if (p == null) {
            System.out.println("Partido no encontrado.");
            return;
        }
        System.out.print("Nombre [" + p.getNombre() + "]: ");
        String n = sc.nextLine().trim();
        if (!n.isEmpty()) p.setNombre(n);
        System.out.print("Goles local [" + p.getGolesLocal() + "]: ");
        int gl = leerEntero();
        if (gl >= 0) p.setGolesLocal(gl);
        System.out.print("Goles visitante [" + p.getGolesVisitante() + "]: ");
        int gv = leerEntero();
        if (gv >= 0) p.setGolesVisitante(gv);
        System.out.print("Cantidad jugadores [" + p.getCantidadJugadores() + "]: ");
        int j = leerEntero();
        if (j >= 0) p.setCantidadJugadores(j);
        if (partidoDAO.actualizar(p)) {
            System.out.println("Partido actualizado.");
        }
    }

    private void registrarGoles() throws SQLException {
        System.out.print("ID del partido: ");
        int partidoId = leerEntero();
        if (partidoId < 0) return;
        Partido p = partidoDAO.buscarPorId(partidoId);
        if (p == null) {
            System.out.println("Partido no encontrado.");
            return;
        }
        System.out.print("Minuto: ");
        int minuto = leerEntero();
        if (minuto < 0) minuto = 0;
        System.out.print("¿Gol del equipo local? (s/n): ");
        boolean esLocal = sc.nextLine().trim().toLowerCase().startsWith("s");
        System.out.print("ID jugador que anotó (vacío si desconocido): ");
        String uid = sc.nextLine().trim();
        Integer usuarioId = uid.isEmpty() ? null : Integer.parseInt(uid);

        Gol g = new Gol(partidoId, minuto, esLocal);
        g.setUsuarioId(usuarioId);
        int id = golDAO.insertar(g);
        System.out.println("Gol registrado con ID: " + id);
    }

    private void actualizarCantidadJugadores() throws SQLException {
        System.out.print("ID del partido: ");
        int id = leerEntero();
        if (id < 0) return;
        Partido p = partidoDAO.buscarPorId(id);
        if (p == null) {
            System.out.println("Partido no encontrado.");
            return;
        }
        System.out.print("Cantidad de jugadores [" + p.getCantidadJugadores() + "]: ");
        int cant = leerEntero();
        if (cant >= 0 && partidoDAO.actualizarCantidadJugadores(id, cant)) {
            System.out.println("Cantidad actualizada.");
        }
    }

    private void agregarParticipante() throws SQLException {
        System.out.print("ID del partido: ");
        int partidoId = leerEntero();
        if (partidoId < 0) return;
        System.out.print("ID del usuario/jugador: ");
        int usuarioId = leerEntero();
        if (usuarioId < 0) return;
        partidoDAO.agregarParticipante(partidoId, usuarioId);
        int total = partidoDAO.contarParticipantes(partidoId);
        partidoDAO.actualizarCantidadJugadores(partidoId, total);
        System.out.println("Participante agregado. Total: " + total);
    }

    private void cobrarParticipaciones() throws SQLException {
        System.out.print("ID del partido: ");
        int partidoId = leerEntero();
        if (partidoId < 0) return;
        Partido p = partidoDAO.buscarPorId(partidoId);
        if (p == null) {
            System.out.println("Partido no encontrado.");
            return;
        }
        int n = partidoDAO.contarParticipantes(partidoId);
        if (n == 0) {
            System.out.println("No hay participantes. Agregue participantes primero.");
            return;
        }
        double porPersona = p.getCostoTotal() / n;
        List<UsuarioDAO.Usuario> usuarios = usuarioDAO.listarTodos();
        // Cobrar a los que están en partido_participantes
        String sql = "SELECT usuario_id FROM partido_participantes WHERE partido_id = ?";
        // Usamos el DAO - necesitamos un método para listar participantes
        // Por simplicidad, asumimos que debemos cobrar a todos los participantes
        // Agregar método en PartidoDAO para listar participantes
        System.out.println("Costo por persona: " + porPersona);
        System.out.print("¿Confirmar cobro a " + n + " participantes? (s/n): ");
        if (!sc.nextLine().trim().toLowerCase().startsWith("s")) return;
        cobrarParticipantesPartido(partidoId, p.getNombre(), p.getFecha(), porPersona, n);
        System.out.println("Cobro realizado.");
    }

    private void cobrarParticipantesPartido(int partidoId, String nombre, LocalDate fecha, double monto, int n) throws SQLException {
        DatabaseConnection dbConn = DatabaseConnection.getInstance();
        try (Connection conn = dbConn.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT usuario_id FROM partido_participantes WHERE partido_id = ?")) {
            ps.setInt(1, partidoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int uid = rs.getInt("usuario_id");
                movimientoDAO.registrarMovimiento(uid, monto, fecha,
                        "Participación en: " + nombre, "COBRO_PARTICIPACION");
            }
        }
    }

    private void eliminarPartido() throws SQLException {
        System.out.print("ID del partido: ");
        int id = leerEntero();
        if (id < 0) return;
        if (partidoDAO.eliminar(id)) {
            System.out.println("Partido eliminado.");
        } else {
            System.out.println("No se pudo eliminar.");
        }
    }

    private void menuGoles() {
        while (true) {
            System.out.println("\n--- GOLES ---");
            System.out.println("1. Ver goles de un partido");
            System.out.println("2. Registrar gol");
            System.out.println("3. Eliminar gol");
            System.out.println("4. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1": verGolesPartido(); break;
                    case "2": registrarGoles(); break;
                    case "3": eliminarGol(); break;
                    case "4": return;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private void verGolesPartido() throws SQLException {
        System.out.print("ID del partido: ");
        int id = leerEntero();
        if (id < 0) return;
        List<Gol> goles = golDAO.listarPorPartido(id);
        if (goles.isEmpty()) {
            System.out.println("No hay goles registrados.");
            return;
        }
        System.out.println("\nID | Min | Local | Jugador");
        for (Gol g : goles) {
            System.out.printf("%-3d| %-3d | %-5s | %s%n", g.getId(), g.getMinuto(),
                    g.isEsLocal() ? "Sí" : "No", g.getUsuarioId() != null ? g.getUsuarioId() : "-");
        }
    }

    private void eliminarGol() throws SQLException {
        System.out.print("ID del gol: ");
        int id = leerEntero();
        if (id < 0) return;
        if (golDAO.eliminar(id)) {
            System.out.println("Gol eliminado.");
        } else {
            System.out.println("No se pudo eliminar.");
        }
    }

    private void menuMovimientos() {
        while (true) {
            System.out.println("\n--- MOVIMIENTOS / PAGOS ---");
            System.out.println("1. Ver historial de un usuario");
            System.out.println("2. Registrar pago anticipado");
            System.out.println("3. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1": verMovimientosUsuario(); break;
                    case "2": registrarPagoAnticipado(); break;
                    case "3": return;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private void verMovimientosUsuario() throws SQLException {
        System.out.print("ID del usuario: ");
        int id = leerEntero();
        if (id < 0) return;
        UsuarioDAO.Usuario u = usuarioDAO.buscarPorId(id);
        if (u == null) {
            System.out.println("Usuario no encontrado.");
            return;
        }
        var movs = movimientoDAO.listarPorUsuario(id);
        System.out.println("\nMovimientos de " + u.nombre + " (Saldo: " + u.saldo + ")");
        if (movs.isEmpty()) {
            System.out.println("Sin movimientos.");
            return;
        }
        for (MovimientoDAO.MovimientoRegistro m : movs) {
            System.out.printf("%s | %s | %.2f | %s%n", m.fecha, m.tipo, m.monto, m.descripcion);
        }
    }

    private void registrarPagoAnticipado() throws SQLException {
        System.out.print("ID del usuario: ");
        int id = leerEntero();
        if (id < 0) return;
        System.out.print("Monto: ");
        double monto = leerDouble();
        if (monto < 0) return;
        System.out.print("Descripción [Pago anticipado]: ");
        String desc = sc.nextLine().trim();
        if (desc.isEmpty()) desc = "Pago anticipado";
        movimientoDAO.registrarMovimiento(id, monto, LocalDate.now(), desc, "PAGO_ANTICIPADO");
        System.out.println("Pago registrado.");
    }

    private int leerEntero() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double leerDouble() {
        try {
            return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
