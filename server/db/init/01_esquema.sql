-- Esquema reconstruido a partir de los PHP originales (no existía volcado SQL).
SET NAMES utf8mb4;

CREATE TABLE licencias (
  dni             VARCHAR(20)  NOT NULL PRIMARY KEY,
  nombre          VARCHAR(100) NOT NULL,
  fecha_ini       DATE         NOT NULL,
  fecha_fin       DATE         NOT NULL,
  tipo            VARCHAR(5)   NOT NULL COMMENT 'P = piloto, Ins = instructor',
  n_intalaciones  INT          NOT NULL DEFAULT 1 COMMENT 'instalaciones restantes (nombre original con errata)',
  campo_club      VARCHAR(100) NOT NULL DEFAULT '',
  pagina_BD       VARCHAR(255) NOT NULL COMMENT 'URL base que usará la app para el resto de llamadas'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE horasdevuelo (
  id_hora_vuelo INT AUTO_INCREMENT PRIMARY KEY,
  forma         VARCHAR(10)  NOT NULL DEFAULT '',
  matricula     VARCHAR(20)  NOT NULL DEFAULT '',
  fecha         VARCHAR(20)  NOT NULL DEFAULT '' COMMENT 'yyyy-MM-dd',
  hora_ini      VARCHAR(10)  NOT NULL DEFAULT '' COMMENT 'HH:mm:ss',
  hora_fin      VARCHAR(10)  NOT NULL DEFAULT '',
  id_usuario    VARCHAR(20)  NOT NULL DEFAULT '' COMMENT 'DNI piloto',
  id_copiloto   VARCHAR(20)  NOT NULL DEFAULT '',
  comentario    TEXT,
  ruta          MEDIUMTEXT,
  aterrizajes   INT          NOT NULL DEFAULT 0,
  latini        VARCHAR(30)  NOT NULL DEFAULT '',
  lonini        VARCHAR(30)  NOT NULL DEFAULT '',
  campoini      VARCHAR(100) NOT NULL DEFAULT '',
  latfin        VARCHAR(30)  NOT NULL DEFAULT '',
  lonfin        VARCHAR(30)  NOT NULL DEFAULT '',
  campofin      VARCHAR(100) NOT NULL DEFAULT '',
  pagotasa      VARCHAR(10)  NOT NULL DEFAULT '',
  INDEX idx_usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE camposvuelo (
  id  INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  lat DOUBLE NOT NULL,
  lon DOUBLE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
