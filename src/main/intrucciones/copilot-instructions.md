# Instrucciones para Copilot · TrackBit (Aula TIC) · Hito 3, versión 0.3

Eres el asistente de programación de un grupo de 2.º de DAM (módulo Desarrollo de Interfaces). Tu trabajo es construir **la primera versión funcional (v0.3)** de una aplicación de escritorio de **gestión de inventario de un centro educativo**, en **JavaFX** con base de datos **SQLite**, a partir del diseño de Figma y de los requisitos de este documento.

> Colócalo en `.github/copilot-instructions.md` del repositorio. Lee este documento entero antes de generar código y síguelo en todas las respuestas.

- **Diseño de Figma (fuente visual de verdad):** https://www.figma.com/design/6koOIA82LSReYCfvZuxQRB/Dise%C3%B1o-TrackBit--Community-?node-id=2-15
- Si tienes acceso al MCP de Figma, lee el diseño (pantallas `01 · Acceso` a `06 · Informes` y los diálogos). Si no, usa las especificaciones de este documento, que están extraídas de ese diseño.

---

## 0. Reglas que no se pueden romper

1. **Datos 100 % ficticios.** Ninguna persona, correo, departamento, grupo ni usuario real, ni en la base de datos, ni en el código, ni en las capturas, ni en los tests. Los correos usan el dominio `@iesquevedo.example`.
2. **Sin nombres de personas en el proyecto.** Nada de nombres reales en `@author`, paquetes, nombre del proyecto, rutas o comentarios. Usa el nombre del grupo: **LaCompetencia**. Ejemplos: `groupId = com.lacompetencia`, paquete raíz `com.lacompetencia.trackbit`, `@author LaCompetencia`.
3. **El código va en ZIP** (nunca RAR ni 7z).
4. **El `.jar` lo van a probar otros grupos** solo con el manual. Tiene que arrancar en otro equipo sin tocar código y sin configurar nada a mano.
5. **Ningún botón debe romper la aplicación.** Lo que no funcione en esta versión muestra el aviso «Disponible en la próxima versión».
6. **Nunca se borra un equipo.** La baja es un cambio de estado a «De Baja» con su fecha.
7. Todo el texto de la interfaz, los mensajes y los comentarios están en **español**.
8. No añadas funcionalidades que no estén aquí. Si algo no está claro, elige la opción más simple y déjala anotada en un comentario `// DECISIÓN:`.

---

## 1. Tecnologías

| Elemento | Valor |
|---|---|
| Lenguaje | Java 25 (usa `records`, `switch` con patrones, `var` cuando mejore la lectura) |
| Interfaz | JavaFX 25 con **FXML + controladores + una hoja CSS** |
| Base de datos | SQLite (versión 3.45 o superior) con `org.xerial:sqlite-jdbc` y **JDBC puro** (sin ORM) |
| Construcción | Maven |
| Iconos | Ikonli (`ikonli-javafx` y `ikonli-feather-pack`), por su parecido con los iconos del diseño |
| Fuente | Roboto, incluida como recurso del proyecto (`/fonts`) |
| Pruebas | JUnit 5 |
| Contraseñas | Hash con `PBKDF2WithHmacSHA256` de la JDK (sin bibliotecas externas) |

Si Java 25 o JavaFX 25 no estuvieran disponibles en el entorno, usa la LTS más reciente disponible y deja el valor en una propiedad de Maven (`<java.version>`, `<javafx.version>`).

---

## 2. Estructura del proyecto

```
trackbit/
├─ pom.xml
├─ README.md                     ← manual de instalación y ejecución (ver §11)
├─ db/
│  ├─ trackbit_schema.sql        ← crea las tablas
│  └─ trackbit_seed.sql          ← datos de prueba ficticios
└─ src/
   ├─ main/java/com/lacompetencia/trackbit/
   │  ├─ Launcher.java           ← main() que NO extiende Application (necesario para el jar con JavaFX)
   │  ├─ TrackBitApp.java        ← extends Application
   │  ├─ model/                  ← records: Equipo, Arrendatario, Alumno, Profesor, Prestamo, Incidencia, Usuario, enums
   │  ├─ dao/                    ← acceso a datos (JDBC): EquipoDao, ArrendatarioDao, PrestamoDao, IncidenciaDao, UsuarioDao
   │  ├─ service/                ← reglas de negocio: AuthService, InventarioService, UsuarioService, PrestamoService, IncidenciaService
   │  ├─ db/                     ← Database (conexión), DatabaseInitializer, DbLocator
   │  ├─ security/               ← PasswordHasher, Session
   │  ├─ ui/
   │  │  ├─ nav/                 ← Navigator (cambio de pantallas), Screen (enum)
   │  │  ├─ controller/          ← un controlador por pantalla y por diálogo
   │  │  └─ component/           ← componentes reutilizables (StatusChip, KpiCard, FilterChipBar, Pager, FormField…)
   │  └─ util/                   ← Validators, Fechas, Mensajes
   └─ main/resources/com/lacompetencia/trackbit/
      ├─ view/                   ← *.fxml
      ├─ css/trackbit.css
      ├─ fonts/                  ← Roboto
      └─ db/                     ← copia de schema.sql y seed.sql para crear la BD si no existe
```

