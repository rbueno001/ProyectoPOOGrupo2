-- Ejecutar solo si t_calificaciones ya existía con la definición TINYINT.
USE bd_sistema_musical;
ALTER TABLE t_calificaciones DROP CHECK t_calificaciones_chk_1;
ALTER TABLE t_calificaciones MODIFY calificacion DECIMAL(2, 1) NOT NULL;
ALTER TABLE t_calificaciones
    ADD CONSTRAINT chk_t_calificaciones_rango CHECK (calificacion BETWEEN 0.0 AND 5.0);
