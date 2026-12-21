-- BiblioQ, sesión 5: más préstamos para que los reportes tengan qué mostrar.
-- Ejecutar como root después de 01, 02, 03 y 07. Todos son préstamos ya devueltos.
SET NAMES utf8mb4;
USE biblioq;

START TRANSACTION;

INSERT INTO prestamo (id_prestamo, id_socio, id_bibliotecario, fecha_prestamo, fecha_vencimiento, estado) VALUES
  (4,  4, 3, '2026-10-05 09:30:00', '2026-10-19', 'DEVUELTO'),
  (5,  5, 2, '2026-10-12 11:10:00', '2026-10-26', 'DEVUELTO'),
  (6,  6, 2, '2026-10-20 16:45:00', '2026-11-03', 'DEVUELTO'),
  (7,  4, 2, '2026-11-03 08:50:00', '2026-11-17', 'DEVUELTO'),
  (8,  5, 3, '2026-11-15 10:00:00', '2026-11-29', 'DEVUELTO'),
  (9,  6, 3, '2026-11-25 15:20:00', '2026-12-09', 'DEVUELTO'),
  (10, 4, 2, '2026-12-02 09:00:00', '2026-12-16', 'DEVUELTO'),
  (11, 5, 2, '2026-12-05 13:30:00', '2026-12-19', 'DEVUELTO');

INSERT INTO detalle_prestamo (id_prestamo, id_ejemplar, fecha_devolucion) VALUES
  (4,  2, '2026-10-18 15:00:00'),
  (4,  8, '2026-10-18 15:00:00'),
  (5,  5, '2026-10-30 10:00:00'),   -- 4 días tarde
  (6,  9, '2026-11-02 09:20:00'),
  (7,  5, '2026-11-24 14:00:00'),   -- 7 días tarde
  (8,  8, '2026-11-28 12:30:00'),
  (8,  9, '2026-12-01 17:00:00'),   -- 2 días tarde
  (9,  2, '2026-12-08 11:45:00'),
  (10, 3, '2026-12-10 10:10:00'),
  (11, 8, '2026-12-12 16:00:00');

-- Q2.00 por día de atraso, igual que en 03
INSERT INTO multa (id_prestamo, id_ejemplar, dias_atraso, monto, estado, generada_en, pagada_en) VALUES
  (5, 5, 4,  8.00, 'PAGADA',    '2026-10-30 10:00:00', '2026-10-30 10:10:00'),
  (7, 5, 7, 14.00, 'PENDIENTE', '2026-11-24 14:00:00', NULL),
  (8, 9, 2,  4.00, 'PAGADA',    '2026-12-01 17:00:00', '2026-12-03 09:00:00');

COMMIT;

SELECT COUNT(*) AS prestamos FROM prestamo;
SELECT COUNT(*) AS detalles  FROM detalle_prestamo;
SELECT SUM(monto) AS total_multas FROM multa;
