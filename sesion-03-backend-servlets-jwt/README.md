# Sesión 3: API REST con Servlets, JDBC y JWT

Lunes 14 de diciembre. Java 21, Maven 3.9, Tomcat 10.1, MySQL 8, NetBeans o IntelliJ.

Se construye `biblioq-api`: un CRUD de libros (listar, buscar, crear, editar, eliminar) y un login que entrega un token JWT. Un filtro decide quién puede crear, editar o borrar. Es un proyecto aparte, solo para practicar.

1. [Glosario](#glosario)
2. [Cómo seguir la clase](#cómo-seguir-la-clase)
3. [Paso 1. Preparar la base y desplegar la plantilla](#paso-1-preparar-la-base-y-desplegar-la-plantilla)
4. [Paso 2. Modelo y DAO](#paso-2-modelo-y-dao)
5. [Paso 3. Servicio y Servlet de consulta](#paso-3-servicio-y-servlet-de-consulta)
6. [Paso 4. Crear, editar y eliminar](#paso-4-crear-editar-y-eliminar)
7. [Paso 5. Login con JWT](#paso-5-login-con-jwt)
8. [Paso 6. Filtro de autorización y CORS](#paso-6-filtro-de-autorización-y-cors)
9. [Paso 7. JSP, AJAX y XSS](#paso-7-jsp-ajax-y-xss)
10. [Si falla](#si-falla)

---

## Glosario

| Término | Qué es aquí |
|---|---|
| **HTTP: request y response** | El navegador o Angular manda una petición (método, ruta, cabeceras, cuerpo) y el servidor devuelve una respuesta (código de estado, cabeceras, cuerpo). |
| **Método** | `GET` consulta, `POST` crea, `PUT` reemplaza, `DELETE` borra. |
| **Código de estado** | `200` bien, `201` creado, `204` bien sin cuerpo, `400` datos inválidos, `401` sin sesión, `403` sin permiso, `404` no existe, `409` choca con una regla, `500` error del servidor. |
| **JSON** | El formato de texto con el que viajan los datos entre Angular y la API. |
| **Tomcat** | El servidor que recibe las peticiones HTTP y se las pasa a los Servlets. |
| **war** | El archivo que genera Maven con todo el proyecto. Se copia a Tomcat para desplegarlo. |
| **Maven y pom.xml** | Maven compila y empaqueta. El `pom.xml` dice qué librerías usa el proyecto. |
| **Servlet** | Una clase Java que atiende una ruta. Tomcat llama a `doGet`, `doPost`, `doPut` o `doDelete` según el método. Aquí solo traduce HTTP a Java y de vuelta. |
| **JDBC** | La API de Java para hablar con una base de datos. |
| **PreparedStatement** | Una consulta SQL con `?` en lugar de los valores. El driver los envía aparte, así que un texto como `' OR 1=1` no cambia la consulta (evita la inyección SQL). |
| **Pool de conexiones** | Un grupo de conexiones abiertas que se prestan y se devuelven. Abrir una conexión nueva en cada petición es lento. Aquí lo hace HikariCP. |
| **Modelo / DTO** | Las clases que llevan datos, aquí `record` de Java. Un DTO (Data Transfer Object) es lo que viaja como JSON; en este proyecto `Libro` sirve de modelo y de DTO. |
| **DAO** | Data Access Object: la clase que tiene el SQL de una tabla. Recibe la conexión, ejecuta y devuelve objetos. No sabe nada de HTTP. |
| **Servicio** | La clase con las reglas: valida, decide qué error devolver y abre la conexión. Llama al DAO. |
| **Filtro** | Código que corre antes de cualquier Servlet. Aquí revisa el token y el rol, y corta con `401` o `403`. |
| **Hash y BCrypt** | La contraseña nunca se guarda: se guarda un hash BCrypt. Al iniciar sesión se compara la contraseña escrita contra ese hash. |
| **JWT** | JSON Web Token: un texto firmado por el servidor con el id, el nombre y el rol del usuario. El cliente lo manda en cada petición en la cabecera `Authorization: Bearer <token>`. Se puede leer, pero no se puede cambiar sin romper la firma. |
| **CORS** | La regla del navegador que impide que una página de otro origen (Angular en el puerto 4200) lea las respuestas de la API (puerto 8080), salvo que la API lo permita. |
| **JSP** | Una página HTML que Tomcat arma en el servidor, con etiquetas como `<c:out>`. |
| **AJAX / fetch** | Pedir datos a la API desde JavaScript sin recargar la página. |
| **XSS** | Cross-Site Scripting: que un texto del usuario se ejecute como código en la página de otro. Se evita escapando lo que se imprime. |
| **CSRF** | Cross-Site Request Forgery: que otra página haga peticiones con la sesión del usuario. Funciona con cookies que el navegador manda solo; con el token en la cabecera `Authorization` no. |

Capas, de arriba a abajo:

```
Angular / Postman / curl
   │  HTTP + JSON
Filtro      ¿quién es y qué puede hacer?
Servlet     HTTP ↔ Java
Servicio    reglas y errores
DAO         SQL con PreparedStatement
Pool        conexiones con el usuario biblioq_app
MySQL
```

---

## Cómo seguir la clase

`biblioq-api/` es la plantilla: compila, despliega y se conecta a MySQL, y nada más. Lo demás se escribe en clase, un paso a la vez. Cada paso termina con un commit y un tag en este repo (`s3-paso1` a `s3-paso7`).

Copie `biblioq-api` fuera del clon y trabaje en la copia. Si se atrasa, en el clon:

```bash
git pull --tags
git checkout s3-paso4          # el proyecto tal como quedó al cerrar el paso 4
# copie a su carpeta los archivos que le falten
git checkout main
```

Para instalar Tomcat, registrarlo en NetBeans o IntelliJ y depurar, vea la [guía de instalación](../inicio-desde-cero/README.md).

Ya trae la plantilla:

| Archivo | Para qué |
|---|---|
| `pom.xml` | `war`, Java 21 y las librerías: servlet-api, mysql-connector-j, HikariCP, Jackson, bcrypt, java-jwt, JSTL |
| `config.properties.example` | Plantilla de la configuración (se copia a `src/main/resources/config.properties`) |
| `db/Configuracion.java` | Lee `config.properties` |
| `db/ConexionBD.java` | El pool: `ConexionBD.obtener()` presta una conexión, `close()` la devuelve |
| `db/InicioAplicacion.java` | Crea el pool al desplegar y lo cierra al detener Tomcat |
| `web/Json.java` | `Json.leer(req, Tipo.class)` y `Json.escribir(resp, status, objeto)` con Jackson |
| `servicio/ServicioException.java` | Un error con su código HTTP: `new ServicioException(404, "No existe")` |

---

## Paso 1. Preparar la base y desplegar la plantilla

Base de la sesión 2 más el permiso para borrar libros, como root:

```bash
cd sesion-02-analisis-er-sql/biblioteca-db
mysql -u root -p < 01_ddl.sql
mysql -u root -p < 02_dcl.sql
mysql -u root -p < 03_dml_datos_prueba.sql
mysql -u root -p < ../../sesion-03-backend-servlets-jwt/biblioteca-db/07_permisos_sesion3.sql
```

En PowerShell use `mysql -u root -p -e "source 01_ddl.sql"`, o ábralos en Workbench.

Configuración:

```bash
cd biblioq-api
cp config.properties.example src/main/resources/config.properties     # Windows: copy
```

En `config.properties`: `db.password=Biblio_App_2026!` y en `jwt.secreto` una cadena larga suya.

Abrir el proyecto en el IDE y correrlo en Tomcat (NetBeans: F6; IntelliJ: `mvn package` y copiar `target/biblioq-api.war` a `webapps/`).

**Resultado esperado**

- `http://localhost:8080/biblioq-api/` muestra "biblioq-api desplegado."
- En el log de Tomcat: `biblioq - Start completed.` (el pool se conectó).

Commit y tag: `s3-paso1`.

---

## Paso 2. Modelo y DAO

Crear en `modelo/`:

```java
public record Libro(Integer id, String isbn, String titulo, String editorial, int anio,
        int idCategoria, String categoria) { }

public record Categoria(int id, String nombre) { }
```

Crear `dao/LibroDAO` con `listar(cn, texto)`, `buscarPorId(cn, id)` y `categorias(cn)`. Cada método recibe la `Connection`, usa `PreparedStatement` y devuelve objetos:

```java
String sql = SQL_SELECT + " WHERE l.titulo LIKE ? OR l.isbn = ? ORDER BY l.titulo";
try (PreparedStatement ps = cn.prepareStatement(sql)) {
    ps.setString(1, "%" + texto + "%");
    ps.setString(2, texto);
    try (ResultSet rs = ps.executeQuery()) { /* while (rs.next()) lista.add(leer(rs)); */ }
}
```

`SQL_SELECT` une `libro` con `categoria` para traer el nombre de la categoría.

Commit y tag: `s3-paso2`. Todavía no hay nada que probar desde el navegador.

---

## Paso 3. Servicio y Servlet de consulta

1. `web/ApiServlet`: clase base para todos los Servlets. En `service()` atrapa `ServicioException` y responde su código con `{"error": "..."}`; cualquier otra excepción la registra en el log y responde `500` sin detalles. Tiene `idDeRuta(req)` para leer el `{id}` de `/api/libros/{id}`.
2. `servicio/LibroServicio`: `listar(texto)` y `buscar(id)`. Abre la conexión con `ConexionBD.obtener()` en un `try`-with-resources y llama al DAO. Si no hay libro, `ServicioException(404, ...)`.
3. `web/LibroServlet` con `@WebServlet("/api/libros/*")`: en `doGet`, sin id lista, con id busca.
4. `web/CategoriaServlet` con `@WebServlet("/api/categorias")`.

**Probar**

```bash
curl http://localhost:8080/biblioq-api/api/libros?q=cien
# [{"id":2,"isbn":"9780307474728","titulo":"Cien años de soledad","editorial":"Vintage Español","anio":1967,"idCategoria":1,"categoria":"Novela"}]
curl http://localhost:8080/biblioq-api/api/libros/99
# {"error":"No existe el libro 99"}          404
curl http://localhost:8080/biblioq-api/api/libros/abc
# {"error":"Identificador inválido"}         400
curl "http://localhost:8080/biblioq-api/api/libros?q=%27%20OR%201%3D1%20--%20"
# []        la comilla se busca como texto: no hay inyección
```

Commit y tag: `s3-paso3`.

---

## Paso 4. Crear, editar y eliminar

1. En `LibroDAO`: `insertar` (con `Statement.RETURN_GENERATED_KEYS` para obtener el id nuevo), `actualizar` y `eliminar`. Los dos últimos devuelven `executeUpdate() == 1`: si es `false`, no existía.
2. En `LibroServicio`: `crear`, `actualizar` y `eliminar`, más:
   - `validar(libro)`: ISBN de 10 o 13 dígitos, título y editorial obligatorios, año entre 1450 y 2100. Si algo falla, `400`.
   - Atrapar `SQLIntegrityConstraintViolationException` y traducir su `getErrorCode()`: `1062` (ISBN repetido) a `409`, `1451` (el libro tiene copias) a `409`, `1452` (la categoría no existe) a `400`.
3. En `LibroServlet`: `doPost` (`201` con el libro creado), `doPut` (`200`) y `doDelete` (`204`).

**Probar** (en Postman, o con `curl`; en PowerShell use `curl.exe`)

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"isbn":"9789929000001","titulo":"Prueba","editorial":"CUNOC","anio":2026,"idCategoria":5}' \
  http://localhost:8080/biblioq-api/api/libros
# 201 {"id":8,...,"categoria":"Programación"}
```

| Prueba | Resultado |
|---|---|
| El mismo POST otra vez | `409` "Ya existe un libro con ese ISBN" |
| `"isbn":"12"` | `400` "El ISBN debe tener 10 o 13 dígitos" |
| `PUT /api/libros/8` con `"idCategoria":99` | `400` "La categoría no existe" |
| `DELETE /api/libros/2` | `409` "El libro tiene copias o autores registrados" |
| `DELETE /api/libros/8` | `204` |

Fíjese: cualquiera puede crear y borrar. Eso se arregla en el paso 6.

Commit y tag: `s3-paso4`.

---

## Paso 5. Login con JWT

1. `modelo/`: `Rol` y `EstadoUsuario` (enums con los valores de la base), `Usuario` (con `passwordHash`) y `UsuarioToken` (`id`, `nombre`, `rol`: lo que va dentro del token).
2. `dao/UsuarioDAO.buscarPorUsername`.
3. `seguridad/Tokens`: `crear(usuarioToken)` firma con `jwt.secreto` y vence en `jwt.minutos`; `verificar(token)` devuelve el usuario o vacío si la firma no coincide o ya venció.
4. `servicio/AuthServicio.iniciar(username, password)`:
   - Busca el usuario y compara con `BCrypt.verifyer().verify(password.toCharArray(), hash)`.
   - Si no existe o no coincide, el mismo `401` "Usuario o contraseña incorrectos": no se le dice al atacante cuál de los dos falló.
   - Si la cuenta no está `ACTIVO`, `403`.
   - Devuelve `{ token, usuario }`.
5. `web/AuthServlet` con `@WebServlet("/api/auth/login")` y `doPost`.

**Probar**

```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{"username":"cmendez","password":"Prueba123!"}' \
  http://localhost:8080/biblioq-api/api/auth/login
# {"token":"eyJ...","usuario":{"id":2,"nombre":"Carlos Méndez Ruiz","rol":"BIBLIOTECARIO"}}
```

Con `"password":"mala"` o `"username":"nadie"`: el mismo `401`. Pegue el token en [jwt.io](https://jwt.io): se lee el contenido (no está cifrado), pero si cambia una letra la firma deja de ser válida.

Usuarios de prueba (todos con `Prueba123!`): `cmendez` es BIBLIOTECARIO, `dramirez` es SOCIO.

Commit y tag: `s3-paso5`.

---

## Paso 6. Filtro de autorización y CORS

1. `seguridad/FiltroAutenticacion` (extiende `HttpFilter`). Una lista de reglas método + ruta + roles:

   | Método | Ruta | Quién |
   |---|---|---|
   | POST | `/api/auth/login` | público |
   | GET | `/api/libros`, `/api/categorias` | público |
   | POST, PUT, DELETE | `/api/libros` | ADMIN o BIBLIOTECARIO |

   Si la regla es pública, sigue. Si no: sin token válido, `401`; con un rol que no está en la regla, `403`. Lo que no está en la lista se niega.
2. `seguridad/FiltroCors`: si el `Origin` es el de `cors.origen`, agrega las cabeceras `Access-Control-Allow-*`. A un `OPTIONS` (la pregunta previa del navegador) responde `204`.
3. `web.xml`: declarar los dos filtros sobre `/api/*`, primero CORS y luego autenticación. El orden de los `<filter-mapping>` es el orden en que corren.

**Probar**

| Petición | Resultado |
|---|---|
| `POST /api/libros` sin token | `401` "Falta el token o ya venció" |
| con `-H "Authorization: Bearer <token de dramirez>"` | `403` "No tiene permiso para esta operación" |
| con el token de `cmendez` | `201` |
| con `Authorization: Bearer x.y.z` | `401` |
| `GET /api/libros` sin token | `200` |

CORS:

```bash
curl -i -X OPTIONS -H "Origin: http://localhost:4200" http://localhost:8080/biblioq-api/api/libros
# HTTP/1.1 204   Access-Control-Allow-Origin: http://localhost:4200
curl -i -X OPTIONS -H "Origin: http://otro.com" http://localhost:8080/biblioq-api/api/libros
# HTTP/1.1 403
```

Postman y `curl` no aplican CORS: la seguridad de verdad es el filtro de autenticación.

Commit y tag: `s3-paso6`.

---

## Paso 7. JSP, AJAX y XSS

1. `webapp/catalogo.jsp`: un formulario de búsqueda y una tabla. La parte de arriba la arma Tomcat (JSP); la tabla la llena el navegador con `fetch('api/libros?q=...')` y `textContent`.
2. En `web.xml`, `<welcome-file>catalogo.jsp</welcome-file>`.

**XSS.** Abrir:

```
http://localhost:8080/biblioq-api/catalogo.jsp?q=<img src=x onerror="document.body.style.background='red'">
```

Con `<c:out value="${param.q}"/>` se ve el texto tal cual. Cambie esa línea por `${param.q}` sin `<c:out>`, vuelva a desplegar y abra la misma URL: la página se pone roja. Un enlace así lo puede mandar cualquiera. Regrese el `<c:out>`.

En la tabla pasa lo mismo: con `textContent` el texto nunca se interpreta como HTML; con `innerHTML` sí.

**CSRF.** No aplica a esta API: el token va en la cabecera `Authorization`, que el navegador no agrega por su cuenta.

Commit y tag: `s3-paso7`.

---

## Si falla

Mire primero el log de Tomcat. En NetBeans es la pestaña *Output > Apache Tomcat*. En los demás casos, `logs/catalina.<fecha>.log` y `logs/localhost.<fecha>.log`. Las excepciones de la aplicación quedan en este último.

| Síntoma | Causa | Qué hacer |
|---|---|---|
| 404 en `/biblioq-api/...` | La app no se desplegó, o tiene otro nombre | Busque `SEVERE` en el log. El nombre sale de `<finalName>` del `pom.xml` o del *Context Path* del IDE. |
| `Falta src/main/resources/config.properties` | No copió el `.example` | Paso 1 |
| `Access denied for user 'biblioq_app'@'localhost'` | No corrió `02_dcl.sql`, o la clave no coincide | Corra el script y copie la clave exacta |
| `Communications link failure` | MySQL apagado o en otro puerto | Inicie el servicio de MySQL; revise `db.url` |
| `500 Error interno del servidor` | Una excepción en su código | El detalle está en `localhost.<fecha>.log` |
| `DELETE command denied to user 'biblioq_app'` | Falta `07_permisos_sesion3.sql` | Córralo como root |
| `405 Method Not Allowed` | El Servlet no tiene ese `doXxx` | Agregue el método |
| Un cambio no se ve | Sigue el `.war` anterior | Vuelva a empaquetar y desplegar (NetBeans: *Clean and Build* y F6) |
| `ClassNotFoundException: javax.servlet...` | Tomcat 9 o imports `javax` | Tomcat 10.1 e imports `jakarta.servlet` |
| `UnsupportedClassVersionError` | Tomcat corre con un JDK anterior al 21 | `JAVA_HOME` al JDK 21 |
| `401` aunque mandó el token | Le falta `Bearer ` adelante, o venció | `Authorization: Bearer <token>`; vuelva a iniciar sesión |
| Angular: "blocked by CORS policy" | `cors.origen` distinto de `http://localhost:4200`, o falta `FiltroCors` en `web.xml` | Revise los dos |

La guía de instalación tiene más errores de NetBeans, IntelliJ y Tomcat.
