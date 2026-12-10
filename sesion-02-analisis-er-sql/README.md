# Sesión 2: análisis, E/R y SQL

Martes 8 de diciembre. MySQL 8, Workbench, Java 21, Maven 3.9.

Todo se modela con el caso **BiblioQ**, distinto a Ticket-Zone a propósito: aquí se ve el método y ustedes lo aplican a su proyecto.

1. [El caso BiblioQ](#1-el-caso-biblioq)
2. [Lectura del enunciado](#2-lectura-del-enunciado)
3. [Análisis en vivo](#3-análisis-en-vivo)
4. [Del concepto a las tablas](#4-del-concepto-a-las-tablas)
5. [SQL en vivo](#5-sql-en-vivo)
6. [Conexión desde Maven](#6-conexión-desde-maven)
7. [Arranque del Hito 1](#7-arranque-del-hito-1)

Antes de empezar: MySQL corriendo, Workbench conectado como root, VS Code con la extensión **PlantUML** (jebbs). Con `!pragma layout smetana` no hace falta Graphviz. Si prefiere no instalarla, las imágenes `.png` de [diagramas/](diagramas/) son las mismas.

---

## 1. El caso BiblioQ

La Biblioteca Municipal de Quetzaltenango tiene dos sedes. Presta libros con fichas de papel, pierde ejemplares, no sabe quién debe qué y a veces un libro "aparece disponible" pero alguien más se lo llevó.

1. Cualquier persona puede **registrarse en línea como socio** con nombre completo, CUI, correo, teléfono y fecha de nacimiento. El correo y el CUI no se pueden repetir. La cuenta queda pendiente hasta que un **bibliotecario** verifica el DPI en el mostrador.
2. El **administrador** crea las cuentas de los bibliotecarios y administra sedes y categorías.
3. De cada **libro** se guarda ISBN, título, autores (puede tener varios), editorial, año y categoría. Hay varias **copias** de un libro, cada una con código de inventario y sede. Una copia puede estar disponible, prestada, en reparación o dada de baja.
4. El bibliotecario **registra un préstamo**: busca al socio y escanea una o más copias. **Como máximo 3 copias** a la vez. Plazo de **14 días**. Con una multa pendiente no se presta nada.
5. Un préstamo se **renueva una sola vez**, si nadie reservó ese libro.
6. Al **devolver** con atraso se genera una **multa de Q2.00 por día y por copia**. El monto de una multa ya generada no cambia aunque cambie la tarifa.
7. Sin copias disponibles, el socio puede **reservar el libro**. Las reservas van en orden de llegada; al devolverse una copia, el primero tiene **48 horas** para recogerla.
8. "Nunca debe pasar que el sistema le preste la misma copia a dos personas".
9. Reportes: libros más prestados por mes y socios con multas pendientes.
10. Cada intento de inicio de sesión queda registrado y ese registro no se puede modificar.

---

## 2. Lectura del enunciado

Cuatro marcas:

| Marca | Produce | En BiblioQ |
|---|---|---|
| Sustantivos | Conceptos y datos | socio, copia, préstamo |
| Verbos con actor | Casos de uso | "el bibliotecario registra un préstamo" |
| Reglas: *nunca, solo, como máximo, no se puede* | Validaciones | "como máximo 3 copias" |
| Estados y tiempos | Ciclos de vida | pendiente → activo; 14 días |

Ejemplos con las notas 1, 3 y 4:

| Texto | Qué produce |
|---|---|
| "puede **registrarse** como socio" | CU Registrarse como socio |
| "correo y CUI **no se pueden repetir**" | `UNIQUE` en la BD y validación en la API |
| "la cuenta queda **pendiente**" | ciclo de vida de la cuenta |
| "varias **copias** del mismo libro" | dos conceptos: Libro (obra) y Copia (física) |
| "**como máximo 3** copias" | validación del CU Registrar préstamo |

Un sustantivo no siempre es tabla (el CUI es atributo) y un verbo no siempre es caso de uso ("escanea" es un paso).

**Con Ticket-Zone (10 min):** marcar las secciones *Usuarios y registro* y *Módulo de Organizador*, y anotar 3 preguntas para el cliente. Lo que decidan suponer, se documenta.

---

## 3. Análisis en vivo

### 3.1 Glosario

Un glosario define, no repite el nombre:

| Término | Definición |
|---|---|
| Libro | Obra identificada por su ISBN. No se presta: se prestan sus copias. |
| Copia | Ejemplar físico con código de inventario único y una sede. Es lo que se presta. |
| Préstamo | Entrega de una a tres copias a un socio activo por 14 días, registrada por un bibliotecario. |

### 3.2 Casos de uso de alto nivel

Actores: Visitante, Socio, Bibliotecario, Administrador.

```
CU-04  Registrar préstamo
Actores: Bibliotecario (iniciador)
Tipo: primario, esencial
Descripción: El bibliotecario identifica al socio, registra de una a tres copias
y el sistema crea el préstamo con fecha de vencimiento a 14 días.
```

Diagrama: [diagramas/01_casos_de_uso.puml](diagramas/01_casos_de_uso.puml) (Alt+D para la vista previa).

- Nombre verbo + objeto: "Registrar préstamo", no "Préstamos".
- `<<extend>>` apunta al caso base: "Generar multa" extiende "Registrar devolución" si hay atraso.
- Errores típicos: un caso por pantalla, flechas entre actores, CRUD suelto ("Insertar libro") en vez de "Gestionar catálogo".

![Casos de uso](diagramas/casos_de_uso.png)

### 3.3 Caso de uso expandido

```
CU-04 Registrar préstamo
Actor principal: Bibliotecario
Precondiciones: El bibliotecario inició sesión.
Postcondiciones: Existe un préstamo ACTIVO; cada copia quedó PRESTADA.

Flujo principal
 Actor                                   Sistema
 1. Ingresa el CUI del socio.            2. Muestra datos del socio, copias
                                            prestadas y multas pendientes.
 3. Ingresa el código de una copia.      4. Muestra título y sede, y la agrega.
 5. Repite 3 y 4 para cada copia.
 6. Confirma el préstamo.                7. Registra el préstamo a 14 días,
                                            marca las copias como prestadas
                                            y muestra el comprobante.

Flujos alternos
 2a. El socio no existe o no está ACTIVO: lo indica y termina.
 2b. El socio tiene multa PENDIENTE: lo indica y termina.
 4a. La copia no está DISPONIBLE: muestra su estado y no la agrega.
 4b. El socio pasaría de 3 copias: lo indica y no la agrega.
 7a. Otra persona prestó una de las copias mientras tanto: no registra
     nada e indica qué copia ya no está disponible.
```

El 7a es la nota 8 del cliente. En el análisis solo se declara qué debe pasar; cómo se garantiza (transacciones y concurrencia) se ve el lunes 14. Cada regla del cliente tiene que aparecer en un flujo alterno o en una precondición.

### 3.4 Diagrama de secuencia del sistema

[diagramas/02_ssd_registrar_prestamo.puml](diagramas/02_ssd_registrar_prestamo.puml)

- Dos participantes: el actor y el sistema como caja negra. Nada de Servlets, DAOs ni tablas.
- Cada paso que el sistema procesa es una operación con parámetros: `iniciarPrestamo(cuiSocio)`, `agregarCopia(codigo)`, `confirmarPrestamo()`.
- El `loop` es el paso 5.
- Estas operaciones serán los endpoints del Hito 2.

![SSD Registrar préstamo](diagramas/ssd_registrar_prestamo.png)

Ticket-Zone pide SSD de **6 flujos**: búsquenlos en el enunciado.

---

## 4. Del concepto a las tablas

### 4.1 Tres niveles

[03_modelo_conceptual.puml](diagramas/03_modelo_conceptual.puml): conceptos, atributos y multiplicidades, sin tipos ni FK.

![Modelo conceptual](diagramas/modelo_conceptual.png)

[04_er_fragmento.puml](diagramas/04_er_fragmento.puml): E/R en notación de Chen, con atributos de relación.

![E/R](diagramas/er_fragmento.png)

El diagrama de tablas lo genera Workbench desde el DDL (4.3). Los tres tienen que ser coherentes: si el conceptual dice que un préstamo tiene de 1 a 3 copias, el E/R y las tablas lo deben permitir.

### 4.2 Reglas de mapeo

| En el E/R | En las tablas | BiblioQ |
|---|---|---|
| 1:N | FK del lado N | `ejemplar.id_libro` |
| N:M | Tabla intermedia, PK compuesta | `libro_autor` |
| Atributo de N:M | Columna de la intermedia | `libro_autor.orden` |
| Encabezado y detalle | Dos tablas | `prestamo`, `detalle_prestamo` |
| Especialización | Tabla 1 a 1, PK que es FK | `usuario`, `socio` |
| Valor que cambia después | Se copia al registro | `multa.monto` |
| Registro que no se borra | Estado en vez de `DELETE` | `prestamo.estado` |

Preguntas:

- ¿Por qué `fecha_devolucion` está en el detalle? Cada copia se devuelve en una fecha distinta.
- ¿Por qué la multa guarda el monto si se puede calcular? Nota 6: la tarifa cambia, la multa no.
- ¿`ENUM` o tabla catálogo? `ENUM` si los valores son fijos y el código depende de ellos; tabla si el administrador los crea, como `categoria`. En Java, ese `ENUM` es un `enum`.

### 4.3 Diagrama de tablas

Después de correr `01_ddl.sql`: Workbench, *Database > Reverse Engineer*, elegir `biblioq`. Exportar con *File > Export* a PNG o PDF para `docs/`. El diagrama sale del script, así nunca se desincroniza.

---

## 5. SQL en vivo

Scripts en [biblioteca-db/](biblioteca-db/). En Workbench se abren y se corren con el rayo. Desde la terminal:

```bash
cd biblioteca-db
mysql -u root -p < 01_ddl.sql
mysql -u root -p < 02_dcl.sql
mysql -u root -p < 03_dml_datos_prueba.sql
```

En PowerShell `<` no funciona: `cmd /c "mysql -u root -p < 01_ddl.sql"`, o entrar a `mysql` y usar `SOURCE 01_ddl.sql;`.

### 5.1 DDL: `01_ddl.sql`

Recorrer solo esto:

1. `CREATE DATABASE ... utf8mb4` y `SET NAMES utf8mb4`: si no, las tildes se guardan mal.
2. `usuario`: `password_hash CHAR(60)` para BCrypt, `UNIQUE` en username y correo, `ENUM` de rol y estado.
3. `socio`: PK que también es FK; `CHECK` del CUI con expresión regular.
4. `libro_autor`: PK compuesta.
5. `multa`: `DECIMAL(10,2)` para dinero (nunca `FLOAT` ni `DOUBLE`), FK compuesta y un `CHECK` entre dos columnas.

### 5.2 DCL: `02_dcl.sql`

- Usuario `'biblioq_app'@'localhost'`, no `'%'`.
- Permisos por tabla. Sin `DROP`, `ALTER` ni `CREATE`. Sin `DELETE` en tablas de historial.
- `bitacora_acceso` solo con `SELECT, INSERT`: la base garantiza que no se modifica aunque el código falle.

Probarlo:

```bash
mysql -u biblioq_app -p biblioq
```

```sql
SELECT COUNT(*) FROM libro;                  -- funciona
DROP TABLE libro;                            -- ERROR 1142
UPDATE bitacora_acceso SET exitoso = FALSE;  -- ERROR 1142
```

Todas las pruebas juntas:

```bash
mysql -u biblioq_app -p biblioq --force < 05_prueba_permisos.sql
```

### 5.3 DML: `03_dml_datos_prueba.sql`

- `START TRANSACTION ... COMMIT`: entran todos los datos o ninguno.
- Contraseñas como hash BCrypt, nunca en texto plano, ni en datos de prueba. Todas son `Prueba123!`.
- `UPDATE` y `DELETE` siempre con `WHERE`.

Verificar con el usuario de la app (`JOIN`, `LEFT JOIN`, `GROUP BY`, `GROUP_CONCAT`):

```bash
mysql -u biblioq_app -p biblioq < 04_consultas_verificacion.sql
```

### 5.4 Las restricciones trabajan por ustedes

```bash
mysql -u biblioq_app -p biblioq --force < 06_errores_a_proposito.sql
```

Seis errores esperados: 1062 (UNIQUE), 1452 (FK), 3819 dos veces (CHECK), 1265 (ENUM) y 1048 (NOT NULL). Cada uno es un error que el sistema no puede tener aunque la API se equivoque.

En Workbench, para los scripts que fallan a propósito: *Query > Continue on SQL Script Error*.

---

## 6. Conexión desde Maven

Proyecto: [conexion-jdbc/](conexion-jdbc/).

1. `pom.xml`: Java 21 y `mysql-connector-j`.
2. `db.properties.example` y `.gitignore`: la contraseña real va en `db.properties`, que no se sube.
3. `ConexionBD.obtener()` y `PruebaConexion`: `PreparedStatement` y `try-with-resources`.

```bash
cd conexion-jdbc
cp db.properties.example db.properties     # Windows: copy
# poner la contraseña de 02_dcl.sql: Biblio_App_2026!
mvn -q compile exec:java
```

```
Conectado como: biblioq_app@localhost
Servidor MySQL: 8.x

Cien años de soledad           1 disponible(s)
Clean Code                     1 disponible(s)
Cosmos                         0 disponible(s)
...
```

Esto es el último punto del Hito 1: Maven conectándose a **su** base con **su** usuario de permisos mínimos. Para su proyecto cambien el paquete, la URL y la consulta.

---

## 7. Arranque del Hito 1

Antes de salir, en su repo:

```bash
mkdir -p docs db
# docs/glosario.md con 5 términos de Ticket-Zone
# db/01_ddl.sql con su encabezado
git add docs db
git commit -m "Agrega estructura de docs y glosario inicial"
git push
```

Entrega: lunes 14 a las 16:00, con tag. Se califica lo que esté en el tag.

```bash
git tag h1
git push origin h1
git ls-remote --tags origin     # debe aparecer refs/tags/h1
```
