-- Corregir error "new row violates row-level security policy"
-- Ejecutar en Supabase: SQL Editor > New query > Pegar y Run
-- (Si ya creaste las tablas antes, solo ejecuta ESTE archivo)

-- Quitar políticas antiguas si existen
DROP POLICY IF EXISTS "Permitir todo usuarios" ON usuarios;
DROP POLICY IF EXISTS "Permitir todo cuentas" ON cuentas;
DROP POLICY IF EXISTS "Permitir todo partidos" ON partidos;
DROP POLICY IF EXISTS "Permitir todo partido_participantes" ON partido_participantes;
DROP POLICY IF EXISTS "Permitir todo goles" ON goles;
DROP POLICY IF EXISTS "Permitir todo movimientos" ON movimientos;

-- Políticas explícitas por operación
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

-- INSERT (esto es lo que fallaba)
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
