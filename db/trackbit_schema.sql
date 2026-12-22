PRAGMA foreign_keys = ON;

CREATE TABLE usuario (
  id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre TEXT NOT NULL UNIQUE,
  contrasena TEXT NOT NULL
);

CREATE TABLE equipo (
  id_equipo INTEGER PRIMARY KEY AUTOINCREMENT,
  numero_serie TEXT NOT NULL UNIQUE,
  tipo TEXT NOT NULL CHECK (tipo IN ('PC','Portátil','Monitor','Impresora','Tablet','Armario de Carga','Pantalla Táctil')),
  marca TEXT NOT NULL,
  modelo TEXT NOT NULL,
  ubicacion TEXT NOT NULL,
  estado TEXT NOT NULL DEFAULT 'Disponible' CHECK (estado IN ('Disponible','Prestado','Averiado','De Baja')),
  fecha_alta TEXT NOT NULL,
  fecha_baja TEXT,
  procesador TEXT,
  memoria_ram TEXT,
  almacenamiento TEXT,
  CHECK ((estado = 'De Baja') = (fecha_baja IS NOT NULL))
);

CREATE TABLE arrendatario (
  id_arrendatario INTEGER PRIMARY KEY AUTOINCREMENT,
  correo TEXT NOT NULL UNIQUE,
  nombre TEXT NOT NULL
);

CREATE TABLE alumno (
  id_arrendatario INTEGER PRIMARY KEY REFERENCES arrendatario(id_arrendatario),
  grupo TEXT NOT NULL
);

CREATE TABLE profesor (
  id_arrendatario INTEGER PRIMARY KEY REFERENCES arrendatario(id_arrendatario),
  departamento TEXT NOT NULL
);

CREATE TABLE prestamo (
  id_prestamo INTEGER PRIMARY KEY AUTOINCREMENT,
  id_equipo INTEGER NOT NULL REFERENCES equipo(id_equipo),
  id_arrendatario INTEGER NOT NULL REFERENCES arrendatario(id_arrendatario),
  fecha_prestamo TEXT NOT NULL,
  fecha_limite TEXT NOT NULL,
  fecha_devolucion TEXT,
  CHECK (fecha_limite >= fecha_prestamo)
);

CREATE TABLE incidencia (
  id_incidencia INTEGER PRIMARY KEY AUTOINCREMENT,
  id_equipo INTEGER NOT NULL REFERENCES equipo(id_equipo),
  id_arrendatario INTEGER NOT NULL REFERENCES arrendatario(id_arrendatario),
  descripcion TEXT NOT NULL,
  estado TEXT NOT NULL DEFAULT 'Nueva' CHECK (estado IN ('Nueva','Siendo Atendida','Cerrada')),
  fecha_apertura TEXT NOT NULL,
  fecha_cierre TEXT,
  solucion TEXT,
  CHECK ((estado = 'Cerrada') = (fecha_cierre IS NOT NULL))
);
