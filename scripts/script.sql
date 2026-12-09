-- ============================================================================
-- Base de datos TecnoFix - Servicio Técnico de Notebooks y Smartphones (3FN)
-- Evaluación Final Transversal DSY1102 - Programación Orientada a Objetos
-- Compatible con MySQL 8 y MariaDB (XAMPP / phpMyAdmin)
-- ============================================================================

DROP DATABASE IF EXISTS tecnofix;
CREATE DATABASE tecnofix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tecnofix;

-- Tabla: cliente (Entidad relacionada C4)
CREATE TABLE cliente (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT chk_cliente_telefono CHECK (CHAR_LENGTH(telefono) = 9)
) ENGINE=InnoDB;

-- Tabla: dispositivo (Supertipo abstracto Dispositivo)
CREATE TABLE dispositivo (
    codigo            VARCHAR(10)  NOT NULL,
    tipo_dispositivo  ENUM('NOTEBOOK', 'SMARTPHONE') NOT NULL,
    marca             VARCHAR(60)  NOT NULL,
    modelo            VARCHAR(80)  NOT NULL,
    anio              INT          NOT NULL,
    descripcion_falla VARCHAR(255) NOT NULL,
    estado            ENUM('INGRESADO', 'EN_REVISION', 'LISTO', 'ENTREGADO') NOT NULL DEFAULT 'INGRESADO',
    rut_cliente       VARCHAR(12)  NOT NULL,
    CONSTRAINT pk_dispositivo PRIMARY KEY (codigo),
    CONSTRAINT fk_dispositivo_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente (rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_dispositivo_codigo CHECK (codigo LIKE 'TEC-____'),
    CONSTRAINT chk_dispositivo_anio CHECK (anio BETWEEN 2000 AND 2030)
) ENGINE=InnoDB;

-- Tabla: notebook (Subtipo Notebook - relación 1:0..1 con dispositivo)
CREATE TABLE notebook (
    codigo_dispositivo  VARCHAR(10) NOT NULL,
    memoria_ram         INT         NOT NULL,
    tipo_almacenamiento ENUM('HDD', 'SSD', 'NVME') NOT NULL,
    CONSTRAINT pk_notebook PRIMARY KEY (codigo_dispositivo),
    CONSTRAINT fk_notebook_dispositivo FOREIGN KEY (codigo_dispositivo)
        REFERENCES dispositivo (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_notebook_ram CHECK (memoria_ram BETWEEN 4 AND 128)
) ENGINE=InnoDB;

-- Tabla: smartphone (Subtipo Smartphone - relación 1:0..1 con dispositivo)
CREATE TABLE smartphone (
    codigo_dispositivo VARCHAR(10)  NOT NULL,
    tamano_pantalla    DECIMAL(3,1) NOT NULL,
    dano_pantalla      ENUM('SIN_DANO', 'VIDRIO_TRIZADO', 'PANTALLA_COMPLETA') NOT NULL,
    CONSTRAINT pk_smartphone PRIMARY KEY (codigo_dispositivo),
    CONSTRAINT fk_smartphone_dispositivo FOREIGN KEY (codigo_dispositivo)
        REFERENCES dispositivo (codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_smartphone_pantalla CHECK (tamano_pantalla >= 4.5 AND tamano_pantalla <= 7.5)
) ENGINE=InnoDB;

-- ============================================================================
-- Datos ficticios iniciales para verificación (C8)
-- ============================================================================
INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
    ('12345678-9', 'Ana Morales Silva', '912345678'),
    ('98765432-1', 'Carlos Vega Soto',  '987654321');

INSERT INTO dispositivo (codigo, tipo_dispositivo, marca, modelo, anio, descripcion_falla, estado, rut_cliente) VALUES
    ('TEC-0001', 'NOTEBOOK',   'Lenovo',  'ThinkPad E14', 2022, 'Sobrecalentamiento y ventilador ruidoso', 'INGRESADO',   '12345678-9'),
    ('TEC-0002', 'SMARTPHONE', 'Samsung', 'Galaxy S23',   2023, 'Pantalla fracturada tras caída',         'EN_REVISION', '98765432-1');

INSERT INTO notebook (codigo_dispositivo, memoria_ram, tipo_almacenamiento) VALUES
    ('TEC-0001', 16, 'NVME');

INSERT INTO smartphone (codigo_dispositivo, tamano_pantalla, dano_pantalla) VALUES
    ('TEC-0002', 6.1, 'VIDRIO_TRIZADO');
