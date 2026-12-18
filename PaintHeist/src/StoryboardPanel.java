import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class StoryboardPanel extends JPanel {
    // OOP CONCEPT: INHERITANCE
    // StoryboardPanel extends JPanel to display scenes inside the Swing window.
    // === Storyboard Data ===
    private static final Color BG_TOP = new Color(16, 18, 28);
    private static final Color BG_BOTTOM = new Color(28, 22, 34);
    private static final Color GOLD = new Color(235, 198, 108);
    private static final Color CREAM = new Color(242, 236, 220);
    private static final Color BOX_BG = new Color(14, 16, 24, 220);

    private static final class StoryBeat {
        final String sceneTitle;
        final String speaker;
        final String text;
        final String audioFile;
        final String imageFile;
        final int fallbackDurationMs;
        final boolean isTitleReveal;

        StoryBeat(String sceneTitle, String speaker, String text, String audioFile, String imageFile, int fallbackDurationMs, boolean isTitleReveal) {
            this.sceneTitle = sceneTitle;
            this.speaker = speaker;
            this.text = text;
            this.audioFile = audioFile;
            this.imageFile = imageFile;
            this.fallbackDurationMs = fallbackDurationMs;
            this.isTitleReveal = isTitleReveal;
        }
    }

    // DSA CONCEPT: ARRAYLIST
    // Story beats are stored in an ordered list for playback from first to last.
    private final List<StoryBeat> beats = new ArrayList<>();
    // DSA CONCEPT: HASHMAP
    // Scene images are looked up by their file-name key.
    private final Map<String, BufferedImage> sceneImages = new HashMap<>();
    private final Runnable onComplete;
    private int currentBeatIndex = -1;
    private Clip activeClip;
    private Timer advanceTimer;
    private Timer animTimer;
    private float fadeAlpha = 0f;
    private boolean finished = false;

    // === Constructor and Story Sequence ===
    public StoryboardPanel(Runnable onComplete) {
        this.onComplete = onComplete;
        setBackground(BG_TOP);
        setPreferredSize(new Dimension(960, 600));
        setDoubleBuffered(true);
        setFocusable(true);
        buildScript();

        animTimer = new Timer(16, e -> {
            if (fadeAlpha < 1f) {
                fadeAlpha = Math.min(1f, fadeAlpha + 0.06f);
                repaint();
            }
        });
        animTimer.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getX() > getWidth() - 130 && e.getY() < 60) {
                    finishStoryboard();
                } else {
                    nextBeat();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    finishStoryboard();
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    nextBeat();
                }
            }
        });

        SwingUtilities.invokeLater(this::nextBeat);
    }

    private void buildScript() {
        beats.add(new StoryBeat("Scene 1: A Masterpiece of Their Own", "Narrator",
            "Once upon a time, an aspiring artist dreamed of becoming one of the greatest painters in the world.",
            "narrator_1.wav", "scene1.png", 4500, false));
        beats.add(new StoryBeat("Scene 1: A Masterpiece of Their Own", "Painter",
            "\"Finally! A masterpiece! I'm sure the professors will love this!\"",
            "painter_1.wav", "scene1.png", 4000, false));

        beats.add(new StoryBeat("Scene 2: Rejection 1.0", "Painter",
            "\"What...? Rejected...?\"",
            "painter_2.wav", "scene2.png", 2500, false));

        beats.add(new StoryBeat("Scene 3: Rejection 1.1", "Professor 1",
            "\"This is what you consider art? Absolutely unacceptable!\"",
            "prof1_reject.wav", "scene3.png", 4000, false));
        beats.add(new StoryBeat("Scene 3: Rejection 1.1", "Professor 2",
            "\"You clearly don't belong here. Pack your things and leave!\"",
            "prof2_reject.wav", "scene3.png", 4000, false));

        beats.add(new StoryBeat("Scene 4: The Walk Home", "Narrator",
            "Despite their hard work and passion, the painter was once again rejected and kicked out of art school.",
            "narrator_2.wav", "scene4.png", 4500, false));
        beats.add(new StoryBeat("Scene 4: The Walk Home", "Painter",
            "\"But... I worked so hard on it...\"",
            "painter_3.wav", "scene4.png", 3500, false));

        beats.add(new StoryBeat("Scene 5: The Unfair Recognition", "Narrator",
            "While walking home, the painter noticed a television displaying familiar faces—the very professors who had rejected them.",
            "narrator_3.wav", "scene5_tv.png", 4500, false));
        beats.add(new StoryBeat("Scene 5: The Unfair Recognition", "Professor 1 (on TV)",
            "\"Absolutely magnificent! Such a remarkable work of art!\"",
            "prof1_tv.wav", "scene5_tv.png", 4000, false));
        beats.add(new StoryBeat("Scene 5: The Unfair Recognition", "Professor 2 (on TV)",
            "\"This student has a truly promising future!\"",
            "prof2_tv.wav", "scene5_tv.png", 3500, false));
        beats.add(new StoryBeat("Scene 5: The Unfair Recognition", "Narrator",
            "But the painter wasn't impressed by the praise. It was the painting itself—a simple drawing that looked like a child's work.",
            "narrator_4.wav", "scene5_tv.png", 5000, false));
        beats.add(new StoryBeat("Scene 5: The Unfair Recognition", "Painter",
            "\"YOU'VE GOT TO BE KIDDING ME! THEY REJECTED MY MASTERPIECE BUT PRAISED THAT?!\"",
            "painter_4.wav", "scene5_tv.png", 4500, false));

        beats.add(new StoryBeat("Scene 5: The Grand Plan", "Narrator",
            "Consumed by anger and envy, the painter came up with an outrageous idea.",
            "narrator_5.wav", "scene5_plan.png", 4000, false));
        beats.add(new StoryBeat("Scene 5: The Grand Plan", "Painter",
            "\"If they refuse to appreciate my art, then I'll make the entire world admire it!\"",
            "painter_5.wav", "scene5_plan.png", 4500, false));
        beats.add(new StoryBeat("Scene 5: The Grand Plan", "Narrator",
            "They decided to steal the world's most famous paintings, replacing each original with their own carefully crafted replica.",
            "narrator_6.wav", "scene5_plan.png", 5500, false));
        beats.add(new StoryBeat("Scene 5: The Grand Plan", "Painter",
            "\"Let's see if those so-called art experts can even tell the difference!\"",
            "painter_6.wav", "scene5_plan.png", 4000, false));

        beats.add(new StoryBeat("Scene 6: The Beginning of a Heist", "Narrator",
            "And so, a new chapter began. The rejected artist was about to become the world's most notorious art thief.",
            "narrator_7.wav", "scene6_museum.png", 5500, false));
        beats.add(new StoryBeat("Scene 6: The Beginning of a Heist", "Painter",
            "\"HAHAHAHA! LET THE GREAT ART HEIST BEGIN!\"",
            "painter_7.wav", "scene6_laugh.png", 4500, false));
        beats.add(new StoryBeat("Scene 6: The Beginning of a Heist", "Narrator",
            "After all, who would suspect that the greatest masterpieces in the world had been replaced by the work of a rejected artist?",
            "narrator_8.wav", "scene6_museum.png", 6000, false));

        beats.add(new StoryBeat("", "", "PAINT HEIST", null, null, 3000, true));
    }

    private BufferedImage getSceneImage(String fileName) {
        if (fileName == null) return null;
        if (sceneImages.containsKey(fileName)) return sceneImages.get(fileName);
        String[] candidates = {
            "assets/storyboard/scenes/" + fileName,
            "../assets/storyboard/scenes/" + fileName
        };
        BufferedImage img = null;
        for (String path : candidates) {
            File file = new File(path);
            if (!file.exists()) continue;
            try {
                img = ImageIO.read(file);
                if (img != null) break;
            } catch (IOException ignored) {
            }
        }
        sceneImages.put(fileName, img);
        return img;
    }

    private void nextBeat() {
        if (finished) return;
        stopAudioAndTimer();

        currentBeatIndex++;
        if (currentBeatIndex >= beats.size()) {
            finishStoryboard();
            return;
        }

        fadeAlpha = 0f;
        StoryBeat beat = beats.get(currentBeatIndex);
        repaint();

        if (beat.audioFile != null && playAudio(beat.audioFile)) {
            return;
        }

        advanceTimer = new Timer(beat.fallbackDurationMs, e -> nextBeat());
        advanceTimer.setRepeats(false);
        advanceTimer.start();
    }

    private boolean playAudio(String fileName) {
        String[] candidates = {
            "assets/storyboard/audio/" + fileName,
            "../assets/storyboard/audio/" + fileName
        };
        File file = null;
        for (String path : candidates) {
            File candidate = new File(path);
            if (candidate.exists()) {
                file = candidate;
                break;
            }
        }
        if (file == null) return false;
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            activeClip = clip;
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    SwingUtilities.invokeLater(() -> {
                        if (activeClip == clip && !finished) {
                            nextBeat();
                        }
                    });
                }
            });
            clip.start();
            return true;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            return false;
        }
    }

    private void stopAudioAndTimer() {
        if (advanceTimer != null) {
            advanceTimer.stop();
            advanceTimer = null;
        }
        if (activeClip != null) {
            Clip clip = activeClip;
            activeClip = null;
            clip.stop();
            clip.close();
        }
    }

    private void finishStoryboard() {
        if (finished) return;
        finished = true;
        stopAudioAndTimer();
        if (animTimer != null) animTimer.stop();
        if (onComplete != null) onComplete.run();
    }

    @Override
    // === Rendering and Drawing ===
    // OOP CONCEPT: POLYMORPHISM (METHOD OVERRIDING)
    // This overrides JPanel's paintComponent to draw the storyboard scene.
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        if (currentBeatIndex < 0 || currentBeatIndex >= beats.size()) {
            g2.dispose();
            return;
        }

        StoryBeat beat = beats.get(currentBeatIndex);

        // Skip button
        g2.setColor(new Color(255, 255, 255, 35));
        g2.fillRoundRect(w - 120, 18, 96, 32, 12, 12);
        g2.setColor(GOLD);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("SKIP >>", w - 98, 39);

        if (beat.isTitleReveal) {
            g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), (int) (255 * fadeAlpha)));
            g2.setFont(new Font("Serif", Font.BOLD, Math.max(42, w / 14)));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(beat.text);
            g2.drawString(beat.text, (w - tw) / 2, h / 2 + fm.getAscent() / 3);
            g2.dispose();
            return;
        }

        // Scene header
        g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 210));
        g2.setFont(new Font("Serif", Font.BOLD, 24));
        FontMetrics sceneFm = g2.getFontMetrics();
        g2.drawString(beat.sceneTitle, (w - sceneFm.stringWidth(beat.sceneTitle)) / 2, 56);

        // Dialogue box
        int boxW = Math.min(860, w - 80);
        int boxH = 160;
        int boxX = (w - boxW) / 2;
        int boxY = h - boxH - 36;

        // Scene illustration centered between header and dialogue box
        BufferedImage sceneImg = getSceneImage(beat.imageFile);
        if (sceneImg != null) {
            int availTop = 76;
            int availBottom = boxY - 18;
            int availH = Math.max(120, availBottom - availTop);
            int availW = Math.min(720, w - 120);
            double scale = Math.min((double) availW / sceneImg.getWidth(), (double) availH / sceneImg.getHeight());
            int drawW = Math.max(1, (int) Math.round(sceneImg.getWidth() * scale));
            int drawH = Math.max(1, (int) Math.round(sceneImg.getHeight() * scale));
            int drawX = (w - drawW) / 2;
            int drawY = availTop + (availH - drawH) / 2;

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(sceneImg, drawX, drawY, drawW, drawH, null);
            g2.setColor(GOLD);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRect(drawX - 1, drawY - 1, drawW + 2, drawH + 2);
        }

        g2.setColor(BOX_BG);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 18, 18);
        g2.setColor(GOLD);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 18, 18);

        // Speaker badge
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(speakerColor(beat.speaker));
        g2.drawString(beat.speaker, boxX + 24, boxY + 34);

        // Wrapped dialogue text
        g2.setColor(new Color(CREAM.getRed(), CREAM.getGreen(), CREAM.getBlue(), (int) (255 * fadeAlpha)));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 19));
        drawWrappedText(g2, beat.text, boxX + 24, boxY + 66, boxW - 48, 26);

        // Hint
        g2.setColor(new Color(180, 180, 195, 160));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String hint = "Click or press SPACE to continue  |  ESC to skip";
        g2.drawString(hint, boxX + boxW - g2.getFontMetrics().stringWidth(hint) - 20, boxY + boxH - 14);

        g2.dispose();
    }

    private Color speakerColor(String speaker) {
        if (speaker.startsWith("Painter")) return new Color(235, 110, 95);
        if (speaker.startsWith("Professor")) return new Color(130, 185, 245);
        return GOLD;
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int curY = y;
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                g2.drawString(line.toString(), x, curY);
                line = new StringBuilder(word);
                curY += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, curY);
        }
    }
}
