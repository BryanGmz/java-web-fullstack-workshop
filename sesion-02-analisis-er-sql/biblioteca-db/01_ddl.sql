-- BiblioQ: estructura de la base. Ejecutar como root.
-- Borra y vuelve a crear la base: solo para desarrollo.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS biblioq;

CREATE DATABASE biblioq
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE biblioq;

CREATE TABLE sede (
  id_sede      INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nombre       VARCHAR(80)   NOT NULL,
  direccion    VARCHAR(150)  NOT NULL,
  activa       BOOLEAN       NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_sede PRIMARY KEY (id_sede),
  CONSTRAINT uq_sede_nombre UNIQUE (nombre)
);

CREATE TABLE categoria (
  id_categoria INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nombre       VARCHAR(60)   NOT NULL,
  activa       BOOLEAN       NOT NULL DEFAULT TRUE,
  CONSTRAINT pk_categoria PRIMARY KEY (id_categoria),
  CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

-- Una sola tabla de usuarios con rol; lo exclusivo del socio va en su propia tabla.
CREATE TABLE usuario (
  id_usuario       INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nombre_completo  VARCHAR(120)  NOT NULL,
  username         VARCHAR(40)   NOT NULL,
  correo           VARCHAR(120)  NOT NULL,
  password_hash    CHAR(60)      NOT NULL,            -- BCrypt
  rol              ENUM('ADMIN','BIBLIOTECARIO','SOCIO') NOT NULL,
  estado           ENUM('PENDIENTE','ACTIVO','INACTIVO') NOT NULL DEFAULT 'PENDIENTE',
  creado_en        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_username UNIQUE (username),
  CONSTRAINT uq_usuario_correo   UNIQUE (correo)
);

CREATE TABLE socio (
  id_usuario        INT UNSIGNED  NOT NULL,           -- PK y FK: relación 1 a 1
  cui               CHAR(13)      NOT NULL,
  telefono          VARCHAR(15)   NOT NULL,
  fecha_nacimiento  DATE          NOT NULL,
  id_sede_registro  INT UNSIGNED  NOT NULL,
  CONSTRAINT pk_socio PRIMARY KEY (id_usuario),
  CONSTRAINT uq_socio_cui UNIQUE (cui),
  CONSTRAINT fk_socio_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
  CONSTRAINT fk_socio_sede    FOREIGN KEY (id_sede_registro) REFERENCES sede (id_sede),
  CONSTRAINT ck_socio_cui CHECK (cui REGEXP '^[0-9]{13}$')
);

-- libro es la obra; ejemplar es la copia física que se presta
CREATE TABLE libro (
  id_libro      INT UNSIGNED      NOT NULL AUTO_INCREMENT,
  isbn          VARCHAR(13)       NOT NULL,
  titulo        VARCHAR(200)      NOT NULL,
  editorial     VARCHAR(100)      NOT NULL,
  anio          SMALLINT UNSIGNED NOT NULL,
  id_categoria  INT UNSIGNED      NOT NULL,
  CONSTRAINT pk_libro PRIMARY KEY (id_libro),
  CONSTRAINT uq_libro_isbn UNIQUE (isbn),
  CONSTRAINT fk_libro_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
  CONSTRAINT ck_libro_anio CHECK (anio BETWEEN 1450 AND 2100)
);

CREATE TABLE autor (
  id_autor  INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nombre    VARCHAR(120)  NOT NULL,
  CONSTRAINT pk_autor PRIMARY KEY (id_autor)
);

-- N:M entre libro y autor
CREATE TABLE libro_autor (
  id_libro  INT UNSIGNED     NOT NULL,
  id_autor  INT UNSIGNED     NOT NULL,
  orden     TINYINT UNSIGNED NOT NULL DEFAULT 1,
  CONSTRAINT pk_libro_autor PRIMARY KEY (id_libro, id_autor),
  CONSTRAINT fk_la_libro FOREIGN KEY (id_libro) REFERENCES libro (id_libro),
  CONSTRAINT fk_la_autor FOREIGN KEY (id_autor) REFERENCES autor (id_autor)
);

CREATE TABLE ejemplar (
  id_ejemplar       INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  codigo_inventario VARCHAR(20)   NOT NULL,
  id_libro          INT UNSIGNED  NOT NULL,
  id_sede           INT UNSIGNED  NOT NULL,
  estado            ENUM('DISPONIBLE','PRESTADO','EN_REPARACION','DADO_DE_BAJA')
                                  NOT NULL DEFAULT 'DISPONIBLE',
  CONSTRAINT pk_ejemplar PRIMARY KEY (id_ejemplar),
  CONSTRAINT uq_ejemplar_codigo UNIQUE (codigo_inventario),
  CONSTRAINT fk_ejemplar_libro FOREIGN KEY (id_libro) REFERENCES libro (id_libro),
  CONSTRAINT fk_ejemplar_sede  FOREIGN KEY (id_sede)  REFERENCES sede (id_sede)
);

CREATE TABLE prestamo (
  id_prestamo        INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_socio           INT UNSIGNED  NOT NULL,
  id_bibliotecario   INT UNSIGNED  NOT NULL,
  fecha_prestamo     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_vencimiento  DATE          NOT NULL,
  renovaciones       TINYINT UNSIGNED NOT NULL DEFAULT 0,
  estado             ENUM('ACTIVO','DEVUELTO','ATRASADO') NOT NULL DEFAULT 'ACTIVO',
  CONSTRAINT pk_prestamo PRIMARY KEY (id_prestamo),
  CONSTRAINT fk_prestamo_socio FOREIGN KEY (id_socio) REFERENCES socio (id_usuario),
  CONSTRAINT fk_prestamo_bibliotecario FOREIGN KEY (id_bibliotecario) REFERENCES usuario (id_usuario),
  CONSTRAINT ck_prestamo_renovaciones CHECK (renovaciones <= 1)
);

CREATE TABLE detalle_prestamo (
  id_prestamo       INT UNSIGNED  NOT NULL,
  id_ejemplar       INT UNSIGNED  NOT NULL,
  fecha_devolucion  DATETIME      NULL,  
  CONSTRAINT pk_detalle_prestamo PRIMARY KEY (id_prestamo, id_ejemplar),
  CONSTRAINT fk_dp_prestamo FOREIGN KEY (id_prestamo) REFERENCES prestamo (id_prestamo),
  CONSTRAINT fk_dp_ejemplar FOREIGN KEY (id_ejemplar) REFERENCES ejemplar (id_ejemplar)
);

-- El monto se guarda calculado: si la tarifa cambia, las multas ya generadas no.
CREATE TABLE multa (
  id_multa      INT UNSIGNED   NOT NULL AUTO_INCREMENT,
  id_prestamo   INT UNSIGNED   NOT NULL,
  id_ejemplar   INT UNSIGNED   NOT NULL,
  dias_atraso   SMALLINT UNSIGNED NOT NULL,
  monto         DECIMAL(10,2)  NOT NULL,
  estado        ENUM('PENDIENTE','PAGADA') NOT NULL DEFAULT 'PENDIENTE',
  generada_en   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  pagada_en     DATETIME       NULL,
  CONSTRAINT pk_multa PRIMARY KEY (id_multa),
  CONSTRAINT uq_multa_detalle UNIQUE (id_prestamo, id_ejemplar),
  CONSTRAINT fk_multa_detalle FOREIGN KEY (id_prestamo, id_ejemplar)
      REFERENCES detalle_prestamo (id_prestamo, id_ejemplar),
  CONSTRAINT ck_multa_monto CHECK (monto > 0),
  CONSTRAINT ck_multa_pago  CHECK ((estado = 'PAGADA') = (pagada_en IS NOT NULL))
);

-- Se reserva la obra, no un ejemplar
CREATE TABLE reserva (
  id_reserva     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_socio       INT UNSIGNED  NOT NULL,
  id_libro       INT UNSIGNED  NOT NULL,
  creada_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  avisada_en     DATETIME      NULL,
  estado         ENUM('EN_ESPERA','LISTA','ATENDIDA','VENCIDA','CANCELADA')
                               NOT NULL DEFAULT 'EN_ESPERA',
  CONSTRAINT pk_reserva PRIMARY KEY (id_reserva),
  CONSTRAINT fk_reserva_socio FOREIGN KEY (id_socio) REFERENCES socio (id_usuario),
  CONSTRAINT fk_reserva_libro FOREIGN KEY (id_libro) REFERENCES libro (id_libro)
);

-- Solo INSERT y SELECT (ver 02_dcl.sql)
CREATE TABLE bitacora_acceso (
  id_bitacora  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username     VARCHAR(40)     NOT NULL,             -- texto, no FK: se registra aunque no exista
  exitoso      BOOLEAN         NOT NULL,
  ip           VARCHAR(45)     NOT NULL,
  fecha_hora   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_bitacora PRIMARY KEY (id_bitacora)
);

-- Las FK ya tienen índice propio
CREATE INDEX ix_libro_titulo   ON libro (titulo);
CREATE INDEX ix_prestamo_estado ON prestamo (estado, fecha_vencimiento);
