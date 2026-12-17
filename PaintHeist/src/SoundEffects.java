import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** Lightweight synthesized sound effects using standard Java Sound PCM audio. */
public final class SoundEffects {
    // === Audio Cues ===
    public enum Cue {
        CLICK,
        COPY_COMPLETE,
        SWAP,
        DISTRACT,
        HIDE,
        PASSAGE,
        SWITCH,
        ALERT,
        VICTORY,
        BUSTED,
        BRUSH,
        FOOTSTEP,
        SMOKE,
        DOOR_OPEN,
        DOOR_SLAM,
        HEARTBEAT,
        WHISTLE
    }

    private static final float SAMPLE_RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
    private static final Map<Cue, byte[]> BUFFERS = buildBuffers();
    private static final Map<Cue, String> VFX_FILES = buildVfxFiles();
    private static final ExecutorService AUDIO_THREAD = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "paintheist-audio");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile boolean muted;
    private static volatile float volume = 1.0f;
    private static volatile boolean muteCustomized;
    private static volatile boolean volumeCustomized;
    private static volatile boolean audioUnavailable;
    private static final List<Runnable> STATE_LISTENERS = new CopyOnWriteArrayList<>();
    private static final Set<javax.sound.sampled.Clip> ACTIVE_CLIPS =
        ConcurrentHashMap.newKeySet();

    static {
        STATE_LISTENERS.add(SoundEffects::applyActiveClipGain);
    }

    private SoundEffects() { }

    public static boolean isMuted() {
        return muted;
    }

    public static boolean toggleMute() {
        if (muted) {
            if (volume <= 0.0f) volume = 0.5f;
            muted = false;
        } else {
            muted = true;
        }
        muteCustomized = true;
        notifyStateListeners();
        return muted;
    }

    public static void setVolume(float value) {
        volume = Math.max(0.0f, Math.min(1.0f, value));
        volumeCustomized = true;
        if (volume <= 0.0f) {
            muted = true;
        } else {
            muted = false;
        }
        notifyStateListeners();
    }

    public static float getVolume() {
        return volume;
    }

    public static boolean isMuteCustomized() {
        return muteCustomized;
    }

    public static boolean isVolumeCustomized() {
        return volumeCustomized;
    }

    public static void applySavedMute(boolean value) {
        muted = value;
        notifyStateListeners();
    }

    public static void applySavedVolume(float value) {
        volume = Math.max(0.0f, Math.min(1.0f, value));
        notifyStateListeners();
    }

    public static void addStateListener(Runnable listener) {
        if (listener != null) STATE_LISTENERS.add(listener);
    }

    private static void notifyStateListeners() {
        for (Runnable listener : STATE_LISTENERS) listener.run();
    }

    public static void playWav(String fileName) {
        if (muted || audioUnavailable || fileName == null) return;
        AUDIO_THREAD.submit(() -> playFile(fileName));
    }

    public static void play(Cue cue) {
        if (muted || audioUnavailable || cue == null) return;
        byte[] data = BUFFERS.get(cue);
        if (data == null || data.length == 0) return;
        String fileName = VFX_FILES.get(cue);
        if (fileName == null) {
            AUDIO_THREAD.submit(() -> playBuffer(data));
            return;
        }
        AUDIO_THREAD.submit(() -> {
            if (!playFile(fileName)) playBuffer(data);
        });
    }

    private static boolean playFile(String fileName) {
        File file = findAudioFile(fileName);
        if (file != null) {
            try (javax.sound.sampled.AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
                javax.sound.sampled.Clip clip = AudioSystem.getClip();
                clip.open(ais);
                applyGain(clip);
                ACTIVE_CLIPS.add(clip);
                clip.addLineListener(event -> {
                    if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                        ACTIVE_CLIPS.remove(clip);
                        clip.close();
                    }
                });
                clip.start();
                return true;
            } catch (Exception exception) {
                System.err.println("Unable to play audio file: " + file);
                exception.printStackTrace();
            }
        }
        return false;
    }

    public static File findAudioFile(String fileName) {
        if (fileName == null || fileName.isBlank()) return null;
        String relativePath = "assets/audio/" + fileName;
        Path workingDirectory = Paths.get("").toAbsolutePath();
        for (Path current = workingDirectory; current != null; current = current.getParent()) {
            File candidate = current.resolve(relativePath).toFile();
            if (candidate.isFile()) return candidate;
            candidate = current.resolve("PaintHeist").resolve(relativePath).toFile();
            if (candidate.isFile()) return candidate;
        }
        try {
            Path codeLocation = Paths.get(SoundEffects.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            if (!java.nio.file.Files.isDirectory(codeLocation)) {
                codeLocation = codeLocation.getParent();
            }
            for (Path current = codeLocation; current != null; current = current.getParent()) {
                File candidate = current.resolve(relativePath).toFile();
                if (candidate.isFile()) return candidate;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void playBuffer(byte[] data) {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT);
            line.start();
            line.write(scaleBuffer(data), 0, data.length);
            line.drain();
        } catch (LineUnavailableException | SecurityException | IllegalArgumentException ignored) {
            audioUnavailable = true;
        }
    }

    private static byte[] scaleBuffer(byte[] data) {
        float scale = muted ? 0.0f : volume;
        if (scale >= 1.0f) return data;
        byte[] scaled = data.clone();
        for (int i = 0; i + 1 < scaled.length; i += 2) {
            short sample = (short) ((scaled[i] & 0xff) | (scaled[i + 1] << 8));
            short adjusted = (short) Math.round(sample * scale);
            scaled[i] = (byte) adjusted;
            scaled[i + 1] = (byte) (adjusted >> 8);
        }
        return scaled;
    }

    private static void applyGain(javax.sound.sampled.Clip clip) {
        try {
            javax.sound.sampled.FloatControl gain =
                (javax.sound.sampled.FloatControl) clip.getControl(
                    javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
            float effectiveVolume = muted ? 0.0f : volume;
            float decibels = effectiveVolume <= 0.0f
                ? gain.getMinimum()
                : (float) (20.0 * Math.log10(effectiveVolume));
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
        } catch (IllegalArgumentException | IllegalStateException ignored) {
        }
    }

    private static void applyActiveClipGain() {
        for (javax.sound.sampled.Clip clip : ACTIVE_CLIPS) {
            applyGain(clip);
        }
    }

    private static Map<Cue, byte[]> buildBuffers() {
        Map<Cue, byte[]> map = new EnumMap<>(Cue.class);
        map.put(Cue.CLICK, sequence(new double[][] {{680, 45, 0.16}}));
        map.put(Cue.COPY_COMPLETE, sequence(new double[][] {{587, 70, 0.20}, {880, 120, 0.22}}));
        map.put(Cue.SWAP, sequence(new double[][] {{440, 55, 0.18}, {660, 75, 0.20}, {990, 95, 0.20}}));
        map.put(Cue.DISTRACT, sequence(new double[][] {{1040, 40, 0.18}, {740, 60, 0.15}}));
        map.put(Cue.HIDE, sequence(new double[][] {{280, 70, 0.16}}));
        map.put(Cue.PASSAGE, sequence(new double[][] {{330, 80, 0.18}, {495, 110, 0.18}}));
        map.put(Cue.SWITCH, sequence(new double[][] {{520, 55, 0.18}, {390, 85, 0.18}}));
        map.put(Cue.ALERT, sequence(new double[][] {{780, 95, 0.24}, {620, 95, 0.24}, {780, 115, 0.24}}));
        map.put(Cue.VICTORY, sequence(new double[][] {
            {523, 90, 0.20}, {659, 90, 0.20}, {784, 90, 0.22}, {1046, 180, 0.24}
        }));
        map.put(Cue.BUSTED, sequence(new double[][] {{310, 130, 0.22}, {220, 200, 0.22}}));
        map.put(Cue.BRUSH, sequence(new double[][] {{260, 25, 0.08}, {340, 35, 0.10}}));
        map.put(Cue.FOOTSTEP, sequence(new double[][] {{110, 20, 0.07}, {85, 25, 0.05}}));
        map.put(Cue.SMOKE, sequence(new double[][] {{190, 60, 0.16}, {150, 90, 0.20}, {110, 120, 0.18}}));
        map.put(Cue.DOOR_OPEN, sequence(new double[][] {{240, 50, 0.12}, {320, 60, 0.10}}));
        map.put(Cue.DOOR_SLAM, sequence(new double[][] {{110, 45, 0.28}, {75, 120, 0.26}}));
        map.put(Cue.HEARTBEAT, sequence(new double[][] {{60, 40, 0.24}, {50, 50, 0.20}}));
        map.put(Cue.WHISTLE, sequence(new double[][] {{1050, 80, 0.26}, {1320, 110, 0.28}}));
        return map;
    }

    private static Map<Cue, String> buildVfxFiles() {
        Map<Cue, String> map = new EnumMap<>(Cue.class);
        map.put(Cue.DISTRACT, "coin_distraction.wav");
        map.put(Cue.HIDE, "hatch_close.wav");
        map.put(Cue.PASSAGE, "hatch_open.wav");
        map.put(Cue.ALERT, "guard_alert.wav");
        map.put(Cue.VICTORY, "paint_finish.wav");
        map.put(Cue.BUSTED, "game_over.wav");
        map.put(Cue.DOOR_OPEN, "door_open_vfx.wav");
        return map;
    }

    private static byte[] sequence(double[][] notes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (double[] note : notes) {
            appendTone(out, note[0], (int) note[1], note[2]);
        }
        return out.toByteArray();
    }

    private static void appendTone(ByteArrayOutputStream out, double freqHz, int durationMs, double volume) {
        int samples = Math.max(1, (int) (SAMPLE_RATE * durationMs / 1000.0));
        int attack = Math.max(1, samples / 12);
        for (int i = 0; i < samples; i++) {
            double env = i < attack ? (double) i / attack : (double) (samples - i) / (samples - attack);
            double wave = Math.sin(2.0 * Math.PI * freqHz * i / SAMPLE_RATE);
            short sample = (short) Math.round(wave * env * volume * Short.MAX_VALUE);
            out.write(sample & 0xFF);
            out.write((sample >> 8) & 0xFF);
        }
    }
}
