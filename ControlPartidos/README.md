# Control de Partidos

Sistema de control de partidos: usuarios/jugadores, partidos, goles, precio por partido, reparto entre jugadores y movimientos. Disponible como **app web (Supabase)** o **app de consola (Java + PostgreSQL)**.

---

## Cómo ejecutarlo (resumen)

| Forma | Pasos rápidos |
|-------|----------------|
| **Web (recomendado)** | 1) Crear proyecto en [Supabase](https://supabase.com). 2) En Supabase → SQL Editor, ejecutar el contenido de `web/supabase-schema.sql`. 3) En `web/js/config.js` poner tu **Project URL** y **anon key**. 4) Abrir `web/index.html` en el navegador o ejecutar `npx -y serve .` dentro de la carpeta `web` y abrir la URL (ej. http://localhost:3000). |
| **Java (consola)** | 1) Tener PostgreSQL y crear la base `control_partidos`. 2) Configurar `src/resources/db.properties` (usuario/contraseña). 3) Ejecutar `mvn compile exec:java` (o desde el IDE la clase `admin.AdminConsola`). |

---

## Uso web con Supabase (recomendado)

La versión web funciona en el navegador y usa Supabase como base de datos (PostgreSQL en la nube, gratis para proyectos pequeños).

### 1. Crear proyecto en Supabase

1. Entra en [supabase.com](https://supabase.com) y crea una cuenta.
2. **New project** → nombre y contraseña de base de datos → **Create**.
3. En el menú: **Settings** → **API**. Anota:
   - **Project URL** (ej: `https://xxxxx.supabase.co`)
   - **anon public** key.

### 2. Crear las tablas

1. En Supabase: **SQL Editor** → **New query**.
2. Abre el archivo `web/supabase-schema.sql` del proyecto, copia todo su contenido y pégalo en el editor.
3. Pulsa **Run**. Deben crearse las tablas y políticas.

### 3. Configurar la app web

1. Abre `web/js/config.js`.
2. Sustituye los valores por los de tu proyecto:

```javascript
const SUPABASE_URL = 'https://TU_PROJECT_REF.supabase.co';
const SUPABASE_ANON_KEY = 'tu_anon_key_aqui';
```

### 4. Abrir la app

- Abre `web/index.html` en el navegador (doble clic o arrastrar al Chrome/Edge),  
  **o**
- Sirve la carpeta `web` con un servidor local, por ejemplo:
  ```bash
  cd web
  npx -y serve .
  ```
  y entra en la URL que muestre (ej: http://localhost:3000).

Ya puedes usar la pestaña **Usuarios**, **Partidos**, **Goles** y **Movimientos** en la web.

---

## Uso con Java + PostgreSQL local

### Requisitos

- Java 11+
- PostgreSQL
- Maven

### Configuración

1. Crear la base de datos:
```sql
CREATE DATABASE control_partidos;
```

2. Configurar `src/resources/db.properties`:
```properties
db.url=jdbc:postgresql://localhost:5432/control_partidos
db.user=tu_usuario
db.password=tu_password
```

O variables de entorno: `DB_URL`, `DB_USER`, `DB_PASSWORD`

### Ejecución

```bash
mvn compile exec:java
```

Al iniciar se crea el esquema si no existe.

---

## Funcionalidades

### Usuarios / Jugadores
- Crear, listar y eliminar usuarios. Cada usuario tiene una cuenta con saldo.

### Partidos
- Crear partidos (nombre, fecha, equipos, costo, cantidad de jugadores).
- Control de **goles** (local/visitante) y **cantidad de jugadores**.

### Goles
- Ver y registrar goles (partido, minuto, equipo, jugador). Eliminar goles.

### Movimientos
- Historial de movimientos por usuario. Registrar pagos anticipados (actualiza el saldo).