**Separación obligatoria de capas:** los controladores (`ui`) solo hablan con `service`; `service` aplica las reglas y llama a `dao`; solo `dao` y `db` ven JDBC. **No hay SQL en los controladores.**

---

## 3. Modelo de datos común (SQLite)

Es el modelo acordado entre todos los grupos. No cambies nombres ni tipos.

```sql
PRAGMA foreign_keys = ON;

CREATE TABLE usuario (              -- personal que inicia sesión (NO son los arrendatarios)
  id_usuario      INTEGER PRIMARY KEY AUTOINCREMENT,
  nombre          TEXT NOT NULL UNIQUE,   -- nombre de usuario con el que se inicia sesión
  contrasena      TEXT NOT NULL           -- NUNCA en texto plano: hash con formato iteraciones$salt_base64$hash_base64
);
-- La tabla usuario tiene SOLO estas tres columnas: sin correo, sin «activo» ni ninguna otra.

CREATE TABLE equipo (
  id_equipo      INTEGER PRIMARY KEY AUTOINCREMENT,
  numero_serie   TEXT NOT NULL UNIQUE,
  tipo           TEXT NOT NULL CHECK (tipo IN
                   ('PC','Portátil','Monitor','Impresora','Tablet','Armario de Carga','Pantalla Táctil')),
  marca          TEXT NOT NULL,
  modelo         TEXT NOT NULL,
  ubicacion      TEXT NOT NULL,
  estado         TEXT NOT NULL DEFAULT 'Disponible'
                   CHECK (estado IN ('Disponible','Prestado','Averiado','De Baja')),
  fecha_alta     TEXT NOT NULL,     -- ISO yyyy-MM-dd
  fecha_baja     TEXT,              -- obligatoria si y solo si estado = 'De Baja'
  procesador     TEXT,              -- solo PC y Portátil
  memoria_ram    TEXT,
  almacenamiento TEXT,
  CHECK ((estado = 'De Baja') = (fecha_baja IS NOT NULL))
);

CREATE TABLE arrendatario (         -- persona que pide equipos y avisa de averías
  id_arrendatario INTEGER PRIMARY KEY AUTOINCREMENT,
  correo          TEXT NOT NULL UNIQUE,
  nombre          TEXT NOT NULL
);

CREATE TABLE alumno (
  id_arrendatario INTEGER PRIMARY KEY REFERENCES arrendatario(id_arrendatario),
  grupo           TEXT NOT NULL     -- p. ej. '2.º ESO C'
);

CREATE TABLE profesor (
  id_arrendatario INTEGER PRIMARY KEY REFERENCES arrendatario(id_arrendatario),
  departamento    TEXT NOT NULL     -- p. ej. 'Matemáticas'
);

CREATE TABLE prestamo (
  id_prestamo      INTEGER PRIMARY KEY AUTOINCREMENT,
  id_equipo        INTEGER NOT NULL REFERENCES equipo(id_equipo),
  id_arrendatario  INTEGER NOT NULL REFERENCES arrendatario(id_arrendatario),
  fecha_prestamo   TEXT NOT NULL,   -- «Salida» en pantalla
  fecha_limite     TEXT NOT NULL,   -- «Devolución» prevista en pantalla
  fecha_devolucion TEXT,            -- NULL mientras el préstamo está activo
  CHECK (fecha_limite >= fecha_prestamo)
);

CREATE TABLE incidencia (
  id_incidencia   INTEGER PRIMARY KEY AUTOINCREMENT,
  id_equipo       INTEGER NOT NULL REFERENCES equipo(id_equipo),
  id_arrendatario INTEGER NOT NULL REFERENCES arrendatario(id_arrendatario),
  descripcion     TEXT NOT NULL,
  estado          TEXT NOT NULL DEFAULT 'Nueva'
                    CHECK (estado IN ('Nueva','Siendo Atendida','Cerrada')),
  fecha_apertura  TEXT NOT NULL,
  fecha_cierre    TEXT,
  solucion        TEXT,
  CHECK ((estado = 'Cerrada') = (fecha_cierre IS NOT NULL))
);
```

Reglas de interpretación:

