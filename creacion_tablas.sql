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
    CHECK (precio >= 0),
    CHECK (duracion_segundos >= 0)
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
