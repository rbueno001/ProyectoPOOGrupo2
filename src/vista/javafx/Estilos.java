package vista.javafx;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Modern Dark Theme stylesheet (Inspired by Spotify, YouTube Music, and modern mobile/desktop apps).
 * Clean, translucent cards, subtle gradients, polished sliders, and clear layout elements.
 */
public final class Estilos {

    private Estilos() { }

    static FlowPane filaBotones(double espacio, Button... botones) {
        for (Button boton : botones) {
            boton.setMinWidth(Region.USE_PREF_SIZE);
        }
        return new FlowPane(espacio, 8, botones);
    }

    public static void aplicar(Scene scene) {
        try {
            Path css = Files.createTempFile("modern_music_app", ".css");
            Files.writeString(css, CSS);
            css.toFile().deleteOnExit();
            scene.getStylesheets().add(css.toUri().toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final String CSS = """
        .root {
                 -fx-font-family: 'Inter', 'SF Pro Display', 'Segoe UI', sans-serif;
                 -fx-font-size: 14px;
                 -fx-base: #07070a;
                 -fx-control-inner-background: #121217;
                 -fx-text-inner-color: #ffffff;
                 -fx-background: #050507;
                 -fx-background-color: linear-gradient(to bottom, #050507, #090b10 35%, #030405);
             }

        .label {
            -fx-text-fill: #ffffff;
        }

        .raiz {
                -fx-background: #050507;
                -fx-background-color: linear-gradient(to bottom, #050507, #0b0d12 30%, #050608);
            }

        /* ---------- Typography ---------- */
        .titulo {
            -fx-font-size: 42px;
            -fx-font-weight: 800;
            -fx-text-fill: #ffffff;
        }

        .subtitulo {
            -fx-font-size: 14px;
            -fx-text-fill: #a0a0a6;
        }

        .titulo-seccion {
            -fx-font-size: 22px;
            -fx-font-weight: 700;
            -fx-text-fill: #ffffff;
        }

        .catalogo-titulo {
            -fx-font-size: 28px;
            -fx-font-weight: 800;
            -fx-text-fill: #ffffff;
        }

        .catalogo-subtitulo {
            -fx-font-size: 13px;
            -fx-text-fill: #a0a0a6;
            -fx-padding: 0 0 4px 0;
        }

        .catalogo-chip {
            -fx-background-color: rgba(255, 255, 255, 0.05);
            -fx-text-fill: #f0f0f2;
            -fx-border-color: rgba(255, 255, 255, 0.08);
            -fx-border-radius: 999px;
            -fx-background-radius: 999px;
            -fx-padding: 7px 14px;
            -fx-cursor: hand;
        }

        .catalogo-chip:hover {
            -fx-background-color: rgba(125, 211, 252, 0.18);
            -fx-border-color: rgba(125, 211, 252, 0.5);
            -fx-text-fill: #ffffff;
        }

        /* ---------- Buttons ---------- */
        .btn-neon, .button {
            -fx-background-color: #7dd3fc;
            -fx-text-fill: #04131d;
            -fx-font-weight: bold;
            -fx-background-radius: 20px;
            -fx-padding: 10px 24px;
            -fx-cursor: hand;
        }

        .btn-neon:hover, .button:hover {
            -fx-background-color: #9fe1ff;
        }

        .btn-secundario {
            -fx-background-color: rgba(255, 255, 255, 0.08);
            -fx-text-fill: #ffffff;
            -fx-border-color: rgba(255, 255, 255, 0.15);
            -fx-border-radius: 20px;
            -fx-background-radius: 20px;
            -fx-padding: 8px 20px;
            -fx-cursor: hand;
        }

        .btn-secundario:hover {
            -fx-background-color: rgba(255, 255, 255, 0.15);
        }

        .btn-player-icon,
        .btn-overlay-icon,
        .btn-overlay-play,
        .btn-play-circle {
            -fx-font-family: 'Segoe UI', sans-serif;
            -fx-font-size: 11px;
            -fx-font-weight: 800;
            -fx-text-fill: #ffffff;
            -fx-background-color: rgba(255, 255, 255, 0.04);
            -fx-background-radius: 999px;
            -fx-border-color: rgba(255, 255, 255, 0.12);
            -fx-border-radius: 999px;
            -fx-padding: 0 10 0 10;
            -fx-cursor: hand;
            -fx-alignment: center;
            -fx-content-display: CENTER;
            -fx-graphic-text-gap: 0;
            -fx-wrap-text: false;
            -fx-text-overrun: CLIP;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0.2, 0, 2);
        }

        .btn-player-icon .text,
        .btn-overlay-icon .text,
        .btn-overlay-play .text,
        .btn-play-circle .text {
            -fx-font-family: 'Segoe UI', sans-serif;
            -fx-font-size: 11px;
            -fx-font-weight: 800;
            -fx-fill: #ffffff;
        }

        .btn-player-icon:hover,
        .btn-overlay-icon:hover {
            -fx-background-color: rgba(255, 255, 255, 0.12);
        }

        .btn-play-circle,
        .btn-overlay-play {
            -fx-background-color: #7dd3fc;
            -fx-text-fill: #04131d;
            -fx-border-color: transparent;
            -fx-padding: 0 14 0 14;
            -fx-font-size: 11px;
        }

        .btn-play-circle .text,
        .btn-overlay-play .text {
            -fx-fill: #04131d;
        }

        .btn-overlay-play {
            -fx-pref-width: 58px;
            -fx-pref-height: 58px;
            -fx-background-radius: 50%;
            -fx-border-radius: 50%;
        }

        .btn-player-icon {
            -fx-pref-width: 38px;
            -fx-pref-height: 38px;
        }

        .btn-overlay-icon {
            -fx-pref-width: 42px;
            -fx-pref-height: 42px;
        }

        /* ---------- Text & Input Fields ---------- */
        .text-field, .password-field, .date-picker {
            -fx-background-color: #121217;
            -fx-text-fill: #ffffff;
            -fx-prompt-text-fill: #6e6e73;
            -fx-background-radius: 12px;
            -fx-border-color: rgba(255, 255, 255, 0.12);
            -fx-border-radius: 12px;
            -fx-padding: 10px 14px;
            -fx-effect: innershadow(gaussian, rgba(0,0,0,0.5), 6, 0.15, 0, 0);
        }

        .text-field:focused, .password-field:focused, .date-picker:focused {
            -fx-border-color: #7dd3fc;
            -fx-effect: dropshadow(gaussian, rgba(125,211,252,0.45), 8, 0.2, 0, 0);
        }

        /* ---------- Cards & Panels ---------- */
        .tarjeta, .panel-glass {
            -fx-background-color: rgba(18, 18, 23, 0.95);
            -fx-background-radius: 18px;
            -fx-border-color: rgba(255, 255, 255, 0.08);
            -fx-border-radius: 18px;
            -fx-padding: 20px;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 22, 0.25, 0, 8);
        }

        .perfil-tarjeta {
            -fx-background-color: rgba(255, 255, 255, 0.04);
            -fx-background-radius: 18px;
            -fx-border-color: rgba(255, 255, 255, 0.08);
            -fx-border-radius: 18px;
            -fx-border-width: 1px;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.22), 10, 0.18, 0, 3);
            -fx-transition: background-color 0.2s ease;
        }

        .perfil-tarjeta:hover {
            -fx-background-color: rgba(125, 211, 252, 0.12);
            -fx-border-color: rgba(125, 211, 252, 0.52);
        }

        .album-art-card {
            -fx-background-color: linear-gradient(to bottom, #1f1f23, #121215);
            -fx-background-radius: 28px;
            -fx-border-color: rgba(255, 255, 255, 0.06);
            -fx-border-radius: 28px;
            -fx-border-width: 1px;
            -fx-padding: 0;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 18, 0.25, 0, 10);
        }

        /* ---------- List Views ---------- */
        .list-view {
            -fx-background-color: transparent;
            -fx-border-color: transparent;
        }

        .catalogo-lista {
            -fx-background-color: rgba(18, 18, 23, 0.65);
            -fx-background-radius: 16px;
            -fx-border-color: rgba(255, 255, 255, 0.06);
            -fx-border-radius: 16px;
        }

        .list-cell {
            -fx-background-color: transparent;
            -fx-text-fill: #e1e1e6;
            -fx-padding: 10px 14px;
            -fx-background-radius: 8px;
        }

        .list-cell:filled:hover {
            -fx-background-color: rgba(255, 255, 255, 0.08);
        }

        .list-cell:filled:selected {
            -fx-background-color: rgba(125, 211, 252, 0.2);
            -fx-text-fill: #7dd3fc;
            -fx-font-weight: bold;
        }

        /* ---------- Player Bar ---------- */
        .reproductor-bar {
            -fx-background-color: rgba(18, 18, 21, 0.96);
            -fx-border-color: rgba(255, 255, 255, 0.08);
            -fx-border-width: 1px;
            -fx-border-radius: 18px;
            -fx-background-radius: 18px;
            -fx-padding: 12px 18px;
            -fx-max-width: 760px;
            -fx-pref-width: 760px;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 18, 0.22, 0, 4);
        }

        .tiempo-label {
            -fx-text-fill: #f4f7fb;
            -fx-font-size: 15px;
            -fx-font-weight: 700;
        }

        .slider .track {
            -fx-background-color: rgba(255, 255, 255, 0.2);
            -fx-pref-height: 6px;
            -fx-background-radius: 3px;
        }

        .slider .range {
            -fx-background-color: #7dd3fc;
            -fx-background-radius: 3px;
        }

        .slider .thumb {
            -fx-background-color: #ffffff;
            -fx-pref-width: 12px;
            -fx-pref-height: 12px;
            -fx-background-radius: 6px;
        }

        /* ---------- ScrollPane / ScrollBar ---------- */
        .scroll-pane {
            -fx-background-color: transparent;
            -fx-background-insets: 0;
            -fx-padding: 0;
        }

        .scroll-pane > .viewport {
            -fx-background-color: transparent;
        }

        .scroll-bar:vertical, .scroll-bar:horizontal {
            -fx-background-color: transparent;
        }

        .scroll-bar .thumb {
            -fx-background-color: rgba(255, 255, 255, 0.2);
            -fx-background-radius: 4px;
        }

        .scroll-bar .thumb:hover {
            -fx-background-color: rgba(255, 255, 255, 0.4);
        }

        /* ---------- Dialogo de verificacion ---------- */
        .dialogo-identidad {
            -fx-background-color: #111116;
            -fx-background-radius: 20px;
            -fx-border-color: rgba(125, 211, 252, 0.22);
            -fx-border-radius: 20px;
            -fx-border-width: 1px;
            -fx-padding: 22px;
        }

        .dialogo-identidad > .content {
            -fx-padding: 0;
            -fx-background-color: transparent;
        }

        .dialogo-identidad > .button-bar {
            -fx-background-color: transparent;
            -fx-padding: 18px 0 0 0;
        }

        .dialogo-identidad .button {
            -fx-background-radius: 12px;
            -fx-border-radius: 12px;
            -fx-padding: 9px 22px;
        }

        .dialogo-identidad .button:default {
            -fx-background-color: #7dd3fc;
            -fx-text-fill: #04131d;
        }

        .dialogo-contenido {
            -fx-background-color: transparent;
            -fx-spacing: 10px;
            -fx-padding: 4px 2px;
        }

        .dialogo-icono {
            -fx-text-fill: #7dd3fc;
            -fx-font-size: 30px;
            -fx-font-weight: bold;
        }

        .dialogo-titulo {
            -fx-text-fill: #ffffff;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
        }

        .dialogo-subtitulo {
            -fx-text-fill: #a0a0a6;
            -fx-font-size: 13px;
            -fx-padding: 0 0 10px 0;
        }

        .dialogo-etiqueta {
            -fx-text-fill: #d8d8df;
            -fx-font-size: 11px;
            -fx-font-weight: bold;
        }

        /* El progreso queda limitado al ancho de la tarjeta, no de la ventana. */
        .slider-progreso-player {
            -fx-pref-width: 440px;
            -fx-max-width: 440px;
            -fx-min-width: 260px;
        }
    """;
}