- **Un arrendatario es alumno o profesor, nunca ambos.** Se crea la fila en `arrendatario` y en la tabla hija, dentro de una **transacción**.
- **Préstamo activo** = `fecha_devolucion IS NULL`. **Fuera de plazo** = activo y `fecha_limite < hoy`.
- Los **códigos de pantalla** (`EQ-041`, `PR-064`, `IN-023`) son solo de presentación: prefijo + `id` con ceros a la izquierda (3 dígitos como mínimo). No se guardan.
- En la pantalla, el alumno se elige con **Curso** (`1.º ESO`… `2.º Bachillerato`) y **Grupo** (`A`, `B`, `C`); se guarda unido en `alumno.grupo` (p. ej. `2.º ESO C`). El curso no es una columna aparte.
- Activa `PRAGMA foreign_keys = ON` en **cada** conexión. Usa siempre `PreparedStatement`.

---

## 4. Base de datos: ubicación, creación y datos de prueba

- **Localización (`DbLocator`)**, por este orden:
  1. propiedad del sistema `-Dtrackbit.db=/ruta/fichero.db`;
  2. carpeta donde está el `.jar` (`trackbit.db`);
  3. directorio de trabajo (`user.dir`) si lo anterior no es posible (por ejemplo, al ejecutar desde el IDE).
- **Si el fichero no existe**, `DatabaseInitializer` lo crea ejecutando `schema.sql` y `seed.sql` desde los recursos del `.jar`. Si existe, no lo toca.
- Los scripts también van en `db/` (fuera de `src`) para entregarlos en el ZIP.
- **Datos de prueba ficticios y suficientes:**
  - **Usuario de acceso:** nombre de usuario `secretaria` · contraseña `ClavePrueba2026`.
  - 20–30 **equipos** de los 7 tipos y los 4 estados (al menos uno «De Baja» con fecha). PC y Portátil con procesador, RAM y almacenamiento. Ejemplos: `Dell OptiPlex 7010` (PC, Aula TIC 1), `Lenovo ThinkPad E14` (Portátil, Armario TIC), `LG 24MP400` (Monitor), `HP LaserJet Pro 4003` (Impresora, Secretaría), `Samsung Galaxy Tab A9` (Tablet), `LapCabby 32` (Armario de Carga), `Promethean ActivPanel 65` (Pantalla Táctil, De Baja).
  - **Profesores** (departamentos: Matemáticas, Tecnología, Lengua y Literatura, Inglés, Informática) y **alumnos** (p. ej. 4.º ESO B, 1.º Bachillerato A, 3.º ESO A): al menos 4 y 4.
  - **Préstamos:** al menos 4 activos (uno **fuera de plazo**, uno que vence **hoy**) y 2 ya devueltos. Los equipos con préstamo activo deben tener `estado = 'Prestado'`. Usa fechas relativas a la fecha de creación del seed (puedes generarlas en Java al inicializar).
  - **Incidencias:** al menos 6 con los tres estados.
- **Contraseñas del seed:** no pongas un hash inventado. Crea una clase pequeña (`tools/GenerarHash` o un test) que use `PasswordHasher` y copia el resultado al `seed.sql`. Comprueba que el login funciona con `ClavePrueba2026`.

---

## 5. Seguridad y sesión (RF-06)

- `PasswordHasher`: PBKDF2WithHmacSHA256, 120 000 iteraciones o más, salt aleatorio de 16 bytes, comparación en tiempo constante. Formato `iteraciones$saltBase64$hashBase64`.
- `AuthService.login(nombre, contrasena)` devuelve `Optional<Usuario>`: vacío si el usuario no existe o la contraseña no coincide. **El mensaje de error es el mismo en todos los casos** y no dice cuál de los dos datos falló.
- `Session` (singleton): guarda el usuario autenticado. `Navigator` **no muestra ninguna pantalla de gestión si no hay sesión**. «Cerrar sesión» limpia la sesión y vuelve al acceso.
- No guardes ni imprimas contraseñas en texto plano (ni en logs).

---

## 6. Navegación

- **Una sola ventana (`Stage`)**: primero la escena de **Acceso**; tras iniciar sesión, la escena **principal** con barra lateral + zona de trabajo, donde se cambia el contenido de la zona central sin recrear la ventana.
- Mapa:
  - `Acceso` → (credenciales correctas) → `Inventario` (**es la pantalla principal**).
  - `Acceso` → (incorrectas) → se queda en `Acceso` con el mensaje de error; se puede reintentar.
  - Barra lateral: **Inventario, Usuarios, Préstamos, Incidencias, Informes**, desde cualquiera a cualquiera.
  - **Volver a la principal:** clic en «Inventario» en la barra lateral **o** en «Gestión TIC» de la ruta superior (migas de pan).
  - **Cerrar sesión** (barra lateral) → `Acceso`.
- Los **diálogos** (ficha de equipo, nuevo/editar usuario, cerrar incidencia) son ventanas modales; se cierran con la X, «Cancelar» o al confirmar, y vuelven a la pantalla desde la que se abrieron.
- Implementa `Navigator.go(Screen)` con un `enum Screen { ACCESO, INVENTARIO, USUARIOS, PRESTAMOS, INCIDENCIAS, INFORMES }`. Resalta en la barra lateral el módulo activo (con el punto azul a la derecha).

