-- V39: Notificaciones push para movil/web (apertura de puertas, cambio de horario, confirmacion de entrada)

CREATE TABLE alerta_movil_push (
    id_alerta BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion BIGINT NOT NULL,
    id_evento BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    titulo VARCHAR(160) NOT NULL,
    mensaje TEXT NOT NULL,
    leida BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_lectura TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_alerta_push_org FOREIGN KEY (id_organizacion)
        REFERENCES organizacion (id_organizacion) ON DELETE CASCADE,
    CONSTRAINT fk_alerta_push_evento FOREIGN KEY (id_evento)
        REFERENCES evento (id_evento) ON DELETE CASCADE,
    CONSTRAINT fk_alerta_push_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_alerta_push_tipo CHECK (tipo IN (
        'APERTURA_PUERTAS',
        'CAMBIO_HORARIO',
        'CONFIRMACION_ENTRADA',
        'RECORDATORIO',
        'LISTA_ESPERA'
    ))
);

CREATE INDEX idx_alerta_push_usuario_org ON alerta_movil_push (id_usuario, id_organizacion, leida, fecha_creacion DESC);
CREATE INDEX idx_alerta_push_evento ON alerta_movil_push (id_evento, fecha_creacion DESC);
