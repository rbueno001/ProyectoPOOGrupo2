# OOPmusic | Proyecto de Programación Orientada a Objetos

Proyecto del Grupo 2. OOPmusic permite explorar un catálogo de canciones, reproducir muestras, comprar canciones, crear listas de reproducción y calificar canciones compradas.

## Requisitos

- JDK 21
- Maven
- MySQL

Maven descarga JavaFX automáticamente al ejecutar el proyecto.

## Preparar la base de datos

1. Inicie MySQL y abra una conexión en Beekeeper Studio.
2. En una instalación nueva, ejecute el archivo `creacion_tablas.sql` completo una sola vez. El script crea la base `bd_sistema_musical` y precarga canciones, cuentas de prueba, compras, listas de reproducción y algunas calificaciones.
3. Abra `src/cr/ac/ucenfotec/db.properties` y configure su usuario y contraseña de MySQL.

## Ejecutar el proyecto

Abra una terminal en la carpeta donde está `pom.xml`.

Para abrir la aplicación de escritorio:

```powershell
mvn clean javafx:run
```

Para abrir la versión de consola:

```powershell
mvn clean javafx:run "-Djavafx.args=--cli"
```

## Si ya tiene una base de datos de una versión anterior

- Si todavía no aplicó los cambios de calificaciones y reproducciones, use `migracion_calificaciones_reproducciones.sql`. Si `cedula` ya tiene un índice único, omita la instrucción del script que lo crea.
- Si ya aplicó una versión de la migración que usaba calificaciones enteras, use `migracion_calificacion_decimal.sql`.

Para una instalación nueva, basta con ejecutar `creacion_tablas.sql`.

## Estructura del proyecto

| Ruta | Contenido |
| --- | --- |
| `src/app/` | Punto de entrada de la aplicación |
| `src/modelo/` | Clases del dominio |
| `src/servicio/` | Reglas de negocio |
| `src/cr/ac/ucenfotec/dl/` | Conexión y acceso a MySQL |
| `src/vista/javafx/` | Interfaz de escritorio |
| `src/vista/cli/` | Interfaz de consola |
| `src/recursos/` y `datos/` | Archivos de audio e imágenes |
| `diagramaOPPMusic.pdf` | Diagrama de clases |