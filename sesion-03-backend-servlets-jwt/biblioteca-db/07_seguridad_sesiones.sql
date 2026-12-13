-- BiblioQ, sesión 3: lo que necesita el inicio de sesión del backend.
-- Ejecutar como root después de 01, 02 y 03 de la sesión 2.
SET NAMES utf8mb4;
USE biblioq;

-- Bloqueo después de 5 intentos fallidos consecutivos
ALTER TABLE usuario
  ADD COLUMN intentos_fallidos TINYINT UNSIGNED NOT NULL DEFAULT 0,
  ADD COLUMN bloqueado         BOOLEAN          NOT NULL DEFAULT FALSE;

-- Un registro por inicio de sesión. Se guarda el hash del refresh token, nunca el token.
CREATE TABLE sesion (
  id_sesion   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_usuario  INT UNSIGNED    NOT NULL,
  token_hash  CHAR(64)        NOT NULL,
  creada_en   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expira_en   DATETIME        NOT NULL,
  revocada    BOOLEAN         NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_sesion PRIMARY KEY (id_sesion),
  CONSTRAINT uq_sesion_token UNIQUE (token_hash),
  CONSTRAINT fk_sesion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
);

-- Sin DELETE: cerrar sesión es marcarla como revocada.
GRANT SELECT, INSERT, UPDATE ON biblioq.sesion TO 'biblioq_app'@'localhost';

SHOW GRANTS FOR 'biblioq_app'@'localhost';
