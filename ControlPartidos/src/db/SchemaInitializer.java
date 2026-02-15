package db;

import java.sql.Connection;
import java.sql.Statement;

/**
 * Crea el esquema inicial de la base de datos.
 */
public class SchemaInitializer {

    public static void initialize() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS usuarios (" +
                "id SERIAL PRIMARY KEY, " +
                "nombre VARCHAR(100) NOT NULL)",
            "CREATE TABLE IF NOT EXISTS cuentas (" +
                "id SERIAL PRIMARY KEY, " +
                "usuario_id INTEGER REFERENCES usuarios(id) ON DELETE CASCADE, " +
                "saldo DECIMAL(12,2) DEFAULT 0)",
            "CREATE TABLE IF NOT EXISTS tipos_movimiento (" +
                "id SERIAL PRIMARY KEY, " +
                "tipo VARCHAR(50) UNIQUE NOT NULL)",
            "CREATE TABLE IF NOT EXISTS movimientos (" +
                "id SERIAL PRIMARY KEY, " +
                "cuenta_id INTEGER REFERENCES cuentas(id) ON DELETE CASCADE, " +
                "monto DECIMAL(12,2) NOT NULL, " +
                "fecha DATE NOT NULL, " +
                "descripcion VARCHAR(255), " +
                "tipo VARCHAR(20) NOT NULL)",
            "CREATE TABLE IF NOT EXISTS partidos (" +
                "id SERIAL PRIMARY KEY, " +
                "nombre VARCHAR(200) NOT NULL, " +
                "fecha DATE NOT NULL, " +
                "costo_total DECIMAL(12,2) DEFAULT 0, " +
                "goles_local INTEGER DEFAULT 0, " +
                "goles_visitante INTEGER DEFAULT 0, " +
                "cantidad_jugadores INTEGER DEFAULT 0, " +
                "equipo_local VARCHAR(100), " +
                "equipo_visitante VARCHAR(100))",
            "CREATE TABLE IF NOT EXISTS partido_participantes (" +
                "partido_id INTEGER REFERENCES partidos(id) ON DELETE CASCADE, " +
                "usuario_id INTEGER REFERENCES usuarios(id) ON DELETE CASCADE, " +
                "PRIMARY KEY (partido_id, usuario_id))",
            "CREATE TABLE IF NOT EXISTS goles (" +
                "id SERIAL PRIMARY KEY, " +
                "partido_id INTEGER REFERENCES partidos(id) ON DELETE CASCADE, " +
                "usuario_id INTEGER REFERENCES usuarios(id) ON DELETE SET NULL, " +
                "minuto INTEGER, " +
                "es_local BOOLEAN DEFAULT true)",
            "INSERT INTO tipos_movimiento (tipo) VALUES ('PAGO_ANTICIPADO'), ('COBRO_PARTICIPACION') " +
                "ON CONFLICT (tipo) DO NOTHING"
        };

        DatabaseConnection db = DatabaseConnection.getInstance();
        try (Connection conn = db.getConnection()) {
            for (String sql : ddl) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                }
            }
            System.out.println("Esquema de base de datos inicializado correctamente.");
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando esquema: " + e.getMessage());
        }
    }
}
