
import java.awt.AWTEvent;
import java.awt.Cursor;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;

public class Main {
    // === Application Window and State ===
    private static JFrame window;
    private static Rectangle windowedBounds;
    private static boolean fullScreen;
    private static volatile Clip backgroundMusicClip;
    private static long backgroundMusicGeneration;
    private static final LevelManager startupProgress = new LevelManager();

    // === Application Startup ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            window = new JFrame("PaintHeist");
            SoundEffects.addStateListener(Main::applyBackgroundMusicVolume);
            SoundEffects.addStateListener(startupProgress::saveSettings);
            startBackgroundMusic("menu.wav");

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setResizable(true);
            applyCustomCursor(window);
            boolean showTutorial = startupProgress.shouldShowTutorial();
            boolean showStoryboard = startupProgress.shouldShowStoryboard();

            StudioSplashPanel splashScreen = new StudioSplashPanel(() -> {
                Runnable startLoading = () -> {
                    LoadingPanel loadingScreen = new LoadingPanel(assets -> {
                        try {
                            Runnable openGamePanel = () -> {
                                startBackgroundMusic("bgm.wav");
                                GamePanel gamePanel = new GamePanel(assets);
                                gamePanel.setCursor(window.getCursor());
                                if (showTutorial) gamePanel.startTutorialReplay();
                                window.setContentPane(gamePanel);
                                window.revalidate();
                                window.repaint();
                                window.requestFocus();
                            };
                            openGamePanel.run();
                        } catch (RuntimeException exception) {
                            showStartupError(exception);
                        }
                    });
                    window.setContentPane(loadingScreen);
                    window.revalidate();
                    window.repaint();

                    SwingWorker<GamePanel.Assets, Void> assetLoader =
                        new SwingWorker<GamePanel.Assets, Void>() {
                            @Override
                            protected GamePanel.Assets doInBackground() {
                                return GamePanel.loadAssets();
                            }

                            @Override
                            protected void done() {
                                try {
                                    loadingScreen.setAssets(get());
                                } catch (InterruptedException exception) {
                                    Thread.currentThread().interrupt();
                                    showStartupError(exception);
                                } catch (ExecutionException exception) {
                                    showStartupError(exception.getCause());
                                }
                            }
                        };
                    assetLoader.execute();
                };

                if (showStoryboard) {
                    try {
                        StoryboardPanel storyboard = new StoryboardPanel(() -> {
                            startupProgress.markStoryboardSeen();
                            startLoading.run();
                        });
                        storyboard.setCursor(window.getCursor());
                        window.setContentPane(storyboard);
                        window.revalidate();
                        window.repaint();
                        storyboard.requestFocusInWindow();
                    } catch (RuntimeException exception) {
                        showStartupError(exception);
                    }
                } else {
                    startLoading.run();
                }
            });

            window.setContentPane(splashScreen);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    private static void showStartupError(Throwable error) {
        error.printStackTrace();
        StringBuilder details = new StringBuilder(error.toString());
        Throwable cause = error.getCause();
        while (cause != null) {
            details.append("\nCaused by: ").append(cause);
            for (Throwable suppressed : cause.getSuppressed()) {
                details.append("\nSuppressed: ").append(suppressed);
            }
            cause = cause.getCause();
        }
        JOptionPane.showMessageDialog(window,
            "The game could not finish loading:\n" + details,
            "PaintHeist startup error", JOptionPane.ERROR_MESSAGE);
    }

    // === Full-Screen Control ===
    static boolean isFullScreen() {
        return fullScreen;
    }

    static void toggleFullScreen() {
        if (window == null) return;

        if (fullScreen) {
            window.dispose();
            window.setUndecorated(false);
            window.setResizable(true);
            window.setBounds(windowedBounds);
            window.setVisible(true);
            fullScreen = false;
        } else {
            windowedBounds = window.getBounds();
            Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
            window.dispose();
            window.setUndecorated(true);
            window.setResizable(false);
            window.setBounds(screenBounds);
            window.setVisible(true);
            fullScreen = true;
        }

        window.revalidate();
        window.repaint();
        window.requestFocus();
    }

