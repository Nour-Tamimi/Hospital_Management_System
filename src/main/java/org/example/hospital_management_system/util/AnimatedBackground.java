package org.example.hospital_management_system.util;

import javafx.animation.AnimationTimer;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.Random;

/**
 * ITTT animated background.
 *
 * Adds a canvas BEHIND everything inside a screen's root pane. The canvas is
 * unmanaged and mouse-transparent, so layout, clicks, controllers and FXML
 * are not affected in any way.
 *
 *  - Login screen  (root has style class "login-root")  -> dark, glowing theme
 *    with a moving heartbeat line.
 *  - Every other screen                                  -> light, soft theme.
 *
 * Usage: AnimatedBackground.install(root);
 */
public final class AnimatedBackground {

    private static final String INSTALLED_KEY = "ittt.animated.background";

    private AnimatedBackground() { }

    // ------------------------------------------------------------------
    // Public entry point
    // ------------------------------------------------------------------
    public static void install(Parent root) {
        if (!(root instanceof Pane pane)) {
            return;                                   // nothing to do
        }
        if (pane.getProperties().containsKey(INSTALLED_KEY)) {
            return;                                   // already installed
        }
        pane.getProperties().put(INSTALLED_KEY, Boolean.TRUE);

        boolean dark = pane.getStyleClass().contains("login-root");

        Canvas canvas = new Canvas();
        canvas.setManaged(false);                     // ignored by layout
        canvas.setMouseTransparent(true);             // never steals clicks
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());
        pane.getChildren().add(0, canvas);            // bottom of the stack

        Painter painter = new Painter(canvas, dark);

        AnimationTimer timer = new AnimationTimer() {
            private long start = -1;

            @Override
            public void handle(long now) {
                if (start < 0) {
                    start = now;
                }
                painter.draw((now - start) / 1_000_000_000.0);
            }
        };

