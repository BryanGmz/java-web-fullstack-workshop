# Laboratorio IPC2 (3236) - Vacaciones diciembre 2026

CUNOC, USAC. Del 7 al 29 de diciembre de 2026.

Aquí queda lo que se programa en clase: el código de cada demostración, las plantillas de práctica y los scripts SQL de ejemplo. Cada sesión tiene su carpeta y su README con los pasos en el orden en que se hacen en el laboratorio, para que pueda repetirlos en su máquina.

El enunciado, el programa y las diapositivas están en el espacio del curso en Teams. Su proyecto va en **su propio repositorio privado**, no en este.

## Sesiones

| # | Fecha | Carpeta |
|---|---|---|
| 1 | Lun 7 dic | [Git, enums y streams](sesion-01-git-enums-streams/) |
| 2 | Mar 8 dic | [Análisis, E/R y SQL](sesion-02-analisis-er-sql/) |
| 3 | Lun 14 dic | [Backend: Servlets, JDBC y JWT](sesion-03-backend-servlets-jwt/) |
| 4 | Mar 15 dic | [Angular contra la API](sesion-04-angular/) |
| 5 | Lun 21 dic | [Reportes con JasperReports](sesion-05-jasperreports/) |
| 6 | Mar 22 dic | [Taller de reportes y pre-revisión](sesion-06-taller-reportes/) |
| 7 | Lun 28 dic | Defensas |
| 8 | Mar 29 dic | Defensas y notas preliminares |

Entregas del proyecto Ticket-Zone, con tag en su repo:

| Entrega | Fecha | Tag |
|---|---|---|
| Hito 1 | Lun 14 dic, 16:00 | `h1` |
| Hito 2 | Lun 21 dic, 16:00 | `h2` |
| Final | Lun 28 dic, 17:00 | `v1.0` |

## Cómo usarlo

Clónelo una vez y actualícelo antes de cada clase:

```bash
git clone <url-de-este-repo> ipc2-lab
cd ipc2-lab
git pull
```

No trabaje dentro de este clon. Copie la carpeta que necesite a su repo; si modifica algo aquí, el siguiente `git pull` le va a dar conflictos.

Para preparar su máquina para las sesiones 3 y 4 (Tomcat 10.1 y MySQL instalados, NetBeans o IntelliJ), siga la [guía de instalación](inicio-desde-cero/).

Los proyectos Maven se corren desde su propia carpeta:

```bash
cd sesion-01-git-enums-streams/demo-sesion1
mvn -q compile exec:java
```

Si la consola de Windows muestra `?` en lugar de tildes: `chcp 65001`.

## Versiones

| Herramienta | Versión |
|---|---|
| JDK | 21 LTS |
| Maven | 3.9.x |
| Git | 2.40 o superior |
| MySQL | 8.4 LTS (o 8.0) y Workbench 8 |
| Tomcat | 10.1.x (usa `jakarta.*`, no `javax.*`) |
| Node.js | LTS actual |
| Angular CLI | estable actual |
| Jaspersoft Studio | 7.x, igual que la librería JasperReports |
| Postman o Bruno | reciente |

Comprobación rápida:

```bash
java -version
mvn -v
git --version
mysql --version
```

## Reglas

- Nunca suba contraseñas. La configuración real va en `db.properties` o `config.properties`, que están en `.gitignore`; se sube el `.example`.
- `main` siempre compila. Los cambios entran por rama y pull request.
- El código de clase sirve para entender la técnica. En el proyecto se espera su propio diseño.