---

## 7. Aspecto: Material Design (todo en `trackbit.css`)

Tamaño de diseño **1440 × 900**. Ventana inicial 1440 × 900 (ajústala a la pantalla si es menor), **mínimo 1200 × 760**, redimensionable. Barra lateral fija de **244 px**; la zona de trabajo ocupa el resto con márgenes de **36 px**.

**No pongas colores ni tamaños en los controladores ni en los FXML:** todo en el CSS, con clases (`.btn-primary`, `.chip`, `.card`, `.table-view`…). Define los colores como variables en `.root`.

Paleta (valores aproximados extraídos del diseño; si tienes Figma, contrástalos y ajusta):

| Variable | Uso | Valor aprox. |
|---|---|---|
| `-tb-primary` | botones principales, enlaces, módulo activo | `#1E40AF` |
| `-tb-primary-container` | fondo de chips azules, módulo activo | `#E8F0FE` |
| `-tb-surface` | tarjetas y paneles | `#FFFFFF` |
| `-tb-background` | fondo de la aplicación | `#F8FAFC` |
| `-tb-outline` | bordes y separadores | `#E2E8F0` |
| `-tb-text` | texto principal | `#0F172A` |
| `-tb-text-muted` | texto secundario | `#5F6B7A` |
| `-tb-success` / contenedor | Disponible, Cerrada, Activo | `#1E7B4B` / `#E3F4EA` |
| `-tb-info` / contenedor | Prestado, Siendo Atendida, Profesor | `#1E40AF` / `#E8F0FE` |
| `-tb-error` / contenedor | Averiado, Vencido, errores | `#B3261E` / `#FCE8E6` |
| `-tb-neutral` / contenedor | De Baja | `#5F6B7A` / `#ECEFF3` |
| `-tb-warning` / contenedor | Nueva | `#8A5A00` / `#FFF4D6` |

Tipografía **Roboto**: título de pantalla 32 px bold; subtítulo/descripción 14 px gris; etiqueta de sección en mayúsculas 10–11 px bold con espaciado, color primario («GESTIÓN DEL CENTRO / 01»); cuerpo 14 px; cabeceras de tabla 12 px gris. Esquinas redondeadas: tarjetas 16 px, campos 10–12 px, botones y chips **totalmente redondeados** (píldora). Tarjetas con borde fino y sombra muy suave. Espaciado en múltiplos de 4/8 px.

Componentes reutilizables (créalos una vez, úsalos en todas las pantallas):

- **`StatusChip`**: píldora con punto de color + texto (Disponible, Prestado, Averiado, De Baja, Nueva, Siendo Atendida, Cerrada, Profesor, Alumno, Activo, Vencido). **El color nunca va solo: siempre con texto.**
- **`KpiCard`**: título pequeño, cifra grande y, a la derecha, un chip o texto de apoyo.
- **`FilterChipBar`**: fila con etiqueta («Tipo», «Estado») y chips seleccionables con «Todos» con check por defecto.
- **`SearchField`**: campo con icono de lupa.
- **`Pager`**: «Mostrando 1–7 de 128 equipos» y flechas con «1 / 19».
- **`FormField`**: etiqueta + campo + texto de ayuda/error debajo.
- **Botón primario** azul en píldora (icono + texto), **botón secundario** con borde, **botón de texto**.
- **Cabecera de módulo**: etiqueta superior, título, descripción y, a la derecha, la acción principal.

Accesibilidad: buen contraste, foco visible, navegación con **Tab** y **Enter** (Enter envía el formulario de acceso y los diálogos), `accessibleText` en iconos sin texto.

---

## 8. Pantallas (todas deben existir)

### Estructura común (pantallas 02–06)

- **Barra lateral (244 px):** logotipo «Aula TIC» + «GESTIÓN DE INVENTARIO»; tarjeta del centro («IES Francisco de Quevedo», «Curso 2026–2027»); rótulo «ÁREA DE GESTIÓN»; módulos con icono: **Inventario, Usuarios, Préstamos, Incidencias, Informes**; abajo, cuenta (nombre del usuario en sesión y «Coordinación TIC») y **Cerrar sesión**.
- **Barra superior (68 px):** migas de pan «Gestión TIC › Inventario» (la primera parte es clicable) y, a la derecha, el centro con su icono.
- **Cabecera del módulo:** «GESTIÓN DEL CENTRO / 0N», título, descripción y acción principal.
- Las tablas llevan cabecera de tarjeta («Equipos registrados» + «128 equipos»), cabeceras de columna, filas con separador, y pie con paginación.

> El Figma muestra datos de ejemplo que parecen reales (nombre de la cuenta) y «Curso 2025–2026» en el pie del acceso. **No los copies**: usa los datos ficticios de la BD y «Curso 2026–2027» (constante única en `Config`).

