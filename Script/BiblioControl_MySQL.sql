DROP DATABASE IF EXISTS bibliocontrol;
CREATE DATABASE bibliocontrol CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bibliocontrol;

CREATE TABLE tipo_libro (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(30)  NOT NULL,
                               CONSTRAINT pk_tipo_libro PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_libro_descripcion UNIQUE (descripcion)
);

CREATE TABLE libro (
                          -- Datos generales.
                          id                    INT           NOT NULL AUTO_INCREMENT,
                          id_tipo               INT           NOT NULL,
                          titulo                VARCHAR(100)  NOT NULL,
                          autor                 VARCHAR(50)   NOT NULL,
                          cantidad              INT           NOT NULL,
                          -- Comic.
                          es_coleccionable      BOOLEAN       NULL,
                          esta_descatalogado    BOOLEAN       NULL,
                          -- Novela.
                          genero                VARCHAR(30)   NULL,
                          edicion_bolsillo      BOOLEAN       NULL,
                          tiene_ilustraciones   BOOLEAN       NULL,
                          -- Libro academico.
                          area_conocimiento     VARCHAR(50)   NULL,
                          CONSTRAINT pk_libro PRIMARY KEY (id),
                          CONSTRAINT fk_libro_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_libro (id_tipo),
                          CONSTRAINT ck_libro_cantidad CHECK (cantidad >= 0)
);

INSERT INTO tipo_libro (id_tipo, descripcion) VALUES (1, 'Comic');
INSERT INTO tipo_libro (id_tipo, descripcion) VALUES (2, 'Novela');
INSERT INTO tipo_libro (id_tipo, descripcion) VALUES (3, 'Libro Academico');
