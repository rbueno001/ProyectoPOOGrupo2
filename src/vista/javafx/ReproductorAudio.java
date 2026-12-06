package vista.javafx;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.net.URI;
import java.nio.file.Paths;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Reproductor de audio real basado en JavaFX MediaPlayer.
 * Se reproduce el MP3 real del proyecto sin usar melodías sintéticas.
 */
public class ReproductorAudio {
    private static MediaPlayer mediaPlayer;
    private static volatile boolean reproduciendo = false;
    private static float volumen = 0.8f;
    private static volatile boolean finalizada = false;
    private static volatile String ultimoError = null;
    private static volatile int limiteReproduccionSegundos;
    private static volatile double inicioSegmentoSegundos;
    private static volatile double finSegmentoSegundos;
    private static volatile double duracionSegmentoSegundos;

    public static synchronized void reproducirAudio(String rutaAudio) {
        reproducirAudio(rutaAudio, 0);
    }

    public static synchronized void reproducirAudio(String rutaAudio, int limiteSegundos) {
        ultimoError = null;
        finalizada = false;
        limiteReproduccionSegundos = Math.max(0, limiteSegundos);
        inicioSegmentoSegundos = 0;
        finSegmentoSegundos = 0;
        duracionSegmentoSegundos = 0;
        if (rutaAudio == null || rutaAudio.trim().isEmpty()) {
            ultimoError = "Esta canción no tiene un archivo de audio asociado.";
            detener();
            return;
        }

        URI uri = resolverUri(rutaAudio);
        if (uri == null) {
            ultimoError = "No se encontró el archivo de audio: " + rutaAudio;
            detener();
            return;
        }

        try {
            detener();
            Media media = new Media(uri.toString());
            MediaPlayer nuevoReproductor = new MediaPlayer(media);
            mediaPlayer = nuevoReproductor;
            nuevoReproductor.setVolume(volumen);
            nuevoReproductor.setOnReady(() -> {
                if (mediaPlayer == nuevoReproductor) {
                    Duration duracionMedia = nuevoReproductor.getTotalDuration();
                    double duracion = duracionMedia == null || duracionMedia.isUnknown()
                            ? limiteReproduccionSegundos : duracionMedia.toSeconds();
                    if (limiteReproduccionSegundos > 0 && duracion > limiteReproduccionSegundos) {
                        double inicioMaximo = duracion - limiteReproduccionSegundos;
                        inicioSegmentoSegundos = inicioMaximo == 0 ? 0
                                : ThreadLocalRandom.current().nextDouble(inicioMaximo);
                    }
                    finSegmentoSegundos = limiteReproduccionSegundos > 0
                            ? Math.min(duracion, inicioSegmentoSegundos + limiteReproduccionSegundos)
                            : duracion;
                    duracionSegmentoSegundos = Math.max(0,
                            finSegmentoSegundos - inicioSegmentoSegundos);
                    nuevoReproductor.setStopTime(Duration.seconds(finSegmentoSegundos));
                    if (inicioSegmentoSegundos > 0) {
                        nuevoReproductor.seek(Duration.seconds(inicioSegmentoSegundos));
                    }
                    nuevoReproductor.play();
                    reproduciendo = true;
                }
            });
            nuevoReproductor.setOnPlaying(() -> {
                if (mediaPlayer == nuevoReproductor) reproduciendo = true;
            });
            nuevoReproductor.setOnPaused(() -> {
                if (mediaPlayer == nuevoReproductor) reproduciendo = false;
            });
            nuevoReproductor.setOnStopped(() -> {
                if (mediaPlayer == nuevoReproductor) reproduciendo = false;
            });
            nuevoReproductor.setOnEndOfMedia(() -> {
                if (mediaPlayer == nuevoReproductor) {
                    reproduciendo = false;
                    finalizada = true;
                    nuevoReproductor.stop();
                }
            });
            nuevoReproductor.setOnError(() -> {
                if (mediaPlayer == nuevoReproductor) {
                    reproduciendo = false;
                    ultimoError = nuevoReproductor.getError() == null
                            ? "No se pudo reproducir el archivo de audio."
                            : nuevoReproductor.getError().getMessage();
                }
            });
        } catch (Exception e) {
            ultimoError = "No se pudo abrir el audio: " + e.getMessage();
            reproduciendo = false;
            if (mediaPlayer != null) {
                mediaPlayer.dispose();
                mediaPlayer = null;
            }
        }
    }

    public static synchronized void reanudar() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            reproduciendo = true;
        }
    }

    public static synchronized void pausar() {
        reproduciendo = false;
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public static synchronized void detener() {
        reproduciendo = false;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    public static boolean isFinalizada() {
        return finalizada;
    }

    public static String getUltimoError() {
        return ultimoError;
    }

    public static void limpiarError() {
        ultimoError = null;
    }

    public static boolean isReproduciendo() {
        return mediaPlayer != null && reproduciendo;
    }

    public static double getTiempoActualSegundos() {
        if (mediaPlayer == null) {
            return 0;
        }
        return Math.max(0, Math.min(duracionSegmentoSegundos,
                mediaPlayer.getCurrentTime().toSeconds() - inicioSegmentoSegundos));
    }

    public static double getDuracionSegundos() {
        if (mediaPlayer == null) {
            return 0;
        }
        Duration total = mediaPlayer.getTotalDuration();
        if (total == null || total.isUnknown()) {
            return limiteReproduccionSegundos > 0 ? limiteReproduccionSegundos : 0;
        }
        return duracionSegmentoSegundos > 0 ? duracionSegmentoSegundos : total.toSeconds();
    }

    public static void seekToPercent(double porcentaje) {
        if (mediaPlayer == null) {
            return;
        }
        Duration total = mediaPlayer.getTotalDuration();
        if (total == null || total.isUnknown() || total.toMillis() <= 0) {
            return;
        }
        double pct = Math.max(0, Math.min(100, porcentaje)) / 100.0;
        double objetivo = inicioSegmentoSegundos
                + Duration.seconds(duracionSegmentoSegundos).toMillis() * pct / 1000.0;
        mediaPlayer.seek(Duration.seconds(Math.min(finSegmentoSegundos, objetivo)));
    }

    private static URI resolverUri(String rutaAudio) {
        String raw = rutaAudio.trim();
        File archivoRaw = new File(raw);
        String nombreArchivo = archivoRaw.getName();
        java.net.URL recurso = ReproductorAudio.class.getResource("/recursos/audio/" + nombreArchivo);
        if (recurso != null) {
            try { return recurso.toURI(); }
            catch (Exception ignored) { /* continuar con rutas locales */ }
        }

        String[] candidatos = {
                raw,
                archivoRaw.isAbsolute() ? raw : Paths.get(System.getProperty("user.dir"), raw).toString(),
                Paths.get(System.getProperty("user.dir"), "src", "recursos", "audio", new File(raw).getName()).toString(),
                Paths.get(System.getProperty("user.dir"), "ProyectoPOOGrupo2", "src", "recursos", "audio", new File(raw).getName()).toString(),
                Paths.get(System.getProperty("user.dir"), "src", raw).toString(),
                Paths.get(System.getProperty("user.dir"), "src", "app", raw).toString(),
                Paths.get(System.getProperty("user.dir"), "ProyectoPOOGrupo2", "src", raw).toString()
        };

        for (String candidato : candidatos) {
            File archivo = new File(candidato);
            if (archivo.exists() && archivo.isFile()) {
                return archivo.toURI();
            }
        }

        return null;
    }

    public static void setVolumen(float v) {
        volumen = Math.max(0.0f, Math.min(1.0f, v));
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volumen);
        }
    }
}