### 01 · Acceso — RF-06

- Fondo `-tb-background` con círculos concéntricos tenues en las esquinas (decorativos). Cabecera: marca «Aula TIC / GESTIÓN DE INVENTARIO» a la izquierda y chip del centro a la derecha. Pie: «IES Francisco de Quevedo / Coordinación TIC» y «CURSO 2026–2027».
- **Tarjeta central (464 px):** icono de candado en cuadrado azul claro; «ACCESO DEL PERSONAL»; título **«Inicia sesión»**; texto «Gestiona los equipos, préstamos e incidencias del instituto.»; campo **«Usuario»** (icono de persona; **no** es un correo, es el `nombre` de la tabla `usuario`; el Figma lo rotula «Correo institucional», aquí se cambia porque `usuario` no tiene correo); campo **«Contraseña»** (icono de candado y **ojo** para mostrar/ocultar); botón primario ancho **«Iniciar sesión →»**; y debajo el aviso «Uso interno del centro educativo» con icono de escudo.
- **Comportamiento (no está en Figma, impleméntalo):**
  - Campos vacíos → no se envía; se marca el campo y se muestra «Escribe tu usuario» / «Escribe tu contraseña».
  - Credenciales incorrectas → mensaje en rojo bajo el formulario (con icono de aviso): **«Usuario o contraseña incorrectos»**, la contraseña se vacía y el foco vuelve al campo de contraseña. No se entra.
  - Credenciales correctas → `Session` y `Navigator.go(INVENTARIO)`.
  - Los campos **no** vienen rellenos (el valor de ejemplo del Figma es solo ilustración).

### 02 · Inventario (pantalla principal) — RF-01

- Título «Inventario», descripción «Consulta y mantén el registro de los equipos informáticos del instituto.», botón primario **«+ Nuevo Equipo»**.
- **4 KpiCard** calculadas desde la BD: **Equipos registrados** (total, con «N tipos»), **Listos para usar** (Disponible), **Fuera del centro** (Prestado), **Requieren revisión** (Averiado), cada una con su chip de estado.
- **Búsqueda y filtros:** buscador «Buscar por código, equipo o ubicación»; filtro **Tipo** (Todos, PC, Portátil, Monitor, Impresora, Tablet, Armario de Carga, Pantalla Táctil); filtro **Estado** (Todos, Disponible, Prestado, Averiado, De Baja); a la derecha, «Sin filtros activos» / «N filtros activos». Los filtros se combinan. Los equipos «De Baja» **siguen apareciendo** (historial) y se pueden filtrar.
- **Tabla «Equipos registrados»:** columnas **Código** (azul, ordenable), **Equipo** (marca + modelo, en negrita), **Tipo**, **Ubicación**, **Estado** (StatusChip), **Ficha** (botón «Ver ficha» en la primera fila y flecha en las demás; haz que **toda la fila** y la flecha abran la ficha). **7 filas por página**.
- **Diálogo «Ficha de Equipo»** (cabecera «INVENTARIO / EQ-041», título, subtítulo «Dell OptiPlex 7010 · Aula TIC 1»): campos **Tipo** y **Estado** (desplegables); sección **«Especificaciones técnicas»** (CPU, RAM, Disco) **solo visible/activa si el tipo es PC o Portátil**; **Fecha de baja** con selector de fecha, **obligatoria al cambiar el estado a «De Baja»**; aviso «La baja conserva el equipo y su historial. El registro no se borra.»; botones **«Dar de baja»** (a la izquierda), **«Cancelar»** y **«Guardar cambios»**.
- **Alta de equipo («Nuevo Equipo»):** el Figma no incluye un diálogo propio. **Reutiliza el diálogo de la ficha en modo alta**, con título «Nuevo equipo», y añade los campos que el modelo necesita y el Figma no muestra: **Número de serie, Marca, Modelo, Ubicación** (con los mismos estilos y el mismo orden de la ficha: identificación arriba, tipo/estado, especificaciones, fecha de baja). En el alta el estado empieza en «Disponible» y `fecha_alta` es hoy. La edición permite cambiar también marca, modelo y ubicación.
- **Reglas (en `InventarioService`):**
  - Número de serie único («El número de serie ya existe»).
  - PC y Portátil: especificaciones recomendadas; el resto de tipos las ignora y guarda `NULL`.
  - **Dar de baja:** pide confirmación; estado → «De Baja» y `fecha_baja` (no futura, por defecto hoy). **No se permite si el equipo tiene un préstamo activo** («Devuelve el equipo antes de darlo de baja»). Nunca se ejecuta `DELETE` sobre `equipo`.
  - Un equipo «De Baja» no se puede editar salvo consultar su ficha (campos desactivados) y **no se ofrece en préstamos**.
  - Cambiar el estado manualmente a «Prestado» no está permitido: lo gestiona el módulo de préstamos.

