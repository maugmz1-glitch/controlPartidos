# Control de Partidos – Versión web (Supabase)

## Requisitos

- Cuenta en [Supabase](https://supabase.com) (gratis).
- Navegador moderno (Chrome, Edge, Firefox).

## Configuración en 3 pasos

1. **Supabase** → Crear proyecto → **Settings** → **API**: copiar **Project URL** y **anon public** key.
2. **SQL Editor** en Supabase → Pegar y ejecutar todo el contenido de `supabase-schema.sql`.
3. En `js/config.js` reemplazar `SUPABASE_URL` y `SUPABASE_ANON_KEY` con los valores del paso 1.

## Cómo abrir la app

- Doble clic en `index.html` para abrirlo en el navegador, o
- Desde la carpeta `web`: `npx -y serve .` y abrir la URL indicada (ej: http://localhost:3000).

## Control por partido (precio y reparto)

- **Precio del partido:** al crear o editar un partido puedes poner el monto total (ej. cancha, arbitraje).
- **Jugadores:** en cada partido usa el botón **Jugadores** para agregar o quitar quiénes participaron.
- **Distribuir:** el botón **Distribuir** reparte el precio del partido entre los jugadores asignados y descuenta esa cuota del saldo de cada uno (movimiento tipo cobro por participación). Los datos se guardan en la nube (Supabase).

## Estructura

- `index.html` – Página principal y pestañas.
- `css/style.css` – Estilos.
- `js/config.js` – URL y clave de Supabase (editar aquí).
- `js/app.js` – Lógica y conexión con Supabase.
- `supabase-schema.sql` – Script para crear tablas en Supabase.
- `config.example.js` - hay que copiar config.example.js a config.js y rellenar sus valores.
