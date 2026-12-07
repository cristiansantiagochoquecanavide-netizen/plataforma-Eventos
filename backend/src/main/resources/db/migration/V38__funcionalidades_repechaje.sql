-- V38: Funcionalidades de repechaje (Waitlist, Encuestas + IA, Cupones, Ponentes y Branding White-Label)

-- 1. Branding White-Label en organizacion
ALTER TABLE organizacion ADD COLUMN logo_url VARCHAR(500);
ALTER TABLE organizacion ADD COLUMN color_primario VARCHAR(20) NOT NULL DEFAULT '#0b6656';
ALTER TABLE organizacion ADD COLUMN color_secundario VARCHAR(20) NOT NULL DEFAULT '#d79b24';
ALTER TABLE organizacion ADD COLUMN lema VARCHAR(200);

-- 2. Lista de espera (Waitlist)
CREATE TABLE lista_espera (
    id_lista_espera BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    id_evento BIGINT NOT NULL,
    id_participante BIGINT NOT NULL,
    id_tipo_entrada BIGINT,
    estado VARCHAR(20) NOT NULL DEFAULT 'EN_ESPERA',
    fecha_registro TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_promocion TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_lista_espera_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE,
    CONSTRAINT fk_lista_espera_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento) ON DELETE CASCADE,
    CONSTRAINT fk_lista_espera_participante FOREIGN KEY (id_participante)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_lista_espera_tipo_entrada FOREIGN KEY (id_tipo_entrada)
        REFERENCES tipo_entrada (id_tipo_entrada) ON DELETE SET NULL,
    CONSTRAINT uk_lista_espera_evento_participante UNIQUE (id_evento, id_participante),
    CONSTRAINT ck_lista_espera_estado CHECK (estado IN ('EN_ESPERA', 'PROMOVIDO', 'CANCELADO'))
);

CREATE INDEX idx_lista_espera_evento_estado ON lista_espera (id_evento, estado, fecha_registro);
CREATE INDEX idx_lista_espera_participante ON lista_espera (id_participante);

-- 3. Encuestas de satisfaccion post-evento
CREATE TABLE encuesta_satisfaccion (
    id_encuesta BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    id_evento BIGINT NOT NULL,
    id_participante BIGINT NOT NULL,
    calificacion INT NOT NULL,
    nps INT,
    comentario TEXT,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_encuesta_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE,
    CONSTRAINT fk_encuesta_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento) ON DELETE CASCADE,
    CONSTRAINT fk_encuesta_participante FOREIGN KEY (id_participante)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT uk_encuesta_evento_participante UNIQUE (id_evento, id_participante),
    CONSTRAINT ck_encuesta_calificacion CHECK (calificacion BETWEEN 1 AND 5),
    CONSTRAINT ck_encuesta_nps CHECK (nps IS NULL OR (nps BETWEEN 0 AND 10))
);

CREATE INDEX idx_encuesta_evento ON encuesta_satisfaccion (id_evento);
CREATE INDEX idx_encuesta_org ON encuesta_satisfaccion (id_organizacion);

-- 4. Cupones de descuento
CREATE TABLE cupon_descuento (
    id_cupon BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    id_evento BIGINT,
    codigo VARCHAR(40) NOT NULL,
    descripcion VARCHAR(255),
    tipo_descuento VARCHAR(20) NOT NULL,
    valor NUMERIC(10, 2) NOT NULL,
    cupo_maximo INT,
    usos_actuales INT NOT NULL DEFAULT 0,
    fecha_expiracion TIMESTAMP WITH TIME ZONE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cupon_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE,
    CONSTRAINT fk_cupon_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento) ON DELETE CASCADE,
    CONSTRAINT uk_cupon_org_codigo UNIQUE (id_organizacion, codigo),
    CONSTRAINT ck_cupon_tipo CHECK (tipo_descuento IN ('PORCENTAJE', 'MONTO_FIJO')),
    CONSTRAINT ck_cupon_valor CHECK (valor > 0),
    CONSTRAINT ck_cupon_cupo CHECK (cupo_maximo IS NULL OR cupo_maximo > 0),
    CONSTRAINT ck_cupon_usos CHECK (usos_actuales >= 0)
);

CREATE INDEX idx_cupon_org ON cupon_descuento (id_organizacion);
CREATE INDEX idx_cupon_evento ON cupon_descuento (id_evento);

ALTER TABLE inscripcion ADD COLUMN id_cupon BIGINT;
ALTER TABLE inscripcion ADD COLUMN descuento_aplicado NUMERIC(10, 2) NOT NULL DEFAULT 0.00;
ALTER TABLE inscripcion
    ADD CONSTRAINT fk_inscripcion_cupon FOREIGN KEY (id_cupon)
        REFERENCES cupon_descuento (id_cupon) ON DELETE SET NULL;
ALTER TABLE inscripcion
    ADD CONSTRAINT ck_inscripcion_descuento CHECK (descuento_aplicado >= 0);

-- 5. Ponentes / Speakers y asignacion a eventos
CREATE TABLE ponente (
    id_ponente BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    especialidad VARCHAR(120),
    empresa VARCHAR(120),
    biografia TEXT,
    foto_url VARCHAR(500),
    red_social VARCHAR(255),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ponente_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE
);

CREATE INDEX idx_ponente_org ON ponente (id_organizacion);

CREATE TABLE evento_ponente (
    id_evento_ponente BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    id_evento BIGINT NOT NULL,
    id_ponente BIGINT NOT NULL,
    tema_charla VARCHAR(200),
    orden_aparicion INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_evento_ponente_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE,
    CONSTRAINT fk_evento_ponente_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento) ON DELETE CASCADE,
    CONSTRAINT fk_evento_ponente_ponente FOREIGN KEY (id_ponente)
        REFERENCES ponente (id_ponente) ON DELETE CASCADE,
    CONSTRAINT uk_evento_ponente UNIQUE (id_evento, id_ponente)
);

CREATE INDEX idx_evento_ponente_evento ON evento_ponente (id_evento, orden_aparicion);