### 03 · Usuarios — RF-02

- Título «Usuarios», descripción «Administra las fichas de profesores y alumnos autorizados a solicitar equipos.», botón **«+ Nuevo usuario»**.
- **3 KpiCard:** **Personas registradas** («Curso actual»), **Personal docente** (chip Profesor), **Estudiantes** (chip Alumno).
- **Pestañas** Todos / Profesores / Alumnos con indicador azul inferior y **buscador** «Buscar por nombre o correo» + «N personas en el directorio».
- **Tabla «Directorio de usuarios»:** **Nombre** (ordenable), **Correo institucional**, **Perfil** (StatusChip Profesor/Alumno), **Departamento / Grupo**, **Acción** (flecha → abre la edición). **6 filas por página**.
- **Diálogo «Nuevo usuario»** (cabecera «USUARIOS / ALTA DE PROFESOR» o «ALTA DE ALUMNO», título «Nuevo usuario», «Añade una persona al directorio del centro.»): **Nombre y apellidos \***, **Correo institucional \***, **Perfil \*** (desplegable Profesor/Alumno que **cambia el formulario**): Profesor → **Departamento \***; Alumno → **Curso \*** y **Grupo \*** (dos desplegables). «\* Campo obligatorio», **Cancelar** y **Crear usuario**.
- **Editar:** el mismo diálogo con título «Editar usuario» y botón «Guardar cambios»; el perfil queda **desactivado** (no se cambia de alumno a profesor).
- **Validación:** campos obligatorios; correo con formato válido; **correo único** («El correo ya está registrado»); los mensajes dicen qué hay que corregir y aparecen junto al campo. Los datos se guardan en una **transacción** (`arrendatario` + `alumno`/`profesor`).
- En esta versión **no se eliminan** usuarios.

### 04 · Préstamos — RF-03

- Título «Préstamos», descripción «Registra entregas y devoluciones de portátiles y tablets del centro.» (sin botón en la cabecera).
- **3 KpiCard:** **Préstamos activos**, **Devoluciones hoy** (activos con `fecha_limite = hoy`, con la fecha de hoy a la derecha) y **Fuera de plazo** (chip «Vencido» en rojo).
- **Dos zonas en la misma pantalla (no se cambia de pantalla):**
  - **Izquierda (≈ 728 px) · Listado:** buscador «Buscar por usuario o equipo» y casilla **«Solo activos»** (marcada por defecto). Tabla **«Préstamos activos»** con «N activos»: **Código** (`PR-064`), **Usuario** (nombre y debajo «Profesora»/«4.º ESO B»…), **Equipo** (código `EQ-058` y debajo el modelo), **Salida**, **Devolución** (prevista; en rojo si está fuera de plazo) y **Acción** (botón **«Devolver»**). **5 filas por página**.
  - **Derecha (≈ 376 px) · Panel «Nuevo Préstamo»** («REGISTRO DE ENTREGA», «Selecciona a la persona y el equipo que se entregará.»):
    1. **«Usuario · correo institucional»** con lupa: al escribir, busca **al instante** (sin pulsar nada) a la persona por su correo.
    2. Si la encuentra: línea verde con check **«Nombre · Alumno · 3.º ESO A»**; si no, mensaje rojo «No hay ninguna persona con ese correo».
    3. **«Equipo disponible»** (desplegable): **solo Portátiles y Tablets con estado «Disponible»**, mostrados como «EQ-101 · Acer TravelMate P2». Ayuda: «Solo portátiles y tablets con estado Disponible.»
    4. **Fecha de salida** (hoy por defecto) y **Fecha de devolución** (hoy + 7 días por defecto), con selector de fecha (`DatePicker`, formato `dd/MM/yyyy`).
    5. Botón primario **«Registrar préstamo»**.
- **Reglas (en `PrestamoService`, en una transacción):** persona y equipo obligatorios; fecha de devolución ≥ fecha de salida; el equipo debe estar «Disponible» **en el momento de guardar** (vuelve a comprobarse); al guardar se inserta el préstamo **y** el equipo pasa a «Prestado». Tras registrar: mensaje de confirmación, el panel se limpia y la tabla y los contadores se actualizan.
- **Alcance de la v0.3:** el botón **«Devolver»** puede mostrar «Disponible en la próxima versión» (la devolución se completa en la v0.6).

### 05 · Incidencias — RF-04 (solo pantalla en esta versión)

