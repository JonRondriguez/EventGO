-- CUIDADO: borra la base completa si ya existía
DROP DATABASE IF EXISTS eventgo;
CREATE DATABASE eventgo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE eventgo;

CREATE TABLE categoria (
    id_categoria  INT          NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (id_categoria),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE evento (
    id_evento          INT           NOT NULL AUTO_INCREMENT,
    nombre             VARCHAR(100)  NOT NULL,
    artista            VARCHAR(100)  NULL,
    id_categoria       INT           NOT NULL,
    fecha              DATETIME      NOT NULL,
    lugar              VARCHAR(100)  NOT NULL,
    precio             INT           NOT NULL,
    capacidad          INT           NOT NULL,
    cupos_disponibles  INT           NOT NULL,
    CONSTRAINT pk_evento PRIMARY KEY (id_evento),
    CONSTRAINT fk_evento_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
    CONSTRAINT ck_evento_precio CHECK (precio >= 0),
    CONSTRAINT ck_evento_capacidad CHECK (capacidad > 0),
    CONSTRAINT ck_evento_cupos CHECK (cupos_disponibles >= 0 AND cupos_disponibles <= capacidad)
);

CREATE TABLE usuario (
    id_usuario  INT           NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(100)  NOT NULL,
    correo      VARCHAR(100)  NOT NULL,
    telefono    VARCHAR(20)   NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo)
);

CREATE TABLE reserva (
    id_reserva         INT          NOT NULL AUTO_INCREMENT,
    id_usuario         INT          NOT NULL,
    id_evento          INT          NOT NULL,
    cantidad_entradas  INT          NOT NULL,
    total              INT          NOT NULL,
    fecha_reserva      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado             VARCHAR(20)  NOT NULL DEFAULT 'Confirmada',
    CONSTRAINT pk_reserva PRIMARY KEY (id_reserva),
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_reserva_evento FOREIGN KEY (id_evento) REFERENCES evento (id_evento),
    CONSTRAINT ck_reserva_cantidad CHECK (cantidad_entradas > 0),
    CONSTRAINT ck_reserva_estado CHECK (estado IN ('Confirmada', 'Cancelada'))
);

INSERT INTO categoria (id_categoria, nombre) VALUES (1, 'Música');
INSERT INTO categoria (id_categoria, nombre) VALUES (2, 'Teatro');
INSERT INTO categoria (id_categoria, nombre) VALUES (3, 'Tecnología');
INSERT INTO categoria (id_categoria, nombre) VALUES (4, 'Comedia');
INSERT INTO categoria (id_categoria, nombre) VALUES (5, 'Deporte');
