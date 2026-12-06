-- Ejecutar una sola vez en bd_sistema_musical si la base ya existía.
-- En una instalación nueva, creacion_tablas.sql ya incluye estos cambios.
-- Si reproducciones ya se agregó con una migración anterior, omita su ALTER.
USE bd_sistema_musical;

ALTER TABLE t_canciones
    ADD COLUMN reproducciones INT NOT NULL DEFAULT 0;

ALTER TABLE t_usuarios
    ADD CONSTRAINT uq_t_usuarios_cedula UNIQUE (cedula);

UPDATE t_usuarios
SET nacionalidad = 'Costa Rica'
WHERE LOWER(nacionalidad) = 'costarricense';

CREATE TABLE IF NOT EXISTS t_calificaciones (
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,
    calificacion DECIMAL(2, 1) NOT NULL,

    PRIMARY KEY (id_usuario, id_cancion),
    FOREIGN KEY (id_usuario, id_cancion)
        REFERENCES t_compras(id_usuario, id_cancion),
    CONSTRAINT chk_t_calificaciones_rango CHECK (calificacion BETWEEN 0.0 AND 5.0)
);
ALTER TABLE t_calificaciones MODIFY calificacion DECIMAL(2, 1) NOT NULL;
