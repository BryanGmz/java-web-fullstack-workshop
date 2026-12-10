-- BiblioQ: datos de prueba (ficticios). Ejecutar después de 01 y 02.
-- Todos los usuarios tienen la contraseña Prueba123! (el hash BCrypt de abajo).
SET NAMES utf8mb4;
USE biblioq;

START TRANSACTION;

INSERT INTO sede (nombre, direccion) VALUES
  ('Sede Central',  '4a. calle 12-30, zona 1'),
  ('Sede Las Rosas', 'Diagonal 3 5-14, zona 3');

INSERT INTO categoria (nombre) VALUES
  ('Novela'), ('Historia'), ('Ciencia'), ('Infantil'), ('Programación');

INSERT INTO usuario (nombre_completo, username, correo, password_hash, rol, estado) VALUES
  ('Andrea Pérez López',     'admin',     'admin@biblioq.test',     '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'ADMIN',         'ACTIVO'),
  ('Carlos Méndez Ruiz',     'cmendez',   'cmendez@biblioq.test',   '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'BIBLIOTECARIO', 'ACTIVO'),
  ('Lucía Barrios Soto',     'lbarrios',  'lbarrios@biblioq.test',  '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'BIBLIOTECARIO', 'ACTIVO'),
  ('Diego Ramírez Coyoy',    'dramirez',  'dramirez@correo.test',   '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'SOCIO',         'ACTIVO'),
  ('María José Tzul Xicará', 'mtzul',     'mtzul@correo.test',      '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'SOCIO',         'ACTIVO'),
  ('Josué Alvarado Pac',     'jalvarado', 'jalvarado@correo.test',  '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'SOCIO',         'ACTIVO'),
  ('Ana Lucía Gómez Juárez', 'agomez',    'agomez@correo.test',     '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'SOCIO',         'PENDIENTE'),
  ('Pedro Cifuentes Mazariegos', 'pcifuentes', 'pcifuentes@correo.test', '$2b$10$iaZBHL43BsTPtD8.eFVm8u64Dhi28FDgw7cnUZizxCH3tSRt7WNiq', 'SOCIO',     'INACTIVO');

-- ids 4 a 8 de la tabla usuario
INSERT INTO socio (id_usuario, cui, telefono, fecha_nacimiento, id_sede_registro) VALUES
  (4, '1234567890901', '55001122', '2001-03-14', 1),
  (5, '2345678900901', '55002233', '1998-11-02', 1),
  (6, '3456789010901', '55003344', '2003-07-21', 2),
  (7, '4567890120901', '55004455', '1995-01-30', 2),
  (8, '5678901230901', '55005566', '1989-09-09', 1);

INSERT INTO autor (nombre) VALUES
  ('Miguel Ángel Asturias'), ('Gabriel García Márquez'), ('Isabel Allende'),
  ('Yuval Noah Harari'), ('Carl Sagan'), ('Robert C. Martin'),
  ('Andrew Hunt'), ('David Thomas');

INSERT INTO libro (isbn, titulo, editorial, anio, id_categoria) VALUES
  ('9788437604183', 'Hombres de maíz',                 'Cátedra',          1949, 1),
  ('9780307474728', 'Cien años de soledad',            'Vintage Español',  1967, 1),
  ('9788401352836', 'La casa de los espíritus',        'Plaza & Janés',    1982, 1),
  ('9788499926223', 'Sapiens',                         'Debate',           2011, 2),
  ('9788408172185', 'Cosmos',                          'Planeta',          1980, 3),
  ('9780132350884', 'Clean Code',                      'Prentice Hall',    2008, 5),
  ('9780135957059', 'The Pragmatic Programmer',        'Addison-Wesley',   2019, 5);

-- The Pragmatic Programmer tiene dos autores
INSERT INTO libro_autor (id_libro, id_autor, orden) VALUES
  (1, 1, 1), (2, 2, 1), (3, 3, 1), (4, 4, 1), (5, 5, 1), (6, 6, 1),
  (7, 7, 1), (7, 8, 2);

INSERT INTO ejemplar (codigo_inventario, id_libro, id_sede, estado) VALUES
  ('BQ-0001', 1, 1, 'PRESTADO'),
  ('BQ-0002', 1, 2, 'DISPONIBLE'),
  ('BQ-0003', 2, 1, 'DISPONIBLE'),
  ('BQ-0004', 2, 1, 'PRESTADO'),
  ('BQ-0005', 3, 2, 'DISPONIBLE'),
  ('BQ-0006', 4, 1, 'PRESTADO'),
  ('BQ-0007', 5, 1, 'EN_REPARACION'),
  ('BQ-0008', 6, 2, 'DISPONIBLE'),
  ('BQ-0009', 7, 1, 'DISPONIBLE'),
  ('BQ-0010', 7, 2, 'DADO_DE_BAJA');

-- Uno devuelto con atraso (tiene multa), uno activo y uno atrasado
INSERT INTO prestamo (id_socio, id_bibliotecario, fecha_prestamo, fecha_vencimiento, estado) VALUES
  (4, 2, '2026-11-02 10:15:00', '2026-11-16', 'DEVUELTO'),
  (5, 3, '2026-12-01 16:40:00', '2026-12-15', 'ACTIVO'),
  (6, 2, '2026-11-10 09:05:00', '2026-11-24', 'ATRASADO');

INSERT INTO detalle_prestamo (id_prestamo, id_ejemplar, fecha_devolucion) VALUES
  (1, 3, '2026-11-20 11:00:00'),   -- 4 días tarde
  (2, 1, NULL),
  (2, 6, NULL),
  (3, 4, NULL);

INSERT INTO multa (id_prestamo, id_ejemplar, dias_atraso, monto, estado, generada_en, pagada_en) VALUES
  (1, 3, 4, 8.00, 'PAGADA', '2026-11-20 11:00:00', '2026-11-20 11:05:00');

INSERT INTO reserva (id_socio, id_libro, estado) VALUES
  (4, 2, 'EN_ESPERA');

COMMIT;

-- Verificación de identidad en el mostrador
UPDATE usuario
   SET estado = 'ACTIVO'
 WHERE username = 'agomez' AND estado = 'PENDIENTE';

-- Corregir un autor: se toca la tabla intermedia, no el libro ni el autor
DELETE FROM libro_autor WHERE id_libro = 5 AND id_autor = 5;
INSERT INTO libro_autor (id_libro, id_autor, orden) VALUES (5, 5, 1);
