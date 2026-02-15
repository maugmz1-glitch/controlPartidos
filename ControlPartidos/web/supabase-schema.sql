-- Ejecutar en Supabase: SQL Editor > New query > Pegar y ejecutar
-- https://app.supabase.com → tu proyecto → SQL Editor

-- Tablas (esquema público)
CREATE TABLE IF NOT EXISTS usuarios (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS cuentas (
  id BIGSERIAL PRIMARY KEY,
  usuario_id BIGINT REFERENCES usuarios(id) ON DELETE CASCADE UNIQUE,
  saldo DECIMAL(12,2) DEFAULT 0,
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partidos (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(200) NOT NULL,
  fecha DATE NOT NULL,
  costo_total DECIMAL(12,2) DEFAULT 0,
  goles_local INTEGER DEFAULT 0,
  goles_visitante INTEGER DEFAULT 0,
  cantidad_jugadores INTEGER DEFAULT 0,
  equipo_local VARCHAR(100),
  equipo_visitante VARCHAR(100),
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS partido_participantes (
  partido_id BIGINT REFERENCES partidos(id) ON DELETE CASCADE,
  usuario_id BIGINT REFERENCES usuarios(id) ON DELETE CASCADE,
  PRIMARY KEY (partido_id, usuario_id)
);

CREATE TABLE IF NOT EXISTS goles (
  id BIGSERIAL PRIMARY KEY,
  partido_id BIGINT REFERENCES partidos(id) ON DELETE CASCADE,
  usuario_id BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
  minuto INTEGER,
  es_local BOOLEAN DEFAULT true,
  created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS movimientos (
  id BIGSERIAL PRIMARY KEY,
  cuenta_id BIGINT REFERENCES cuentas(id) ON DELETE CASCADE,
  monto DECIMAL(12,2) NOT NULL,
  fecha DATE NOT NULL,
  descripcion VARCHAR(255),
  tipo VARCHAR(20) NOT NULL,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Crear cuenta automáticamente al insertar usuario (trigger)
CREATE OR REPLACE FUNCTION crear_cuenta_para_usuario()
RETURNS TRIGGER AS $$
BEGIN
  INSERT INTO cuentas (usuario_id) VALUES (NEW.id);
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_crear_cuenta ON usuarios;
CREATE TRIGGER trg_crear_cuenta
  AFTER INSERT ON usuarios
  FOR EACH ROW EXECUTE PROCEDURE crear_cuenta_para_usuario();

-- Habilitar RLS (Row Level Security)
ALTER TABLE usuarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE cuentas ENABLE ROW LEVEL SECURITY;
ALTER TABLE partidos ENABLE ROW LEVEL SECURITY;
ALTER TABLE partido_participantes ENABLE ROW LEVEL SECURITY;
ALTER TABLE goles ENABLE ROW LEVEL SECURITY;
ALTER TABLE movimientos ENABLE ROW LEVEL SECURITY;

-- Políticas explícitas por operación (evita "new row violates row-level security policy")
-- DROP IF EXISTS permite ejecutar este script varias veces sin error
DROP POLICY IF EXISTS "Permitir todo usuarios" ON usuarios;
DROP POLICY IF EXISTS "Permitir todo cuentas" ON cuentas;
DROP POLICY IF EXISTS "Permitir todo partidos" ON partidos;
DROP POLICY IF EXISTS "Permitir todo partido_participantes" ON partido_participantes;
DROP POLICY IF EXISTS "Permitir todo goles" ON goles;
DROP POLICY IF EXISTS "Permitir todo movimientos" ON movimientos;
-- SELECT
DROP POLICY IF EXISTS "usuarios_select" ON usuarios;
CREATE POLICY "usuarios_select" ON usuarios FOR SELECT USING (true);
DROP POLICY IF EXISTS "cuentas_select" ON cuentas;
CREATE POLICY "cuentas_select" ON cuentas FOR SELECT USING (true);
DROP POLICY IF EXISTS "partidos_select" ON partidos;
CREATE POLICY "partidos_select" ON partidos FOR SELECT USING (true);
DROP POLICY IF EXISTS "partido_participantes_select" ON partido_participantes;
CREATE POLICY "partido_participantes_select" ON partido_participantes FOR SELECT USING (true);
DROP POLICY IF EXISTS "goles_select" ON goles;
CREATE POLICY "goles_select" ON goles FOR SELECT USING (true);
DROP POLICY IF EXISTS "movimientos_select" ON movimientos;
CREATE POLICY "movimientos_select" ON movimientos FOR SELECT USING (true);

-- INSERT (WITH CHECK es lo que permite la nueva fila)
DROP POLICY IF EXISTS "usuarios_insert" ON usuarios;
CREATE POLICY "usuarios_insert" ON usuarios FOR INSERT WITH CHECK (true);
DROP POLICY IF EXISTS "cuentas_insert" ON cuentas;
CREATE POLICY "cuentas_insert" ON cuentas FOR INSERT WITH CHECK (true);
DROP POLICY IF EXISTS "partidos_insert" ON partidos;
CREATE POLICY "partidos_insert" ON partidos FOR INSERT WITH CHECK (true);
DROP POLICY IF EXISTS "partido_participantes_insert" ON partido_participantes;
CREATE POLICY "partido_participantes_insert" ON partido_participantes FOR INSERT WITH CHECK (true);
DROP POLICY IF EXISTS "goles_insert" ON goles;
CREATE POLICY "goles_insert" ON goles FOR INSERT WITH CHECK (true);
DROP POLICY IF EXISTS "movimientos_insert" ON movimientos;
CREATE POLICY "movimientos_insert" ON movimientos FOR INSERT WITH CHECK (true);

-- UPDATE
DROP POLICY IF EXISTS "usuarios_update" ON usuarios;
CREATE POLICY "usuarios_update" ON usuarios FOR UPDATE USING (true) WITH CHECK (true);
DROP POLICY IF EXISTS "cuentas_update" ON cuentas;
CREATE POLICY "cuentas_update" ON cuentas FOR UPDATE USING (true) WITH CHECK (true);
DROP POLICY IF EXISTS "partidos_update" ON partidos;
CREATE POLICY "partidos_update" ON partidos FOR UPDATE USING (true) WITH CHECK (true);
DROP POLICY IF EXISTS "partido_participantes_update" ON partido_participantes;
CREATE POLICY "partido_participantes_update" ON partido_participantes FOR UPDATE USING (true) WITH CHECK (true);
DROP POLICY IF EXISTS "goles_update" ON goles;
CREATE POLICY "goles_update" ON goles FOR UPDATE USING (true) WITH CHECK (true);
DROP POLICY IF EXISTS "movimientos_update" ON movimientos;
CREATE POLICY "movimientos_update" ON movimientos FOR UPDATE USING (true) WITH CHECK (true);

-- DELETE
DROP POLICY IF EXISTS "usuarios_delete" ON usuarios;
CREATE POLICY "usuarios_delete" ON usuarios FOR DELETE USING (true);
DROP POLICY IF EXISTS "cuentas_delete" ON cuentas;
CREATE POLICY "cuentas_delete" ON cuentas FOR DELETE USING (true);
DROP POLICY IF EXISTS "partidos_delete" ON partidos;
CREATE POLICY "partidos_delete" ON partidos FOR DELETE USING (true);
DROP POLICY IF EXISTS "partido_participantes_delete" ON partido_participantes;
CREATE POLICY "partido_participantes_delete" ON partido_participantes FOR DELETE USING (true);
DROP POLICY IF EXISTS "goles_delete" ON goles;
CREATE POLICY "goles_delete" ON goles FOR DELETE USING (true);
DROP POLICY IF EXISTS "movimientos_delete" ON movimientos;
CREATE POLICY "movimientos_delete" ON movimientos FOR DELETE USING (true);

-- Habilitar Realtime en tablas (opcional)
-- ALTER PUBLICATION supabase_realtime ADD TABLE partidos;
