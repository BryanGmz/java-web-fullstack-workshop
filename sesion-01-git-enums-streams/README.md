# Sesión 1: Git, enums y streams

Lunes 7 de diciembre. Java 21, Maven 3.9, Git.

1. [Git en vivo](#1-git-en-vivo)
2. [Repo del proyecto](#2-repo-del-proyecto)
3. [Java 21: enums, records y streams](#3-java-21-enums-records-y-streams)
4. [Práctica de streams](#4-práctica-de-streams)
5. [Comandos de rescate](#comandos-de-rescate)

---

## 1. Git en vivo

### 1.1 Repo local y primer commit

```bash
mkdir demo-git && cd demo-git
git init -b main
mkdir src
```

`src/Saludo.java`:

```java
public class Saludo {
    public static String saludar(String nombre) {
        return "Bienvenido";
    }

    public static void main(String[] args) {
        System.out.println(saludar("Ana"));
    }
}
```

`.gitignore`:

```
target/
*.class
.idea/
nbproject/private/
```

```bash
git status
git add .
git commit -m "Agrega clase Saludo y .gitignore"
git log --oneline
java src/Saludo.java
```

`git status` antes de cada `add`. Nunca `git add .` sin mirar qué entra.

### 1.2 Rama de funcionalidad

```bash
git switch -c feature/saludo
```

Cambiar el `return`:

```java
        return "Hola, " + nombre;
```

```bash
git diff
git commit -am "Saluda por nombre"
```

### 1.3 Provocar un conflicto

```bash
git switch main
```

Cambiar **la misma línea** de otra forma:

```java
        return "Bienvenido al sistema";
```

```bash
git commit -am "Cambia el mensaje de bienvenida"
git log --oneline --graph --all
git merge feature/saludo
```

```
CONFLICT (content): Merge conflict in src/Saludo.java
Automatic merge failed; fix conflicts and then commit the result.
```

```java
<<<<<<< HEAD
        return "Bienvenido al sistema";
=======
        return "Hola, " + nombre;
>>>>>>> feature/saludo
```

Arriba de `=======` está la rama actual (`main`); abajo, lo que viene de `feature/saludo`.

### 1.4 Resolver

Dejar una sola versión y borrar los tres marcadores:

```java
        return "Bienvenido al sistema, " + nombre;
```

```bash
java src/Saludo.java           # Bienvenido al sistema, Ana
git add src/Saludo.java
git commit -m "Une feature/saludo resolviendo conflicto en Saludo.java"
git log --oneline --graph --all
git branch -d feature/saludo
```

Si se pierde a medio merge: `git merge --abort`.

### 1.5 GitHub y pull request

Crear en GitHub el repo privado `demo-git` **sin README**.

```bash
git remote add origin https://github.com/<usuario>/demo-git.git
git push -u origin main

git switch -c feature/despedida
```

Agregar a `Saludo.java`:

```java
    public static String despedir(String nombre) {
        return "Hasta luego, " + nombre;
    }
```

```bash
git commit -am "Agrega método despedir"
git push -u origin feature/despedida
```

En GitHub: *Compare & pull request*, revisar *Files changed*, comentar, *Merge pull request*, *Delete branch*.

```bash
git switch main
git pull
git branch -d feature/despedida
git log --oneline --graph
```

Así se trabaja todo el curso: una rama por funcionalidad, PR hacia `main`, `main` siempre compila.

---

## 2. Repo del proyecto

### 2.1 En GitHub

1. *New repository*, nombre `ipc2-vac2026-<carné>`, **Private**, sin README ni `.gitignore`.
2. *Settings > Collaborators > Add people*: `BryanGmz`.

### 2.2 Estructura base

```bash
mkdir ipc2-vac2026-<carné> && cd ipc2-vac2026-<carné>
git init -b main
mkdir -p backend/src/main/java/gt/edu/usac/cunoc/ipc2/proyecto frontend db reportes docs practicas
touch frontend/.gitkeep db/.gitkeep reportes/.gitkeep docs/.gitkeep practicas/.gitkeep
```

En Windows, crear las carpetas y los `.gitkeep` desde el explorador o el IDE.

```
ipc2-vac2026-<carné>/
├── README.md
├── .gitignore
├── backend/      Maven, Java 21
├── frontend/     Angular (15 dic)
├── db/           scripts SQL
├── reportes/     .jrxml (21 dic)
├── docs/         diagramas y documentos
└── practicas/    lo que se hace en clase
```

### 2.3 Backend mínimo

`backend/pom.xml`: copiar el de [demo-sesion1/pom.xml](demo-sesion1/pom.xml) y cambiar `artifactId` a `proyecto-backend` y `mainClass` a `gt.edu.usac.cunoc.ipc2.proyecto.App`.

`backend/src/main/java/gt/edu/usac/cunoc/ipc2/proyecto/App.java`:

```java
package gt.edu.usac.cunoc.ipc2.proyecto;

public class App {
    public static void main(String[] args) {
        System.out.println("Proyecto IPC2 - backend listo con Java " + Runtime.version().feature());
    }
}
```

```bash
cd backend && mvn -q compile exec:java && cd ..
# Proyecto IPC2 - backend listo con Java 21
```

### 2.4 `.gitignore` y README

Copiar el [.gitignore](../.gitignore) de este repo a la raíz del suyo. README con nombre, carné, tecnologías y carpetas.

### 2.5 Primer push

```bash
git status                   # no debe aparecer target/
git add .
git commit -m "Crea estructura base del proyecto"
git remote add origin https://github.com/<usuario>/ipc2-vac2026-<carné>.git
git push -u origin main
```

Revisar:

- [ ] Repo privado `ipc2-vac2026-<carné>`
- [ ] Catedrático como colaborador
- [ ] `backend` compila con Java 21
- [ ] `target/` no está en GitHub

---

## 3. Java 21: enums, records y streams

Proyecto: [demo-sesion1](demo-sesion1/). Abrirlo en el IDE como proyecto Maven.

```bash
cd demo-sesion1
mvn -q compile exec:java
```

```
demo-sesion1/src/main/java/gt/edu/usac/cunoc/ipc2/
├── modelo/
│   ├── Categoria.java       enum con atributo
│   ├── EstadoPedido.java    enum con método y switch
│   ├── TipoCliente.java     enum con una lambda por constante
│   ├── Producto.java        record con validación
│   └── Pedido.java          record con lista inmutable
└── demo/
    ├── Datos.java
    └── Main.java            9 secciones
```

Orden:

1. **`EstadoPedido`**. Quitar un `case` del `switch`: no compila, el switch sobre un enum obliga a cubrir todos. En la BD se guarda `name()`, nunca `ordinal()`.
2. **`TipoCliente`**. Cada constante trae su `DoubleUnaryOperator`: patrón estrategia sin clases extra.
3. **`Producto`**. Accesores sin `get`, `equals` por valor, validación en el constructor compacto. Probar `new Producto("x", Categoria.HOGAR, -5, 1)`.
4. **`Main`**, secciones 3 a 8:
   - 3: `filter`, `sorted`, `map`, `toList`
   - 4 y 5: `groupingBy` con `EnumMap`, `counting`, `summingDouble`
   - 6: `Predicate` con `and` y `negate`; `partitioningBy`
   - 7: `mapToDouble().sum()`, `average()`, `max`, `anyMatch`
   - 8: `flatMap` y `distinct`

Salida esperada:

```
=== 1. Enums con atributos y métodos ===
PENDIENTE  ordinal=0 etiqueta=Pendiente
PAGADO     ordinal=1 etiqueta=Pagado
ENVIADO    ordinal=2 etiqueta=Enviado
ENTREGADO  ordinal=3 etiqueta=Entregado
CANCELADO  ordinal=4 etiqueta=Cancelado
PAGADO -> ENVIADO?   true
PAGADO -> ENTREGADO? false
VIP sobre Q1500: 1275.0

=== 2. Records ===
Producto[nombre=Laptop, categoria=ELECTRONICA, precio=6500.0, stock=4]
Laptop vale en inventario Q26000.0
equals por valor: true
Validación: Precio negativo: Error

=== 3. filter + map + sorted + toList ===
[Laptop, Silla, Java a fondo, Lámpara, Mouse]

=== 4. groupingBy: productos por categoría ===
Electrónica: 3
Hogar: 2
Libros: 2

=== 5. Valor de inventario por categoría ===
Electrónica: Q29000.00
Hogar: Q4775.00
Libros: Q2275.00

=== 6. Predicados combinados y partitioningBy ===
Caros y disponibles: [Laptop]
Agotados: [Monitor, SQL práctico]
Con stock: [Laptop, Mouse, Lámpara, Silla, Java a fondo]

=== 7. Operaciones terminales con pedidos ===
Total vendido (sin cancelados): Q7187.43
Promedio por pedido: Q1693.99
Pedido mayor: #1 de Ana
¿Hay pendientes? true
Total por cliente: {Ana=6562.425, Luis=625.0, Marta=1282.5}

=== 8. flatMap: productos distintos vendidos ===
[Java a fondo, Laptop, Lámpara, Monitor, Mouse, SQL práctico, Silla]

=== 9. switch moderno sobre un enum ===
#1 Pagado: Preparar envío
#2 Pendiente: Esperar pago
#3 Entregado: Nada que hacer
#4 Cancelado: Nada que hacer
#5 Enviado: Dar seguimiento
```

`Ana=6562.425` sale sin redondear: por eso el dinero en el proyecto va con `BigDecimal` en Java y `DECIMAL` en MySQL, nunca `double`.

---

## 4. Práctica de streams

Plantilla: [practica-streams](practica-streams/). Se trabaja en `EjercicioStreams.java`; `Verificador.java` compara cada resultado con el esperado.

### 4.1 En su repo

```bash
git switch main
git pull
git switch -c practica/streams
```

Copiar la carpeta `practica-streams` dentro de `practicas/`.

```bash
git add practicas/practica-streams
git commit -m "Agrega práctica de streams de la sesión 1"
cd practicas/practica-streams
mvn -q compile exec:java          # todo sale [--] pendiente
```

### 4.2 Las consultas

Cada `throw` se reemplaza por **un solo stream**. Un commit cada vez que una pasa a `[OK]`.

| # | Método | Devuelve |
|---|---|---|
| 1 | `nombresAprobados` | Aprobados (≥ 61), orden alfabético |
| 2 | `cantidadPorCarrera` | `Map<Carrera, Long>` |
| 3 | `promedioPorCarrera` | `Map<Carrera, Double>` |
| 4 | `mejorNota` | `Optional<Estudiante>` |
| 5 | `hayReprobadosEn` | `boolean` |
| 6 | `top3` | `"Nombre (nota)"`, de mayor a menor |
| 7 | `nombresPorRango` | `Map<Rango, List<String>>` |
| 8 | `carnesReprobados` | Carnés separados por `", "` |

Pistas: `Estudiante::aprobado`, `Collectors.groupingBy(clasificador, colectorAbajo)`, `Comparator.comparingDouble(Estudiante::nota).reversed()`, `Collectors.joining(", ")`. Ningún método necesita un `for`.

### 4.3 Entregar el PR

```bash
git push -u origin practica/streams
```

En GitHub, *Compare & pull request*. En la descripción, cuántas consultas pasaron.

### 4.4 Resolución en clase

La versión resuelta está en `SolucionStreams.java`:

```bash
mvn -q compile exec:java -Dexec.args=solucion
# Resultado: 10 de 10 correctas
```

Errores frecuentes:

- `collect(toList())` y luego `Collections.sort`: funciona, pero ya no es un solo stream.
- En la 6, `(a, b) -> (int) (b.nota() - a.nota())`: falla con decimales.
- En la 4, `.get()` en lugar del `Optional`: revienta con la lista vacía (prueba 4b).
- En la 5, `filter(...).count() > 0`: funciona, pero recorre todo. `anyMatch` se detiene en el primero.

---

## Comandos de rescate

| Situación | Comando |
|---|---|
| Deshacer cambios de un archivo | `git restore archivo` |
| Sacar un archivo del `add` | `git restore --staged archivo` |
| Corregir el último mensaje (sin push) | `git commit --amend -m "..."` |
| Dejar de seguir `target/` ya subido | `git rm -r --cached target` |
| Traer `main` a mi rama | `git merge main` |
| Cancelar un merge | `git merge --abort` |
