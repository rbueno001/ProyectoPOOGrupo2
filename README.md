# Proyecto POO – Grupo 2 (OOPmusic)

## Estructura del proyecto

```text
src/
├── app/
│   └── Main.java                 Punto de entrada y datos iniciales
├── modelo/                       Entidades del sistema
├── servicio/
│   └── SistemaMusical.java       Reglas de negocio y autenticación
├── recursos/
│   ├── albumes/                  Portadas de álbumes
│   └── audio/                    Archivos MP3
└── vista/javafx/
    ├── AppFX.java                Inicio y coordinación de la aplicación
    ├── CatalogoView.java         Pantalla del catálogo
    ├── PantallaReproduccion.java Pantalla de reproducción ampliada
    ├── CaratulasAlbum.java       Carga y representación de portadas
    ├── ReproductorAudio.java     Integración con JavaFX MediaPlayer
    └── Estilos.java              Estilos visuales
```

## Ejecutar

Requisitos: JDK 21 y Maven. JavaFX 21 se descarga automáticamente mediante Maven.

1. Abrir en VS Code la carpeta que contiene este `pom.xml`.
2. Esperar a que VS Code termine de importar el proyecto Maven.
3. Ejecutar desde una terminal situada en esa carpeta:

   ```bash
   mvn clean javafx:run
   ```

No agregues jars de JavaFX manualmente al classpath. El `pom.xml` administra una sola versión de JavaFX.

## Notas

- Las portadas y los MP3 se empaquetan como recursos Maven desde `src/recursos`.
- El catálogo permite seleccionar una canción sin abrir la pantalla ampliada. Se puede reproducir con el botón o con doble clic.
- La barra inferior separa la información/controles de la línea de progreso para evitar que el slider se expanda por toda la ventana.
- `target/`, los reportes `hs_err_pid*.log` y los archivos temporales de herramientas son artefactos generados; no deben incluirse en el ZIP de entrega.
