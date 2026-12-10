-- BiblioQ: cada sentencia debe fallar por una restricción. Correr con --force.
SET NAMES utf8mb4;
USE biblioq;

-- UNIQUE: correo repetido                       -> ERROR 1062 Duplicate entry
INSERT INTO usuario (nombre_completo, username, correo, password_hash, rol)
VALUES ('Otro Diego', 'otro', 'dramirez@correo.test', REPEAT('x', 60), 'SOCIO');

-- FOREIGN KEY: ejemplar de un libro que no existe -> ERROR 1452
INSERT INTO ejemplar (codigo_inventario, id_libro, id_sede) VALUES ('BQ-9999', 999, 1);

-- CHECK: CUI con letras                          -> ERROR 3819 Check constraint 'ck_socio_cui'
UPDATE socio SET cui = 'ABC4567890901' WHERE id_usuario = 4;

-- CHECK: multa con monto 0                       -> ERROR 3819 Check constraint 'ck_multa_monto'
UPDATE multa SET monto = 0 WHERE id_multa = 1;

-- ENUM: estado que no existe (modo estricto)     -> ERROR 1265 Data truncated
UPDATE ejemplar SET estado = 'PERDIDO' WHERE id_ejemplar = 1;

-- NOT NULL: libro sin título                     -> ERROR 1048
INSERT INTO libro (isbn, titulo, editorial, anio, id_categoria)
VALUES ('9999999999999', NULL, 'X', 2020, 1);
