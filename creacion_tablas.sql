-- Ejecutar este script completo una sola vez en una instalación nueva.
CREATE DATABASE bd_sistema_musical CHARACTER SET utf8mb4;
USE bd_sistema_musical;

CREATE TABLE t_administradores (
    id INT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    correo_electronico VARCHAR(254) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL,
    contrasenia VARCHAR(255) NOT NULL,
    CHECK (id = 1)
);

CREATE TABLE t_usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    nacionalidad VARCHAR(80) NOT NULL,
    cedula VARCHAR(50) NOT NULL,
    avatar VARCHAR(512),
    correo_electronico VARCHAR(254) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia VARCHAR(255) NOT NULL,
    UNIQUE (cedula),
    saldo DECIMAL(10, 2) NOT NULL DEFAULT 4.99
);

CREATE TABLE t_canciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    genero VARCHAR(80) NOT NULL,
    artista VARCHAR(150) NOT NULL,
    tipo_artista VARCHAR(80) NOT NULL,
    compositor VARCHAR(150) NOT NULL,
    fecha_lanzamiento DATE NOT NULL,
    album VARCHAR(150),
    precio DECIMAL(10, 2) NOT NULL,
    ruta_audio VARCHAR(512) NOT NULL UNIQUE,
    duracion_segundos INT NOT NULL DEFAULT 0,
    ruta_portada VARCHAR(255),
    reproducciones INT NOT NULL DEFAULT 0,
    CHECK (precio >= 0),
    CHECK (duracion_segundos >= 0),
    CHECK (reproducciones >= 0)
);

CREATE TABLE t_compras (
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,
    fecha_compra DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    precio_pagado DECIMAL(10, 2) NOT NULL,

    PRIMARY KEY (id_usuario, id_cancion),
    FOREIGN KEY (id_usuario) REFERENCES t_usuarios(id),
    FOREIGN KEY (id_cancion) REFERENCES t_canciones(id),
    CHECK (precio_pagado >= 0)
);

CREATE TABLE t_calificaciones (
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,
    calificacion DECIMAL(2, 1) NOT NULL,

    PRIMARY KEY (id_usuario, id_cancion),
    FOREIGN KEY (id_usuario, id_cancion)
        REFERENCES t_compras(id_usuario, id_cancion),
    CONSTRAINT chk_t_calificaciones_rango CHECK (calificacion BETWEEN 0.0 AND 5.0)
);

CREATE TABLE t_listas_reproduccion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    UNIQUE (id_usuario, nombre),
    UNIQUE (id, id_usuario),
    FOREIGN KEY (id_usuario) REFERENCES t_usuarios(id)
);

CREATE TABLE t_lista_canciones (
    id_lista INT NOT NULL,
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,

    PRIMARY KEY (id_lista, id_cancion),
    FOREIGN KEY (id_lista, id_usuario)
        REFERENCES t_listas_reproduccion(id, id_usuario),
    FOREIGN KEY (id_usuario, id_cancion)
        REFERENCES t_compras(id_usuario, id_cancion)
);

-- Datos de prueba para la primera ejecución.
-- Cuentas de demostración: admin, sramirez, fgonzalez y abueno.
-- Contraseña de demostración: Cenfotec26!
START TRANSACTION;

INSERT INTO t_administradores VALUES
    (1, 'Raquel Bueno', 'raquel@test.com', 'admin', '600000$FKg5tZNMnm7FdocSkNGKTw==$ESg/UF+vFb8DElDT+Veu5Rl6dMYyNBxFhRMhUIdZgSY=');

INSERT INTO t_usuarios VALUES
    (1, 'Santiago Ramirez Chamorro', '2000-01-01', 'Costa Rica', '111111111', 'src/recursos/avatares/Bart_Simpson_200px.png', 'Santiago@test.com', 'sramirez', '600000$N1ZQblh0xe67moJ5tEylcg==$EwvmY3SryYvn0tEoVXEYHeMJFxxFuYRKgNhSFEBtOdk=', 4.99),
    (2, 'Felipe Gonzalez Vargas', '2001-01-01', 'Costa Rica', '2222222222', 'src/recursos/avatares/KennyMcCormick.png', 'felipe@test.com', 'fgonzalez', '600000$suGK9w2TyTf/Wzoet6i9uQ==$k4//LTzFQWXdrIcq2aa3I34ZQFlRJF6eSkNj52WVoZs=', 4.00),
    (3, 'Alexander Bueno', '2001-08-03', 'Costa Rica', '3333333333', '', 'alexander@test.com', 'abueno', '600000$WCexa+LcWl7HFfIKPcV3RA==$IWtPx5o53qdlMZ3JWFznZtPxYy2KNbkSZx7dSdxhrEs=', 4.52);