- Título «Incidencias», descripción «Consulta las averías del centro, su seguimiento y las soluciones aplicadas.»
- **3 KpiCard:** **Pendientes de revisar** (Nueva), **En reparación** (Siendo Atendida), **Resueltas este curso** (Cerrada).
- Buscador «Buscar por avería, equipo o código» y filtro **Estado** (Todos, Nueva, Siendo Atendida, Cerrada).
- Tabla **«Registro de averías»** con «N abiertas · N cerradas»: **Código** (`IN-023`), **Avería y equipo** (descripción en negrita y debajo «EQ-072 · HP LaserJet Pro 4003»), **Ubicación**, **Fecha de alta**, **Estado**, **Acción** («Cerrar incidencia» en las que están «Siendo Atendida», flecha en las demás). 6 filas por página.
- Puedes **leer los datos de la BD** (solo lectura). **Cerrar incidencia** abre el diálogo («INCIDENCIAS / IN-023», «Cerrar incidencia», descripción · equipo; **Solución aplicada \*** obligatoria; **Fecha de cierre** automática y no editable; **Cancelar** / **Confirmar cierre**), pero «Confirmar cierre» solo muestra «Disponible en la próxima versión».
- No hay alta de incidencias en esta versión.

### 06 · Informes — RF-05 (solo pantalla en esta versión)

- Título «Informes», descripción «Prepara listados del centro para archivo, seguimiento o impresión.», botones **«Imprimir»** y **«Exportar PDF»** (los dos muestran «Disponible en la próxima versión»).
- **Pestañas:** Inventario Completo, Préstamos Activos, Averías.
- **Vista previa** (izquierda): «VISTA PREVIA · IES FRANCISCO DE QUEVEDO», título del informe, fecha y una tabla de muestra (para Préstamos Activos: Usuario, Departamento, Equipo, Devolución, «3 filas de muestra»), pie «Vista preliminar · Página 1» y nota «El PDF y la impresión incluyen todos los resultados del filtro activo.»
- **Panel «Filtros del informe»** (derecha): **Préstamos Activos** → colectivo (Profesores / Alumnos), **Departamento · Profesores** y **Grupo · Alumnos** (desplegables con «Todos…»); **Averías** → estado (Activas / Históricas) y rango de fechas **Desde / Hasta**; botón **«Aplicar filtros»**.
- Basta con que se vea, se pueda cambiar de pestaña y los controles respondan sin romper nada. Los datos de la vista previa pueden ser de muestra.

---

## 9. Mensajes y validación

- Todo dato obligatorio se valida **antes de guardar**, con el mensaje junto al campo y diciendo **qué hay que corregir** («Falta indicar la ubicación», «El correo no tiene un formato válido», «El correo ya está registrado»).
- Las acciones correctas confirman con un mensaje visible pero no intrusivo (un aviso tipo *snackbar* que desaparece solo en 3–4 segundos).
- Las acciones destructivas o relevantes (dar de baja) piden **confirmación explícita**.
- Los errores inesperados de BD se registran en el log y al usuario se le muestra «No se ha podido completar la operación. Inténtalo de nuevo.» (sin trazas ni códigos técnicos).
- Formato de fechas en pantalla: `16 abr 2026` en tablas y `dd/MM/yyyy` en los campos. En la BD, siempre `yyyy-MM-dd`.

---

## 10. Ejecutable (`.jar`)

- Un único **jar ejecutable «gordo»** (maven-shade-plugin) con JavaFX, el controlador de SQLite e Ikonli dentro.
- `Main-Class` = `com.lacompetencia.trackbit.Launcher` (clase **sin** `extends Application` que llama a `Application.launch(TrackBitApp.class, args)`).
- Incluye las dependencias nativas de JavaFX para **Windows, Linux y macOS** (clasificadores `win`, `linux`, `mac` y `mac-aarch64`), porque los demás grupos lo probarán en equipos distintos. Aplica `ServicesResourceTransformer` y filtra las firmas (`META-INF/*.SF`, `*.DSA`, `*.RSA`) para evitar errores de arranque.
- Nombre final: **`E19-LaCompetencia_v0.3.jar`** (`<finalName>`).
- Debe arrancar con `java -jar E19-LaCompetencia_v0.3.jar` **sin parámetros** y crear la BD si no existe (§4).
- Prueba el jar **fuera del IDE** y desde otra carpeta antes de darlo por bueno.

---

## 11. Entregables y documentación

1. **ZIP del código fuente** `E19-LaCompetencia_v0.3.zip`: `pom.xml`, `src/`, `db/` (esquema, datos de prueba y/o `trackbit.db`) y `README.md`. Sin `target/`, sin `.idea/`, sin ficheros con rutas ni nombres personales.
2. **`E19-LaCompetencia_v0.3.jar`**.
3. **`README.md`** que sirva de **«Manual de instalación y ejecución»** (se copiará al documento del proyecto). Debe contener:
   - **Requisitos:** versión de Java (JRE/JDK) y de JavaFX (ya incluido en el jar), sistema operativo.
   - **Instalación y arranque paso a paso**, con el comando exacto `java -jar E19-LaCompetencia_v0.3.jar`.
   - **Dónde está la base de datos** y cómo se crea (automáticamente si no existe) o se restaura (borrar `trackbit.db` y volver a arrancar; o ejecutar `db/trackbit_schema.sql` y `db/trackbit_seed.sql` con `sqlite3`).
   - **Usuario y contraseña de prueba:** `secretaria` / `ClavePrueba2026`.
   - **Qué funciona y qué no todavía** (§12).
   - Cómo compilar: `mvn clean package`.
