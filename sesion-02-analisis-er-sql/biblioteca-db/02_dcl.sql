-- BiblioQ: usuario de la aplicación con permisos mínimos. Ejecutar como root después de 01.
-- La app se conecta con biblioq_app, nunca con root. Esta contraseña es solo de desarrollo.
SET NAMES utf8mb4;

DROP USER IF EXISTS 'biblioq_app'@'localhost';

CREATE USER 'biblioq_app'@'localhost'
  IDENTIFIED BY 'Biblio_App_2026!';

-- Sin DELETE en tablas con historial: se cambia el estado.
GRANT SELECT, INSERT, UPDATE         ON biblioq.usuario          TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.socio            TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.libro            TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON biblioq.libro_autor      TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.autor            TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.ejemplar         TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.prestamo         TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.detalle_prestamo TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.multa            TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.reserva          TO 'biblioq_app'@'localhost';

GRANT SELECT, INSERT, UPDATE         ON biblioq.sede             TO 'biblioq_app'@'localhost';
GRANT SELECT, INSERT, UPDATE         ON biblioq.categoria        TO 'biblioq_app'@'localhost';

-- La bitácora no se modifica ni se borra.
GRANT SELECT, INSERT                 ON biblioq.bitacora_acceso  TO 'biblioq_app'@'localhost';

SHOW GRANTS FOR 'biblioq_app'@'localhost';

-- Nunca:
--   GRANT ALL PRIVILEGES ON *.* TO ...       (es otro root)
--   GRANT ALL PRIVILEGES ON biblioq.* TO ... (incluye DROP, ALTER, CREATE)
--   CREATE USER 'app'@'%' ...                (acepta conexiones desde cualquier equipo)
