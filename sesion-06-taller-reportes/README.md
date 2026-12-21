# Sesión 6: Taller de reportes y pre-revisión

Martes 22 de diciembre. Mismo entorno que la sesión 5.

Se sigue sobre `biblioq-api` y `biblioq-web` de la [sesión 5](../sesion-05-jasperreports/): no hay proyectos nuevos en esta carpeta. Son tres pasos cortos con las dos técnicas que faltan para los reportes de Ticket-Zone, y después la pre-revisión de su proyecto.

| Paso | Técnica | Reportes de Ticket-Zone que la usan |
|---|---|---|
| 1 | Grupos y subtotales | 4, 5, 6, 7, 9 |
| 2 | Una página por registro con código QR | 8 (boletos) |
| 3 | Código firmado que no se puede inventar | Boletos y validación en la puerta |
| 4 | Pre-revisión de la entrega final | Todo |

1. [Glosario](#glosario)
2. [Paso 1. Agrupar por socio con subtotales](#paso-1-agrupar-por-socio-con-subtotales)
3. [Paso 2. Carné del socio con QR](#paso-2-carné-del-socio-con-qr)
4. [Paso 3. Verificar el código](#paso-3-verificar-el-código)
5. [Paso 4. Pre-revisión de la entrega final](#paso-4-pre-revisión-de-la-entrega-final)
6. [Los 9 reportes de Ticket-Zone](#los-9-reportes-de-ticket-zone)
7. [Si falla](#si-falla)

---

## Glosario

| Término | Qué es aquí |
|---|---|
| **Grupo** | Parte las filas cada vez que cambia una expresión (`$F{socio}`). Trae dos bandas: *Group Header* (antes de las filas del grupo) y *Group Footer* (después, para el subtotal). |
| **Reset Type** | Cuándo vuelve a cero una variable: `Report` (nunca, total general) o `Group` (al empezar cada grupo, subtotal). |
| `$V{porSocio_COUNT}` | Jasper crea solo una variable con las filas de cada grupo: el nombre del grupo + `_COUNT`. |
| **QR Code** | Elemento de la paleta *Barcode* de Studio. Dibuja el texto de una expresión como QR. Necesita `jasperreports-barcode4j`. |
| **HMAC** | Una firma hecha con una clave secreta del servidor. Si alguien cambia una letra del código, la firma ya no coincide. |

---

## Paso 1. Agrupar por socio con subtotales

Todo en `prestamos.jrxml`, más una línea de SQL en el DAO.

1. La consulta, en el `.jrxml` y en `ReporteDAO`, ordenada primero por el campo del grupo. Si no, el grupo se parte cada vez que cambia el socio:

   ```sql
   ORDER BY u.nombre_completo, p.fecha_prestamo
   ```

2. *Outline* > clic derecho en el reporte > *Create Group*: nombre `porSocio`, *Group by* el campo `socio`. Studio agrega *porSocio Group Header* y *porSocio Group Footer*.
3. *Group Header*: un *Text Field* `$F{socio}` con fondo gris claro (*Mode* `Opaque`). Quite la columna Socio de *Detail* y *Column Header*, y ensanche Libro.
4. Variable `MULTAS_SOCIO`: `java.math.BigDecimal`, *Calculation* `Sum`, *Expression* `$F{multa}`, *Reset Type* `Group`, *Reset Group* `porSocio`.
5. *Group Footer*: `"Subtotal: " + $V{porSocio_COUNT} + " ejemplares"` y `$V{MULTAS_SOCIO}` con pattern `Q #,##0.00`.
6. El título: "BiblioQ · Préstamos por socio". *Summary* no cambia: `TOTAL_MULTAS` sigue con *Reset Type* `Report`.

**Resultado esperado** (sin fechas)

| Socio | Ejemplares | Multas |
|---|---|---|
| Diego Ramírez Coyoy | 5 | Q 22.00 |
| Josué Alvarado Pac | 3 | Q 0.00 |
| María José Tzul Xicará | 6 | Q 12.00 |
| **Total** | **14** | **Q 34.00** |

No hubo que tocar Java: el endpoint del PDF es el mismo. La tabla de Angular sale en el mismo orden.

Commit y tag: `s6-paso1`.

---

## Paso 2. Carné del socio con QR

El socio descarga su carné en PDF con un QR. Es lo mismo que el boleto de Ticket-Zone: una página con datos y un código.

1. `pom.xml`:

   ```xml
   <dependency>
       <groupId>net.sf.jasperreports</groupId>
       <artifactId>jasperreports-barcode4j</artifactId>
       <version>${jasper.version}</version>
   </dependency>
   ```

2. `config.properties` (y `config.properties.example`), una clave nueva, distinta a la del JWT:

   ```properties
   qr.secreto=otra-cadena-larga-y-aleatoria
   ```

3. `seguridad/CodigoFirmado.java`:

   ```java
   public static String firmar(String dato) {          // "S-4" -> "S-4.KkaDdkyRRH8IcsTo"
       return dato + "." + firma(dato);
   }

   private static String firma(String dato) {
       Mac mac = Mac.getInstance("HmacSHA256");
       mac.init(new SecretKeySpec(CLAVE, "HmacSHA256"));
       byte[] hmac = mac.doFinal(dato.getBytes(StandardCharsets.UTF_8));
       return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac).substring(0, 16);
   }
   ```

4. `reportes/carne.jrxml` en Studio:
   - Parámetros `ID_SOCIO` (`java.lang.Integer`, *Default Value* `4` para el *Preview*) y `CODIGO` (`java.lang.String`, *Default Value* `"S-4.PRUEBA"`).
   - Consulta: `usuario` + `socio` + `sede` con `WHERE u.id_usuario = $P{ID_SOCIO}`.
   - En *Detail*: un rectángulo de borde, el nombre, usuario, CUI, sede, "socio desde" y el código en texto.
   - De la paleta *Barcode*, el elemento **QR Code**, con *Code Expression* `$P{CODIGO}`.
5. `ReporteServicio.carnePdf(idSocio)`: `ID_SOCIO` y `CODIGO = CodigoFirmado.firmar("S-" + idSocio)`.
6. `ReporteServlet`, caso `"/carne/pdf"` con el id **del token**:

   ```java
   case "/carne/pdf" -> Reportes.enviar(resp, servicio.carnePdf(usuario.id()), "carne.pdf");
   ```

7. Regla: `new Regla("GET", "/api/reportes/carne", Set.of(Rol.SOCIO))`.
8. Angular: `carnePdf()` en `ReporteService` (sin parámetros) y en `app.html` un botón "Mi carné" dentro de `@if (auth.tieneRol('SOCIO'))` que llama a `descargar(archivo, 'carne.pdf')`.

**Probar**

| Prueba | Resultado |
|---|---|
| `dramirez`, "Mi carné" | `carne.pdf` de Diego Ramírez Coyoy, con el QR y `S-4.` + 16 caracteres |
| `mtzul`, "Mi carné" | El de María José Tzul Xicará, con `S-5.…` |
| Token de `cmendez` a `/api/reportes/carne/pdf` | `403` |
| Leer el QR con el celular | El mismo texto que aparece bajo "CÓDIGO" |

Nadie puede pedir el carné de otro: la URL no lleva id.

Commit y tag: `s6-paso2`.

---

## Paso 3. Verificar el código

Lo que haría el lector de la puerta.

1. En `CodigoFirmado`, `verificar(codigo)`: separa en el último `.`, vuelve a calcular la firma del dato y compara con `MessageDigest.isEqual`. Devuelve `Optional<String>` con el dato, o vacío.
2. `web/CarneServlet.java` con `@WebServlet("/api/carnes/verificar")`: responde `{"valido": true, "dato": "S-4"}` o `{"valido": false, "motivo": "Código alterado o inventado"}`.
3. Regla: `new Regla("GET", "/api/carnes/verificar", GESTION)`.

**Probar** (con el código de su carné y el token de `cmendez`)

```bash
curl -G -H "Authorization: Bearer $TOKEN" --data-urlencode "codigo=S-4.KkaDdkyRRH8IcsTo" http://localhost:8080/biblioq-api/api/carnes/verificar
# {"valido":true,"dato":"S-4"}
```

| Código | Resultado |
|---|---|
| El del carné | `valido: true` |
| El mismo con `S-5` en lugar de `S-4` | `valido: false` |
| `inventado` | `valido: false` |
| Con el token de un SOCIO | `403` |

Commit y tag: `s6-paso3`.

**En Ticket-Zone:** el código del boleto se genera **al pagar** y se guarda en la tabla de boletos (columna única). El reporte 8 lo lee con la consulta, igual que cualquier otro campo. Al validar en la puerta: primero la firma (¿lo emitimos nosotros?), luego el estado en la base (¿activo, de esta función, no usado?). Para "todos los boletos de una compra", una página por fila: en *Detail*, al final, un elemento *Break* de tipo *Page*.

---

## Paso 4. Pre-revisión de la entrega final

Entrega: **lunes 28 de diciembre, 17:00, tag `v1.0`**. Revise su repo con esta lista y pregunte en clase lo que no tenga claro.

**Repositorio**

- [ ] Carpetas `backend/`, `frontend/`, `db/`, `reportes/`, `docs/` y `README.md` en la raíz.
- [ ] El README dice qué hay en cada carpeta y cómo correr todo desde cero.
- [ ] Ni `config.properties`, ni `target/`, ni `node_modules/` en el repo (`git status` antes de cada commit).
- [ ] Commits a lo largo de las semanas, no uno solo al final. Tags `h1` y `h2` puestos.

**Base de datos**

- [ ] `db/` corre sin errores en una base vacía: DDL, DCL y datos de prueba.
- [ ] Datos mínimos: 1 administrador, 3 organizadores, 10 compradores, 3 validadores, 3 recintos, 5 eventos en distintos estados, 3 cupones.
- [ ] La app se conecta con su usuario de permisos mínimos, nunca con root.

**Seguridad**

- [ ] Token que vence a los pocos minutos y se renueva; al cerrar sesión ya no se renueva.
- [ ] Cada regla de rol y de dueño se revisa en el servidor (pruébela con Postman, no con la pantalla).
- [ ] Contraseñas con BCrypt; el error de login no dice si el usuario existe.
- [ ] Todo el SQL con `PreparedStatement`; nada de `[innerHTML]` con datos del usuario; CORS solo para su Angular.

**Funcionalidad**

- [ ] El flujo de compra completo sin sobreventa (pruébelo con dos navegadores comprando los últimos boletos).
- [ ] Cancelación con reembolso: todo o nada (transacción).
- [ ] Los 9 reportes en pantalla con sus filtros y en PDF.
- [ ] Boleto en PDF con QR y código que no se puede inventar.
- [ ] Enums y Streams usados en la lógica (y anotados para el manual).

**Documentos**

- [ ] Manual técnico: diagramas, endpoints, librerías con su justificación, seguridad, cómo evitó la sobreventa, dónde usó Enums y Streams.
- [ ] Manual de usuario por rol, con capturas.
- [ ] El `.war` y el build de Angular.

**Para la defensa:** el sistema corriendo en Tomcat local con la base cargada, y saber explicar y cambiar en vivo cualquier parte.

---

## Los 9 reportes de Ticket-Zone

| # | Reporte | Cómo armarlo |
|---|---|---|
| 1 | Ganancias por comisión | Lista con intervalo y total al final (sesión 5) |
| 2 | Top 5 eventos y organizadores | Una consulta con `UNION ALL` y una columna `tipo`; un grupo por `tipo`. `LIMIT 5` en cada parte |
| 3 | Historial de comisiones | Lista simple sin filtro |
| 4 | Ventas y ocupación | Grupo por función con subtotales (paso 1); el porcentaje se calcula en SQL |
| 5 | Asistencia contra vendidos | Una fila por función con `SUM(CASE WHEN estado = 'USADO' THEN 1 ELSE 0 END)` y similares |
| 6 | Ingresos netos por función | Grupo por evento con subtotales y total general |
| 7 | Historial de compras y recargas | Lista ordenada por fecha; el id del comprador sale del token |
| 8 | Boleto con QR | Una página por boleto con QR (pasos 2 y 3) |
| 9 | Bitácora de validaciones | Lista con filtros; el resumen por motivo, como grupo o como segunda consulta |

Todo el cálculo pesado conviene hacerlo en la consulta SQL; el `.jrxml` solo acomoda y suma.

---

## Si falla

| Síntoma | Causa | Qué hacer |
|---|---|---|
| El mismo socio aparece en varios grupos | La consulta no está ordenada por el campo del grupo | `ORDER BY` primero por ese campo |
| El subtotal acumula los grupos anteriores | La variable tiene *Reset Type* `Report` | *Reset Type* `Group` y el grupo correcto |
| `Could not resolve type id 'barcode4j:QRCode'` | Falta `jasperreports-barcode4j` | Agréguela al `pom.xml` |
| `Falta la clave qr.secreto` al desplegar | No está en `config.properties` | Agréguela |
| El *Preview* de Studio falla en el carné | Parámetros sin valor por defecto | *Default Value Expression* en `ID_SOCIO` y `CODIGO` |
| Todos los códigos salen inválidos al verificar | Cambió `qr.secreto` después de generar los carnés | Con otra clave, las firmas viejas ya no coinciden: no cambie la clave en producción |