4. Comentarios **Javadoc** en las clases y los métodos públicos de `model`, `service`, `dao` y `security`.

---

## 12. Alcance de la v0.3 (qué debe funcionar y qué no)

| Funciona de verdad | Solo pantalla / aviso «Disponible en la próxima versión» |
|---|---|
| **Acceso** con usuario y contraseña (error claro si son incorrectos) | Devolver un préstamo |
| **Navegación** entre todas las pantallas y vuelta a la principal; cerrar sesión | Cerrar incidencia, alta de incidencias |
| **Inventario:** alta, consulta, filtros, búsqueda, modificación y baja con fecha | Imprimir y Exportar PDF |
| **Usuarios:** alta, consulta, búsqueda y modificación de profesores y alumnos | Aplicar filtros de informes (el cambio de pestañas sí) |
| **Préstamos:** nuevo préstamo (por correo, solo portátiles/tablets disponibles) y consulta de activos | |

---

## 13. Pruebas

- **JUnit 5** sobre una BD SQLite **temporal** (nunca la de producción): `PasswordHasher` (hash y verificación), `AuthService` (correcto, contraseña mala, usuario inexistente), `InventarioService` (alta, número de serie duplicado, baja con fecha, baja con préstamo activo rechazada), `UsuarioService` (alta de profesor y de alumno, correo duplicado), `PrestamoService` (solo equipos prestables y disponibles, fechas incoherentes, equipo pasa a «Prestado», contadores de vencidos).
- Los **casos de prueba comunes de acceso** que se usarán en las pruebas cruzadas son estos; la aplicación debe pasarlos todos:

| ID | Requisito | Entrada | Resultado esperado |
|---|---|---|---|
| CP-06-01 | RF-06.1 | Abrir la aplicación | Pantalla de acceso, sin menú ni datos |
| CP-06-02 | RF-06.2, RF-06.3 | Usuario `secretaria` / `ClavePrueba2026` | Entra en Inventario |
| CP-06-03 | RF-06.4 | Usuario válido, contraseña `incorrecta123` | No entra; «Usuario o contraseña incorrectos»; puede reintentar |
| CP-06-04 | RF-06.4 | Usuario `nadie` y cualquier contraseña | Mismo mensaje que CP-06-03 |
| CP-06-05 | RF-06.2, RF-06.4 | Campos vacíos y «Iniciar sesión» | No entra; se marca el campo que falta: «Escribe tu usuario» o «Escribe tu contraseña» |
| CP-06-06 | RF-06.5 | Escribir contraseña y pulsar el ojo | Se oculta al escribir; el ojo la muestra y la oculta |
| CP-06-07 | RF-06.6 | Tras entrar, mirar la tabla `usuario` | `contrasena` guarda un hash y no contiene la contraseña en texto plano |
| CP-06-08 | RF-06.7 | «Cerrar sesión» estando dentro | Vuelve al acceso; no se puede entrar a otras pantallas sin iniciar sesión |

---

## 14. Lista de comprobación antes de entregar

- [ ] Existen las 6 pantallas y los 3 diálogos, con el aspecto del Figma (CSS en una sola hoja).
- [ ] No se entra con credenciales incorrectas y se muestra un mensaje claro; no hay forma de saltarse el acceso.
- [ ] Se llega a todas las pantallas y se vuelve a la principal desde cada una.
- [ ] Inventario: alta, consulta, modificación y baja **sin borrar** (estado «De Baja» + fecha).
- [ ] Usuarios: alta, consulta y modificación de profesores y alumnos; correo único.
- [ ] Préstamos: búsqueda por correo, solo portátiles y tablets disponibles, el equipo pasa a «Prestado», lista de activos.
- [ ] Datos obligatorios validados con mensajes útiles; ningún botón rompe la aplicación.
- [ ] Código en paquetes, sin SQL en los controladores, `PreparedStatement` en todo el acceso a datos.
- [ ] BD con datos de prueba ficticios suficientes y scripts en `db/`.
- [ ] `E19-LaCompetencia_v0.3.jar` arranca con `java -jar` desde otra carpeta y otro equipo, y encuentra o crea su BD.
- [ ] README con el manual de instalación y ejecución completo.
- [ ] **Ningún nombre real de persona** en código, paquetes, rutas, capturas o datos.
- [ ] Si has usado IA para el código, revisado y probado: el grupo es responsable de todo lo entregado.
