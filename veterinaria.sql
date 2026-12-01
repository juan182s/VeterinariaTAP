-- =====================================================================
--  BASE DE DATOS: veterinaria
--  Proyecto: Sistema de gestión para clínica veterinaria
--            (mascotas comunes y exóticas)
--  Motor:    MySQL 8.0.16 o superior (Windows)
--  Cliente:  DataGrip
--  Charset:  utf8mb4 (acentos, ñ, °, etc.)
-- =====================================================================
--
--  CÓMO EJECUTARLO EN DATAGRIP
--   1. Crea la conexión: + > Data Source > MySQL
--      Host: localhost   Port: 3306   User: root   (tu contraseña)
--      Si pide drivers, da clic en "Download missing driver files".
--      Clic en "Test Connection" y luego OK.
--   2. Abre este archivo (File > Open) o arrástralo a DataGrip.
--   3. Arriba a la derecha del editor elige tu conexión MySQL
--      (el selector de "data source" / esquema).
--   4. Ejecuta TODO el script: Ctrl+A y luego Ctrl+Enter
--      (o clic derecho sobre el archivo > Run 'veterinaria.sql').
--   5. En el panel Database da clic en Refresh (Ctrl+F5) para ver
--      el esquema "veterinaria" con sus tablas y vistas.
--
--  El script se puede ejecutar varias veces: borra y vuelve a crear
--  las tablas y vistas, así que regresa los datos a su estado inicial.
-- =====================================================================
--
--  ESTRUCTURA (en orden de creación)
--   1. zona                   Zonas geográficas (colonia/ciudad/estado)
--   2. categoria_especie      Grupos de especies (COMUN / EXOTICA)
--   3. especie                Especies concretas (Perro, Ajolote, ...)
--   4. duenio                 Dueños de mascotas
--   5. veterinario            Veterinarios de la red
--   6. veterinario_categoria  Qué categorías atiende cada veterinario (N:M)
--   7. mascota                Mascotas registradas
--   8. cita                   Citas entre mascota y veterinario
--   9. cita_cuidado           Cuidados/seguimiento enviados al dueño en cada cita
--  10. usuario                Cuentas de acceso (veterinarios y dueños)
--
--  RELACIONES
--   zona               1 ── N  duenio
--   zona               1 ── N  veterinario
--   categoria_especie  1 ── N  especie
--   especie            1 ── N  mascota
--   duenio             1 ── N  mascota
--   mascota            1 ── N  cita
--   veterinario        1 ── N  cita
--   cita               1 ── 1  cita_cuidado
--   veterinario        N ── M  categoria_especie  (veterinario_categoria)
--   veterinario        1 ── 1  usuario   (rol VETERINARIO)
--   duenio             1 ── 1  usuario   (rol DUENIO)
-- =====================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS veterinaria
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE veterinaria;

-- Limpieza para poder re-ejecutar el script (orden inverso a la creación)
DROP VIEW  IF EXISTS v_guia_cuidados;          -- (ya no se usa; se borra si existe)
DROP VIEW  IF EXISTS v_veterinario_especialidades;
DROP VIEW  IF EXISTS v_agenda_citas;
DROP VIEW  IF EXISTS v_mascotas;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS cita_cuidado;
DROP TABLE IF EXISTS cita;
DROP TABLE IF EXISTS mascota;
DROP TABLE IF EXISTS veterinario_categoria;
DROP TABLE IF EXISTS veterinario;
DROP TABLE IF EXISTS duenio;
DROP TABLE IF EXISTS cuidado;                  -- (ya no se usa; se borra si existe)
DROP TABLE IF EXISTS especie;
DROP TABLE IF EXISTS categoria_especie;
DROP TABLE IF EXISTS zona;


-- =====================================================================
--  1. TABLAS
-- =====================================================================

