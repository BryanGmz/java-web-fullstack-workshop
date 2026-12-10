-- BiblioQ: lo que biblioq_app NO puede hacer. Correr con --force: aquí los errores son lo esperado.
SET NAMES utf8mb4;
USE biblioq;

-- Permitido: leer y registrar un acceso en la bitácora
SELECT COUNT(*) AS libros FROM libro;
INSERT INTO bitacora_acceso (username, exitoso, ip) VALUES ('cmendez', TRUE, '127.0.0.1');

-- Esperado: ERROR 1142 (DROP command denied)
DROP TABLE libro;

-- Esperado: ERROR 1142 (ALTER command denied)
ALTER TABLE usuario ADD COLUMN apodo VARCHAR(20);

-- Esperado: ERROR 1142 (DELETE command denied): el historial no se borra
DELETE FROM prestamo WHERE id_prestamo = 1;

-- Esperado: ERROR 1142 (UPDATE command denied): la bitácora no se modifica
UPDATE bitacora_acceso SET exitoso = FALSE;

-- Esperado: ERROR 1142 (SELECT command denied ... for table 'user')
SELECT user, host FROM mysql.user;
