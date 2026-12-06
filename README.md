# Proyecto POO â€“ Grupo 2 (OOPmusic)

## Estructura del proyecto

```text
diagramaOPPMusic.pdf                   Diagrama completo de clases de la aplicaciÃ³n
src/
â”œâ”€â”€ app/
â”‚   â””â”€â”€ Main.java                 Punto de entrada y datos iniciales
â”œâ”€â”€ modelo/                       Entidades del sistema
â”œâ”€â”€ servicio/
â”‚   â””â”€â”€ SistemaMusical.java       Reglas de negocio y autenticaciÃ³n
â”œâ”€â”€ recursos/
â”‚   â”œâ”€â”€ albumes/                  Portadas de Ã¡lbumes
â”‚   â””â”€â”€ audio/                    Archivos MP3
â””â”€â”€ vista/
    â”œâ”€â”€ javafx/                   Interfaz de escritorio JavaFX
    â”‚   â”œâ”€â”€ AppFX.java            Inicio y coordinaciÃ³n de la aplicaciÃ³n
    â”‚   â”œâ”€â”€ CatalogoView.java     Pantalla del catÃ¡logo
    â”‚   â”œâ”€â”€ PantallaReproduccion.java
    â”‚   â”œâ”€â”€ CaratulasAlbum.java
    â”‚   â”œâ”€â”€ ReproductorAudio.java
    â”‚   â””â”€â”€ Estilos.java
    â””â”€â”€ cli/
        â””â”€â”€ ConsolaMusical.java   Interfaz de lÃ­nea de comandos
```

## Ejecutar

Requisitos: JDK 21 y Maven. JavaFX 21 se descarga automÃ¡ticamente mediante Maven.

### Preparar MySQL

1. Inicia el servidor local de MySQL y ejecuta [`creacion_tablas.sql`](./creacion_tablas.sql)
   una sola vez. El script crea `bd_sistema_musical` y carga datos de demostraciÃ³n.
2. Copia `src/cr/ac/ucenfotec/db.properties.example` como
   `src/cr/ac/ucenfotec/db.properties` y completa usuario y contraseÃ±a de MySQL.
   El archivo con credenciales personales estÃ¡ excluido de Git.

### Ejecutar aplicaciÃ³n

1. Abrir en VS Code la carpeta que contiene este `pom.xml`.
2. Esperar a que VS Code termine de importar el proyecto Maven.
3. Ejecutar desde una terminal situada en esa carpeta:

   ```bash
   mvn clean javafx:run
   ```

No agregues jars de JavaFX manualmente al classpath. El `pom.xml` administra una sola versiÃ³n de JavaFX.
Para iniciar la interfaz de lÃ­nea de comandos:

   ```bash
   mvn clean javafx:run -Djavafx.args="--cli"
   ```

## Base de datos existente

Las calificaciones decimales, el conteo de reproducciones y la restricciÃ³n de cÃ©dula Ãºnica
requieren las columnas/tablas/Ã­ndices nuevos.
Si `bd_sistema_musical` ya estaba creada, ejecuta una sola vez
[`migracion_calificaciones_reproducciones.sql`](./migracion_calificaciones_reproducciones.sql)
con un usuario que pueda modificar el esquema. En una instalaciÃ³n nueva no hace falta:
[`creacion_tablas.sql`](./creacion_tablas.sql) ya contiene esos cambios.
Si ya aplicaste la migraciÃ³n anterior que definÃ­a calificaciones enteras, ejecuta tambiÃ©n
[`migracion_calificacion_decimal.sql`](./migracion_calificacion_decimal.sql).
Si ya existÃ­a un Ã­ndice Ãºnico para `cedula`, omite la sentencia que lo agrega en la migraciÃ³n.

## Notas

- Las portadas y los MP3 se empaquetan como recursos Maven desde `src/recursos`.
- El catÃ¡logo permite seleccionar una canciÃ³n sin abrir la pantalla ampliada. Se puede reproducir con el botÃ³n o con doble clic.
- La barra inferior separa la informaciÃ³n/controles de la lÃ­nea de progreso para evitar que el slider se expanda por toda la ventana.
- Los usuarios pueden calificar canciones compradas de 0.0 a 5.0, con un decimal; se conserva una calificaciÃ³n por usuario y canciÃ³n.
- Las canciones no compradas se reproducen desde un punto aleatorio como muestra de hasta 30 segundos.
- Los Top 3 muestran canciones mejor calificadas, mÃ¡s compradas y mÃ¡s incluidas en listas.
- En el inicio de sesiÃ³n del usuario se muestran primero sus listas de reproducciÃ³n; el administrador puede consultar las de todos.
- El catÃ¡logo permite buscar por tÃ­tulo, artista, Ã¡lbum o gÃ©nero; la cola se consume antes de continuar el catÃ¡logo.
- Los usuarios buscan sus listas por nombre y el administrador puede consultar y reproducir listas de todos los usuarios.
- El registro ofrece territorios predefinidos y otorga un saldo inicial de $4.99.
- Las recargas de saldo son simuladas y se persisten en MySQL en montos de $5, $10 o $20.
- `target/`, los reportes `hs_err_pid*.log` y los archivos temporales de herramientas son artefactos generados; no deben incluirse en el ZIP de entrega.

