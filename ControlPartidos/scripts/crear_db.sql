-- Ejecutar en psql o pgAdmin para crear la base de datos
-- Conectarse como usuario postgres y ejecutar:

CREATE DATABASE control_partidos
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Spain.1252'
    LC_CTYPE = 'Spanish_Spain.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Las tablas se crean automáticamente al ejecutar la aplicación