INSERT INTO t_canciones (
    id, titulo, genero, artista, tipo_artista, compositor, fecha_lanzamiento,
    album, precio, ruta_audio, duracion_segundos, ruta_portada
) VALUES
    (1, 'Snowfall', 'Instrumental', 'Scott Buckley', 'Solista', 'Scott Buckley', '2018-12-20', 'Snowfall', 0.99, 'datos/audio/5617e660-9dbd-4c82-971f-198837dc19c7.mp3', 248, 'src/recursos/albumes/snowfall.png'),
    (2, 'Titi Me Pregunto', 'Reggaeton', 'Bad Bunny', 'Solista', 'Bad Bunny', '2022-05-06', 'Un Verano Sin Ti', 1.99, 'src/recursos/audio/titi_me_pregunto.mp3', 182, 'src/recursos/albumes/titi_me_pregunto.png'),
    (3, 'Not For Now', 'Jazz Fusion', 'corto.alto', 'Banda Jazz', 'corto.alto', '2021-11-26', 'Not For Now', 2.49, 'src/recursos/audio/not_for_now.mp3', 324, 'src/recursos/albumes/not_for_now.png'),
    (4, 'Childhood', 'Instrumental', 'Scott Buckley', 'Solista', 'Scott Buckley', '2019-01-22', 'Childhood', 0.99, 'datos/audio/40820d47-7057-4e8e-8b6d-89e7718a55fb.mp3', 137, 'datos/caratulas/991d77f4-b94d-4afa-ae74-583500fd4dee.jpg'),
    (5, '999,999', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/01_999999_64kb.mp3', 85, 'src/recursos/albumes/the_slip.jpg'),
    (6, '1,000,000', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/02_1000000_64kb.mp3', 236, 'src/recursos/albumes/the_slip.jpg'),
    (7, 'Letting You', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/03_letting_you_64kb.mp3', 230, 'src/recursos/albumes/the_slip.jpg'),
    (8, 'Discipline', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/04_discipline_64kb.mp3', 259, 'src/recursos/albumes/the_slip.jpg'),
    (9, 'Echoplex', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/05_echoplex_64kb.mp3', 285, 'src/recursos/albumes/the_slip.jpg'),
    (10, 'Head Down', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/06_head_down_64kb.mp3', 296, 'src/recursos/albumes/the_slip.jpg'),
    (11, 'Lights in the Sky', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/07_lights_in_the_sky_64kb.mp3', 210, 'src/recursos/albumes/the_slip.jpg'),
    (12, 'Corona Radiata', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/08_corona_radiata_64kb.mp3', 454, 'src/recursos/albumes/the_slip.jpg'),
    (13, 'The Four of Us Are Dying', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/09_the_four_of_us_are_dying_64kb.mp3', 278, 'src/recursos/albumes/the_slip.jpg'),
    (14, 'Demon Seed', 'Rock industrial', 'Nine Inch Nails', 'Banda', 'Trent Reznor', '2008-05-05', 'The Slip', 0.99, 'src/recursos/audio/10_demon_seed_64kb.mp3', 299, 'src/recursos/albumes/the_slip.jpg');

INSERT INTO t_compras VALUES
    (2, 1, '2026-12-05 06:07:46', 0.99),
    (3, 1, '2026-12-04 23:29:15', 0.99),
    (3, 2, '2026-12-05 06:22:26', 1.99),
    (3, 3, '2026-12-05 06:29:33', 2.49);

-- Calificaciones de demostración de canciones ya compradas.
INSERT INTO t_calificaciones (id_usuario, id_cancion, calificacion)
VALUES
    (2, 1, 4.6),
    (3, 1, 4.8),
    (3, 2, 4.2),
    (3, 3, 4.9);

INSERT INTO t_listas_reproduccion VALUES
    (1, 3, 'Test', '2026-12-05 05:04:54'),
    (2, 2, 'Felipe\'s playlist', '2026-12-05 06:08:48');

INSERT INTO t_lista_canciones VALUES
    (1, 3, 1),
    (1, 3, 2),
    (1, 3, 3),
    (2, 2, 1);

COMMIT;
