# Guía de instalación: NetBeans o IntelliJ con Tomcat y MySQL

Cómo preparar su máquina para las sesiones 3 y 4: Tomcat y MySQL instalados en su computadora, y el proyecto `biblioq-api` corriendo desde NetBeans o IntelliJ. Los pasos del proyecto están en el README de cada sesión.

1. [Qué instalar](#1-qué-instalar)
2. [Abrir el proyecto](#2-abrir-el-proyecto)
3. [NetBeans: registrar Tomcat, correr y depurar](#3-netbeans-registrar-tomcat-correr-y-depurar)
4. [IntelliJ IDEA: correr y depurar](#4-intellij-idea-correr-y-depurar)
5. [Errores comunes](#5-errores-comunes)

---
## 1. Qué instalar

| Herramienta | Versión | Comprobar |
|---|---|---|
| JDK | 21 | `java -version` |
| Maven | 3.9 (NetBeans e IntelliJ traen uno) | `mvn -v` |
| MySQL Server | 8.0 o 8.4, puerto 3306 | `mysql --version` |
| Tomcat | **10.1**, descargado como zip | `catalina version` en `bin/` |

Tomcat 10.1 implementa Jakarta Servlet 6.0 (paquetes `jakarta.servlet`). Tomcat 9 usa `javax.servlet` y no le va a servir.

En Windows baje el **zip** de Tomcat (*64-bit Windows zip*), no el instalador de servicio, y descomprímalo en una ruta sin espacios, por ejemplo `C:\tomcat\apache-tomcat-10.1.x`. El IDE arranca y detiene Tomcat con los scripts de `bin\`. El instalador lo deja como servicio de Windows, que ocupa el 8080 y choca con el IDE. Si ya lo instaló así, detenga el servicio en *Servicios* y póngalo en inicio manual.

Variables de entorno (Windows: *Editar las variables de entorno del sistema*):

```
JAVA_HOME     = C:\Program Files\Java\jdk-21
CATALINA_HOME = C:\tomcat\apache-tomcat-10.1.x
Path         += %JAVA_HOME%\bin;C:\Program Files\MySQL\MySQL Server 8.4\bin
```

Cierre y vuelva a abrir la terminal después de cambiarlas.

---

## 2. Abrir el proyecto

Copie `sesion-03-backend-servlets-jwt/biblioq-api` fuera del clon. Luego:

- **NetBeans:** *File > Open Project* y elija la carpeta (reconoce el `pom.xml`).
- **IntelliJ:** *File > Open*, elija el `pom.xml` y *Open as Project*.

La base y `config.properties` se preparan en el paso 1 del [README de la sesión 3](../sesion-03-backend-servlets-jwt/README.md#paso-1-preparar-la-base-y-desplegar-la-plantilla).

Si crea un proyecto web nuevo con el asistente del IDE, revise que quede así:

| Qué | Debe quedar |
|---|---|
| `<packaging>` | `war` |
| `<maven.compiler.release>` | `21` |
| Jakarta | solo `jakarta.servlet:jakarta.servlet-api:6.0.0` con `<scope>provided</scope>`. Quite `jakarta.jakartaee-api`: trae JPA, JAX-RS y otras APIs que Tomcat no implementa. |
| `web.xml` | encabezado `https://jakarta.ee/xml/ns/jakartaee`, `version="6.0"` (copie el de la plantilla) |

---

## 3. NetBeans: registrar Tomcat, correr y depurar

Registrar Tomcat (una vez):

1. *Tools > Servers > Add Server...*
2. *Apache Tomcat or TomEE* > *Next*.
3. *Server Location*: la carpeta de Tomcat (`C:\tomcat\apache-tomcat-10.1.x`).
4. *Username* y *Password*: invente unos (por ejemplo `nbadmin`) y marque *Create user if it does not exist*. NetBeans los agrega a `conf/tomcat-users.xml` para desplegar con el Manager.
5. *Finish*. En la pestaña *Platform* del servidor, verifique que el *Java Platform* sea JDK 21.

Asociar el proyecto (una vez): clic derecho en el proyecto > *Properties > Run*. Ponga *Server* = Apache Tomcat, y *Context Path* = `/biblioq-api` (o `/biblioq-api`). NetBeans guarda esto en `nb-configuration.xml`, que está en el `.gitignore`.

Correr: *Run Project* (F6). Compila, despliega y abre el navegador. Probar `http://localhost:8080/biblioq-api/api/libros`.

Depurar: ponga un breakpoint en `doGet` y use *Debug Project* (Ctrl+F5). NetBeans arranca Tomcat en modo depuración. Al llamar `/api/libros` desde el navegador o Postman, se detiene en la línea.

El log de Tomcat sale en la pestaña *Output > Apache Tomcat*. Si ya tenía Tomcat corriendo por su cuenta, deténgalo antes: NetBeans necesita arrancarlo él.

## 4. IntelliJ IDEA: correr y depurar

Desde la versión 2025.3, IntelliJ IDEA es un solo producto. Sin suscripción no trae la integración con Tomcat. Esa función es del plugin *Jakarta EE: Application Servers*, que solo funciona con la suscripción Ultimate ([documentación de JetBrains](https://www.jetbrains.com/help/idea/application-servers-support.html)). Hay tres caminos:

| Camino | Qué necesita |
|---|---|
| A. Desplegar el `.war` a mano y depurar con *Remote JVM Debug* | Nada extra. Funciona siempre. |
| B. Ultimate con licencia educativa gratuita de JetBrains | Pedirla con su correo de estudiante en jetbrains.com/community/education |
| C. Plugin *Smart Tomcat* (Marketplace) | No lo he probado con Tomcat 10.1. Si falla, use A. |

### A. Desplegar a mano (sin suscripción)

Arrancar Tomcat en modo depuración, en una terminal aparte:

```bash
# Windows (cmd)
%CATALINA_HOME%\bin\catalina.bat jpda start
# Linux o macOS
$CATALINA_HOME/bin/catalina.sh jpda start
```

`jpda` deja a Tomcat escuchando al depurador en `localhost:8000`.

Compilar y desplegar, desde la terminal de IntelliJ (*View > Tool Windows > Terminal*):

```bash
mvn -q package
copy target\biblioq-api.war %CATALINA_HOME%\webapps\       # Linux o macOS: cp target/biblioq-api.war $CATALINA_HOME/webapps/
```

Tomcat ve el `.war` nuevo y lo vuelve a desplegar en unos segundos. Repita esos dos comandos después de cada cambio. En la ventana *Maven*, *Lifecycle > package* hace lo mismo que `mvn package`.

Depurar (una vez): *Run > Edit Configurations > + > Remote JVM Debug*, *Host* `localhost`, *Port* `8000`. Guárdela como "Tomcat". Con Tomcat corriendo, elija esa configuración y pulse *Debug*. Ponga un breakpoint en `doGet` y llame `/api/libros`.

Log: `%CATALINA_HOME%\logs\catalina.<fecha>.log` y `localhost.<fecha>.log` (las excepciones de los Servlets quedan en este último).

Detener: `catalina.bat stop` (o `catalina.sh stop`).

### B. Ultimate

*Run > Edit Configurations > + > Tomcat Server > Local*. *Application server*: *Configure...* y elija la carpeta de Tomcat. En *Deployment*, *+ > Artifact > biblioq-api:war exploded* y *Application context* `/biblioq-api`. Luego *Run* o *Debug*.

## 5. Errores comunes

| Síntoma | Causa | Arreglo |
|---|---|---|
| `No suitable driver found for jdbc:mysql://...` | Dentro de Tomcat, `DriverManager` no siempre encuentra el driver de `WEB-INF/lib` | Use el pool de la plantilla (`ConexionBD`), que indica el driver con `setDriverClassName`. Con `DriverManager`, llame antes a `Class.forName("com.mysql.cj.jdbc.Driver")`. |
| `Access denied for user 'biblioq_app'@'localhost'` | No corrió el DCL, o la clave de `config.properties` no coincide | Corra `02_dcl.sql` otra vez y copie la clave exacta |
| `Communications link failure` | MySQL no está corriendo, o no está en el 3306 | Windows: *Servicios > MySQL84 > Iniciar*. Revise el puerto en `db.url`. |
| `Public Key Retrieval is not allowed` | Usuario con `caching_sha2_password` y conexión sin SSL | Agregue `&allowPublicKeyRetrieval=true` a `db.url`, solo en desarrollo |
| `IllegalStateException: Falta src/main/resources/config.properties` | No copió el `.example`, o lo dejó en la raíz del proyecto | Debe estar en `src/main/resources/` |
| 404 en `/biblioq-api/api/libros` | Otro context path, o el despliegue falló | Revise el nombre del `.war` (`finalName`) o el *Context Path* del IDE. En el log busque `SEVERE`. |
| `ClassNotFoundException: javax.servlet...` o el Servlet no carga | Tomcat 9, o un import `javax.servlet` | Use Tomcat 10.1 e imports `jakarta.servlet` |
| `UnsupportedClassVersionError ... class file version 65.0` | Tomcat arrancó con un JDK anterior a 21 | `JAVA_HOME` al JDK 21. En NetBeans, *Platform* del servidor. |
| `Address already in use: bind` o `Port 8080 is already in use` | Otro Tomcat, Oracle XE u otro programa usa el 8080 | Cierre el otro programa, o cambie `port="8080"` en `conf/server.xml` |
| NetBeans: `Deployment error: Starting of Tomcat failed` | Tomcat ya estaba corriendo por fuera, o falta el usuario del Manager | Detenga el otro Tomcat. *Tools > Servers*: revise usuario y clave. |
| Cambié código y no se ve | El `.war` viejo sigue desplegado | Vuelva a `mvn package` y copiar. En NetBeans: *Clean and Build* y F6. |
| Fechas corridas seis horas | Tomcat o MySQL con otra zona horaria | `serverTimezone=America/Guatemala` en `db.url` y la zona de Windows en Guatemala |
