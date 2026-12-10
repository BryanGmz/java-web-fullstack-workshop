-- BiblioQ: consultas para revisar que el esquema y los datos tienen sentido.
-- Se pueden correr con biblioq_app.
SET NAMES utf8mb4;
USE biblioq;

-- 1. ¿Cuántos ejemplares hay por estado?
SELECT estado, COUNT(*) AS cantidad
  FROM ejemplar
 GROUP BY estado
 ORDER BY cantidad DESC;

-- 2. Libros con sus autores (N:M) y cuántos ejemplares disponibles tiene cada uno
SELECT l.titulo,
       GROUP_CONCAT(a.nombre ORDER BY la.orden SEPARATOR ', ') AS autores,
       (SELECT COUNT(*) FROM ejemplar e
         WHERE e.id_libro = l.id_libro AND e.estado = 'DISPONIBLE') AS disponibles
  FROM libro l
  JOIN libro_autor la ON la.id_libro = l.id_libro
  JOIN autor a        ON a.id_autor  = la.id_autor
 GROUP BY l.id_libro, l.titulo
 ORDER BY l.titulo;

-- 3. Préstamos sin devolver, con socio, libro y días de atraso al día de hoy
SELECT p.id_prestamo,
       u.nombre_completo           AS socio,
       l.titulo,
       e.codigo_inventario,
       p.fecha_vencimiento,
       GREATEST(DATEDIFF(CURDATE(), p.fecha_vencimiento), 0) AS dias_atraso
  FROM prestamo p
  JOIN usuario u          ON u.id_usuario  = p.id_socio
  JOIN detalle_prestamo d ON d.id_prestamo = p.id_prestamo
  JOIN ejemplar e         ON e.id_ejemplar = d.id_ejemplar
  JOIN libro l            ON l.id_libro    = e.id_libro
 WHERE d.fecha_devolucion IS NULL
 ORDER BY p.fecha_vencimiento;

-- 4. Socios y su cantidad de préstamos (LEFT JOIN: también los que tienen 0)
SELECT u.username, u.estado, COUNT(p.id_prestamo) AS prestamos
  FROM usuario u
  LEFT JOIN prestamo p ON p.id_socio = u.id_usuario
 WHERE u.rol = 'SOCIO'
 GROUP BY u.id_usuario, u.username, u.estado
 ORDER BY prestamos DESC, u.username;