-- ---------------------------------------------------------------------
--  zona
-- ---------------------------------------------------------------------
CREATE TABLE zona (
  id_zona   INT          NOT NULL AUTO_INCREMENT,
  nombre    VARCHAR(80)  NOT NULL,
  ciudad    VARCHAR(80)  NOT NULL,
  estado    VARCHAR(80)  NOT NULL,
  CONSTRAINT pk_zona PRIMARY KEY (id_zona),
  CONSTRAINT uq_zona UNIQUE (nombre, ciudad, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  categoria_especie
-- ---------------------------------------------------------------------
CREATE TABLE categoria_especie (
  id_categoria  INT                       NOT NULL AUTO_INCREMENT,
  nombre        VARCHAR(50)               NOT NULL,
  tipo          ENUM('COMUN','EXOTICA')   NOT NULL,
  CONSTRAINT pk_categoria_especie PRIMARY KEY (id_categoria),
  CONSTRAINT uq_categoria_nombre  UNIQUE (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  especie
-- ---------------------------------------------------------------------
CREATE TABLE especie (
  id_especie         INT           NOT NULL AUTO_INCREMENT,
  id_categoria       INT           NOT NULL,
  nombre             VARCHAR(60)   NOT NULL,
  nombre_cientifico  VARCHAR(100)  DEFAULT NULL,
  esperanza_vida     VARCHAR(40)   DEFAULT NULL,
  descripcion        TEXT          DEFAULT NULL,
  CONSTRAINT pk_especie            PRIMARY KEY (id_especie),
  CONSTRAINT uq_especie_nombre     UNIQUE (nombre),
  CONSTRAINT fk_especie_categoria  FOREIGN KEY (id_categoria)
    REFERENCES categoria_especie (id_categoria)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  duenio
-- ---------------------------------------------------------------------
CREATE TABLE duenio (
  id_duenio  INT           NOT NULL AUTO_INCREMENT,
  nombre     VARCHAR(100)  NOT NULL,
  telefono   VARCHAR(20)   DEFAULT NULL,
  correo     VARCHAR(100)  DEFAULT NULL,
  direccion  VARCHAR(150)  DEFAULT NULL,
  id_zona    INT           NOT NULL,
  CONSTRAINT pk_duenio         PRIMARY KEY (id_duenio),
  CONSTRAINT uq_duenio_correo  UNIQUE (correo),
  CONSTRAINT fk_duenio_zona    FOREIGN KEY (id_zona)
    REFERENCES zona (id_zona)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  veterinario
-- ---------------------------------------------------------------------
CREATE TABLE veterinario (
  id_veterinario    INT           NOT NULL AUTO_INCREMENT,
  nombre            VARCHAR(100)  NOT NULL,
  cedula            VARCHAR(30)   NOT NULL,
  telefono          VARCHAR(20)   DEFAULT NULL,
  correo            VARCHAR(100)  DEFAULT NULL,
  id_zona           INT           NOT NULL,
  atiende_exoticos  TINYINT(1)    NOT NULL DEFAULT 0,   -- 0 = No, 1 = Sí
  CONSTRAINT pk_veterinario          PRIMARY KEY (id_veterinario),
  CONSTRAINT uq_veterinario_cedula   UNIQUE (cedula),
  CONSTRAINT uq_veterinario_correo   UNIQUE (correo),
  CONSTRAINT fk_veterinario_zona     FOREIGN KEY (id_zona)
    REFERENCES zona (id_zona)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  veterinario_categoria  (tabla puente N:M)
-- ---------------------------------------------------------------------
CREATE TABLE veterinario_categoria (
  id_veterinario  INT NOT NULL,
  id_categoria    INT NOT NULL,
  CONSTRAINT pk_veterinario_categoria PRIMARY KEY (id_veterinario, id_categoria),
  CONSTRAINT fk_vc_veterinario FOREIGN KEY (id_veterinario)
    REFERENCES veterinario (id_veterinario)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_vc_categoria   FOREIGN KEY (id_categoria)
    REFERENCES categoria_especie (id_categoria)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  mascota
-- ---------------------------------------------------------------------
CREATE TABLE mascota (
  id_mascota        INT            NOT NULL AUTO_INCREMENT,
  id_duenio         INT            NOT NULL,
  id_especie        INT            NOT NULL,
  nombre            VARCHAR(60)    NOT NULL,
  raza              VARCHAR(60)    DEFAULT NULL,
  sexo              ENUM('M','H')  NOT NULL,             -- M = Macho, H = Hembra
  fecha_nacimiento  DATE           DEFAULT NULL,
  peso_kg           DECIMAL(6,2)   DEFAULT NULL,
  CONSTRAINT pk_mascota          PRIMARY KEY (id_mascota),
  CONSTRAINT chk_mascota_peso    CHECK (peso_kg IS NULL OR peso_kg > 0),
  CONSTRAINT fk_mascota_duenio   FOREIGN KEY (id_duenio)
    REFERENCES duenio (id_duenio)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_mascota_especie  FOREIGN KEY (id_especie)
    REFERENCES especie (id_especie)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  cita
-- ---------------------------------------------------------------------
CREATE TABLE cita (
  id_cita         INT           NOT NULL AUTO_INCREMENT,
  id_mascota      INT           NOT NULL,
  id_veterinario  INT           NOT NULL,
  fecha           DATE          NOT NULL,
  hora            TIME          NOT NULL,
  motivo          VARCHAR(200)  NOT NULL,
  estado          ENUM('PROGRAMADA','ATENDIENDO','COMPLETADA','CANCELADA')
                                NOT NULL DEFAULT 'PROGRAMADA',
  CONSTRAINT pk_cita              PRIMARY KEY (id_cita),
  -- Un veterinario no puede tener dos citas a la misma fecha y hora
  CONSTRAINT uq_cita_vet_horario  UNIQUE (id_veterinario, fecha, hora),
  CONSTRAINT fk_cita_mascota      FOREIGN KEY (id_mascota)
    REFERENCES mascota (id_mascota)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_cita_veterinario  FOREIGN KEY (id_veterinario)
    REFERENCES veterinario (id_veterinario)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  cita_cuidado  (cuidados/seguimiento que se envían al dueño en cada cita)
--  Una fila por cita; si la cita se elimina, sus recomendaciones también.
-- ---------------------------------------------------------------------
CREATE TABLE cita_cuidado (
  id_cita              INT        NOT NULL,
  recomendaciones      TEXT       NOT NULL,
  fecha_actualizacion  TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP
                                  ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_cita_cuidado       PRIMARY KEY (id_cita),
  CONSTRAINT fk_cita_cuidado_cita  FOREIGN KEY (id_cita)
    REFERENCES cita (id_cita)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  usuario  (inicio de sesión de veterinarios y dueños)
--  La contraseña NUNCA se guarda en texto plano: se guarda su hash
--  SHA-256 (64 caracteres en hexadecimal).
--  Ver veterinaria.security.PasswordUtil en el proyecto Java.
--    rol = 'VETERINARIO' -> se llena id_veterinario (id_duenio queda NULL)
--    rol = 'DUENIO'      -> se llena id_duenio      (id_veterinario queda NULL)
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
  id_usuario      INT                            NOT NULL AUTO_INCREMENT,
  rol             ENUM('VETERINARIO','DUENIO')   NOT NULL DEFAULT 'VETERINARIO',
  id_veterinario  INT                            DEFAULT NULL,
  id_duenio       INT                            DEFAULT NULL,
  usuario         VARCHAR(50)                    NOT NULL,
  password_hash   CHAR(64)                       NOT NULL,
  activo          TINYINT(1)                     NOT NULL DEFAULT 1,   -- 0 = bloqueado
  ultimo_acceso   DATETIME                       DEFAULT NULL,
  CONSTRAINT pk_usuario              PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_usuario      UNIQUE (usuario),
  CONSTRAINT uq_usuario_veterinario  UNIQUE (id_veterinario),
  CONSTRAINT uq_usuario_duenio       UNIQUE (id_duenio),
  CONSTRAINT fk_usuario_veterinario  FOREIGN KEY (id_veterinario)
    REFERENCES veterinario (id_veterinario)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_usuario_duenio       FOREIGN KEY (id_duenio)
    REFERENCES duenio (id_duenio)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
--  2. DATOS
-- =====================================================================

-- ---------------------------------------------------------------------
--  zona
-- ---------------------------------------------------------------------
INSERT INTO zona (id_zona, nombre, ciudad, estado) VALUES
  (1, 'Centro',     'Cortazar',  'Guanajuato'),
  (2, 'San Juan',   'Cortazar',  'Guanajuato'),
  (3, 'Centro',     'Celaya',    'Guanajuato'),
  (4, 'Zona Norte', 'Celaya',    'Guanajuato'),
  (5, 'Centro',     'Salamanca', 'Guanajuato'),
  (6, 'Centro',     'Querétaro', 'Querétaro');

-- ---------------------------------------------------------------------
--  categoria_especie
-- ---------------------------------------------------------------------
INSERT INTO categoria_especie (id_categoria, nombre, tipo) VALUES
  -- Comunes
  ( 1, 'Perros',             'COMUN'),
  ( 2, 'Gatos',              'COMUN'),
  ( 3, 'Roedores',           'COMUN'),
  ( 4, 'Conejos',            'COMUN'),
  ( 5, 'Aves',               'COMUN'),
  ( 6, 'Peces',              'COMUN'),
  -- Exóticas
  ( 7, 'Reptiles',           'EXOTICA'),
  ( 8, 'Anfibios',           'EXOTICA'),
  ( 9, 'Arácnidos',          'EXOTICA'),
  (10, 'Aves exóticas',      'EXOTICA'),
  (11, 'Mamíferos exóticos', 'EXOTICA');

-- ---------------------------------------------------------------------
--  especie
-- ---------------------------------------------------------------------
INSERT INTO especie (id_especie, id_categoria, nombre, nombre_cientifico, esperanza_vida, descripcion) VALUES
  -- Perros
  ( 1,  1, 'Perro',                   'Canis lupus familiaris',    '10-15 años', 'Animal doméstico social y leal, requiere ejercicio y compañía diaria.'),
  -- Gatos
  ( 2,  2, 'Gato',                    'Felis catus',               '12-18 años', 'Animal doméstico independiente, muy limpio y de hábitos nocturnos.'),
  -- Roedores
  ( 3,  3, 'Hámster sirio',           'Mesocricetus auratus',      '2-3 años',   'Roedor solitario y nocturno, ideal para espacios pequeños.'),
  ( 4,  3, 'Cobayo (cuyo)',           'Cavia porcellus',           '5-8 años',   'Roedor social y dócil, necesita vitamina C en su dieta.'),
  -- Conejos
  ( 5,  4, 'Conejo',                  'Oryctolagus cuniculus',     '8-12 años',  'Animal sociable y activo, requiere mucho heno y espacio.'),
  -- Aves
  ( 6,  5, 'Canario',                 'Serinus canaria',           '10-15 años', 'Ave cantora pequeña, sensible a corrientes de aire.'),
  ( 7,  5, 'Perico australiano',      'Melopsittacus undulatus',   '5-10 años',  'Ave social e inteligente que puede aprender a imitar sonidos.'),
  -- Peces
  ( 8,  6, 'Pez betta',               'Betta splendens',           '3-5 años',   'Pez colorido y territorial, debe vivir solo en su acuario.'),
  -- Reptiles
  ( 9,  7, 'Gecko leopardo',          'Eublepharis macularius',    '15-20 años', 'Reptil terrestre dócil, ideal para principiantes en reptiles.'),
  (10,  7, 'Iguana verde',            'Iguana iguana',             '15-20 años', 'Reptil herbívoro de gran tamaño, requiere terrario amplio.'),
  (11,  7, 'Tortuga de orejas rojas', 'Trachemys scripta elegans', '20-40 años', 'Tortuga acuática de larga vida, requiere agua filtrada y zona seca.'),
  (12,  7, 'Serpiente del maíz',      'Pantherophis guttatus',     '15-20 años', 'Serpiente dócil, no venenosa, popular como mascota.'),
  -- Anfibios
  (13,  8, 'Ajolote',                 'Ambystoma mexicanum',       '10-15 años', 'Anfibio endémico de México que conserva rasgos larvarios toda su vida.'),
  (14,  8, 'Rana de ojos rojos',      'Agalychnis callidryas',     '5-10 años',  'Rana arborícola nocturna que necesita alta humedad.'),
  -- Arácnidos
  (15,  9, 'Tarántula rosa chilena',  'Grammostola rosea',         '15-20 años', 'Tarántula terrestre dócil, de bajo mantenimiento.'),
  -- Aves exóticas
  (16, 10, 'Cacatúa',                 'Cacatua alba',              '40-60 años', 'Ave muy inteligente y demandante, necesita mucha interacción diaria.'),
  -- Mamíferos exóticos
  (17, 11, 'Erizo pigmeo africano',   'Atelerix albiventris',      '4-6 años',   'Mamífero pequeño y nocturno, sensible a cambios de temperatura.'),
  (18, 11, 'Hurón',                   'Mustela putorius furo',     '6-10 años',  'Mamífero juguetón y curioso, requiere supervisión fuera de su jaula.');

-- ---------------------------------------------------------------------
--  duenio
-- ---------------------------------------------------------------------
INSERT INTO duenio (id_duenio, nombre, telefono, correo, direccion, id_zona) VALUES
  (1, 'Juan Pérez López',     '4111111111', 'jperez@mail.com',     'Calle Hidalgo 12',   1),
  (2, 'María Fernández Cruz', '4612222222', 'mfernandez@mail.com', 'Av. Tecnológico 45', 3);

-- ---------------------------------------------------------------------
--  veterinario
-- ---------------------------------------------------------------------
INSERT INTO veterinario (id_veterinario, nombre, cedula, telefono, correo, id_zona, atiende_exoticos) VALUES
  (1, 'Dra. Laura Mendoza Ríos',   'CED-100001', '4111234567', 'lmendoza@vet.com',   1, 0),
  (2, 'Dr. Carlos Hernández Soto', 'CED-100002', '4111234568', 'chernandez@vet.com', 2, 1),
  (3, 'Dra. Ana Gómez Torres',     'CED-100003', '4611234569', 'agomez@vet.com',     3, 1),
  (4, 'Dr. Miguel Ángel Ruiz',     'CED-100004', '4611234570', 'mruiz@vet.com',      4, 0),
  (5, 'Dra. Sofía Ramírez Luna',   'CED-100005', '4641234571', 'sramirez@vet.com',   5, 1),
  (6, 'Dr. Javier Ortega Pérez',   'CED-100006', '4421234572', 'jortega@vet.com',    6, 1);

-- ---------------------------------------------------------------------
--  veterinario_categoria  (agrupado por veterinario)
-- ---------------------------------------------------------------------
INSERT INTO veterinario_categoria (id_veterinario, id_categoria) VALUES
  -- 1 Dra. Laura Mendoza:   Perros, Gatos, Conejos
  (1, 1), (1, 2), (1, 4),
  -- 2 Dr. Carlos Hernández: Perros, Gatos, Roedores, Reptiles, Anfibios
  (2, 1), (2, 2), (2, 3), (2, 7), (2, 8),
  -- 3 Dra. Ana Gómez:       Perros, Gatos, Aves, Reptiles, Arácnidos
  (3, 1), (3, 2), (3, 5), (3, 7), (3, 9),
  -- 4 Dr. Miguel Ángel:     Perros, Gatos, Roedores, Peces
  (4, 1), (4, 2), (4, 3), (4, 6),
  -- 5 Dra. Sofía Ramírez:   Perros, Gatos, Reptiles, Aves exóticas
  (5, 1), (5, 2), (5, 7), (5, 10),
  -- 6 Dr. Javier Ortega:    Perros, Gatos, Reptiles, Anfibios, Arácnidos, Aves exóticas, Mamíferos exóticos
  (6, 1), (6, 2), (6, 7), (6, 8), (6, 9), (6, 10), (6, 11);

-- ---------------------------------------------------------------------
--  mascota
-- ---------------------------------------------------------------------
INSERT INTO mascota (id_mascota, id_duenio, id_especie, nombre, raza, sexo, fecha_nacimiento, peso_kg) VALUES
  (1, 1,  1, 'Max',  'Labrador', 'M', '2021-03-15', 28.50),   -- Perro
  (2, 2, 13, 'Axel', NULL,       'M', '2024-01-10',  0.20);   -- Ajolote

-- ---------------------------------------------------------------------
--  cita
-- ---------------------------------------------------------------------
INSERT INTO cita (id_cita, id_mascota, id_veterinario, fecha, hora, motivo, estado) VALUES
  (1, 1, 1, '2026-12-01', '10:00:00', 'Vacunación anual', 'PROGRAMADA'),
  (2, 2, 3, '2026-12-03', '12:30:00', 'Revisión general', 'PROGRAMADA'),
  -- Citas de ejemplo repartidas en 2026 (para las gráficas de estadísticas)
  (3, 1, 5, '2026-01-05', '09:00:00', 'Revisión de piel', 'CANCELADA'),
  (4, 1, 4, '2026-01-12', '09:00:00', 'Vacunación', 'COMPLETADA'),
  (5, 2, 2, '2026-01-14', '11:00:00', 'Revisión de branquias', 'COMPLETADA'),
  (6, 1, 2, '2026-02-02', '09:00:00', 'Revisión de oídos', 'CANCELADA'),
  (7, 1, 5, '2026-02-09', '10:00:00', 'Limpieza dental', 'COMPLETADA'),
  (8, 1, 5, '2026-02-18', '12:00:00', 'Desparasitación', 'CANCELADA'),
  (9, 1, 3, '2026-02-19', '09:30:00', 'Vacunación', 'COMPLETADA'),
  (10, 1, 3, '2026-03-16', '11:00:00', 'Desparasitación', 'COMPLETADA'),
  (11, 1, 4, '2026-03-20', '16:00:00', 'Control de peso', 'COMPLETADA'),
  (12, 1, 2, '2026-04-06', '17:00:00', 'Revisión de oídos', 'CANCELADA'),
  (13, 1, 5, '2026-04-08', '12:00:00', 'Seguimiento', 'COMPLETADA'),
  (14, 2, 6, '2026-04-20', '09:30:00', 'Revisión de branquias', 'COMPLETADA'),
  (15, 1, 5, '2026-04-22', '13:00:00', 'Control de peso', 'COMPLETADA'),
  (16, 2, 6, '2026-04-24', '09:30:00', 'Revisión de branquias', 'COMPLETADA'),
  (17, 2, 2, '2026-05-04', '11:00:00', 'Consulta general', 'CANCELADA'),
  (18, 1, 1, '2026-05-13', '17:00:00', 'Control de peso', 'CANCELADA'),
  (19, 1, 1, '2026-05-16', '12:00:00', 'Seguimiento', 'COMPLETADA'),
  (20, 2, 6, '2026-06-08', '17:00:00', 'Revisión de branquias', 'CANCELADA'),
  (21, 1, 1, '2026-06-08', '17:00:00', 'Desparasitación', 'COMPLETADA'),
  (22, 2, 2, '2026-06-12', '10:00:00', 'Revisión de branquias', 'CANCELADA'),
  (23, 1, 2, '2026-06-13', '16:00:00', 'Limpieza dental', 'COMPLETADA'),
  (24, 1, 4, '2026-07-01', '13:00:00', 'Control de peso', 'COMPLETADA'),
  (25, 1, 4, '2026-07-23', '16:00:00', 'Revisión de oídos', 'COMPLETADA'),
  (26, 2, 6, '2026-08-04', '09:00:00', 'Control de temperatura del agua', 'CANCELADA'),
  (27, 1, 5, '2026-08-04', '10:00:00', 'Vacunación', 'COMPLETADA'),
  (28, 2, 2, '2026-08-07', '09:30:00', 'Consulta general', 'COMPLETADA'),
  (29, 1, 5, '2026-08-10', '13:00:00', 'Seguimiento', 'CANCELADA'),
  (30, 1, 1, '2026-08-20', '11:00:00', 'Revisión de oídos', 'CANCELADA'),
  (31, 1, 6, '2026-09-05', '13:00:00', 'Limpieza dental', 'COMPLETADA'),
  (32, 1, 2, '2026-09-17', '09:00:00', 'Limpieza dental', 'COMPLETADA'),
  (33, 1, 5, '2026-09-23', '09:00:00', 'Revisión de piel', 'COMPLETADA'),
  (34, 2, 6, '2026-09-28', '17:00:00', 'Seguimiento', 'COMPLETADA'),
  (35, 1, 5, '2026-10-12', '13:00:00', 'Revisión de piel', 'COMPLETADA'),
  (36, 1, 6, '2026-10-16', '09:00:00', 'Consulta general', 'COMPLETADA'),
  (37, 1, 2, '2026-10-16', '13:00:00', 'Seguimiento', 'COMPLETADA'),
  (38, 1, 3, '2026-10-24', '09:30:00', 'Revisión de piel', 'CANCELADA'),
  (39, 1, 2, '2026-10-26', '16:00:00', 'Revisión de piel', 'COMPLETADA'),
  (40, 1, 6, '2026-10-28', '12:00:00', 'Control de peso', 'COMPLETADA'),
  (41, 1, 1, '2026-11-02', '09:00:00', 'Vacunación', 'COMPLETADA'),
  (42, 1, 4, '2026-11-03', '11:00:00', 'Revisión de piel', 'CANCELADA'),
  (43, 1, 3, '2026-11-05', '11:00:00', 'Control de peso', 'COMPLETADA'),
  (44, 2, 2, '2026-11-09', '09:00:00', 'Consulta general', 'COMPLETADA'),
  (45, 2, 2, '2026-11-10', '10:00:00', 'Revisión de branquias', 'COMPLETADA'),
  (46, 1, 5, '2026-11-12', '09:00:00', 'Desparasitación', 'CANCELADA'),
  (47, 2, 2, '2026-11-13', '09:00:00', 'Consulta general', 'COMPLETADA'),
  (48, 2, 2, '2026-11-17', '09:00:00', 'Control de temperatura del agua', 'COMPLETADA'),
  (49, 1, 1, '2026-11-18', '17:00:00', 'Consulta general', 'COMPLETADA'),
  (50, 1, 4, '2026-11-19', '13:00:00', 'Revisión de piel', 'COMPLETADA'),
  (51, 2, 6, '2026-11-20', '11:00:00', 'Consulta general', 'COMPLETADA'),
  (52, 1, 4, '2026-11-23', '10:00:00', 'Revisión de oídos', 'CANCELADA'),
  (53, 2, 6, '2026-11-24', '09:30:00', 'Control de temperatura del agua', 'COMPLETADA'),
  (54, 1, 6, '2026-11-26', '12:00:00', 'Vacunación', 'PROGRAMADA'),
  (55, 1, 6, '2026-11-27', '13:00:00', 'Desparasitación', 'PROGRAMADA'),
  (56, 1, 4, '2026-11-30', '11:00:00', 'Vacunación', 'PROGRAMADA'),
  (57, 1, 2, '2026-12-03', '10:00:00', 'Consulta general', 'PROGRAMADA'),
  (58, 2, 2, '2026-12-04', '17:00:00', 'Control de temperatura del agua', 'PROGRAMADA'),
  (59, 1, 5, '2026-12-15', '17:00:00', 'Control de peso', 'PROGRAMADA'),
  (60, 1, 3, '2026-12-16', '11:00:00', 'Seguimiento', 'PROGRAMADA'),
  (61, 1, 4, '2026-12-21', '13:00:00', 'Vacunación', 'PROGRAMADA'),
  (62, 1, 1, '2026-12-21', '16:00:00', 'Seguimiento', 'PROGRAMADA');

-- ---------------------------------------------------------------------
--  usuario
--    Veterinarios: contraseña inicial de TODOS  Vet2026!
--    Dueños:       jperez / 1234      mfernandez / 5678
--  (Los dueños nuevos reciben su usuario y una contraseña de 4 dígitos
--   automáticamente al registrarlos en la pestaña Dueños.)
-- ---------------------------------------------------------------------
INSERT INTO usuario (id_usuario, rol, id_veterinario, id_duenio, usuario, password_hash, activo) VALUES
  (1, 'VETERINARIO', 1, NULL, 'lmendoza', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (2, 'VETERINARIO', 2, NULL, 'chernandez', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (3, 'VETERINARIO', 3, NULL, 'agomez', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (4, 'VETERINARIO', 4, NULL, 'mruiz', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (5, 'VETERINARIO', 5, NULL, 'sramirez', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (6, 'VETERINARIO', 6, NULL, 'jortega', '885f9787af56840cf42ae769add1589bd3b51cfe15c72bc4de9ff98995bb94d2', 1),
  (7, 'DUENIO', NULL, 1, 'jperez', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 1),
  (8, 'DUENIO', NULL, 2, 'mfernandez', 'f8638b979b2f4f793ddb6dbd197e0ee25a7a6ea32b0ae22f5e3c5d119d839e75', 1);


SET FOREIGN_KEY_CHECKS = 1;


-- =====================================================================
--  3. VISTAS ÚTILES PARA EL PROYECTO
-- =====================================================================

-- Mascotas con su dueño, especie y categoría
CREATE OR REPLACE VIEW v_mascotas AS
SELECT  m.id_mascota,
        m.nombre            AS mascota,
        e.nombre            AS especie,
        c.nombre            AS categoria,
        c.tipo,
        m.raza,
        m.sexo,
        m.fecha_nacimiento,
        TIMESTAMPDIFF(YEAR, m.fecha_nacimiento, CURDATE()) AS edad_anios,
        m.peso_kg,
        d.nombre            AS duenio,
        d.telefono          AS tel_duenio
FROM mascota m
JOIN especie e           ON e.id_especie   = m.id_especie
JOIN categoria_especie c ON c.id_categoria = e.id_categoria
JOIN duenio d            ON d.id_duenio    = m.id_duenio;

-- Agenda de citas con todos los datos legibles
CREATE OR REPLACE VIEW v_agenda_citas AS
SELECT  ci.id_cita,
        ci.fecha,
        ci.hora,
        ci.estado,
        ci.motivo,
        m.nombre   AS mascota,
        e.nombre   AS especie,
        d.nombre   AS duenio,
        v.nombre   AS veterinario,
        CONCAT(z.nombre, ', ', z.ciudad) AS zona_veterinario
FROM cita ci
JOIN mascota m     ON m.id_mascota     = ci.id_mascota
JOIN especie e     ON e.id_especie     = m.id_especie
JOIN duenio d      ON d.id_duenio      = m.id_duenio
JOIN veterinario v ON v.id_veterinario = ci.id_veterinario
JOIN zona z        ON z.id_zona        = v.id_zona;

-- Veterinarios y las categorías que atienden
CREATE OR REPLACE VIEW v_veterinario_especialidades AS
SELECT  v.id_veterinario,
        v.nombre AS veterinario,
        CONCAT(z.nombre, ', ', z.ciudad) AS zona,
        IF(v.atiende_exoticos = 1, 'Sí', 'No') AS atiende_exoticos,
        GROUP_CONCAT(c.nombre ORDER BY c.id_categoria SEPARATOR ', ') AS categorias
FROM veterinario v
JOIN zona z                       ON z.id_zona        = v.id_zona
LEFT JOIN veterinario_categoria vc ON vc.id_veterinario = v.id_veterinario
LEFT JOIN categoria_especie c      ON c.id_categoria   = vc.id_categoria
GROUP BY v.id_veterinario, v.nombre, z.nombre, z.ciudad, v.atiende_exoticos;

-- =====================================================================
--  4. VERIFICACIÓN (resultado esperado entre paréntesis)
-- =====================================================================
SELECT 'zona' AS tabla, COUNT(*) AS registros FROM zona                  -- (6)
UNION ALL SELECT 'categoria_especie',     COUNT(*) FROM categoria_especie -- (11)
UNION ALL SELECT 'especie',               COUNT(*) FROM especie           -- (18)
UNION ALL SELECT 'duenio',                COUNT(*) FROM duenio            -- (2)
UNION ALL SELECT 'veterinario',           COUNT(*) FROM veterinario       -- (6)
UNION ALL SELECT 'veterinario_categoria', COUNT(*) FROM veterinario_categoria -- (28)
UNION ALL SELECT 'mascota',               COUNT(*) FROM mascota           -- (2)
UNION ALL SELECT 'cita',                  COUNT(*) FROM cita              -- (62)
UNION ALL SELECT 'cita_cuidado',          COUNT(*) FROM cita_cuidado      -- (0)
UNION ALL SELECT 'usuario',               COUNT(*) FROM usuario;          -- (8)

-- =====================================================================
--  FIN DEL SCRIPT
-- =====================================================================