        // run only while this screen is actually shown
        pane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                timer.start();
            } else {
                timer.stop();
            }
        });
        if (pane.getScene() != null) {
            timer.start();
        }
    }

    // ------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------
    private static final class Painter {

        private final Canvas canvas;
        private final GraphicsContext gc;
        private final boolean dark;
        private final Blob[] blobs;
        private final Plus[] pluses;

        Painter(Canvas canvas, boolean dark) {
            this.canvas = canvas;
            this.gc = canvas.getGraphicsContext2D();
            this.dark = dark;
            this.blobs = dark ? darkBlobs() : lightBlobs();
            this.pluses = makePluses(dark ? 18 : 14, dark);
        }

        void draw(double t) {
            double w = canvas.getWidth();
            double h = canvas.getHeight();
            if (w < 2 || h < 2) {
                return;
            }

            drawBase(w, h, t);
            drawBlobs(w, h, t);
            drawPluses(w, h, t);
            if (dark) {
                drawHeartbeat(w, h, t);
            }
        }

        // ---- base colour (slowly shifting gradient) -------------------
        private void drawBase(double w, double h, double t) {
            double shift = Math.sin(t * 0.10) * 0.18;
            LinearGradient base;
            if (dark) {
                base = new LinearGradient(
                        w * shift, 0, w * (1 + shift), h, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#011f4b")),
                        new Stop(0.55, Color.web("#03396c")),
                        new Stop(1.0, Color.web("#005b96")));
            } else {
                base = new LinearGradient(
                        0, h * shift, w, h * (1 - shift), false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#f8fbff")),
                        new Stop(0.6, Color.web("#e9f2f9")),
                        new Stop(1.0, Color.web("#d9e8f3")));
            }
            gc.setFill(base);
            gc.fillRect(0, 0, w, h);
        }

        // ---- big soft glowing circles drifting around -----------------
        private void drawBlobs(double w, double h, double t) {
            double m = Math.max(w, h);
            for (Blob b : blobs) {
                double x = w * (b.cx + b.ax * Math.sin(t * b.sx + b.px));
                double y = h * (b.cy + b.ay * Math.cos(t * b.sy + b.py));
                double r = m * b.radius * (1.0 + 0.09 * Math.sin(t * 0.45 + b.px));

                RadialGradient g = new RadialGradient(
                        0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, b.inner),
                        new Stop(1.0, b.outer));
                gc.setFill(g);
                gc.fillOval(x - r, y - r, r * 2, r * 2);
            }
        }

        // ---- small medical crosses floating upwards -------------------
        private void drawPluses(double w, double h, double t) {
            for (Plus p : pluses) {
                double travel = h + p.size * 4;
                double y = h + p.size * 2 - ((t * p.speed + p.offset * travel) % travel);
                double x = w * p.x + Math.sin(t * p.swaySpeed + p.phase) * p.sway;

                gc.save();
                gc.translate(x, y);
                gc.rotate(Math.toDegrees(t * p.spin + p.phase));
                gc.setFill(p.color);
                double s = p.size;
                double a = s / 3.0;
                gc.fillRoundRect(-s / 2, -a / 2, s, a, a / 2, a / 2);
                gc.fillRoundRect(-a / 2, -s / 2, a, s, a / 2, a / 2);
                gc.restore();
            }
        }

        // ---- scrolling ECG / heartbeat line (login only) --------------
        private void drawHeartbeat(double w, double h, double t) {
            double baseline = h * 0.84;
            double amp = Math.max(40, h * 0.085);
            double period = 480;
            double offset = t * 85;

            LinearGradient fade = new LinearGradient(
                    0, 0, w, 0, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#4fd1c5", 0.0)),
                    new Stop(0.25, Color.web("#4fd1c5", 0.70)),
                    new Stop(0.75, Color.web("#b3cde0", 0.70)),
                    new Stop(1.0, Color.web("#b3cde0", 0.0)));

            gc.setLineCap(StrokeLineCap.ROUND);
            gc.setLineJoin(StrokeLineJoin.ROUND);
            gc.setStroke(fade);

            for (int pass = 0; pass < 2; pass++) {
                gc.setGlobalAlpha(pass == 0 ? 0.20 : 0.95);
                gc.setLineWidth(pass == 0 ? 7 : 2.2);
                gc.beginPath();
                for (double x = 0; x <= w + 4; x += 4) {
                    double p = (((x - offset) % period) + period) % period / period;
                    double y = baseline - ecg(p) * amp;
                    if (x == 0) {
                        gc.moveTo(x, y);
                    } else {
                        gc.lineTo(x, y);
                    }
                }
                gc.stroke();
            }
            gc.setGlobalAlpha(1.0);
        }

        /** One heartbeat (P, Q, R, S, T waves). p is 0..1, result about -0.4..1. */
        private static double ecg(double p) {
            if (p >= 0.10 && p < 0.18) return 0.16 * Math.sin(Math.PI * (p - 0.10) / 0.08);
            if (p >= 0.26 && p < 0.29) return -0.22 * Math.sin(Math.PI * (p - 0.26) / 0.03);
            if (p >= 0.29 && p < 0.34) return 1.00 * Math.sin(Math.PI * (p - 0.29) / 0.05);
            if (p >= 0.34 && p < 0.38) return -0.38 * Math.sin(Math.PI * (p - 0.34) / 0.04);
            if (p >= 0.48 && p < 0.62) return 0.28 * Math.sin(Math.PI * (p - 0.48) / 0.14);
            return 0;
        }
    }

    // ------------------------------------------------------------------
    // Data holders
    // ------------------------------------------------------------------
    private static final class Blob {
        final double cx, cy, ax, ay, sx, sy, px, py, radius;
        final Color inner, outer;

        Blob(String hex, double alpha, double radius,
             double cx, double cy, double ax, double ay,
             double sx, double sy, double px, double py) {
            Color c = Color.web(hex);
            this.inner = new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
            this.outer = new Color(c.getRed(), c.getGreen(), c.getBlue(), 0.0);
            this.radius = radius;
            this.cx = cx; this.cy = cy;
            this.ax = ax; this.ay = ay;
            this.sx = sx; this.sy = sy;
            this.px = px; this.py = py;
        }
    }

    private static final class Plus {
        double x, size, speed, offset, sway, swaySpeed, phase, spin;
        Color color;
    }

    // colour, alpha, radius, cx, cy, ampX, ampY, speedX, speedY, phaseX, phaseY
    private static Blob[] darkBlobs() {
        return new Blob[] {
                new Blob("#03396c", 0.90, 0.62, 0.70, 0.65, 0.15, 0.12, 0.12, 0.14, 3.0, 4.0),
                new Blob("#005b96", 0.80, 0.55, 0.20, 0.25, 0.12, 0.15, 0.23, 0.19, 0.0, 1.0),
                new Blob("#6497b1", 0.40, 0.45, 0.82, 0.28, 0.10, 0.18, 0.17, 0.27, 2.0, 0.5),
                new Blob("#4fd1c5", 0.20, 0.30, 0.15, 0.80, 0.10, 0.10, 0.30, 0.22, 1.0, 3.0),
                new Blob("#b3cde0", 0.22, 0.36, 0.55, 0.88, 0.20, 0.08, 0.21, 0.15, 4.0, 2.0)
        };
    }

    private static Blob[] lightBlobs() {
        return new Blob[] {
                new Blob("#b3cde0", 0.95, 0.50, 0.15, 0.20, 0.12, 0.15, 0.20, 0.17, 0.0, 1.0),
                new Blob("#6497b1", 0.32, 0.42, 0.85, 0.25, 0.10, 0.18, 0.16, 0.25, 2.0, 0.5),
                new Blob("#005b96", 0.16, 0.46, 0.62, 0.88, 0.16, 0.10, 0.14, 0.19, 3.0, 4.0),
                new Blob("#4fd1c5", 0.22, 0.30, 0.30, 0.78, 0.12, 0.10, 0.27, 0.21, 1.0, 3.0),
                new Blob("#ffffff", 0.80, 0.36, 0.55, 0.45, 0.20, 0.15, 0.18, 0.13, 4.0, 2.0)
        };
    }

    private static Plus[] makePluses(int count, boolean dark) {
        Random rnd = new Random(7);                   // fixed seed = stable look
        Plus[] list = new Plus[count];
        for (int i = 0; i < count; i++) {
            Plus p = new Plus();
            p.x = rnd.nextDouble();
            p.size = 9 + rnd.nextDouble() * 16;
            p.speed = 12 + rnd.nextDouble() * 20;
            p.offset = rnd.nextDouble();
            p.sway = 8 + rnd.nextDouble() * 22;
            p.swaySpeed = 0.3 + rnd.nextDouble() * 0.5;
            p.phase = rnd.nextDouble() * Math.PI * 2;
            p.spin = (rnd.nextDouble() - 0.5) * 0.5;
            double alpha = 0.07 + rnd.nextDouble() * 0.12;
            p.color = dark
                    ? Color.web(i % 3 == 0 ? "#4fd1c5" : "#b3cde0", alpha)
                    : Color.web(i % 3 == 0 ? "#005b96" : "#6497b1", alpha + 0.04);
            list[i] = p;
        }
        return list;
    }
}