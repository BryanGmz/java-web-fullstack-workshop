# Sesión 4: Angular contra la API

Martes 15 de diciembre. Node LTS, Angular CLI 22, Bootstrap 5.3. El backend es `biblioq-api` de la sesión 3, desplegado en Tomcat.

Se construye `biblioq-web`: el listado de libros con búsqueda, el login y el formulario para crear y editar. Crear, editar y borrar solo los ven ADMIN y BIBLIOTECARIO.

1. [Glosario](#glosario)
2. [Cómo seguir la clase](#cómo-seguir-la-clase)
3. [Paso 1. Correr la plantilla](#paso-1-correr-la-plantilla)
4. [Paso 2. Listado de libros](#paso-2-listado-de-libros)
5. [Paso 3. Login](#paso-3-login)
6. [Paso 4. Interceptor](#paso-4-interceptor)
7. [Paso 5. Formulario, eliminar y guard](#paso-5-formulario-eliminar-y-guard)
8. [Paso 6. XSS en Angular](#paso-6-xss-en-angular)
9. [Si falla](#si-falla)

---

## Glosario

| Término | Qué es aquí |
|---|---|
| **Componente** | Una pieza de pantalla: una clase TypeScript con `@Component` y su plantilla HTML. Ejemplos: `Libros`, `Login`, `LibroForm`. |
| **Standalone** | Cada componente declara en `imports` lo que usa. Así se trabaja en Angular moderno. |
| **Módulo (`NgModule`)** | La forma anterior de agrupar componentes. Lo va a ver en proyectos viejos; en uno nuevo ya no se crea. |
| **Plantilla** | El HTML del componente, con `{{ valor }}`, `[propiedad]`, `(evento)`, `@if` y `@for`. |
| **Signal** | Un valor que, al cambiar con `.set()`, actualiza la pantalla: `libros = signal<Libro[]>([])`. |
| **Servicio** | Una clase `@Injectable` que se comparte entre componentes. Aquí hace las peticiones HTTP. Se obtiene con `inject(LibroService)`. |
| **HttpClient y Observable** | `http.get<Libro[]>(url)` devuelve un `Observable`: la petición sale cuando alguien hace `.subscribe()`. |
| **Ruta y router** | Qué componente se muestra para cada URL (`/libros`, `/login`, `/libros/:id/editar`). |
| **Directiva** | Algo que cambia un elemento del HTML. De atributo: `[class.is-invalid]="..."`. Estructurales: `@if` y `@for` (antes `*ngIf` y `*ngFor`). |
| **Pipe** | Transforma un valor al mostrarlo: `{{ libro.categoria \| uppercase }}`. |
| **Formulario reactivo** | El formulario se define en TypeScript con `FormBuilder` y validadores (`Validators.required`, `pattern`, `min`). La plantilla se conecta con `formControlName`. |
| **Interceptor** | Una función por la que pasan todas las peticiones de `HttpClient`. Aquí agrega el token y reacciona al `401`. |
| **Guard** | Una función que decide si se puede entrar a una ruta. Aquí, solo ADMIN o BIBLIOTECARIO entran al formulario. |
| **environment** | El archivo con la URL de la API, para no repetirla en cada servicio. |

Un guard o un `@if` solo esconden cosas en la pantalla. Quien decide de verdad es el filtro del backend: cualquiera puede llamar a la API con Postman.

---

## Cómo seguir la clase

`biblioq-web/` es la plantilla: un proyecto Angular ya creado, con Bootstrap, `environment` y `HttpClient` configurados, y nada más. Así se creó:

```bash
ng new biblioq-web --routing --style=css --ssr=false --skip-tests
cd biblioq-web
npm install bootstrap@5.3
ng generate environments
```

Lo demás se escribe en clase. Cada paso termina con un commit y un tag en este repo (`s4-paso1` a `s4-paso6`). Copie `biblioq-web` fuera del clon y trabaje en la copia. Si se atrasa:

```bash
git pull --tags
git checkout s4-paso3
# copie a su carpeta los archivos que le falten
git checkout main
```

Ya trae la plantilla:

| Archivo | Para qué |
|---|---|
| `angular.json` | Bootstrap en `styles` |
| `src/environments/environment*.ts` | `apiUrl: 'http://localhost:8080/biblioq-api/api'` |
| `app.config.ts` | Router y `provideHttpClient()` |
| `app.html` | La barra de navegación y el `<router-outlet />` |
| `core/errores.ts` | `mensajeDeError(err)`: saca el `{"error": "..."}` de la API, o "No hay conexión con el servidor" |

---

## Paso 1. Correr la plantilla

Antes, el backend de la sesión 3 desplegado y respondiendo:

```bash
curl http://localhost:8080/biblioq-api/api/libros
```

En `config.properties` del backend: `cors.origen=http://localhost:4200`.

```bash
cd biblioq-web
npm install
ng serve
```

**Resultado esperado:** `http://localhost:4200` muestra la barra oscura con "BiblioQ".

Commit y tag: `s4-paso1`.

---

## Paso 2. Listado de libros

```bash
ng g interface core/modelos
ng g s core/libro --type=service
ng g c paginas/libros
```

1. `core/modelos.ts`: `Libro` y `Categoria`, con los mismos nombres de campo que el JSON de la API.
2. `core/libro.service.ts`: `listar(texto)` con `HttpParams` para el `?q=`.
3. `paginas/libros`:
   - Un formulario reactivo de un campo (`texto`) con el botón Buscar.
   - `libros = signal<Libro[]>([])`. En `ngOnInit` y al buscar, `servicio.listar(...).subscribe(...)`.
   - En la plantilla, la tabla con `@for (libro of libros(); track libro.id)` y `@empty`, y `{{ libro.categoria | uppercase }}`.
4. `app.routes.ts`: `''` redirige a `libros`, y `{ path: 'libros', component: Libros }`.

**Resultado esperado:** la tabla con los 7 libros. Al buscar "cien" queda uno. En DevTools, pestaña *Network*, se ve `GET /api/libros?q=cien`.

Commit y tag: `s4-paso2`.

---

## Paso 3. Login

```bash
ng g s core/auth --type=service
ng g c paginas/login
```

1. `modelos.ts`: `Rol`, `Usuario` y `Sesion` (`{ token, usuario }`, lo que devuelve `/auth/login`).
2. `core/auth.service.ts`:
   - `login(username, password)` hace el POST y guarda la sesión en `localStorage` y en un `signal`.
   - `usuario` (un `computed`), `token()`, `tieneRol(...roles)` y `logout()`.
3. `paginas/login`: formulario reactivo con `Validators.required` en los dos campos. Si es inválido, `markAllAsTouched()` y la clase `is-invalid` de Bootstrap. Si la API responde error, se muestra `mensajeDeError(err)`.
4. Ruta `login`. En `app.html`, con `@if (auth.usuario(); as u)`, el nombre, el rol y el botón Salir; si no, el enlace a Iniciar sesión.

**Probar:** `cmendez` con una clave mala muestra "Usuario o contraseña incorrectos". Con `Prueba123!` vuelve al listado y la barra dice "Carlos Méndez Ruiz · BIBLIOTECARIO".

Commit y tag: `s4-paso3`.

---

## Paso 4. Interceptor

```bash
ng g interceptor core/auth
```

1. `core/auth-interceptor.ts`: si hay token, `req.clone({ setHeaders: { Authorization: 'Bearer ' + token } })`. Si la respuesta es `401` (y no es el login), `logout()` y navegar a `/login`.
2. `app.config.ts`: `provideHttpClient(withInterceptors([authInterceptor]))`.

**Probar:** con sesión iniciada, en DevTools > *Network*, cualquier petición lleva la cabecera `Authorization`. Todavía no hay formulario: eso es el paso 5.

Commit y tag: `s4-paso4`.

---

## Paso 5. Formulario, eliminar y guard

```bash
ng g c paginas/libro-form
ng g guard core/rol
```

1. `libro.service.ts`: `buscar(id)`, `crear`, `actualizar`, `eliminar` y `categorias()`.
2. `paginas/libro-form`:
   - El formulario con `isbn` (`pattern` de 10 o 13 dígitos), `titulo`, `editorial`, `anio` (`min` y `max`) y `idCategoria` (un `<select>` con las categorías de la API).
   - `id = input<string>()`: Angular lo llena desde la ruta `libros/:id/editar` gracias a `withComponentInputBinding()`. Si hay id, carga el libro y lo pone en el formulario con `patchValue`; al guardar, `actualizar`. Si no hay, `crear`.
   - Si la API responde `400` o `409`, se muestra el mensaje.
3. `paginas/libros`: el botón "Nuevo libro" y, en cada fila, Editar y Eliminar, todo dentro de `@if (auth.tieneRol('ADMIN', 'BIBLIOTECARIO'))`. Eliminar pide `confirm()` y vuelve a cargar la lista.
4. `core/rol-guard.ts`: sin sesión, a `/login`; sin rol ADMIN o BIBLIOTECARIO, a `/libros`.
5. Rutas `libros/nuevo` y `libros/:id/editar`, con `canActivate: [rolGuard]`.

**Probar**

| Prueba | Resultado |
|---|---|
| Sin sesión, abrir `/libros/nuevo` | Lleva a `/login` |
| Como `cmendez`, Guardar con todo vacío | Los campos en rojo, no sale la petición |
| Crear un libro con ISBN `9789929000001` | Vuelve al listado y aparece |
| Crear otro con el mismo ISBN | "Ya existe un libro con ese ISBN" |
| Editar el libro nuevo | El formulario sale lleno; al guardar se ve el cambio |
| Eliminar "Cien años de soledad" | "El libro tiene copias o autores registrados" |
| Eliminar el libro nuevo | Desaparece |
| Como `dramirez` (SOCIO) | No ve los botones; `/libros/nuevo` lo regresa a `/libros` |
| En la consola, `localStorage` con un token alterado, y guardar | El `401` lo lleva a `/login` |

Commit y tag: `s4-paso5`.

---

## Paso 6. XSS en Angular

Cree un libro con el título `<b>Prueba</b> <img src=x onerror="alert(1)">`. En el listado se ve el texto tal cual: `{{ }}` siempre escapa. Lo peligroso es `[innerHTML]` con datos del usuario; en este proyecto no se usa.

Commit y tag: `s4-paso6`.

---

## Si falla

| Síntoma | Causa | Qué hacer |
|---|---|---|
| "No hay conexión con el servidor" | Tomcat apagado, o `apiUrl` mal escrita | `curl` del paso 1; revise `environment.ts` |
| En la consola: "blocked by CORS policy" | `cors.origen` del backend no es `http://localhost:4200` | Corríjalo, vuelva a empaquetar y desplegar el backend |
| `401` al crear aunque inició sesión | El interceptor no está registrado, o el token venció | `withInterceptors([authInterceptor])` en `app.config.ts`; vuelva a iniciar sesión |
| `403` al crear | Entró como SOCIO | Use `cmendez` |
| `NG0303: Can't bind to 'formGroup'` | Falta `ReactiveFormsModule` en `imports` del componente | Agréguelo |
| `No pipe found with name 'uppercase'` | Falta `UpperCasePipe` en `imports` | Agréguelo |
| `routerLink` no navega | Falta `RouterLink` en `imports` | Agréguelo |
| La tabla no cambia al buscar | Se asignó a una variable normal en vez de `this.libros.set(...)` | Use el `signal` |
| El formulario de editar sale vacío | La ruta no pasa el `id` | `withComponentInputBinding()` en `provideRouter` y `id = input<string>()` |
| `ng` no se reconoce | Falta Angular CLI | `npm i -g @angular/cli` |
| `npm install` falla por versión | Node viejo | Node 22 o 24 (`node -v`) |