    // === Background Music ===
    private static void startBackgroundMusic(String fileName) {
        stopBackgroundMusic();
        final long generation;
        synchronized (Main.class) {
            generation = backgroundMusicGeneration;
        }
        new Thread(() -> {
            File bgmFile = SoundEffects.findAudioFile(fileName);
            if (bgmFile == null) return;
            try (AudioInputStream stream = javax.sound.sampled.AudioSystem.getAudioInputStream(bgmFile)) {
                Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(stream);
                synchronized (Main.class) {
                    if (generation != backgroundMusicGeneration) {
                        clip.close();
                        return;
                    }
                    backgroundMusicClip = clip;
                    applyBackgroundMusicVolume();
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                }
            } catch (Exception exception) {
                System.err.println("Unable to play background music: " + fileName);
                exception.printStackTrace();
            }
        }, "BGM-Thread").start();
    }

    private static void applyBackgroundMusicVolume() {
        Clip clip = backgroundMusicClip;
        if (clip == null) return;
        try {
            javax.sound.sampled.FloatControl gain =
                (javax.sound.sampled.FloatControl) clip.getControl(
                    javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
            float effectiveVolume = SoundEffects.isMuted() ? 0.0f : SoundEffects.getVolume();
            float decibels = effectiveVolume <= 0.0f
                ? gain.getMinimum()
                : (float) (20.0 * Math.log10(effectiveVolume));
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
        } catch (IllegalArgumentException | IllegalStateException ignored) {
        }
    }

    private static void stopBackgroundMusic() {
        synchronized (Main.class) {
            backgroundMusicGeneration++;
            if (backgroundMusicClip != null) {
                backgroundMusicClip.stop();
                backgroundMusicClip.close();
                backgroundMusicClip = null;
            }
        }
    }

    // === Custom Cursor ===
    private static void applyCustomCursor(JFrame frame) {
        Cursor brushCursor = loadCursor("brush_painted.png", new Point(6, 6), "PaintBrushCursor");
        if (brushCursor == null) {
            brushCursor = loadCursor("brush.png", new Point(6, 6), "PaintBrushCursor");
        }
        if (brushCursor == null) return;

        frame.setCursor(brushCursor);
        frame.getContentPane().setCursor(brushCursor);
        Cursor splatterCursor = loadCursor("splatter.png", new Point(16, 16), "PaintSplatterCursor");
        if (splatterCursor == null) return;

        Cursor defaultCursor = brushCursor;
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (!(event instanceof MouseEvent mouseEvent)) return;
            if (mouseEvent.getID() == MouseEvent.MOUSE_PRESSED) {
                frame.setCursor(splatterCursor);
                frame.getContentPane().setCursor(splatterCursor);
            } else if (mouseEvent.getID() == MouseEvent.MOUSE_RELEASED
                || mouseEvent.getID() == MouseEvent.MOUSE_MOVED
                || mouseEvent.getID() == MouseEvent.MOUSE_ENTERED) {
                if (frame.getCursor() != defaultCursor) frame.setCursor(defaultCursor);
                if (frame.getContentPane().getCursor() != defaultCursor) frame.getContentPane().setCursor(defaultCursor);
            }
        }, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    private static Cursor loadCursor(String fileName, Point hotSpot, String name) {
        String[] candidates = {
            "assets/cursor/" + fileName,
            "../assets/cursor/" + fileName
        };
        for (String path : candidates) {
            File file = new File(path);
            if (!file.exists()) continue;
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) continue;
                int hx = Math.min(hotSpot.x, Math.max(0, image.getWidth() - 1));
                int hy = Math.min(hotSpot.y, Math.max(0, image.getHeight() - 1));
                return Toolkit.getDefaultToolkit().createCustomCursor(image, new Point(hx, hy), name);
            } catch (IOException | IndexOutOfBoundsException | HeadlessException ignored) {
            }
        }
        return null;
    }
}
