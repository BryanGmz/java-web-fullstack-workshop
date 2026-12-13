-- BiblioQ, sesión 3: el CRUD de libros también borra. Ejecutar como root después de 01, 02 y 03.
-- Si el libro tiene copias o autores, MySQL no lo deja borrar (llave foránea) y la API responde 409.
SET NAMES utf8mb4;

GRANT DELETE ON biblioq.libro TO 'biblioq_app'@'localhost';

SHOW GRANTS FOR 'biblioq_app'@'localhost';
