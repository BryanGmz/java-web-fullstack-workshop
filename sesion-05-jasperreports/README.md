# Sesión 5: Reportes con JasperReports

Lunes 21 de diciembre. Java 21, Maven 3.9, Tomcat 10.1, MySQL 8, Jaspersoft Studio 7.0, Angular 22.

Se agrega a BiblioQ un reporte de préstamos con filtro de fechas. El mismo reporte se ve en pantalla (JSON en una tabla de Angular) y se descarga en PDF (JasperReports). Solo ADMIN y BIBLIOTECARIO lo pueden pedir.

Es el mismo camino que siguen los 9 reportes de Ticket-Zone:

```
Angular (filtros) ──GET /api/reportes/prestamos?desde=&hasta=──────▶ JSON  ─▶ tabla en pantalla
                 └─GET /api/reportes/prestamos/pdf?desde=&hasta=──▶ PDF   ─▶ descarga
                                         │
                     prestamos.jrxml + parámetros + conexión ─▶ JasperReports
```

1. [Glosario](#glosario)
2. [Cómo seguir la clase](#cómo-seguir-la-clase)
3. [Paso 1. Librerías y datos](#paso-1-librerías-y-datos)
4. [Paso 2. El reporte en JSON](#paso-2-el-reporte-en-json)
5. [Paso 3. Diseñar el reporte en Jaspersoft Studio](#paso-3-diseñar-el-reporte-en-jaspersoft-studio)
6. [Paso 4. El PDF desde la API](#paso-4-el-pdf-desde-la-api)
7. [Paso 5. Ver y descargar desde Angular](#paso-5-ver-y-descargar-desde-angular)
8. [En su proyecto](#en-su-proyecto)
9. [Si falla](#si-falla)

---

## Glosario

| Término | Qué es aquí |
|---|---|
| **JasperReports** | La librería Java que llena un diseño con datos y lo exporta a PDF. Va en el `pom.xml`. |
| **Jaspersoft Studio** | El programa para diseñar el reporte arrastrando elementos. Guarda un `.jrxml`. Use la misma versión mayor que la librería (7). |
| **.jrxml** | El diseño en XML: la consulta, los parámetros, los campos y dónde va cada cosa. Va en `src/main/resources/reportes/`. |
| **Compilar** | Convertir el `.jrxml` en un `JasperReport` listo para llenarse. Se hace una vez y se guarda en memoria. |
| **Llenar (fill)** | Ejecutar la consulta con los parámetros y armar las páginas. |
| **Exportar** | Convertir lo llenado en PDF (un `byte[]`). |
| **Parámetro** `$P{DESDE}` | Un valor que manda Java al llenar: fechas del filtro, quién lo generó, el id del usuario. |
| **Campo** `$F{socio}` | Una columna del resultado de la consulta. |
| **Variable** `$V{TOTAL_MULTAS}` | Un cálculo sobre las filas: suma, cuenta, promedio. `$V{PAGE_NUMBER}` y `$V{REPORT_COUNT}` ya existen. |
| **Bandas** | Las franjas del diseño: *Title* (una vez arriba), *Column Header* (encabezado de la tabla), *Detail* (una vez por fila), *Page Footer* (pie de cada página), *Summary* (una vez al final, para totales). |
| **Data Adapter** | La conexión que usa Studio para mostrar la vista previa. En la API se usa la conexión del pool. |
| **Blob** | Un archivo en el navegador. Angular pide el PDF con `responseType: 'blob'`. |

En la consulta del `.jrxml`, `$P{DESDE}` se convierte en un `?` de `PreparedStatement`: no hay inyección SQL. `$P!{...}` (con `!`) pega el texto tal cual; no lo use con datos del usuario.

---

## Cómo seguir la clase

`biblioq-api/` y `biblioq-web/` son los proyectos terminados de las sesiones 3 y 4: aquí es donde se agregan los reportes. Cada paso termina con un commit y un tag en este repo (`s5-paso1` a `s5-paso5`).

Copie las dos carpetas fuera del clon y trabaje en la copia. Si se atrasa:

```bash
git pull --tags
git checkout s5-paso3
# copie a su carpeta los archivos que le falten
git checkout main
```

Instale **Jaspersoft Studio 7.0.x Community** (descarga gratuita de Jaspersoft; pide crear una cuenta).

---

## Paso 1. Librerías y datos

Más préstamos para que el reporte muestre algo, como root:

```bash
mysql -u root -p < biblioteca-db/08_datos_reportes.sql
# prestamos 11 · detalles 14 · total_multas 34.00
```

En `pom.xml`, dentro de `<properties>`:

```xml
<jasper.version>7.0.3</jasper.version>
```

Y en `<dependencies>`:

```xml
<!-- Jasper trae una versión vieja de este módulo; debe ser la misma que jackson-databind -->
<dependency>
    <groupId>com.fasterxml.jackson.dataformat</groupId>
    <artifactId>jackson-dataformat-xml</artifactId>
    <version>${jackson.version}</version>
</dependency>
<dependency>
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports</artifactId>
    <version>${jasper.version}</version>
</dependency>
<dependency>  <!-- compila el .jrxml dentro de Tomcat -->
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports-jdt</artifactId>
    <version>${jasper.version}</version>
</dependency>
<dependency>  <!-- exportar a PDF -->
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports-pdf</artifactId>
    <version>${jasper.version}</version>
</dependency>
<dependency>  <!-- fuente DejaVu Sans: tildes y ñ en el PDF -->
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports-fonts</artifactId>
    <version>${jasper.version}</version>
</dependency>
```

**Resultado esperado:** `mvn package` termina sin errores y la API sigue respondiendo como antes.

Commit y tag: `s5-paso1`.

---

## Paso 2. El reporte en JSON

Primero los datos, sin Jasper. Así se prueba la consulta y se tiene lo que Angular muestra en pantalla.

1. `modelo/FilaPrestamo.java`:

   ```java
   public record FilaPrestamo(String fecha, String socio, String libro, String ejemplar,
           String estado, BigDecimal multa) { }
   ```

2. `dao/ReporteDAO.java` con `prestamos(cn, desde, hasta)`. Si una fecha viene `null`, no se filtra por ella:

   ```sql
   SELECT p.fecha_prestamo, u.nombre_completo AS socio, l.titulo AS libro,
          e.codigo_inventario AS ejemplar, p.estado, COALESCE(m.monto, 0) AS multa
     FROM prestamo p
     JOIN usuario u           ON u.id_usuario = p.id_socio
     JOIN detalle_prestamo dp ON dp.id_prestamo = p.id_prestamo
     JOIN ejemplar e          ON e.id_ejemplar = dp.id_ejemplar
     JOIN libro l             ON l.id_libro = e.id_libro
     LEFT JOIN multa m        ON m.id_prestamo = dp.id_prestamo AND m.id_ejemplar = dp.id_ejemplar
    WHERE (? IS NULL OR p.fecha_prestamo >= ?)
      AND (? IS NULL OR p.fecha_prestamo < DATE_ADD(?, INTERVAL 1 DAY))
    ORDER BY p.fecha_prestamo
   ```

   `< hasta + 1 día` incluye todo el último día: `fecha_prestamo` tiene hora. La fecha va al JSON como texto: `rs.getObject("fecha_prestamo", LocalDateTime.class).toString()`.

3. `servicio/ReporteServicio.java` con `prestamos(desde, hasta)`: convierte `"2026-11-01"` en `java.sql.Date` (vacío es `null`) y responde `400` si el formato está mal o si `desde` es mayor que `hasta`.
4. `web/ReporteServlet.java` con `@WebServlet("/api/reportes/*")`. En `doGet`, un `switch` sobre `req.getPathInfo()`: `"/prestamos"` responde el JSON; cualquier otro, `404`.
5. En `FiltroAutenticacion`, la regla nueva:

   ```java
   new Regla("GET", "/api/reportes/prestamos", GESTION)
   ```

**Probar** (`TOKEN` es el de `cmendez`, de `/api/auth/login`)

```bash
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/biblioq-api/api/reportes/prestamos?desde=2026-11-01&hasta=2026-11-30"
# [{"fecha":"2026-11-02T10:15","socio":"Diego Ramírez Coyoy","libro":"Cien años de soledad",...,"multa":8.00}, ...]   6 filas
```

| Prueba | Resultado |
|---|---|
| Sin `desde` ni `hasta` | Las 14 filas |
| `desde=01/11/2026` | `400` "La fecha 'desde' debe tener el formato AAAA-MM-DD" |
| `desde=2026-12-01&hasta=2026-11-01` | `400` "La fecha inicial no puede ser mayor que la final" |
| Sin token | `401` |
| Con el token de `dramirez` (SOCIO) | `403` |

Commit y tag: `s5-paso2`.

---

## Paso 3. Diseñar el reporte en Jaspersoft Studio

**Data Adapter** (una vez). En *Repository Explorer*, clic derecho en *Data Adapters* > *Create Data Adapter* > *Database JDBC Connection*:

| Campo | Valor |
|---|---|
| Name | `biblioq` |
| JDBC Driver | `com.mysql.cj.jdbc.Driver` |
| JDBC Url | `jdbc:mysql://localhost:3306/biblioq` |
| Username / Password | `biblioq_app` / `Biblio_App_2026!` |
| Driver Classpath | `mysql-connector-j-9.7.0.jar` (está en `~/.m2/repository/com/mysql/mysql-connector-j/9.7.0/`) |

*Test* debe decir *Successful*.

**El reporte**

1. *File* > *New* > *Jasper Report* > *Blank A4*. Nombre `prestamos.jrxml`, guardado en `biblioq-api/src/main/resources/reportes/`. Data Adapter: `biblioq`.
2. *Outline* > *Parameters* > *Create Parameter*: `DESDE` y `HASTA` de clase `java.sql.Date`, y `GENERADO_POR` de clase `java.lang.String`.
3. *Dataset and Query* (el ícono de la base junto al diseño): pegue la consulta del paso 2 cambiando los `?` por parámetros:

   ```sql
   WHERE ($P{DESDE} IS NULL OR p.fecha_prestamo >= $P{DESDE})
     AND ($P{HASTA} IS NULL OR p.fecha_prestamo < DATE_ADD($P{HASTA}, INTERVAL 1 DAY))
   ```

   *Read Fields* crea los 6 campos. `fecha_prestamo` queda como `java.sql.Timestamp` y `multa` como `java.math.BigDecimal`.
4. Arrastre los campos a la banda *Detail*. Studio pone el título de cada columna en *Column Header*.
5. *Title*: un *Static Text* "BiblioQ · Préstamos" y un *Text Field* con el intervalo:

   ```java
   $P{DESDE} == null && $P{HASTA} == null ? "Todos los registros" : "Del " + ... + " al " + ...
   ```

6. Formatos, en *Properties* > *Text Field* > *Pattern*: la fecha `dd/MM/yyyy HH:mm` y la multa `Q #,##0.00`.
7. *Outline* > *Variables* > *Create Variable*: `TOTAL_MULTAS`, clase `java.math.BigDecimal`, *Calculation* `Sum`, *Expression* `$F{multa}`.
8. *Summary*: "Ejemplares prestados: " + `$V{REPORT_COUNT}` y `$V{TOTAL_MULTAS}`.
9. *Page Footer*: "Generado por " + `$P{GENERADO_POR}`, la fecha (`new java.util.Date()` con pattern) y "Página X de Y" (la Y es un *Text Field* con `$V{PAGE_NUMBER}` y *Evaluation Time* `Report`).
10. Fuente: seleccione todo y ponga *DejaVu Sans*. Con otra fuente, el PDF puede salir sin tildes.
11. En las propiedades del reporte, *When No Data Type* = `No Data Section`, y ponga en esa banda "No hay préstamos en ese intervalo.".

**Resultado esperado:** la pestaña *Preview* pide `DESDE` y `HASTA`. Vacíos: 14 filas y Q 34.00. Del 1 al 30 de noviembre: 6 filas y Q 26.00.

Commit y tag: `s5-paso3`.

---

## Paso 4. El PDF desde la API

1. `reporte/Reportes.java`, la única clase que conoce a Jasper:

   ```java
   public static byte[] pdf(String nombre, Map<String, Object> parametros) throws SQLException {
       Map<String, Object> params = new HashMap<>(parametros);
       params.put(JRParameter.REPORT_LOCALE, GUATEMALA);
       params.put(JRParameter.REPORT_TIME_ZONE, HORA_GUATEMALA);
       try (Connection cn = ConexionBD.obtener()) {
           JasperPrint lleno = JasperFillManager.fillReport(compilado(nombre), params, cn);
           return JasperExportManager.exportReportToPdf(lleno);
       } catch (JRException e) {
           throw new IllegalStateException("No se pudo generar el reporte " + nombre, e);
       }
   }
   ```

   - `compilado(nombre)` lee `/reportes/<nombre>.jrxml` del classpath, lo compila con `JasperCompileManager.compileReport(in)` y lo guarda en un `ConcurrentHashMap` para no compilarlo en cada petición.
   - `enviar(resp, pdf, archivo)` pone `Content-Type: application/pdf` y `Content-Disposition: attachment; filename="..."` y escribe los bytes.

2. En `ReporteServicio`, `prestamosPdf(desde, hasta, generadoPor)`: valida las fechas igual que el JSON y llama a `Reportes.pdf("prestamos", params)`. Los nombres de los parámetros son los del `.jrxml`: `DESDE`, `HASTA`, `GENERADO_POR`.
3. En `ReporteServlet`, el caso `"/prestamos/pdf"`. `GENERADO_POR` sale del token: `((UsuarioToken) req.getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO)).nombre()`.

**Probar**

```bash
curl -H "Authorization: Bearer $TOKEN" -o prestamos.pdf "http://localhost:8080/biblioq-api/api/reportes/prestamos/pdf?desde=2026-11-01&hasta=2026-11-30"
```

Abra `prestamos.pdf`: "Del 01/11/2026 al 30/11/2026", 6 filas, Q 26.00 y "Generado por Carlos Méndez Ruiz". La primera petición tarda un poco (compila); las siguientes no.

Commit y tag: `s5-paso4`.

---

## Paso 5. Ver y descargar desde Angular

```bash
ng g s core/reporte --type=service
ng g c paginas/reporte-prestamos
```

1. `modelos.ts`: `FilaPrestamo`, con los mismos campos del JSON.
2. `core/reporte.service.ts`:

   ```ts
   prestamos(desde: string, hasta: string): Observable<FilaPrestamo[]> {
     return this.http.get<FilaPrestamo[]>(`${this.url}/prestamos`, { params: filtros(desde, hasta) });
   }

   prestamosPdf(desde: string, hasta: string): Observable<Blob> {
     return this.http.get(`${this.url}/prestamos/pdf`, { params: filtros(desde, hasta), responseType: 'blob' });
   }
   ```

   `filtros()` arma los `HttpParams` solo con las fechas que vienen llenas.

3. `core/descargar.ts`: `descargar(blob, nombre)` crea un enlace con `URL.createObjectURL(blob)`, le hace `click()` y libera la URL.
4. `paginas/reporte-prestamos`:
   - Formulario reactivo con `desde` y `hasta` (`<input type="date">` da `"2026-11-01"`). Si las dos vienen y `desde > hasta`, muestra el error y no llama a la API.
   - Botón **Ver**: llena `filas = signal<FilaPrestamo[]>([])`. Tabla con `{{ f.fecha | date: 'dd/MM/yyyy HH:mm' }}` y `{{ f.multa | currency: 'GTQ' : 'symbol-narrow' }}`. El total con `computed(() => this.filas().reduce(...))`.
   - Botón **Descargar PDF**: `prestamosPdf(...).subscribe(archivo => descargar(archivo, 'prestamos.pdf'))`.
5. Ruta `reportes/prestamos` con `canActivate: [rolGuard]`, y en `app.html` el enlace "Reportes" dentro de `@if (auth.tieneRol('ADMIN', 'BIBLIOTECARIO'))`.

¿Por qué no un simple `<a href=".../pdf">`? Porque el navegador no le pone el token: la API respondería `401`. Con `HttpClient` el interceptor lo agrega.

**Probar**

| Prueba | Resultado |
|---|---|
| `cmendez`, Reportes, del 01/11/2026 al 30/11/2026, Ver | 6 filas, total Q26.00 |
| Descargar PDF | Baja `prestamos.pdf` con los mismos datos |
| Desde mayor que Hasta | "La fecha inicial no puede ser mayor que la final" |
| Sin fechas | 14 filas, Q34.00 |
| `dramirez` (SOCIO) | No ve "Reportes"; `/reportes/prestamos` lo regresa a `/libros` |

Commit y tag: `s5-paso5`.

---

## En su proyecto

| BiblioQ | Ticket-Zone |
|---|---|
| `reportes/prestamos.jrxml` en `src/main/resources` | Los diseños van en la carpeta `reportes/` de la raíz del repo (ver abajo) |
| `DESDE` y `HASTA` opcionales | "Si no se indica un intervalo, se toman en cuenta todos los registros" |
| `GESTION` en la regla del filtro | Cada reporte con el rol que dice el enunciado |
| `GENERADO_POR` del token | El id del organizador, comprador o validador **del token**, nunca de la URL |
| JSON y PDF con la misma consulta | "Verse en pantalla con sus filtros y exportarse a PDF" |

Para que Maven tome los `.jrxml` de `reportes/` (al lado de `backend/`), en el `pom.xml` del backend, dentro de `<build>`:

```xml
<resources>
    <resource>
        <directory>src/main/resources</directory>
    </resource>
    <resource>
        <directory>../reportes</directory>
        <targetPath>reportes</targetPath>
    </resource>
</resources>
```

Haga primero el reporte más sencillo de su rol (por ejemplo, el 3, historial de comisiones), de punta a punta. Después los demás son copiar y cambiar la consulta.

---

## Si falla

| Síntoma | Causa | Qué hacer |
|---|---|---|
| `NoSuchFieldError ... XmlBeanSerializerBase` o `NoSuchMethodError` de Jackson | `jackson-dataformat-xml` de Jasper no coincide con `jackson-databind` | Declare `jackson-dataformat-xml` con `${jackson.version}` (paso 1) |
| `Unrecognized field "..."` al compilar | `.jrxml` de Studio 6 con la librería 7, o al revés | La misma versión mayor en Studio y en el `pom.xml` |
| `No existe /reportes/prestamos.jrxml` | El archivo no quedó en `src/main/resources/reportes/` | Revise la ruta y vuelva a empaquetar |
| `Errors were encountered when compiling report expressions` | Error de Java en una expresión, por ejemplo `+` entre `String` y `null` | El mensaje dice el campo; pruébelo en el *Preview* de Studio |
| El PDF sale sin tildes o con cuadros | La fuente no es DejaVu Sans, o falta `jasperreports-fonts` | Ponga DejaVu Sans en todos los textos |
| Las horas salen corridas 6 horas | Falta la zona horaria | `REPORT_TIME_ZONE` en `Reportes.pdf` y `serverTimezone=America/Guatemala` en `db.url` |
| La Y de "Página X de Y" sale igual a la X | El campo no está en *Evaluation Time* `Report` | Cámbielo |
| El PDF sale con una sola página en blanco | La consulta no devolvió filas y no hay *No Data Section* | *When No Data Type* = `No Data Section` |
| Angular: `401` al descargar | Se abrió la URL con `<a href>` o `window.open` | Pídalo con `HttpClient` y `responseType: 'blob'` |
| Angular: el error del PDF dice solo "Error 400" | Con `responseType: 'blob'` el cuerpo del error también es un Blob | Valide en el formulario antes de pedirlo, o lea el Blob con `await err.error.text()` |
| Studio: *Test* del Data Adapter falla | Falta el `.jar` del driver, o MySQL apagado | *Driver Classpath* con `mysql-connector-j` |
