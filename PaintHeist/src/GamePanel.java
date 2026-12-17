import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.RadialGradientPaint;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GamePanel extends JPanel {
    // OOP CONCEPT: INHERITANCE
    // GamePanel extends Swing's JPanel to use its window and drawing behavior.
    // === Screen States and Loaded Assets ===
    private static final long serialVersionUID = 1L;
    private enum Screen {
        MENU, LEVEL_SELECT, SHOP, CUSTOMIZE, SETTINGS, GALLERY, PLAYING, FORGERY, PAUSED, VICTORY, GAME_OVER, CURATOR_INSPECTION
    }

    static final class Assets {
        private final BufferedImage[][] playerSprites;
        private final BufferedImage[][][] guardSprites;
        private final BufferedImage btnPlay;
        private final BufferedImage btnCustomize;
        private final BufferedImage btnSettings;
        private final BufferedImage btnQuit;
        private final BufferedImage btnShop;
        private final BufferedImage framePrimary;
        private final BufferedImage frameSecondary;
        private final BufferedImage frameBadge;
        private final BufferedImage menuBg;
        private final BufferedImage[] stageThumbnails;

        private Assets(BufferedImage[][] playerSprites, BufferedImage[][][] guardSprites,
                       BufferedImage btnPlay, BufferedImage btnCustomize, BufferedImage btnSettings,
                       BufferedImage btnQuit, BufferedImage btnShop, BufferedImage framePrimary,
                       BufferedImage frameSecondary, BufferedImage frameBadge, BufferedImage menuBg,
                       BufferedImage[] stageThumbnails) {
            this.playerSprites = playerSprites;
            this.guardSprites = guardSprites;
            this.btnPlay = btnPlay;
            this.btnCustomize = btnCustomize;
            this.btnSettings = btnSettings;
            this.btnQuit = btnQuit;
            this.btnShop = btnShop;
            this.framePrimary = framePrimary;
            this.frameSecondary = frameSecondary;
            this.frameBadge = frameBadge;
            this.menuBg = menuBg;
            this.stageThumbnails = stageThumbnails;
        }

        BufferedImage[] getThiefLoadingFrames() {
            BufferedImage[] strip = playerSprites[ACTION_ROW_START[RUN_ACTION] + 3];
            if (strip.length <= 4) return strip;
            BufferedImage[] four = new BufferedImage[4];
            System.arraycopy(strip, 0, four, 0, 4);
            return four;
        }

        BufferedImage[] getGuardLoadingFrames() {
            BufferedImage[] strip = guardSprites[1][3];
            if (strip.length <= 4) return strip;
            BufferedImage[] four = new BufferedImage[4];
            System.arraycopy(strip, 0, four, 0, 4);
            return four;
        }

    }

    private static final int WIDTH = MuseumMap.WIDTH;
    private static final int HEIGHT = MuseumMap.HEIGHT;
    private static final Color GOLD = new Color(231, 190, 105);
    private static final Color INK = new Color(15, 17, 24);
    private static final int SPRITE_COLUMNS = 6;
    private static final int SPRITE_ROWS = 20;
    private static final int SPRITE_STRIP_FRAME_COUNT = 4;
    private static final int SPRITE_WIDTH = 32;
    private static final int SPRITE_HEIGHT = 51;
    private static final int GUARD_SPRITE_WIDTH = 32;
    private static final int GUARD_SPRITE_HEIGHT = 64;
    private static final int[] ACTION_ROW_START = {0, 4, 8, 12, 16};
    private static final int IDLE_ACTION = 0;
    private static final int WALK_ACTION = 1;
    private static final int RUN_ACTION = 2;
    private static final int SNEAK_ACTION = 3;
    private static final int[] PREVIEW_DIR_TO_SPRITE_ROW = {0, 3, 1, 2};
    private static final int VICTORY_NEXT_Y = 335;
    private static final int VICTORY_REPLAY_Y = 395;
    private static final int VICTORY_SELECT_Y = 455;
    private static final int PAUSE_BTN_CONTINUE_Y = 236;
    private static final int PAUSE_BTN_RESTART_Y = 296;
    private static final int PAUSE_BTN_SELECT_Y = 356;
    private static final int PAUSE_BTN_SETTINGS_Y = 416;
    private static final int GAMEOVER_BTN_RETRY_Y = 370;
    private static final int GAMEOVER_BTN_SELECT_Y = 430;
    private static final int LEVEL_SELECT_BACK_Y = 466;
    private static final Rectangle MENU_PLAY_BOUNDS = new Rectangle(397, 238, 166, 91);
    private static final Rectangle MENU_CUSTOMIZE_BOUNDS = new Rectangle(401, 340, 158, 57);
    private static final Rectangle MENU_SETTINGS_BOUNDS = new Rectangle(401, 403, 158, 57);
    private static final Rectangle MENU_QUIT_BOUNDS = new Rectangle(401, 466, 158, 57);
    private static final Rectangle MENU_TUTORIAL_BOUNDS = new Rectangle(390, 529, 180, 46);
    private static final Rectangle MENU_SHOP_BOUNDS = new Rectangle(56, 52, 126, 59);
    private static final Rectangle MENU_GALLERY_BOUNDS = new Rectangle(768, 56, 136, 48);
    private static final Rectangle MENU_SPEAKER_BOUNDS = new Rectangle(858, 496, 34, 34);
    private static final Rectangle MENU_VOLUME_TRACK_BOUNDS = new Rectangle(870, 378, 10, 100);
    private static final Rectangle TUTORIAL_BACK_BOUNDS = new Rectangle(210, 440, 180, 46);
    private static final Rectangle TUTORIAL_SKIP_BOUNDS = new Rectangle(390, 440, 180, 46);
    private static final Rectangle TUTORIAL_NEXT_BOUNDS = new Rectangle(570, 440, 180, 46);

    // === Instance Variables ===
    // These fields hold pressed keys, the current world, menu state, and forgery-studio state.
    // DSA CONCEPT: HASHSET
    // Keeps currently pressed keys in a set so each key state is checked once.
    private final Set<String> pressedKeys = new HashSet<>();
    // DSA CONCEPT: HASHMAP
    // Caches tinted player images by their original image for quick reuse.
    private final GameLoop gameLoop;
    private final LevelManager levelManager = new LevelManager();
    private final BufferedImage[][] playerSpriteFrames;
    private final BufferedImage[][][] guardSprites;
    private final Assets uiAssets;
    private static final String[] VARIANT_FOLDERS = {
        "thief", "thief_yellow", "thief_orange", "thief_green", "thief_blue"
    };
    private static final String[][] ACCESSORY_FOLDERS = {
        null,
        {"burglar_mask", "burglar_mask", "burglar_mask_orange", "burglar_mask_green", "burglar_mask_blue"},
        {"gold_monocle", "gold_monocle", "gold_monocle_orange", "gold_monocle_green", "gold_monocle_blue"},
        {"tactical_visor", "tactical_visor", "tactical_visor_orange", "tactical_visor_green", "tactical_visor_blue"},
        {"cat_ears", "cat_ears", "cat_ears_orange", "cat_ears_green", "cat_ears_blue"}
    };
    private static BufferedImage[][][] playerVariantFrames;
    private static BufferedImage[][][][] accessoryVariantFrames;
    private final Map<BufferedImage, BufferedImage[]> tintedPlayerCache = new HashMap<>();
    private GameWorld world;
    private LevelManager.Result lastResult;
    private Screen screen = Screen.MENU;
    private int selectedLevel;
    private long animationFrame;
    private int playerDirectionRow = 1;
    private int hoverX = -1;
    private int hoverY = -1;
    private String uiToast = "";
    private int shopTab = 0;
    private int gallerySelectedWing = 0;
    private String galleryInspectedPainting = null;
    private int customizePreviewDirection = 0;
    private int customizeTab = 0;
    private boolean settingsReturnToPause;
    private double cameraX;
    private double cameraY;
    private MuseumMap.Painting forgeryPainting;
    private BufferedImage forgeryCanvas;
    // DSA CONCEPT: ARRAYLIST (STACK BEHAVIOR)
    // The undo and redo lists store forgery snapshots and remove the newest snapshot last.
    private final java.util.List<BufferedImage> forgeryUndoList = new java.util.ArrayList<>();
    private final java.util.List<BufferedImage> forgeryRedoList = new java.util.ArrayList<>();
    private Color forgerySelectedColor = Color.BLACK;
    private Color forgeryPreviousColor = Color.WHITE;
    private int forgeryBrushSize = 7;
    private boolean forgeryFillMode;
    private boolean forgeryBlurMode;
    private float forgeryHue = 0f;
    private float forgerySat = 0f;
    private float forgeryBri = 0f;
    private BufferedImage colorWheelImage;
    private boolean forgeryDraggingWheel;
    private boolean forgeryDraggingBri;
    private boolean forgeryDraggingSize;
    private boolean forgeryZoomed;
    private boolean forgeryGridEnabled;
    private double forgeryTimeRemaining = 300.0;
    private double forgeryMaxTime = 300.0;
    private Point forgeryLastDrawPoint;
    private int forgeryAccuracyPreview;
    private ForgeryEvaluator.EvaluationBreakdown forgeryBreakdownPreview;
    private boolean forgeryIsDrawing;
    private boolean showTutorialOverlay;
    private int tutorialIndex;
    private boolean objectiveWindowOpen;
    private boolean tutorialPractice;
    private static final Rectangle OBJECTIVE_CLOSE_BOUNDS = new Rectangle(700, 162, 30, 30);
    private static final Rectangle OBJECTIVE_WINDOW_BOUNDS = new Rectangle(210, 145, 540, 330);
    private double brushSoundCooldown;
    private boolean draggingVolume;

    // === Constructors and Input Setup ===
    public GamePanel() {
        this(loadAssets());
    }

    GamePanel(Assets assets) {
        uiAssets = assets;
        showTutorialOverlay = levelManager.shouldShowTutorial();
        playerSpriteFrames = assets.playerSprites;
        guardSprites = assets.guardSprites;
        setPreferredSize(new java.awt.Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        setBackground(INK);
        installKeys();
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                pressedKeys.clear();
            }
        });
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                Point p = toCanvasPoint(event.getX(), event.getY());
                if (p != null) {
                    if (screen == Screen.MENU && MENU_SPEAKER_BOUNDS.contains(p)) {
                        SoundEffects.toggleMute();
                        levelManager.saveSettings();
                        repaint();
                        return;
                    }
                    if (screen == Screen.MENU
                        && new Rectangle(MENU_VOLUME_TRACK_BOUNDS.x - 7,
                            MENU_VOLUME_TRACK_BOUNDS.y - 7,
                            MENU_VOLUME_TRACK_BOUNDS.width + 14,
                            MENU_VOLUME_TRACK_BOUNDS.height + 14).contains(p)) {
                        draggingVolume = true;
                        updateMenuVolume(p.y);
                        levelManager.saveSettings();
                        repaint();
                        return;
                    }
                    if (screen == Screen.SETTINGS && settingsVolumeTrackBounds().contains(p)) {
                        draggingVolume = true;
                        updateSettingsVolume(p.x);
                        levelManager.saveSettings();
                        repaint();
                        return;
                    }
                    if (showTutorialOverlay) {
                        handleTutorialClick(p.x, p.y);
                        return;
                    }
        if (screen == Screen.FORGERY) {
                        handleForgeryMouseDown(p.x, p.y);
                    } else {
                        handleClick(p.x, p.y);
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                Point p = toCanvasPoint(event.getX(), event.getY());
                if (p != null) {
                    hoverX = p.x;
                    hoverY = p.y;
                    if (screen == Screen.MENU && draggingVolume) {
                        updateMenuVolume(p.y);
                        levelManager.saveSettings();
                        repaint();
                        return;
                    }
                    if (screen == Screen.SETTINGS && draggingVolume) {
                        updateSettingsVolume(p.x);
                        levelManager.saveSettings();
                        repaint();
                        return;
                    }
                    if (showTutorialOverlay) {
                        repaint();
                        return;
                    }
        if (screen == Screen.FORGERY) {
                        handleForgeryMouseDrag(p.x, p.y);
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                draggingVolume = false;
                Point p = toCanvasPoint(event.getX(), event.getY());
                if (showTutorialOverlay) {
                    repaint();
                    return;
                }
        if (screen == Screen.FORGERY) {
                    handleForgeryMouseUp(p == null ? -1 : p.x, p == null ? -1 : p.y);
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                Point p = toCanvasPoint(event.getX(), event.getY());
                hoverX = p == null ? -1 : p.x;
                hoverY = p == null ? -1 : p.y;
                updateCursor();
                if (screen != Screen.PLAYING) repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hoverX = -1;
                hoverY = -1;
                if (showTutorialOverlay) {
                    return;
                }
        if (screen == Screen.FORGERY) {
                    handleForgeryMouseUp(-1, -1);
                }
                setCursor(Cursor.getDefaultCursor());
                if (screen != Screen.PLAYING) repaint();
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        gameLoop = new GameLoop(this::updateGame);
    }

    public void startTutorialReplay() {
        gameLoop.stop();
        pressedKeys.clear();
        screen = Screen.MENU;
        tutorialIndex = 0;
        showTutorialOverlay = true;
        objectiveWindowOpen = false;
        repaint();
    }

    private void handleTutorialClick(int x, int y) {
        if (TUTORIAL_SKIP_BOUNDS.contains(x, y)) {
            skipEntireTutorial();
        } else if (TUTORIAL_BACK_BOUNDS.contains(x, y) && tutorialIndex > 0) {
            tutorialIndex--;
            repaint();
        } else if (TUTORIAL_NEXT_BOUNDS.contains(x, y)) {
            if (tutorialIndex < 9) {
                tutorialIndex++;
                repaint();
            } else {
                tutorialPractice = true;
                tutorialIndex = 0;
                showTutorialOverlay = false;
                startGame(0);
            }
        }
    }

    private void skipEntireTutorial() {
        showTutorialOverlay = false;
        tutorialIndex = 0;
        tutorialPractice = false;
        levelManager.markTutorialSeen();
        screen = Screen.MENU;
        repaint();
    }

    private Point toCanvasPoint(int rawX, int rawY) {
        double scale = Math.min(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
        double offsetX = (getWidth() - WIDTH * scale) / 2;
        double offsetY = (getHeight() - HEIGHT * scale) / 2;
        if (rawX < offsetX || rawX >= offsetX + WIDTH * scale
            || rawY < offsetY || rawY >= offsetY + HEIGHT * scale) {
            return null;
        }
        return new Point((int) ((rawX - offsetX) / scale), (int) ((rawY - offsetY) / scale));
    }

    private void updateCursor() {
        // Keep the custom paintbrush cursor set on the window/content pane.
        if (true) return;
        if (screen == Screen.FORGERY) {
            if (hoverX >= 0 && hoverY >= 0) {
                if (getForgeryCanvasScreenBounds().contains(hoverX, hoverY)) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                    return;
                }
                if (getOriginalScreenBounds().contains(hoverX, hoverY) || isForgeryClickable(hoverX, hoverY)) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    return;
                }
            }
            setCursor(Cursor.getDefaultCursor());
            return;
        }
        boolean clickable = false;
        if (hoverX >= 0 && hoverY >= 0) {
            if (screen == Screen.MENU) {
                clickable = MENU_PLAY_BOUNDS.contains(hoverX, hoverY)
                    || MENU_CUSTOMIZE_BOUNDS.contains(hoverX, hoverY)
                    || MENU_SETTINGS_BOUNDS.contains(hoverX, hoverY)
                    || MENU_QUIT_BOUNDS.contains(hoverX, hoverY)
                    || MENU_SHOP_BOUNDS.contains(hoverX, hoverY)
                    || MENU_TUTORIAL_BOUNDS.contains(hoverX, hoverY)
                    || MENU_GALLERY_BOUNDS.contains(hoverX, hoverY);
            } else if (screen == Screen.LEVEL_SELECT) {
                int level = levelAt(hoverX, hoverY);
                clickable = (level >= 0 && levelManager.isUnlocked(level))
                    || buttonBounds(390, LEVEL_SELECT_BACK_Y).contains(hoverX, hoverY);
            } else if (screen == Screen.SHOP) {
                clickable = shopItemAt(hoverX, hoverY) >= 0 || buttonBounds(390, 508).contains(hoverX, hoverY);
            } else if (screen == Screen.CUSTOMIZE) {
                clickable = customizeCardAt(hoverX, hoverY) >= 0
                    || customizeTabBounds(0).contains(hoverX, hoverY)
                    || customizeTabBounds(1).contains(hoverX, hoverY)
                    || customizeRotateLeftBounds().contains(hoverX, hoverY)
                    || customizeRotateRightBounds().contains(hoverX, hoverY)
                    || buttonBounds(390, 508).contains(hoverX, hoverY);
            } else if (screen == Screen.SETTINGS) {
                clickable = settingsRowAt(hoverX, hoverY) >= 0 || buttonBounds(390, 508).contains(hoverX, hoverY);
            } else if (screen == Screen.GALLERY) {
                if (galleryInspectedPainting != null) {
                    clickable = galleryInspectCloseBounds().contains(hoverX, hoverY)
                        || !new Rectangle(150, 35, 660, 530).contains(hoverX, hoverY);
                } else {
                    clickable = galleryWingTabAt(hoverX, hoverY) >= 0
                        || galleryPaintingAt(hoverX, hoverY) != null
                        || buttonBounds(390, 508).contains(hoverX, hoverY);
                }
            } else if (screen == Screen.PAUSED) {
                clickable = buttonBounds(390, PAUSE_BTN_CONTINUE_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, PAUSE_BTN_RESTART_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, PAUSE_BTN_SELECT_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, PAUSE_BTN_SETTINGS_Y).contains(hoverX, hoverY);
            } else if (screen == Screen.CURATOR_INSPECTION) {
                clickable = buttonBounds(390, 508).contains(hoverX, hoverY);
            } else if (screen == Screen.VICTORY) {
                clickable = buttonBounds(390, VICTORY_NEXT_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, VICTORY_REPLAY_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, VICTORY_SELECT_Y).contains(hoverX, hoverY);
            } else if (screen == Screen.GAME_OVER) {
                clickable = buttonBounds(390, GAMEOVER_BTN_RETRY_Y).contains(hoverX, hoverY)
                    || buttonBounds(390, GAMEOVER_BTN_SELECT_Y).contains(hoverX, hoverY);
            }
        }
        setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    static Assets loadAssets() {
        return new Assets(
            loadPlayerSpriteFrames(),
            loadGuardSprites(),
            loadOptionalUiImage("assets/ui/btn_play.png"),
            loadOptionalUiImage("assets/ui/btn_customize.png"),
            loadOptionalUiImage("assets/ui/btn_settings.png"),
            loadOptionalUiImage("assets/ui/btn_quit.png"),
            loadOptionalUiImage("assets/ui/btn_shop.png"),
            loadOptionalUiImage("assets/ui/frame_primary.png"),
            loadOptionalUiImage("assets/ui/frame_secondary.png"),
            loadOptionalUiImage("assets/ui/frame_badge.png"),
            loadOptionalUiImage("assets/ui/menu_bg.png"),
            new BufferedImage[] {
                loadOptionalUiImage("assets/ui/stage_1.png"),
                loadOptionalUiImage("assets/ui/stage_2.png"),
                loadOptionalUiImage("assets/ui/stage_3.png"),
                loadOptionalUiImage("assets/ui/stage_4.png"),
                loadOptionalUiImage("assets/ui/stage_5.png")
            }
        );
    }

    private static BufferedImage loadOptionalUiImage(String assetPath) {
        try {
            InputStream resource = GamePanel.class.getResourceAsStream("/" + assetPath);
            if (resource != null) {
                try (InputStream input = resource) {
                    return ImageIO.read(input);
                }
            }
            File file = findProjectAssetFrom(new File("").getAbsoluteFile().toPath(), assetPath);
            if (file == null) {
                Path classLocation = Paths.get(GamePanel.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
                if (!java.nio.file.Files.isDirectory(classLocation)) {
                    classLocation = classLocation.getParent();
                }
                file = findProjectAssetFrom(classLocation, assetPath);
            }
            return file != null && file.isFile() ? ImageIO.read(file) : null;
        } catch (IOException | URISyntaxException ignored) {
            return null;
        }
    }

    // === Input Handling ===
    private void installKeys() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(event -> {
            if (!isShowing()) return false;
            int id = event.getID();
            int code = event.getKeyCode();
            if (id == KeyEvent.KEY_PRESSED) {
                handleRawKeyPressed(code);
            } else if (id == KeyEvent.KEY_RELEASED) {
                handleRawKeyReleased(code);
            }
            return false;
        });

        bindAction("P", "pause", () -> togglePause());
        bindAction("ESCAPE", "escape", () -> handleEscape());
        bindAction("F11", "fullScreen", Main::toggleFullScreen);
        bindAction("M", "mute", () -> {
            SoundEffects.toggleMute();
            levelManager.saveSettings();
            repaint();
        });
        bindAction("ENTER", "enter", () -> {
            if (screen == Screen.MENU) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.LEVEL_SELECT;
                updateCursor();
            } else if (screen == Screen.LEVEL_SELECT) startSelectedLevel();
            else if (screen == Screen.FORGERY) finishForgery();
            else if (screen == Screen.PAUSED) resumeGame();
            else if (screen == Screen.CURATOR_INSPECTION) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.VICTORY;
                updateCursor();
            } else if (screen == Screen.VICTORY || screen == Screen.GAME_OVER) startGame(selectedLevel);
            repaint();
        });
        bindAction("SPACE", "space", () -> {
            if (screen == Screen.MENU) screen = Screen.LEVEL_SELECT;
            else if (screen == Screen.LEVEL_SELECT) startSelectedLevel();
            else if (screen == Screen.FORGERY) finishForgery();
            else if (screen == Screen.PAUSED) resumeGame();
            else if (screen == Screen.CURATOR_INSPECTION) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.VICTORY;
                updateCursor();
            }
            repaint();
        });
        bindAction("Z", "undo", () -> {
            if (screen == Screen.FORGERY) undoForgeryStroke();
        });
        bindAction("Y", "redo", () -> {
            if (screen == Screen.FORGERY) redoForgeryStroke();
        });
        bindAction("X", "zoomTool", () -> {
            if (showTutorialOverlay) {
                return;
            }
        if (screen == Screen.FORGERY) {
                forgeryZoomed = !forgeryZoomed;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
        });
        bindAction("B", "brushTool", () -> {
            if (showTutorialOverlay) {
                return;
            }
        if (screen == Screen.FORGERY) {
                forgeryFillMode = false;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
        });
        bindAction("K", "fillTool", () -> {
            if (showTutorialOverlay) {
                return;
            }
        if (screen == Screen.FORGERY) {
                forgeryFillMode = true;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
        });
        bindAction("R", "restart", () -> {
            if (screen == Screen.PAUSED || screen == Screen.GAME_OVER || screen == Screen.VICTORY) {
                startGame(selectedLevel);
            }
        });
    }

    private void handleRawKeyPressed(int code) {
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
            if (screen == Screen.LEVEL_SELECT) moveLevelSelection(levelSelectionDelta("up"));
            pressedKeys.add("up");
        } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
            if (screen == Screen.LEVEL_SELECT) moveLevelSelection(levelSelectionDelta("down"));
            pressedKeys.add("down");
        } else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            if (screen == Screen.LEVEL_SELECT) moveLevelSelection(levelSelectionDelta("left"));
            pressedKeys.add("left");
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            if (screen == Screen.LEVEL_SELECT) moveLevelSelection(levelSelectionDelta("right"));
            pressedKeys.add("right");
        } else if (code == KeyEvent.VK_SHIFT) {
            pressedKeys.add("sprint");
        } else if (code == KeyEvent.VK_R) {
            if (screen == Screen.PLAYING) {
                pressedKeys.add("sprint");
            }
        } else if (code == KeyEvent.VK_CONTROL || code == KeyEvent.VK_C) {
            pressedKeys.add("sneak");
        } else if (code == KeyEvent.VK_E) {
            if (!pressedKeys.contains("interact")) worldInputEdge("interact");
            pressedKeys.add("interact");
        } else if (code == KeyEvent.VK_F) {
            if (!pressedKeys.contains("steal")) worldInputEdge("steal");
            pressedKeys.add("steal");
        } else if (code == KeyEvent.VK_Q) {
            if (!pressedKeys.contains("distract")) worldInputEdge("distract");
            pressedKeys.add("distract");
        } else if (code == KeyEvent.VK_G || code == KeyEvent.VK_1 || code == KeyEvent.VK_NUMPAD1) {
            if (screen == Screen.PLAYING && world != null) {
                world.deploySmokeBomb();
                SoundEffects.playWav("smoke.wav");
            }
        } else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
            if (screen == Screen.CUSTOMIZE) {
                customizePreviewDirection = (customizePreviewDirection + 3) % 4;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
        } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
            if (screen == Screen.CUSTOMIZE) {
                customizePreviewDirection = (customizePreviewDirection + 1) % 4;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
        } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
            if (screen == Screen.CURATOR_INSPECTION) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.VICTORY;
                updateCursor();
                repaint();
            }
        }
    }

    private void handleRawKeyReleased(int code) {
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) pressedKeys.remove("up");
        else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) pressedKeys.remove("down");
        else if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) pressedKeys.remove("left");
        else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) pressedKeys.remove("right");
        else if (code == KeyEvent.VK_SHIFT) pressedKeys.remove("sprint");
        else if (code == KeyEvent.VK_R) { if (screen == Screen.PLAYING) pressedKeys.remove("sprint"); }
        else if (code == KeyEvent.VK_CONTROL || code == KeyEvent.VK_C) pressedKeys.remove("sneak");
        else if (code == KeyEvent.VK_E) pressedKeys.remove("interact");
        else if (code == KeyEvent.VK_F) pressedKeys.remove("steal");
        else if (code == KeyEvent.VK_Q) pressedKeys.remove("distract");
    }

    private void bindMove(String key, String control, boolean down) {
        String id = control + (down ? "Down" : "Up") + key;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke((down ? "pressed " : "released ") + key), id
        );
        getActionMap().put(id, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (down) {
                    if (screen == Screen.LEVEL_SELECT && isDirectional(control)) {
                        moveLevelSelection(levelSelectionDelta(control));
                        return;
                    }
                    if (control.equals("interact") || control.equals("steal") || control.equals("distract")) {
                        if (!pressedKeys.contains(control)) {
                            worldInputEdge(control);
                        }
                    }
                    pressedKeys.add(control);
                } else {
                    pressedKeys.remove(control);
                }
            }
        });
    }

    private static boolean isDirectional(String control) {
        return control.equals("up") || control.equals("down")
            || control.equals("left") || control.equals("right");
    }

    private static int levelSelectionDelta(String control) {
        if (control.equals("left")) return -1;
        if (control.equals("right")) return 1;
        if (control.equals("up")) return -2;
        return 2;
    }

    private void worldInputEdge(String control) {
        if (screen != Screen.PLAYING || world == null) return;
        if (control.equals("interact")) world.setInteractPressed(true);
        if (control.equals("steal")) world.setStealPressed(true);
        if (control.equals("distract")) world.setDistractPressed(true);
    }

    private void bindAction(String key, String id, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + key), id);
        getActionMap().put(id, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    private void startGame() {
        startGame(selectedLevel);
    }

    private void startGame(int levelIndex) {
        gameLoop.stop();
        pressedKeys.clear();
        selectedLevel = levelIndex;
        lastResult = null;
        world = new GameWorld(levelIndex);
        world.applyUpgrades(
            levelManager.hasUpgrade(LevelManager.UPGRADE_FAST_COPY),
            levelManager.hasUpgrade(LevelManager.UPGRADE_LONG_THROW),
            levelManager.hasUpgrade(LevelManager.UPGRADE_LONG_SWITCH)
        );
        world.applyEquipmentLoadout(levelManager.getEquippedItems());
        MuseumMap map = world.getMap();
        if (map != null) {
            cameraX = Math.max(0, Math.min(map.getWidth() - WIDTH, world.getPlayerCenterX() - WIDTH / 2.0));
            cameraY = Math.max(0, Math.min(map.getHeight() - HEIGHT, world.getPlayerCenterY() - HEIGHT / 2.0));
        } else {
            cameraX = 0;
            cameraY = 0;
        }
        screen = Screen.PLAYING;
        updateCursor();
        gameLoop.start();
        requestFocusInWindow();
        repaint();
    }

    private void resumeGame() {
        if (screen != Screen.PAUSED) return;
        screen = Screen.PLAYING;
        updateCursor();
        gameLoop.start();
        requestFocusInWindow();
        repaint();
    }

    private void openObjectiveWindow() {
        objectiveWindowOpen = true;
        pressedKeys.clear();
        gameLoop.stop();
        updateCursor();
        repaint();
    }

    private void closeObjectiveWindow() {
        objectiveWindowOpen = false;
        updateCursor();
        if (screen == Screen.PLAYING) gameLoop.start();
        requestFocusInWindow();
        repaint();
    }

    private void togglePause() {
        if (screen == Screen.PLAYING) {
            screen = Screen.PAUSED;
            pressedKeys.clear();
            gameLoop.stop();
            updateCursor();
        } else if (screen == Screen.PAUSED) {
            resumeGame();
        }
        repaint();
    }

    private void handleEscape() {
        if (objectiveWindowOpen) {
            closeObjectiveWindow();
            return;
        }
        if (showTutorialOverlay) {
            skipEntireTutorial();
            return;
        }
        if (screen == Screen.FORGERY) {
            abortForgery();
            return;
        }
        if (screen == Screen.GALLERY && galleryInspectedPainting != null) {
            galleryInspectedPainting = null;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            updateCursor();
            repaint();
            return;
        }
        if (screen == Screen.PLAYING || screen == Screen.PAUSED) togglePause();
        else if (screen == Screen.SETTINGS) {
            if (settingsReturnToPause) {
                settingsReturnToPause = false;
                screen = Screen.PAUSED;
            } else {
                screen = Screen.MENU;
            }
            uiToast = "";
            updateCursor();
            repaint();
        } else if (screen == Screen.LEVEL_SELECT || screen == Screen.SHOP || screen == Screen.CUSTOMIZE
            || screen == Screen.GALLERY) {
            uiToast = "";
            screen = Screen.MENU;
            updateCursor();
            repaint();
        } else if (screen == Screen.VICTORY || screen == Screen.GAME_OVER || screen == Screen.CURATOR_INSPECTION) {
            gameLoop.stop();
            pressedKeys.clear();
            screen = Screen.LEVEL_SELECT;
            updateCursor();
            repaint();
        }
    }

    private void handleClick(int x, int y) {
        if (objectiveWindowOpen) {
            if (OBJECTIVE_CLOSE_BOUNDS.contains(x, y) || !OBJECTIVE_WINDOW_BOUNDS.contains(x, y)) {
                closeObjectiveWindow();
            }
            return;
        }
        if (screen == Screen.MENU) {
            if (MENU_TUTORIAL_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                startTutorialReplay();
                return;
            }
            if (MENU_PLAY_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.LEVEL_SELECT;
                updateCursor();
                repaint();
            } else if (MENU_CUSTOMIZE_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                uiToast = "";
                screen = Screen.CUSTOMIZE;
                updateCursor();
                repaint();
            } else if (MENU_SETTINGS_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                uiToast = "";
                settingsReturnToPause = false;
                screen = Screen.SETTINGS;
                updateCursor();
                repaint();
            } else if (MENU_QUIT_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                System.exit(0);
            } else if (MENU_SHOP_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                uiToast = "";
                screen = Screen.SHOP;
                updateCursor();
                repaint();
            } else if (MENU_GALLERY_BOUNDS.contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                uiToast = "";
                screen = Screen.GALLERY;
                updateCursor();
                repaint();
            }
        } else if (screen == Screen.SHOP) {
            int item = shopItemAt(x, y);
            if (item >= 0) {
                handleShopClick(item);
            } else if (buttonBounds(390, 508).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                handleEscape();
            }
        } else if (screen == Screen.CUSTOMIZE) {
            if (customizeRotateLeftBounds().contains(x, y)) {
                customizePreviewDirection = (customizePreviewDirection + 3) % 4;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            } else if (customizeRotateRightBounds().contains(x, y)) {
                customizePreviewDirection = (customizePreviewDirection + 1) % 4;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            } else if (customizeTabBounds(0).contains(x, y)) {
                customizeTab = 0;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            } else if (customizeTabBounds(1).contains(x, y)) {
                customizeTab = 1;
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            } else {
                int card = customizeCardAt(x, y);
                if (card >= 0) {
                    if (customizeTab == 0) {
                        handleCustomizeClick(card);
                    } else {
                        handleCustomizeAccessoryClick(card);
                    }
                } else if (buttonBounds(390, 508).contains(x, y)) {
                    SoundEffects.play(SoundEffects.Cue.CLICK);
                    handleEscape();
                }
            }
        } else if (screen == Screen.SETTINGS) {
            int row = settingsRowAt(x, y);
            if (row >= 0) {
                handleSettingsClick(row);
            } else if (buttonBounds(390, 508).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                handleEscape();
            }
        } else if (screen == Screen.GALLERY) {
            if (galleryInspectedPainting != null) {
                if (galleryInspectCloseBounds().contains(x, y) || !new Rectangle(150, 35, 660, 530).contains(x, y)) {
                    galleryInspectedPainting = null;
                    SoundEffects.play(SoundEffects.Cue.CLICK);
                    updateCursor();
                    repaint();
                }
            } else {
                int wing = galleryWingTabAt(x, y);
                if (wing >= 0) {
                    gallerySelectedWing = wing;
                    SoundEffects.play(SoundEffects.Cue.CLICK);
                    updateCursor();
                    repaint();
                } else {
                    String clickedPainting = galleryPaintingAt(x, y);
                    if (clickedPainting != null) {
                        galleryInspectedPainting = clickedPainting;
                        SoundEffects.play(SoundEffects.Cue.CLICK);
                        updateCursor();
                        repaint();
                    } else if (buttonBounds(390, 508).contains(x, y)) {
                        SoundEffects.play(SoundEffects.Cue.CLICK);
                        handleEscape();
                    }
                }
            }
        } else if (screen == Screen.LEVEL_SELECT) {
            int clicked = levelAt(x, y);
            if (clicked >= 0) {
                selectedLevel = clicked;
                if (levelManager.isUnlocked(clicked)) {
                    SoundEffects.play(SoundEffects.Cue.CLICK);
                    startSelectedLevel();
                } else {
                    repaint();
                }
            } else if (buttonBounds(390, LEVEL_SELECT_BACK_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                handleEscape();
            }
        } else if (screen == Screen.PLAYING) {
            if (new Rectangle(12, 25, 230, 22).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                openObjectiveWindow();
            }
        } else if (screen == Screen.PAUSED) {
            if (buttonBounds(390, PAUSE_BTN_CONTINUE_Y).contains(x, y)) resumeGame();
            else if (buttonBounds(390, PAUSE_BTN_RESTART_Y).contains(x, y)) startGame();
            else if (buttonBounds(390, PAUSE_BTN_SELECT_Y).contains(x, y)) {
                gameLoop.stop();
                pressedKeys.clear();
                screen = Screen.LEVEL_SELECT;
                updateCursor();
                repaint();
            } else if (buttonBounds(390, PAUSE_BTN_SETTINGS_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                uiToast = "";
                settingsReturnToPause = true;
                screen = Screen.SETTINGS;
                updateCursor();
                repaint();
            }
        } else if (screen == Screen.CURATOR_INSPECTION) {
            if (buttonBounds(390, 508).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.VICTORY;
                updateCursor();
                repaint();
            }
        } else if (screen == Screen.VICTORY) {
            if (buttonBounds(390, VICTORY_NEXT_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                if (levelManager.isUnlocked(selectedLevel + 1)) startGame(selectedLevel + 1);
                else startGame(selectedLevel);
            } else if (buttonBounds(390, VICTORY_REPLAY_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                startGame(selectedLevel);
            } else if (buttonBounds(390, VICTORY_SELECT_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                screen = Screen.LEVEL_SELECT;
                updateCursor();
                repaint();
            }
        } else if (screen == Screen.GAME_OVER) {
            if (buttonBounds(390, GAMEOVER_BTN_RETRY_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                startGame(selectedLevel);
            } else if (buttonBounds(390, GAMEOVER_BTN_SELECT_Y).contains(x, y)) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
                handleEscape();
            }
        }
    }

    private int levelAt(int x, int y) {
        for (int i = 0; i < MuseumLevel.all().size(); i++) {
            java.awt.Rectangle bounds = levelCardBounds(i);
            if (bounds.contains(x, y)) return i;
        }
        return -1;
    }

    private static java.awt.Rectangle levelCardBounds(int index) {
        int column = index % 2;
        int row = index / 2;
        return new java.awt.Rectangle(80 + column * 408, 102 + row * 118, 392, 104);
    }

    private void moveLevelSelection(int amount) {
        if (screen != Screen.LEVEL_SELECT) return;
        int candidate = Math.max(0, Math.min(MuseumLevel.all().size() - 1, selectedLevel + amount));
        if (levelManager.isUnlocked(candidate)) selectedLevel = candidate;
        repaint();
    }

    private void startSelectedLevel() {
        if (levelManager.isUnlocked(selectedLevel)) startGame(selectedLevel);
    }

    private static java.awt.Rectangle buttonBounds(int x, int y) {
        return new java.awt.Rectangle(x, y, 180, 46);
    }

    private void updateGame(double dt) {
        if (world == null) return;
        if (showTutorialOverlay) {
            repaint();
            return;
        }
        if (screen == Screen.FORGERY) {
            updateForgery(dt);
            repaint();
            return;
        }
        if (screen != Screen.PLAYING) return;
        MuseumMap.Painting pending = world.pollForgeryRequest();
        if (pending != null) {
            startForgery(pending);
            repaint();
            return;
        }
        animationFrame++;
        GameWorld.Input input = new GameWorld.Input(
            pressedKeys.contains("up"),
            pressedKeys.contains("down"),
            pressedKeys.contains("left"),
            pressedKeys.contains("right"),
            pressedKeys.contains("sprint"),
            pressedKeys.contains("sneak"),
            pressedKeys.contains("interact"),
            pressedKeys.contains("steal"),
            false,
            false,
            false
        );
        if (input.left != input.right || input.up != input.down) {
            double dx = (input.right ? 1 : 0) - (input.left ? 1 : 0);
            double dy = (input.down ? 1 : 0) - (input.up ? 1 : 0);
            playerDirectionRow = getPlayerDirectionRow(dx, dy);
        }
        world.update(dt, input);
        if (world.isWon()) {
            if (tutorialPractice) {
                tutorialPractice = false;
                levelManager.markTutorialSeen();
                screen = Screen.MENU;
                uiToast = "PRACTICE COMPLETE";
                gameLoop.stop();
                pressedKeys.clear();
                updateCursor();
                repaint();
                return;
            }
            lastResult = levelManager.recordCompletion(world);
            screen = Screen.CURATOR_INSPECTION;
            gameLoop.stop();
            pressedKeys.clear();
            updateCursor();
        } else if (world.isGameOver()) {
            screen = Screen.GAME_OVER;
            gameLoop.stop();
            pressedKeys.clear();
            updateCursor();
        }
        repaint();
    }

    // OOP CONCEPT: POLYMORPHISM (METHOD OVERRIDING)
    // This overrides JPanel's paintComponent method to draw the game's current screen.
    @Override
    // === Rendering and Drawing ===
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int panelW = getWidth();
        int panelH = getHeight();

        // 1. Edge-to-edge dark museum background prevents any raw Swing gray on any resolution
        graphics.setColor(new Color(12, 11, 16));
        graphics.fillRect(0, 0, panelW, panelH);

        // 2. Full-bleed aspect-ratio COVER background for Main Menu & Submenus (no stretching, zero gray borders)
        if ((screen == Screen.MENU || screen == Screen.LEVEL_SELECT || screen == Screen.SETTINGS
                || screen == Screen.SHOP || screen == Screen.CUSTOMIZE || screen == Screen.GALLERY)
                && uiAssets != null && uiAssets.menuBg != null) {
            int bgW = uiAssets.menuBg.getWidth();
            int bgH = uiAssets.menuBg.getHeight();
            double coverScale = Math.max((double) panelW / bgW, (double) panelH / bgH);
            int drawW = (int) Math.ceil(bgW * coverScale);
            int drawH = (int) Math.ceil(bgH * coverScale);
            int drawX = (panelW - drawW) / 2;
            int drawY = (panelH - drawH) / 2;
            Graphics2D bgG = (Graphics2D) graphics.create();
            bgG.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            bgG.drawImage(uiAssets.menuBg, drawX, drawY, drawW, drawH, null);
            bgG.setColor(new Color(8, 10, 15, screen == Screen.MENU ? 85 : 125));
            bgG.fillRect(0, 0, panelW, panelH);
            bgG.dispose();
        }

        Graphics2D g = (Graphics2D) graphics.create();
        double scale = Math.min(panelW / (double) WIDTH, panelH / (double) HEIGHT);
        double offsetX = (panelW - WIDTH * scale) / 2.0;
        double offsetY = (panelH - HEIGHT * scale) / 2.0;
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (screen == Screen.MENU) {
            drawMenu(g);
            if (showTutorialOverlay) drawTutorialOverlay(g);
        }
        else if (screen == Screen.LEVEL_SELECT) drawLevelSelect(g);
        else if (screen == Screen.SHOP) drawShop(g);
        else if (screen == Screen.CUSTOMIZE) drawCustomize(g);
        else if (screen == Screen.SETTINGS) drawSettings(g);
        else if (screen == Screen.GALLERY) drawGallery(g);
        else {
            if (world != null) drawGame(g, world);
            if (screen == Screen.FORGERY) drawForgeryStudio(g);
            else if (screen == Screen.PAUSED) drawOverlay(g, "HEIST PAUSED", "The guards are still on their rounds.", "CONTINUE", "RESTART HEIST", "LEVEL SELECT");
            else if (screen == Screen.CURATOR_INSPECTION) drawCuratorInspection(g);
            else if (screen == Screen.VICTORY) drawVictory(g);
            else if (screen == Screen.GAME_OVER) drawOverlay(g, "HEIST BUSTED", world == null ? "" : world.getEndReason(), "TRY AGAIN", "", "LEVEL SELECT");
            if (objectiveWindowOpen) drawObjectiveWindow(g);
        }
        g.dispose();
    }

    private void drawGame(Graphics2D g, GameWorld game) {
        MuseumMap map = game.getMap();
        int mapW = map.getWidth();
        int mapH = map.getHeight();

        double targetCamX = Math.max(0, Math.min(mapW - WIDTH, game.getPlayerCenterX() - WIDTH / 2.0));
        double targetCamY = Math.max(0, Math.min(mapH - HEIGHT, game.getPlayerCenterY() - HEIGHT / 2.0));

        cameraX += (targetCamX - cameraX) * 0.15;
        cameraY += (targetCamY - cameraY) * 0.15;
        int camX = (int) Math.round(Math.max(0, Math.min(mapW - WIDTH, cameraX)));
        int camY = (int) Math.round(Math.max(0, Math.min(mapH - HEIGHT, cameraY)));

        Graphics2D worldG = (Graphics2D) g.create();
        worldG.translate(-camX, -camY);

        map.draw(worldG, game.getPlayerCenterX(), game.getPlayerCenterY());
        drawDoors(worldG, map.getDoors(), game.getNearbyDoor());
        if (levelManager.isVisionConesEnabled()) {
            drawGuardVision(worldG, game.getGuards());
        }
        drawCameraVision(worldG, game.getCameras());
        drawNoiseIndicators(worldG, game.getNoiseSystem().getEvents());

        for (MuseumLoot item : map.getLoot()) {
            item.draw(worldG, game.isNearLoot(item), animationFrame);
        }

        for (MuseumMap.Painting painting : map.getPaintings()) {
            drawPainting(worldG, painting, painting == game.getActivePainting());
        }
        for (MuseumMap.HideSpot spot : map.getHideSpots()) {
            drawHideSpot(worldG, spot, game.isNear(spot), game.getHidingIn() == spot);
        }
        for (Guard guard : game.getGuards()) drawGuard(worldG, guard);
        drawPlayer(worldG, game);
        drawDistractionEffect(worldG, game);
        drawSmokeScreen(worldG, game);
        if (levelManager.isLightingEnabled()) {
            drawLighting(worldG, game.getPlayerCenterX(), game.getPlayerCenterY(), mapW, mapH);
        }
        worldG.dispose();

        if (screen == Screen.PLAYING) {
            drawPlayerVisionVignette(g, game, camX, camY);
            drawHud(g, game);
            drawMinimap(g, game, camX, camY);
            if (levelManager.isPromptsEnabled()) {
                drawPrompt(g, game);
            }
            if (game.isHidden()) {
                drawHidingStealthVignette(g, game);
            }
        }
    }

    private void drawPlayerVisionVignette(Graphics2D g, GameWorld game, int camX, int camY) {
        float px = (float) (game.getPlayerCenterX() - camX);
        float py = (float) (game.getPlayerCenterY() - camY);
        float radius = 340f;
        RadialGradientPaint vignette = new RadialGradientPaint(
            px, py, radius,
            new float[]{0.0f, 0.45f, 0.80f, 1.0f},
            new Color[]{
                new Color(0, 0, 0, 0),
                new Color(0, 0, 0, 45),
                new Color(4, 6, 12, 165),
                new Color(4, 6, 12, 225)
            }
        );
        g.setPaint(vignette);
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    private void drawGuardVision(Graphics2D g, java.util.List<Guard> guards) {
        for (Guard guard : guards) {
            double angle = guard.getFacingAngle();
            double radius = guard.getVisionRadius();
            double fovDegrees = guard.getVisionHalfAngleDegrees();
            Path2D.Double cone = new Path2D.Double();
            cone.moveTo(guard.centerX(), guard.centerY());
            for (int step = 0; step <= 24; step++) {
                double a = angle - Math.toRadians(fovDegrees) + Math.toRadians(fovDegrees * 2) * step / 24.0;
                java.awt.geom.Point2D.Double endpoint = world.getMap().getVisionEndpoint(
                    guard.centerX(), guard.centerY(), a, radius);
                cone.lineTo(endpoint.x, endpoint.y);
            }
            cone.closePath();

            Guard.DetectionStage stage = guard.getDetectionStage();
            Color fillTint;
            Color borderTint;

            if (guard.getState() == Guard.State.CHASE || stage == Guard.DetectionStage.CHASE) {
                fillTint = new Color(225, 45, 45, 68);
                borderTint = new Color(255, 65, 65, 175);
            } else if (stage == Guard.DetectionStage.ALERT || guard.getState() == Guard.State.ALERT) {
                fillTint = new Color(245, 80, 40, 58);
                borderTint = new Color(255, 105, 50, 160);
            } else if (stage == Guard.DetectionStage.INVESTIGATING || guard.getState() == Guard.State.INSPECT) {
                fillTint = new Color(245, 140, 30, 48);
                borderTint = new Color(255, 165, 45, 145);
            } else if (stage == Guard.DetectionStage.SUSPICIOUS) {
                fillTint = new Color(245, 195, 45, 38);
                borderTint = new Color(255, 215, 65, 130);
            } else {
                fillTint = new Color(238, 205, 110, 24);
                borderTint = new Color(238, 205, 110, 85);
            }

            g.setColor(fillTint);
            g.fill(cone);
            g.setColor(borderTint);
            g.draw(cone);

            // Subtle center flashlight sightline to clearly show looking direction
            java.awt.geom.Point2D.Double centerBeam = world.getMap().getVisionEndpoint(
                guard.centerX(), guard.centerY(), angle, radius * 0.95);
            g.setColor(new Color(borderTint.getRed(), borderTint.getGreen(), borderTint.getBlue(), 60));
            g.drawLine((int) guard.centerX(), (int) guard.centerY(), (int) centerBeam.x, (int) centerBeam.y);
        }
    }

    private void drawCameraVision(Graphics2D g, java.util.List<SecurityCamera> cameras) {
        for (SecurityCamera camera : cameras) {
            double angle = camera.getFacingAngle();
            double radius = camera.getRadius();
            Path2D.Double cone = new Path2D.Double();
            cone.moveTo(camera.getX(), camera.getY());
            for (int step = 0; step <= 24; step++) {
                double a = angle - Math.toRadians(34) + Math.toRadians(68) * step / 24.0;
                java.awt.geom.Point2D.Double endpoint = world.getMap().getVisionEndpoint(
                    camera.getX(), camera.getY(), a, radius);
                cone.lineTo(endpoint.x, endpoint.y);
            }
            cone.closePath();
            boolean disabled = world.getMap().areSecuritySystemsDisabled();
            Color tint = disabled ? new Color(90, 206, 132, 22)
                : camera.isDetecting() ? new Color(222, 44, 49, 64)
                : camera.isTracking() ? new Color(238, 181, 79, 45) : new Color(75, 181, 222, 25);
            g.setColor(tint);
            g.fill(cone);
            g.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 110));
            g.draw(cone);
            int x = (int) camera.getX();
            int y = (int) camera.getY();
            g.setColor(new Color(29, 33, 42));
            g.fillRect(x - 7, y - 5, 14, 10);
            g.setColor(camera.isDetecting() ? new Color(250, 69, 64)
                : camera.isTracking() ? new Color(255, 201, 88)
                : disabled ? new Color(108, 204, 129) : new Color(120, 209, 229));
            g.fillOval(x - 3, y - 3, 6, 6);
            if (camera.isDetecting()) {
                boolean flash = ((animationFrame / 5) % 2) == 0;
                g.setFont(new Font("Monospaced", Font.BOLD, 9));
                g.setColor(flash ? new Color(255, 60, 60) : new Color(255, 200, 70));
                g.drawString("⚠ CCTV ALARM!", x - 35, y - 9);
            }
            if (camera.isTracking()) {
                g.setColor(new Color(32, 34, 39));
                g.fillRect(x - 13, y + 8, 26, 4);
                g.setColor(camera.isDetecting() ? new Color(244, 78, 70) : new Color(247, 198, 93));
                g.fillRect(x - 12, y + 9, (int) (24 * camera.getDetectionProgress()), 2);
            }
        }
    }

    private void drawDoors(Graphics2D g, java.util.List<InteractiveDoor> doors, InteractiveDoor nearbyDoor) {
        for (InteractiveDoor door : doors) {
            int dx = door.getX();
            int dy = door.getY();
            int dw = door.getWidth();
            int dh = door.getHeight();
            boolean horizontal = door.isHorizontal();
            double progress = door.getOpenProgress();

            // Threshold frame beneath doorway
            g.setColor(new Color(42, 34, 28));
            g.fillRect(dx - 1, dy - 1, dw + 2, dh + 2);
            g.setColor(new Color(28, 22, 18));
            g.drawRect(dx - 1, dy - 1, dw + 2, dh + 2);

            // Door Leaf rendering
            if (horizontal) {
                int panelW = (int) Math.round(dw * (1.0 - progress * 0.78));
                int leafX = dx;
                int leafY = dy;
                int leafH = dh;

                // Threshold slat markers
                g.setColor(new Color(75, 58, 45, 120));
                for (int tx = dx + 6; tx < dx + dw - 6; tx += 12) {
                    g.drawLine(tx, dy + 2, tx, dy + dh - 2);
                }

                if (panelW > 2) {
                    g.setColor(new Color(96, 62, 42));
                    g.fillRect(leafX, leafY, panelW, leafH);
                    g.setColor(new Color(138, 92, 62));
                    g.fillRect(leafX + 2, leafY + 2, panelW - 4, leafH - 4);
                    g.setColor(new Color(72, 45, 30));
                    g.drawRect(leafX, leafY, panelW, leafH);

                    // Brass Handle
                    if (panelW > 16) {
                        int hx = leafX + panelW - 12;
                        int hy = leafY + leafH / 2;
                        g.setColor(new Color(245, 205, 95));
                        g.fillOval(hx - 3, hy - 3, 6, 6);
                        g.setColor(new Color(160, 115, 35));
                        g.drawOval(hx - 3, hy - 3, 6, 6);
                    }
                }
            } else {
                int panelH = (int) Math.round(dh * (1.0 - progress * 0.78));
                int leafX = dx;
                int leafY = dy;
                int leafW = dw;

                // Threshold slat markers
                g.setColor(new Color(75, 58, 45, 120));
                for (int ty = dy + 6; ty < dy + dh - 6; ty += 12) {
                    g.drawLine(dx + 2, ty, dx + dw - 2, ty);
                }

                if (panelH > 2) {
                    g.setColor(new Color(96, 62, 42));
                    g.fillRect(leafX, leafY, leafW, panelH);
                    g.setColor(new Color(138, 92, 62));
                    g.fillRect(leafX + 2, leafY + 2, leafW - 4, panelH - 4);
                    g.setColor(new Color(72, 45, 30));
                    g.drawRect(leafX, leafY, leafW, panelH);

                    // Brass Handle
                    if (panelH > 16) {
                        int hx = leafX + leafW / 2;
                        int hy = leafY + panelH - 12;
                        g.setColor(new Color(245, 205, 95));
                        g.fillOval(hx - 3, hy - 3, 6, 6);
                        g.setColor(new Color(160, 115, 35));
                        g.drawOval(hx - 3, hy - 3, 6, 6);
                    }
                }
            }

            // Proximity interaction badge
            if (door == nearbyDoor && levelManager.isPromptsEnabled()) {
                int bob = (int) Math.round(Math.sin(animationFrame * 0.16) * 3);
                int badgeW = 76;
                int badgeH = 20;
                int bx = dx + dw / 2 - badgeW / 2;
                int by = dy - 24 + bob;

                g.setColor(new Color(12, 15, 22, 230));
                g.fillRoundRect(bx, by, badgeW, badgeH, 5, 5);
                g.setColor(new Color(255, 215, 0));
                g.drawRoundRect(bx, by, badgeW, badgeH, 5, 5);

                // [E] Keycap
                int kx = bx + 3;
                int ky = by + 2;
                g.setColor(new Color(210, 165, 60));
                g.fillRoundRect(kx, ky, 15, 15, 3, 3);
                g.setColor(new Color(255, 238, 150));
                g.fillRoundRect(kx + 1, ky + 1, 13, 11, 2, 2);
                g.setColor(new Color(35, 25, 10));
                g.setFont(new Font("Monospaced", Font.BOLD, 9));
                g.drawString("E", kx + 4, ky + 10);

                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                g.setColor(new Color(255, 240, 200));
                g.drawString(door.isOpen() ? "CLOSE" : "DOOR", kx + 20, by + 13);
            }
        }
    }

    private void drawHidingStealthVignette(Graphics2D g, GameWorld game) {
        int w = getWidth();
        int h = getHeight();

        // Screen edge vignette shadow
        for (int layer = 0; layer < 6; layer++) {
            int inset = layer * 18;
            int alpha = 45 - layer * 7;
            g.setColor(new Color(5, 5, 10, Math.max(0, alpha)));
            g.fillRect(0, 0, w, inset + 18);
            g.fillRect(0, h - inset - 18, w, inset + 18);
            g.fillRect(0, 0, inset + 18, h);
            g.fillRect(w - inset - 18, 0, inset + 18, h);
        }

        // Horizontal locker ventilation slat shadows
        g.setColor(new Color(0, 0, 0, 95));
        for (int y = 60; y < 140; y += 14) {
            g.fillRect(0, y, w, 5);
        }
        for (int y = h - 160; y < h - 70; y += 14) {
            g.fillRect(0, y, w, 5);
        }

        // Heartbeat pulse glow
        double pulse = (Math.sin(animationFrame * 0.22) + 1.0) / 2.0;
        int pulseAlpha = (int) (pulse * 35);
        g.setColor(new Color(180, 20, 20, pulseAlpha));
        g.drawRect(4, 4, w - 8, h - 8);
        g.drawRect(8, 8, w - 16, h - 16);

        // Center bottom status badge
        int rw = 290;
        int rh = 28;
        int rx = w / 2 - rw / 2;
        int ry = h - 68;

        g.setColor(new Color(15, 18, 26, 235));
        g.fillRoundRect(rx, ry, rw, rh, 8, 8);
        g.setColor(new Color(119, 232, 160));
        g.drawRoundRect(rx, ry, rw, rh, 8, 8);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(130, 245, 175));
        drawCentered(g, "🕶 CONCEALED IN HIDING SPOT", rx + rw / 2, ry + 13);
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(new Color(200, 220, 210));
        drawCentered(g, "PRESS [E] OR [WASD] TO STEP OUT", rx + rw / 2, ry + 24);
    }

    private void drawNoiseIndicators(Graphics2D g, java.util.List<NoiseSystem.NoiseEvent> events) {
        for (NoiseSystem.NoiseEvent event : events) {
            double progress = 1.0 - event.getProgress();
            int x = (int) Math.round(event.getX());
            int y = (int) Math.round(event.getY());
            double maxR = Math.min(180, event.getRadius() * 0.45);
            int radiusOuter = 8 + (int) (maxR * progress);
            int radiusInner = 4 + (int) (maxR * 0.55 * progress);

            boolean alarm = event.getSource().contains("alarm");
            boolean doorSlam = event.getSource().contains("door") || event.getSource().contains("slam");
            Color baseColor = alarm ? new Color(255, 65, 60)
                : doorSlam ? new Color(255, 145, 45) : new Color(250, 215, 115);

            int alphaOuter = Math.max(0, (int) (140 * (1.0 - progress)));
            int alphaInner = Math.max(0, (int) (90 * (1.0 - progress)));

            // Outer expanding ripple ring
            g.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alphaOuter));
            g.drawOval(x - radiusOuter, y - radiusOuter, radiusOuter * 2, radiusOuter * 2);

            // Inner concentric wave
            if (radiusInner > 2) {
                g.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alphaInner));
                g.drawOval(x - radiusInner, y - radiusInner, radiusInner * 2, radiusInner * 2);
            }

            // Impact center point & source tag
            if (progress < 0.45) {
                g.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 180));
                g.fillOval(x - 3, y - 3, 6, 6);
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                g.setColor(new Color(255, 240, 200, 210));
                g.drawString(event.getSource().toUpperCase(), x + 7, y - 6);
            }
        }
    }

    private void drawPainting(Graphics2D g, MuseumMap.Painting painting, boolean active) {
        int x = painting.getX();
        int y = painting.getY();
        int w = MuseumMap.Painting.WIDTH;
        int h = MuseumMap.Painting.HEIGHT;

        // Ambient radial spotlight pool above and around the painting
        int centerX = x + w / 2;
        int centerY = y + h / 2;
        java.awt.Paint oldPaint = g.getPaint();
        RadialGradientPaint spotlight = new RadialGradientPaint(
            centerX, centerY + 10, 80f,
            new float[]{0.0f, 0.45f, 1.0f},
            new Color[]{new Color(255, 238, 185, 60), new Color(255, 225, 140, 22), new Color(0, 0, 0, 0)}
        );
        g.setPaint(spotlight);
        g.fillOval(centerX - 80, centerY - 45, 160, 120);
        g.setPaint(oldPaint);

        g.setColor(new Color(0, 0, 0, 95));
        g.fillRect(x - 5, y - 4, w + 10, h + 11);
        g.setColor(new Color(92, 54, 37));
        g.fillRect(x - 4, y - 4, w + 8, h + 8);
        g.setColor(new Color(205, 157, 83));
        g.fillRect(x - 2, y - 2, w + 4, h + 4);
        g.setColor(new Color(251, 218, 144));
        g.fillRect(x - 2, y - 2, w + 4, 3);
        if (!painting.isStolen()) {
            int pulse = (int) (130 + 95 * Math.sin(animationFrame * 0.12));
            g.setColor(active ? GOLD : new Color(231, 190, 105, pulse));
            g.drawRect(x - 6, y - 6, w + 12, h + 12);
        }

        // Render artwork canvas: either player's hand-painted fake or original masterpiece
        if (painting.isStolen() && painting.getFakeImage() != null) {
            g.drawImage(painting.getFakeImage(), x, y, w, h, null);
        } else if (painting.getOriginalImage() != null) {
            g.drawImage(painting.getOriginalImage(), x, y, w, h, null);
        } else {
            Color[] skies = {
                new Color(45, 93, 124), new Color(60, 106, 86), new Color(91, 67, 117)
            };
            Color sky = skies[painting.getIndex() % skies.length];
            g.setColor(sky);
            g.fillRect(x, y, w, h);
        }

        // Status badges & Guard inspection indicators
        if (painting.isStolen()) {
            if (painting.isGuardAdmired()) {
                g.setColor(new Color(38, 166, 91));
                g.fillRoundRect(x + w / 2 - 28, y - 14, 56, 12, 4, 4);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                drawCentered(g, "FOOLED " + painting.getQuality() + "%", x + w / 2, y - 5);
            } else if (painting.isGuardAlarmed() || painting.isDiscovered()) {
                g.setColor(new Color(214, 48, 49));
                g.fillRoundRect(x + w / 2 - 26, y - 14, 52, 12, 4, 4);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                drawCentered(g, "ALARM!", x + w / 2, y - 5);
            } else if (painting.isGuardSuspected()) {
                g.setColor(new Color(230, 126, 34));
                g.fillRoundRect(x + w / 2 - 28, y - 14, 56, 12, 4, 4);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                drawCentered(g, "SUSPECT", x + w / 2, y - 5);
            } else {
                g.setColor(new Color(40, 44, 55, 200));
                g.fillRoundRect(x + w / 2 - 22, y - 12, 44, 10, 4, 4);
                g.setColor(new Color(230, 230, 230));
                g.setFont(new Font("Monospaced", Font.BOLD, 7));
                drawCentered(g, "FAKE " + painting.getQuality() + "%", x + w / 2, y - 4);
            }
        } else if (active) {
            int bob = (int) Math.round(Math.sin(animationFrame * 0.16) * 3);
            int badgeW = 72;
            int badgeH = 20;
            int bx = x + w / 2 - badgeW / 2;
            int by = y - 26 + bob;

            // Translucent glowing badge container
            g.setColor(new Color(12, 15, 22, 230));
            g.fillRoundRect(bx, by, badgeW, badgeH, 6, 6);
            g.setColor(new Color(255, 215, 0));
            g.drawRoundRect(bx, by, badgeW, badgeH, 6, 6);

            // Tactile 3D Keycap for [E]
            int kx = bx + 3;
            int ky = by + 2;
            g.setColor(new Color(210, 165, 60));
            g.fillRoundRect(kx, ky, 16, 16, 3, 3);
            g.setColor(new Color(255, 238, 150));
            g.fillRoundRect(kx + 1, ky + 1, 14, 12, 2, 2);
            g.setColor(new Color(35, 25, 10));
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.drawString("E", kx + 4, ky + 11);

            // Action label
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.setColor(new Color(255, 240, 200));
            g.drawString("FORGE", bx + 24, by + 14);
        }
    }

    private void drawDistractionEffect(Graphics2D g, GameWorld game) {
        if (!game.hasDistractionEffect()) return;
        double progress = 1.0 - game.getDistractionEffectProgress();
        int radius = 14 + (int) (progress * 52);
        int x = (int) Math.round(game.getDistractionX());
        int y = (int) Math.round(game.getDistractionY());
        int alpha = Math.max(0, 180 - (int) (progress * 150));
        g.setColor(new Color(246, 213, 143, alpha));
        g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
        g.drawOval(x - radius / 2, y - radius / 2, radius, radius);
        g.setColor(new Color(255, 237, 191, Math.max(0, alpha - 30)));
        g.fillRect(x - 3, y - 3, 6, 6);
    }

    private BufferedImage gameLogoImage;

    private BufferedImage getGameLogoImage() {
        if (gameLogoImage != null) return gameLogoImage;
        String[] candidates = {"assets/logo/paint_heist_logo.png", "../assets/logo/paint_heist_logo.png"};
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    gameLogoImage = ImageIO.read(f);
                    if (gameLogoImage != null) return gameLogoImage;
                } catch (IOException ignored) {}
            }
        }
        return null;
    }

    private BufferedImage[] smokeBombFrames;

    private BufferedImage[] getSmokeBombFrames() {
        if (smokeBombFrames != null) return smokeBombFrames;
        String[] candidates = {"assets/sprites/smoke_bomb_fx.png", "../assets/sprites/smoke_bomb_fx.png"};
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    BufferedImage sheet = ImageIO.read(f);
                    if (sheet != null && sheet.getWidth() >= 4) {
                        int fw = sheet.getWidth() / 4;
                        smokeBombFrames = new BufferedImage[4];
                        for (int i = 0; i < 4; i++) {
                            smokeBombFrames[i] = sheet.getSubimage(i * fw, 0, fw, sheet.getHeight());
                        }
                        return smokeBombFrames;
                    }
                } catch (IOException ignored) {}
            }
        }
        return null;
    }

    private void drawSmokeScreen(Graphics2D g, GameWorld game) {
        if (!game.isSmokeActive()) return;
        double cx = game.getSmokeX();
        double cy = game.getSmokeY();
        double timer = game.getSmokeActiveTimer();
        int baseRadius = 82;

        BufferedImage[] frames = getSmokeBombFrames();
        if (frames != null) {
            int frameIdx = (int) ((animationFrame / 6) % frames.length);
            int drawSize = baseRadius * 2;
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(frames[frameIdx], (int) Math.round(cx - baseRadius), (int) Math.round(cy - baseRadius), drawSize, drawSize, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        } else {
            // Render soft multi-layered swirling smoke cloud puffs
            double t = animationFrame * 0.08;
            for (int i = 0; i < 9; i++) {
                double angle = (i * 2.0 * Math.PI / 9.0) + Math.sin(t + i) * 0.4;
                double dist = 24.0 + Math.cos(t * 0.8 + i * 1.3) * 28.0;
                int px = (int) Math.round(cx + Math.cos(angle) * dist);
                int py = (int) Math.round(cy + Math.sin(angle) * dist);
                int puffR = 38 + (int) (Math.sin(t + i * 2) * 8);

                int alpha = (int) (65 + 30 * Math.sin(t + i));
                g.setColor(new Color(215, 222, 235, Math.min(140, Math.max(30, alpha))));
                g.fillOval(px - puffR, py - puffR, puffR * 2, puffR * 2);
                g.setColor(new Color(110, 120, 138, Math.min(100, Math.max(20, alpha - 25))));
                g.drawOval(px - puffR, py - puffR, puffR * 2, puffR * 2);
            }

            // Inner dense core
            int coreAlpha = Math.min(180, (int) (110 + 40 * Math.sin(t * 1.5)));
            g.setColor(new Color(230, 235, 245, coreAlpha));
            g.fillOval((int) Math.round(cx - 36), (int) Math.round(cy - 36), 72, 72);
        }

        // Outer boundary ring
        g.setColor(new Color(200, 220, 245, 90));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1.0f, new float[]{6f, 6f}, (float) (animationFrame * 0.5)));
        g.drawOval((int) Math.round(cx - baseRadius), (int) Math.round(cy - baseRadius), baseRadius * 2, baseRadius * 2);
        g.setStroke(new BasicStroke(1.0f));

        // Floating tactical smoke countdown label
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(235, 245, 255));
        drawCentered(g, "☁ SMOKE BLIND (" + String.format("%.1f", timer) + "s)", (int) Math.round(cx), (int) Math.round(cy - baseRadius - 6));
    }

    private void drawHideSpot(Graphics2D g, MuseumMap.HideSpot spot, boolean near, boolean occupied) {
        java.awt.Rectangle r = spot.getBounds();
        MuseumProps.drawDropShadow(g, r.x, r.y, r.width, r.height, 0.45f);
        if (!MuseumProps.drawProp(g, MuseumProps.PropType.WARDROBE_OAK, r.x, r.y, r.width, r.height)) {
            g.setColor(new Color(32, 27, 35));
            g.fillRect(r.x + 3, r.y + 5, r.width, r.height);
            g.setColor(new Color(87, 56, 45));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(new Color(153, 101, 61));
            g.fillRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6);
            g.setColor(new Color(62, 47, 43));
            g.fillRect(r.x + 7, r.y + 9, r.width - 14, r.height - 15);
            g.setColor(new Color(218, 176, 106));
            g.fillRect(r.x + 4, r.y + 5, r.width - 8, 3);
        }
        g.setColor(occupied ? new Color(119, 232, 160) : near ? GOLD : new Color(95, 83, 74));
        g.drawRect(r.x - 2, r.y - 2, r.width + 4, r.height + 4);
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(occupied ? new Color(119, 232, 160) : new Color(238, 221, 180));
        g.drawString(occupied ? "HIDDEN" : "HIDE", r.x + 5, r.y + r.height - 4);

        if (near || occupied) {
            int bob = (int) Math.round(Math.sin(animationFrame * 0.16) * 3);
            int badgeW = occupied ? 64 : 62;
            int badgeH = 18;
            int bx = r.x + r.width / 2 - badgeW / 2;
            int by = r.y - 22 + bob;

            g.setColor(new Color(12, 15, 22, 230));
            g.fillRoundRect(bx, by, badgeW, badgeH, 5, 5);
            g.setColor(occupied ? new Color(119, 232, 160) : new Color(255, 215, 0));
            g.drawRoundRect(bx, by, badgeW, badgeH, 5, 5);

            int kx = bx + 3;
            int ky = by + 2;
            g.setColor(new Color(210, 165, 60));
            g.fillRoundRect(kx, ky, 14, 14, 3, 3);
            g.setColor(new Color(255, 238, 150));
            g.fillRoundRect(kx + 1, ky + 1, 12, 10, 2, 2);
            g.setColor(new Color(35, 25, 10));
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.drawString("E", kx + 3, ky + 9);

            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.setColor(new Color(255, 240, 200));
            g.drawString(occupied ? "EXIT" : "HIDE", kx + 18, by + 12);
        }
    }

    private void drawGuard(Graphics2D g, Guard guard) {
        int x = (int) Math.round(guard.getX());
        int y = (int) Math.round(guard.getY());
        boolean chasing = guard.getState() == Guard.State.CHASE;
        Point facing = guard.getFacing();
        int direction = getGuardDirection(facing.x, facing.y);
        int action = !guard.isMoving() ? 0 : chasing ? 2 : 1;
        int ticksPerFrame = action == 0 ? 12 : action == 2 ? 4 : 7;
        int frameCount = GuardSpriteSheetExtractor.getFrameCount(action, direction);
        int frame = guard.isMoving() || action == 0
            ? (int) (animationFrame / ticksPerFrame % frameCount) : 0;
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(x + 2, y + Guard.HEIGHT - 4, Guard.WIDTH - 4, 7);
        g.drawImage(guardSprites[action][direction][frame], x - 4,
            y + Guard.HEIGHT - GUARD_SPRITE_HEIGHT,
            GUARD_SPRITE_WIDTH, GUARD_SPRITE_HEIGHT, null);
        int headY = y + Guard.HEIGHT - GUARD_SPRITE_HEIGHT;

        // --- Overhead Suspicion & Detection Stage Indicator ---
        Guard.DetectionStage stage = guard.getDetectionStage();
        double suspicion = guard.getSuspicion();

        if (!guard.isInspectingArt() && (stage != Guard.DetectionStage.UNAWARE || suspicion > 5.0 || chasing)) {
            int meterW = 32;
            int meterH = 5;
            int meterX = (int) guard.centerX() - meterW / 2;
            int meterY = headY - 10;

            // Background pill
            g.setColor(new Color(15, 12, 20, 220));
            g.fillRoundRect(meterX - 1, meterY - 1, meterW + 2, meterH + 2, 4, 4);

            // Meter fill
            int fillW = (int) Math.round(meterW * (Math.min(100.0, suspicion) / 100.0));
            Color meterColor = (suspicion >= 92.0 || chasing) ? new Color(240, 55, 55)
                : (suspicion >= 60.0) ? new Color(245, 145, 35)
                : (suspicion >= 25.0) ? new Color(250, 205, 55)
                : new Color(180, 220, 120);

            g.setColor(meterColor);
            g.fillRoundRect(meterX, meterY, fillW, meterH, 3, 3);
            g.setColor(new Color(70, 60, 50));
            g.drawRoundRect(meterX - 1, meterY - 1, meterW + 2, meterH + 2, 4, 4);

            // Detection Stage Icon above the meter
            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            if (chasing || stage == Guard.DetectionStage.CHASE) {
                g.setColor(new Color(255, 60, 60));
                drawCentered(g, "!", (int) guard.centerX(), meterY - 4);
            } else if (stage == Guard.DetectionStage.ALERT) {
                g.setColor(new Color(255, 95, 45));
                drawCentered(g, "!", (int) guard.centerX(), meterY - 4);
            } else if (stage == Guard.DetectionStage.INVESTIGATING) {
                g.setColor(new Color(255, 160, 40));
                drawCentered(g, "?", (int) guard.centerX(), meterY - 4);
            } else if (stage == Guard.DetectionStage.SUSPICIOUS) {
                g.setColor(new Color(255, 215, 75));
                drawCentered(g, "?", (int) guard.centerX(), meterY - 4);
            }
        }
        if (guard.isInspectingArt()) {
            int bw = 72;
            int bh = 14;
            boolean showBelow = (headY - 26 < 88);
            int bx = (int) guard.centerX() - bw / 2;
            bx = Math.max(8, Math.min(getWidth() - bw - 8, bx));
            int by = showBelow ? ((int) (guard.getY() + Guard.HEIGHT) + 6) : (headY - 24);

            g.setColor(new Color(18, 16, 24, 230));
            g.fillRoundRect(bx, by, bw, bh, 4, 4);
            g.setColor(new Color(245, 215, 120));
            g.drawRoundRect(bx, by, bw, bh, 4, 4);

            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.setColor(new Color(255, 230, 160));
            drawCentered(g, "🔍 INSPECTING", bx + bw / 2, by + 10);

            // Progress bar below badge
            int barY = by + 16;
            int barW = 60;
            int barH = 4;
            int barX = (int) guard.centerX() - barW / 2;
            barX = Math.max(8, Math.min(getWidth() - barW - 8, barX));
            g.setColor(new Color(30, 26, 38));
            g.fillRect(barX, barY, barW, barH);
            g.setColor(new Color(255, 215, 0));
            int fillW = (int) (barW * guard.getInspectProgress());
            g.fillRect(barX, barY, fillW, barH);
            g.setColor(new Color(140, 110, 50));
            g.drawRect(barX, barY, barW, barH);
        } else if (guard.getSpeechBubbleText() != null) {
            String speech = guard.getSpeechBubbleText();
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            int sw = g.getFontMetrics().stringWidth(speech);
            int bw = sw + 16;
            int bh = 18;
            boolean showBelow = (headY - 24 < 88);
            int bx = (int) guard.centerX() - bw / 2;
            bx = Math.max(8, Math.min(getWidth() - bw - 8, bx));
            int by = showBelow ? ((int) (guard.getY() + Guard.HEIGHT) + 6) : (headY - 24);

            g.setColor(new Color(16, 14, 22, 235));
            g.fillRoundRect(bx, by, bw, bh, 5, 5);
            g.setColor(guard.getSpeechBubbleColor());
            g.drawRoundRect(bx, by, bw, bh, 5, 5);

            // Pointer triangle pointing to guard
            int cx = Math.max(bx + 6, Math.min(bx + bw - 6, (int) guard.centerX()));
            g.setColor(new Color(16, 14, 22, 235));
            if (showBelow) {
                g.fillPolygon(new int[]{cx - 3, cx + 3, cx}, new int[]{by, by, by - 4}, 3);
                g.setColor(guard.getSpeechBubbleColor());
                g.drawLine(cx - 3, by, cx, by - 4);
                g.drawLine(cx + 3, by, cx, by - 4);
            } else {
                g.fillPolygon(new int[]{cx - 3, cx + 3, cx}, new int[]{by + bh, by + bh, by + bh + 4}, 3);
                g.setColor(guard.getSpeechBubbleColor());
                g.drawLine(cx - 3, by + bh, cx, by + bh + 4);
                g.drawLine(cx + 3, by + bh, cx, by + bh + 4);
            }

            drawCentered(g, speech, bx + bw / 2, by + 12);
        }
    }

    private static int getGuardDirection(double facingX, double facingY) {
        if (Math.abs(facingX) > Math.abs(facingY)) return facingX < 0 ? 2 : 3;
        return facingY < 0 ? 1 : 0;
    }

    private static BufferedImage[][][] loadGuardSprites() {
        try {
            BufferedImage[][][] frames = loadGuardSpriteStrips();
            if (frames != null) return frames;
        } catch (IOException exception) {
            // Fall back to the older generated atlas/sheet pipeline below.
        }

        String[] assetNames = {"idle.png", "walk.png", "run.png"};
        BufferedImage[] atlases = new BufferedImage[assetNames.length];
        try {
            for (int i = 0; i < assetNames.length; i++) {
                String assetPath = "assets/sprites/Guard/" + assetNames[i];
                InputStream resource = GamePanel.class.getResourceAsStream("/" + assetPath);
                if (resource != null) {
                    try (InputStream input = resource) {
                        atlases[i] = ImageIO.read(input);
                    }
                } else {
                    atlases[i] = ImageIO.read(findProjectAsset(assetPath));
                }
                if (atlases[i] == null) throw new IOException("Unsupported guard atlas image: " + assetPath);
            }
            return GuardSpriteSheetExtractor.loadAtlases(atlases);
        } catch (IOException exception) {
            String sheetPath = "assets/sprites/Guard/Pixel Guard Animation Sprite Sheet.png";
            try {
                InputStream resource = GamePanel.class.getResourceAsStream("/" + sheetPath);
                if (resource != null) {
                    try (InputStream input = resource) {
                        BufferedImage sheet = ImageIO.read(input);
                        if (sheet == null) throw new IOException("Unsupported guard sprite sheet image.");
                        return GuardSpriteSheetExtractor.loadFrames(sheet);
                    }
                }
                return GuardSpriteSheetExtractor.loadFrames(findProjectAsset(sheetPath));
            } catch (IOException fallbackException) {
                fallbackException.addSuppressed(exception);
                throw new IllegalStateException("Could not load guard sprites from the generated atlases "
                    + "or the original sprite sheet.", fallbackException);
            }
        }
    }

    private static BufferedImage[][][] loadGuardSpriteStrips() throws IOException {
        String[] directionFiles = {
            "Guard Front Walk.png",
            "Guard Back Walk.png",
            "Guard Left Walk.png",
            "Guard Right Walk.png"
        };

        String[] runDirectionFiles = {
            "Guard Front Run.png",
            "Guard Back Run.png",
            "Guard Left Run.png",
            "Guard Right Run.png"
        };

        BufferedImage idleStrip = readGuardSpriteStrip("Guard Idle.png");
        BufferedImage[] walkStrips = new BufferedImage[directionFiles.length];
        BufferedImage[] runStrips = new BufferedImage[runDirectionFiles.length];
        for (int i = 0; i < directionFiles.length; i++) {
            walkStrips[i] = readGuardSpriteStrip(directionFiles[i]);
            runStrips[i] = readGuardSpriteStrip(runDirectionFiles[i]);
        }

        BufferedImage[][][] frames = new BufferedImage[3][4][4];
        for (int direction = 0; direction < 4; direction++) {
            frames[0][direction] = splitGuardSpriteStrip(idleStrip, 4);
            frames[1][direction] = splitGuardSpriteStrip(walkStrips[direction], 4);
            frames[2][direction] = splitGuardSpriteStrip(runStrips[direction], 4);
        }
        return frames;
    }

    private static BufferedImage[] splitGuardSpriteStrip(BufferedImage sheet, int frameCount) throws IOException {
        if (sheet == null) {
            throw new IOException("Guard sprite strip is missing.");
        }
        if (sheet.getWidth() <= 0 || sheet.getHeight() <= 0) {
            throw new IOException("Guard sprite strip dimensions are invalid: "
                + sheet.getWidth() + "x" + sheet.getHeight() + ".");
        }
        int frameWidth = Math.max(1, sheet.getWidth() / frameCount);
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int index = 0; index < frameCount; index++) {
            int left = index * frameWidth;
            int right = (index + 1) * frameWidth;
            frames[index] = sheet.getSubimage(left, 0, right - left, sheet.getHeight());
        }
        return frames;
    }

    private static BufferedImage readGuardSpriteStrip(String fileName) throws IOException {
        String assetPath = "assets/sprites/Guard/" + fileName;
        InputStream resource = GamePanel.class.getResourceAsStream("/" + assetPath);
        if (resource != null) {
            try (InputStream input = resource) {
                BufferedImage image = ImageIO.read(input);
                if (image == null) throw new IOException("Unsupported guard sprite image: " + assetPath);
                return image;
            }
        }

        File spriteFile = findProjectAsset(assetPath);
        BufferedImage image = ImageIO.read(spriteFile);
        if (image == null) {
            throw new IOException("Unsupported guard sprite image: " + spriteFile.getAbsolutePath());
        }
        return image;
    }

    private void drawPlayer(Graphics2D g, GameWorld game) {
        if (game.isHidden()) {
            return;
        }
        BufferedImage frame = getTintedPlayerFrame(getPlayerSpriteFrame(game), levelManager.getSelectedOutfit());
        int drawW = SPRITE_WIDTH;
        int drawH = SPRITE_HEIGHT;
        if (frame != null && frame.getHeight() > 0) {
            drawW = (int) Math.round(SPRITE_HEIGHT * ((double) frame.getWidth() / frame.getHeight()));
        }
        int x = (int) Math.round(game.getPlayerCenterX() - drawW / 2.0);
        int y = (int) Math.round(game.getPlayerBottomY() - drawH);

        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval((int) Math.round(game.getPlayerCenterX() - (SPRITE_WIDTH - 16) / 2.0),
            (int) Math.round(game.getPlayerBottomY() - 8), SPRITE_WIDTH - 16, 7);

        if (game.isSneaking()) {
            Composite previous = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
            g.drawImage(frame, x, y, drawW, drawH, null);
            drawPlayerAccessory(g, x, y, drawW, drawH, levelManager.getSelectedAccessory(), playerDirectionRow);
            g.setComposite(previous);
        } else {
            g.drawImage(frame, x, y, drawW, drawH, null);
            drawPlayerAccessory(g, x, y, drawW, drawH, levelManager.getSelectedAccessory(), playerDirectionRow);
        }

        // CCTV target lock-on warning reticle when spotted
        if (game.isCctvAlarmActive()) {
            boolean flash = ((animationFrame / 5) % 2) == 0;
            g.setColor(flash ? new Color(255, 45, 45, 230) : new Color(220, 30, 30, 150));
            int rx = (int) Math.round(game.getPlayerCenterX() - 16);
            int ry = y - 4;
            int rw = 32;
            int rh = drawH + 8;
            int bLen = 6;
            g.drawLine(rx, ry, rx + bLen, ry);
            g.drawLine(rx, ry, rx, ry + bLen);
            g.drawLine(rx + rw, ry, rx + rw - bLen, ry);
            g.drawLine(rx + rw, ry, rx + rw, ry + bLen);
            g.drawLine(rx, ry + rh, rx + bLen, ry + rh);
            g.drawLine(rx, ry + rh, rx, ry + rh - bLen);
            g.drawLine(rx + rw, ry + rh, rx + rw - bLen, ry + rh);
            g.drawLine(rx + rw, ry + rh, rx + rw, ry + rh - bLen);

            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.setColor(flash ? new Color(255, 75, 75) : new Color(255, 210, 210));
            drawCentered(g, "⚠ CCTV REVEALED", (int) game.getPlayerCenterX(), ry - 4);
        }

        // Stamina gauge beneath player when sprinting, recovering, or exhausted
        if (game.getStamina() < game.getMaxStamina() || game.isExhausted()) {
            int barW = 28;
            int barH = 4;
            int bx = (int) Math.round(game.getPlayerCenterX() - barW / 2.0);
            int by = (int) Math.round(game.getPlayerBottomY() + 4);

            g.setColor(new Color(14, 16, 22, 220));
            g.fillRoundRect(bx - 1, by - 1, barW + 2, barH + 2, 3, 3);

            int fillW = (int) Math.round(barW * (game.getStamina() / game.getMaxStamina()));
            Color stamColor;
            if (game.isExhausted()) {
                boolean flash = ((animationFrame / 4) % 2) == 0;
                stamColor = flash ? new Color(245, 55, 50) : new Color(180, 40, 35);
            } else if (game.getStamina() < 30.0) {
                stamColor = new Color(245, 135, 45);
            } else {
                stamColor = new Color(245, 205, 65);
            }

            g.setColor(stamColor);
            g.fillRoundRect(bx, by, Math.max(0, fillW), barH, 2, 2);
            g.setColor(new Color(70, 60, 50, 180));
            g.drawRoundRect(bx - 1, by - 1, barW + 2, barH + 2, 3, 3);

            if (game.isExhausted()) {
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                g.setColor(new Color(255, 75, 70));
                drawCentered(g, "WINDED!", (int) game.getPlayerCenterX(), by + 13);
            }
        }
    }

    private BufferedImage getPlayerSpriteFrame(GameWorld game) {
        int action;
        int ticksPerFrame;
        if (game.isSprinting()) {
            action = RUN_ACTION;
            ticksPerFrame = 4;
        } else if (game.isSneaking()) {
            action = SNEAK_ACTION;
            ticksPerFrame = 8;
        } else if (game.isMoving()) {
            action = WALK_ACTION;
            ticksPerFrame = 6;
        } else {
            action = IDLE_ACTION;
            ticksPerFrame = 8;
        }

        int frame = (int) (animationFrame / ticksPerFrame % SPRITE_STRIP_FRAME_COUNT);
        return playerSpriteFrames[ACTION_ROW_START[action] + playerDirectionRow][frame];
    }

    private static int getPlayerDirectionRow(double facingX, double facingY) {
        if (Math.abs(facingX) > Math.abs(facingY)) return facingX < 0 ? 2 : 3;
        return facingY < 0 ? 1 : 0;
    }

    private static BufferedImage[][] loadPlayerVariantFrames(String folder) {
        try {
            BufferedImage[] idleFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Idle.png"));
            BufferedImage[] frontWalkFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Front Walk.png"));
            BufferedImage[] backWalkFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Back.png"));
            BufferedImage[] leftWalkFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Left Walk.png"));
            BufferedImage[] rightWalkFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Right Walk.png"));
            BufferedImage[] frontRunFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Front Run.png"));
            BufferedImage[] backRunFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Back Run.png"));
            BufferedImage[] leftRunFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Left Run.png"));
            BufferedImage[] rightRunFrames = splitSpriteStrip(readVariantSpriteSheet(folder, "Right Run.png"));

            BufferedImage[][] frames = new BufferedImage[SPRITE_ROWS][SPRITE_COLUMNS];
            BufferedImage[][] directionalWalkFrames = {
                buildAnimationFrames(frontWalkFrames),
                buildAnimationFrames(backWalkFrames),
                buildAnimationFrames(leftWalkFrames),
                buildAnimationFrames(rightWalkFrames)
            };
            BufferedImage[][] directionalRunFrames = {
                buildAnimationFrames(frontRunFrames),
                buildAnimationFrames(backRunFrames),
                buildAnimationFrames(leftRunFrames),
                buildAnimationFrames(rightRunFrames)
            };
            for (int direction = 0; direction < 4; direction++) {
                frames[ACTION_ROW_START[IDLE_ACTION] + direction] = buildAnimationFrames(idleFrames);
            }
            for (int action = WALK_ACTION; action < ACTION_ROW_START.length; action++) {
                BufferedImage[][] actionFrames = action == RUN_ACTION ? directionalRunFrames : directionalWalkFrames;
                for (int direction = 0; direction < 4; direction++) {
                    frames[ACTION_ROW_START[action] + direction] = actionFrames[direction];
                }
            }
            return frames;
        } catch (IOException ignored) {
            return null;
        }
    }

    private static BufferedImage readVariantSpriteSheet(String folder, String fileName) throws IOException {
        String[] candidates = {
            "assets/sprites/" + folder + "/" + fileName,
            "../assets/sprites/" + folder + "/" + fileName
        };
        for (String path : candidates) {
            File file = new File(path);
            if (file.exists()) {
                BufferedImage img = ImageIO.read(file);
                if (img != null) return img;
            }
        }
        throw new IOException("Missing variant sprite: " + folder + "/" + fileName);
    }

    private static BufferedImage[][] loadPlayerSpriteFrames() {
        try {
            BufferedImage[] idleFrames = splitSpriteStrip(readPlayerSpriteSheet("Idle.png", "PainterThief_Idle_-Sheet-removebg-preview.png"));
            BufferedImage[] frontWalkFrames = splitSpriteStrip(readPlayerSpriteSheet("Front Walk.png"));
            BufferedImage[] backWalkFrames = splitSpriteStrip(readPlayerSpriteSheet("Back.png"));
            BufferedImage[] leftWalkFrames = splitSpriteStrip(readPlayerSpriteSheet("Left Walk.png", "Left walk.png"));
            BufferedImage[] rightWalkFrames = splitSpriteStrip(readPlayerSpriteSheet("Right Walk.png"));

            BufferedImage[] frontRunFrames = splitSpriteStrip(readPlayerSpriteSheet(
                "Front Run.png", "PainterThief_Front.png", "Front Walk.png"));
            BufferedImage[] backRunFrames = splitSpriteStrip(readPlayerSpriteSheet(
                "Back Run.png", "PainterThief-Sheet-removebg-preview.png", "Back.png"));
            BufferedImage[] leftRunFrames = splitSpriteStrip(readPlayerSpriteSheet(
                "Left Run.png", "PainterThief-_Left_running_-removebg-preview.png", "Left Walk.png", "Left walk.png"));
            BufferedImage[] rightRunFrames = splitSpriteStrip(readPlayerSpriteSheet(
                "Right Run.png", "Painter_Right_Running_-removebg-preview.png", "Right Walk.png"));

            BufferedImage[][] frames = new BufferedImage[SPRITE_ROWS][SPRITE_COLUMNS];
            BufferedImage[][] directionalWalkFrames = {
                buildAnimationFrames(frontWalkFrames),
                buildAnimationFrames(backWalkFrames),
                buildAnimationFrames(leftWalkFrames),
                buildAnimationFrames(rightWalkFrames)
            };
            BufferedImage[][] directionalRunFrames = {
                buildAnimationFrames(frontRunFrames),
                buildAnimationFrames(backRunFrames),
                buildAnimationFrames(leftRunFrames),
                buildAnimationFrames(rightRunFrames)
            };

            for (int direction = 0; direction < 4; direction++) {
                frames[ACTION_ROW_START[IDLE_ACTION] + direction] = buildAnimationFrames(idleFrames);
                frames[ACTION_ROW_START[WALK_ACTION] + direction] = directionalWalkFrames[direction];
                frames[ACTION_ROW_START[RUN_ACTION] + direction] = directionalRunFrames[direction];
                frames[ACTION_ROW_START[SNEAK_ACTION] + direction] = directionalWalkFrames[direction];
            }
            return frames;
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Could not load the thief sprites. Make sure the files in assets/sprites/thief are present "
                    + "(Front Walk.png, Back.png, Left Walk.png, Right Walk.png, Idle.png).",
                exception);
        }
    }

    private static BufferedImage[] splitSpriteStrip(BufferedImage sheet) throws IOException {
        int frameCount = SPRITE_STRIP_FRAME_COUNT;
        if (sheet.getWidth() < frameCount || sheet.getHeight() <= 0) {
            throw new IOException("Unexpected thief sprite strip dimensions: "
                + sheet.getWidth() + "x" + sheet.getHeight() + ".");
        }
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int index = 0; index < frameCount; index++) {
            int left = index * sheet.getWidth() / frameCount;
            int right = (index + 1) * sheet.getWidth() / frameCount;
            frames[index] = sheet.getSubimage(left, 0, right - left, sheet.getHeight());
        }
        return frames;
    }

    private static BufferedImage[] buildAnimationFrames(BufferedImage[] frames) {
        BufferedImage[] animationFrames = new BufferedImage[SPRITE_COLUMNS];
        int sourceCount = Math.max(1, frames.length);
        for (int index = 0; index < SPRITE_COLUMNS; index++) {
            animationFrames[index] = frames[Math.min(index, sourceCount - 1)];
        }
        return animationFrames;
    }

    private static BufferedImage readPlayerSpriteSheet(String... candidateNames) throws IOException {
        IOException lastError = null;
        for (String fileName : candidateNames) {
            try {
                return readPlayerSpriteSheetSingle(fileName);
            } catch (IOException exception) {
                lastError = exception;
            }
        }
        throw lastError != null ? lastError : new IOException("No sprite sheet candidates provided.");
    }

    private static BufferedImage readPlayerSpriteSheetSingle(String fileName) throws IOException {
        String assetPath = "assets/sprites/thief/" + fileName;
        File spriteFile = findProjectAssetFrom(new File("").getAbsoluteFile().toPath(), assetPath);
        if (spriteFile == null) {
            try {
                Path classLocation = Paths.get(GamePanel.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
                if (!java.nio.file.Files.isDirectory(classLocation)) {
                    classLocation = classLocation.getParent();
                }
                spriteFile = findProjectAssetFrom(classLocation, assetPath);
            } catch (URISyntaxException exception) {
                throw new IOException("Could not locate project sprites from the game classes.", exception);
            }
        }

        BufferedImage image;
        if (spriteFile != null) {
            image = ImageIO.read(spriteFile);
            if (image == null) {
                throw new IOException("Unsupported thief sprite sheet image: " + spriteFile.getAbsolutePath());
            }
        } else {
            String resourcePath = "/" + assetPath;
            try (InputStream resource = GamePanel.class.getResourceAsStream(resourcePath)) {
                if (resource == null) throw new IOException("Game sprite not found: " + assetPath);
                image = ImageIO.read(resource);
                if (image == null) throw new IOException("Unsupported thief sprite sheet image: " + resourcePath);
            }
        }

        BufferedImage argbImage = new BufferedImage(
            image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = argbImage.createGraphics();
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        return argbImage;
    }

    private static File findProjectAsset(String relativePath) throws IOException {
        File asset = findProjectAssetFrom(new File("").getAbsoluteFile().toPath(), relativePath);
        if (asset != null) return asset;

        try {
            Path classLocation = Paths.get(GamePanel.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            if (!java.nio.file.Files.isDirectory(classLocation)) {
                classLocation = classLocation.getParent();
            }
            asset = findProjectAssetFrom(classLocation, relativePath);
            if (asset != null) return asset;
        } catch (URISyntaxException exception) {
            throw new IOException("Could not locate project assets from the game classes.", exception);
        }

        throw new IOException("Game asset not found: " + relativePath
            + " (searched the working directory and game class ancestors).");
    }

    private static File findProjectAssetFrom(Path directory, String relativePath) {
        for (Path current = directory; current != null; current = current.getParent()) {
            File candidate = current.resolve(relativePath).toFile();
            if (candidate.isFile()) return candidate;
        }
        return null;
    }

    private void drawLighting(Graphics2D g, double x, double y, int mapW, int mapH) {
        java.awt.Rectangle playArea = new java.awt.Rectangle(0, 0, mapW, mapH);
        g.setColor(new Color(8, 10, 18, 68));
        g.fill(playArea);
        float radius = 520f;
        g.setPaint(new RadialGradientPaint(
            new Point((int) x, (int) y), radius,
            new float[]{0f, 0.32f, 0.72f, 1f},
            new Color[]{
                new Color(8, 10, 18, 0),
                new Color(8, 10, 18, 10),
                new Color(8, 10, 18, 65),
                new Color(8, 10, 18, 145)
            }
        ));
        g.fill(playArea);
    }

    private void drawHud(Graphics2D g, GameWorld game) {
        // High alert screen vignette pulse
        if (game.getSuspicion() >= 50) {
            double pulse = (Math.sin(animationFrame * 0.15) + 1.0) / 2.0;
            int alpha = (int) (18 + 45 * pulse * (game.getSuspicion() - 50) / 50.0);
            g.setColor(new Color(220, 20, 30, alpha));
            g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);
            g.drawRect(1, 1, WIDTH - 3, HEIGHT - 3);
            g.drawRect(2, 2, WIDTH - 5, HEIGHT - 5);
        }

        // --- Simplified Sleek Top HUD Bar (Obsidian Glass Strip) ---
        int hudH = 52;
        g.setPaint(new GradientPaint(0, 0, new Color(14, 16, 22, 245), 0, hudH, new Color(9, 11, 16, 250)));
        g.fillRect(0, 0, WIDTH, hudH);

        // Refined hairline gold divider
        g.setColor(new Color(36, 30, 22));
        g.fillRect(0, hudH - 2, WIDTH, 2);
        g.setPaint(new GradientPaint(0, hudH - 2, new Color(215, 185, 95, 200), WIDTH / 2, hudH - 2, new Color(140, 105, 50, 140)));
        g.fillRect(0, hudH - 2, WIDTH, 1);
        g.setColor(new Color(6, 7, 10, 180));
        g.fillRect(0, hudH, WIDTH, 1);

        // ==========================================
        // 1. ZONE 1 (LEFT): Mission & Objective
        // ==========================================
        String levelName = world != null && world.getLevel() != null ? world.getLevel().getName().toUpperCase() : "GALLERY";
        if (levelName.length() > 22) levelName = levelName.substring(0, 20) + "..";
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(255, 220, 130));
        g.drawString(levelName, 18, 17);
        int lvlW = g.getFontMetrics().stringWidth(levelName);

        // Subtle infiltration status dot & label
        int statusX = 26 + lvlW;
        Color statusDotColor = game.getSuspicion() == 0 ? new Color(46, 204, 113)
            : game.getSuspicion() < 60 ? new Color(241, 196, 15) : new Color(231, 76, 60);
        g.setColor(statusDotColor);
        g.fillOval(statusX, 10, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(175, 185, 205));
        String statusText = game.getSuspicion() == 0 ? "INFILTRATING"
            : game.getSuspicion() < 60 ? "INVESTIGATING" : "HIGH ALERT";
        g.drawString(statusText, statusX + 10, 16);

        // Objective line
        boolean allStolen = game.getStolenCount() == game.getTargetCount();
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        if (allStolen) {
            double pulse = (Math.sin(animationFrame * 0.2) + 1.0) / 2.0;
            g.setColor(new Color(130 + (int)(125 * pulse), 255, 150));
            g.drawString("★ ESCAPE TO EXIT!", 18, 38);
        } else {
            g.setColor(Color.WHITE);
            g.drawString("FORGE & SWAP ARTWORK", 18, 38);
            int infoX = 188;
            g.setColor(new Color(225, 181, 100));
            g.fillOval(infoX, 28, 12, 12);
            g.setColor(new Color(20, 20, 26));
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.drawString("i", infoX + 4, 37);
        }

        // Compact Satchel Badge
        int objTextW = g.getFontMetrics().stringWidth(allStolen ? "★ ESCAPE TO EXIT!" : "FORGE & SWAP ARTWORK");
        int satchelBadgeX = 26 + objTextW;
        int satchelBadgeW = 104;
        int satchelBadgeH = 18;
        int satchelBadgeY = 25;

        g.setColor(new Color(22, 26, 36, 220));
        g.fillRoundRect(satchelBadgeX, satchelBadgeY, satchelBadgeW, satchelBadgeH, 4, 4);
        g.setColor(allStolen ? new Color(52, 199, 89, 180) : new Color(60, 70, 90));
        g.drawRoundRect(satchelBadgeX, satchelBadgeY, satchelBadgeW, satchelBadgeH, 4, 4);

        // Draw small canvas frame icon inside badge
        int cvX = satchelBadgeX + 6;
        int cvY = satchelBadgeY + 4;
        g.setColor(new Color(180, 140, 70));
        g.drawRect(cvX, cvY, 11, 8);
        g.setColor(allStolen ? new Color(52, 199, 89) : new Color(245, 215, 120));
        g.fillRect(cvX + 2, cvY + 2, 8, 5);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(allStolen ? new Color(130, 240, 160) : new Color(245, 215, 120));
        String satchelStr = (allStolen ? "✓ " : "") + game.getStolenCount() + "/" + game.getTargetCount() + " SWAPPED";
        g.drawString(satchelStr, cvX + 15, satchelBadgeY + 12);

        // ==========================================
        // 2. ZONE 2 (CENTER): Time & Suspicion Capsule
        // ==========================================
        int capX = 368;
        int capY = 7;
        int capW = 294;
        int capH = 38;
        g.setColor(new Color(20, 24, 34, 230));
        g.fillRoundRect(capX, capY, capW, capH, 6, 6);
        g.setColor(new Color(50, 60, 80, 180));
        g.drawRoundRect(capX, capY, capW, capH, 6, 6);

        // --- Left side: Chronometer ---
        boolean lowTime = game.getTimeLeft() < 30;
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(lowTime ? new Color(255, 140, 140) : new Color(175, 185, 205));
        g.drawString("TIME", capX + 10, capY + 13);

        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(lowTime ? new Color(255, 85, 75) : new Color(140, 235, 165));
        String timeStr = String.format("%02d:%02d", game.getTimeLeft() / 60, game.getTimeLeft() % 60);
        g.drawString(timeStr, capX + 10, capY + 31);

        // Vertical divider inside capsule
        g.setColor(new Color(45, 55, 75, 160));
        g.drawLine(capX + 68, capY + 6, capX + 68, capY + capH - 6);

        // --- Right side: Suspicion Meter ---
        int suspAreaX = capX + 78;
        String alert = game.isCctvAlarmActive() ? "CCTV ALARM!" : game.getAlertStatus();
        Color alertColor = game.isCctvAlarmActive()
            ? (((animationFrame / 5) % 2 == 0) ? new Color(255, 45, 45) : new Color(255, 160, 40))
            : alert.equals("CALM") ? new Color(70, 220, 130)
            : alert.equals("CHASE") ? new Color(255, 75, 75) : new Color(255, 185, 45);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(200, 210, 225));
        g.drawString("SUSPICION " + game.getSuspicion() + "%", suspAreaX, capY + 13);

        int meterTotalW = 10 * (18 + 2) - 2; // 198px
        g.setColor(alertColor);
        int alertW = g.getFontMetrics().stringWidth("[" + alert + "]");
        g.drawString("[" + alert + "]", suspAreaX + meterTotalW - alertW, capY + 13);

        // 10-Segment LED Meter
        int segments = 10;
        int lit = (int) Math.round(game.getSuspicion() / 10.0);
        int segW = 18;
        int segH = 9;
        int segGap = 2;
        int barY = capY + 19;
        for (int i = 0; i < segments; i++) {
            int sx = suspAreaX + i * (segW + segGap);
            if (i < lit) {
                Color c = i < 3 ? new Color(46, 204, 113) : i < 6 ? new Color(241, 196, 15) : new Color(231, 76, 60);
                g.setColor(c);
                g.fillRoundRect(sx, barY, segW, segH, 2, 2);
            } else {
                g.setColor(new Color(32, 38, 50, 160));
                g.fillRoundRect(sx, barY, segW, segH, 2, 2);
            }
            g.setColor(new Color(15, 18, 25));
            g.drawRoundRect(sx, barY, segW, segH, 2, 2);
        }

        // ==========================================
        // 3. ZONE 3 (RIGHT): Tactical Equipment Dock
        // ==========================================
        int eqX = 672;
        int eqY = 7;
        int eqW = 272;
        int eqH = 38;
        g.setColor(new Color(20, 24, 34, 230));
        g.fillRoundRect(eqX, eqY, eqW, eqH, 6, 6);
        g.setColor(new Color(50, 60, 80, 180));
        g.drawRoundRect(eqX, eqY, eqW, eqH, 6, 6);

        // Distraction Coin Slot
        double distCd = game.getDistractionCooldown();
        boolean coinReady = distCd <= 0;
        int coinSize = 16;
        int cx = eqX + 10;
        int cy = eqY + 11;
        g.setColor(coinReady ? new Color(255, 215, 0) : new Color(130, 135, 145));
        g.fillOval(cx, cy, coinSize, coinSize);
        g.setColor(coinReady ? new Color(210, 165, 20) : new Color(90, 95, 105));
        g.drawOval(cx, cy, coinSize, coinSize);
        g.setColor(new Color(20, 18, 12));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        drawCentered(g, "¢", cx + coinSize / 2, cy + 12);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(coinReady ? new Color(130, 240, 160) : new Color(200, 190, 205));
        String coinStr = coinReady ? "Q: COIN READY" : "Q: " + (int) Math.ceil(distCd) + "s CD";
        g.drawString(coinStr, eqX + 32, eqY + 23);

        // Vertical divider inside equipment dock
        g.setColor(new Color(45, 55, 75, 160));
        g.drawLine(eqX + 130, eqY + 6, eqX + 130, eqY + eqH - 6);

        // Secondary Utility / Noise Slot
        int utilX = eqX + 140;
        if (game.hasSmokeBomb()) {
            boolean active = game.isSmokeActive();
            int bombs = game.getSmokeBombsRemaining();
            // Draw clean smoke puff icon
            g.setColor(active ? new Color(110, 235, 255) : new Color(190, 195, 205));
            g.fillOval(utilX, eqY + 15, 7, 7);
            g.fillOval(utilX + 4, eqY + 12, 8, 8);
            g.fillOval(utilX + 8, eqY + 15, 7, 7);

            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            if (active) {
                g.setColor(new Color(110, 235, 255));
                g.drawString("1: " + String.format("%.1f", game.getSmokeActiveTimer()) + "s", utilX + 20, eqY + 23);
            } else if (bombs > 0) {
                g.setColor(new Color(245, 215, 120));
                g.drawString("G/1: SMOKE x" + bombs, utilX + 20, eqY + 23);
            } else {
                g.setColor(new Color(150, 140, 145));
                g.drawString("G/1: EMPTY", utilX + 20, eqY + 23);
            }
        } else {
            int noises = game.getNoiseSystem().getEvents().size();
            Color spkCol = noises == 0 ? new Color(140, 150, 165) : new Color(255, 180, 90);
            g.setColor(spkCol);
            // Draw clean speaker icon
            int spkX = utilX;
            int spkY = eqY + 13;
            g.fillRect(spkX, spkY + 3, 3, 5);
            g.fillPolygon(new int[]{spkX + 3, spkX + 7, spkX + 7, spkX + 3},
                          new int[]{spkY + 3, spkY, spkY + 10, spkY + 7}, 4);
            if (noises > 0) {
                g.drawArc(spkX + 7, spkY + 1, 6, 8, -60, 120);
            }

            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.setColor(spkCol);
            g.drawString(noises == 0 ? "NOISE: QUIET" : "NOISE: " + noises + " HEARD", utilX + 18, eqY + 23);
        }

        // Tactical passive loadout chips (below top bar on left)
        int chipX = 18;
        int chipY = 58;
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        if (game.hasSilentShoes()) {
            drawTacticalChip(g, "👟 SILENT SOLES", chipX, chipY, new Color(46, 204, 113));
            chipX += 105;
        }
        if (game.hasLockpickKit()) {
            drawTacticalChip(g, "🔑 LOCKPICK KIT", chipX, chipY, new Color(241, 196, 15));
            chipX += 105;
        }
        if (game.hasQuickDrawBrush()) {
            drawTacticalChip(g, "🖌 QUICK-DRAW", chipX, chipY, new Color(52, 152, 219));
            chipX += 95;
        }
        if (game.hasDistractionDevice()) {
            drawTacticalChip(g, "🎯 LONG PITCH", chipX, chipY, new Color(155, 89, 182));
            chipX += 95;
        }

        // Valuables HUD indicator on the bottom left
        int totalLoot = game.getMap() != null ? game.getMap().getLoot().size() : 0;
        if (totalLoot > 0) {
            int lootX = 16;
            int lootY = HEIGHT - 46;
            int lootW = 165;
            int lootH = 34;
            g.setColor(new Color(18, 22, 32, 230));
            g.fillRoundRect(lootX, lootY, lootW, lootH, 6, 6);
            g.setColor(new Color(215, 175, 75));
            g.drawRoundRect(lootX, lootY, lootW, lootH, 6, 6);

            // Gold chalice mini icon
            g.setColor(new Color(255, 215, 65));
            g.fillOval(lootX + 8, lootY + 8, 14, 10);
            g.fillRect(lootX + 13, lootY + 16, 4, 8);
            g.fillRect(lootX + 9, lootY + 22, 12, 3);

            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.setColor(new Color(245, 215, 120));
            g.drawString("VALUABLES: $" + game.getBonusLootMoney(), lootX + 28, lootY + 15);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.setColor(new Color(180, 190, 205));
            g.drawString("LOOTED " + game.getStolenLootCount() + "/" + totalLoot, lootX + 28, lootY + 27);
        }
    }

    private void drawTacticalChip(Graphics2D g, String label, int x, int y, Color accent) {
        int w = g.getFontMetrics().stringWidth(label) + 12;
        int h = 16;
        g.setColor(new Color(14, 18, 26, 210));
        g.fillRoundRect(x, y, w, h, 4, 4);
        g.setColor(accent);
        g.drawRoundRect(x, y, w, h, 4, 4);
        g.setColor(new Color(240, 245, 255));
        g.drawString(label, x + 6, y + 11);
    }

    private void drawMinimap(Graphics2D g, GameWorld game, int camX, int camY) {
        int mmX = 798;
        int mmY = 58;
        int mmW = 146;
        int mmH = 92;

        java.awt.Shape oldClip = g.getClip();
        g.clip(new java.awt.geom.RoundRectangle2D.Double(mmX, mmY, mmW, mmH, 8, 8));

        try {
            // Blueprint backing
            g.setColor(new Color(10, 20, 36, 225));
            g.fillRoundRect(mmX, mmY, mmW, mmH, 8, 8);

            // Blueprint grid pattern
            g.setColor(new Color(28, 70, 115, 45));
            for (int x = mmX + 10; x < mmX + mmW; x += 12) {
                g.drawLine(x, mmY, x, mmY + mmH);
            }
            for (int y = mmY + 10; y < mmY + mmH; y += 12) {
                g.drawLine(mmX, y, mmX + mmW, y);
            }

            // Mini header
            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            g.setColor(new Color(110, 200, 255));
            g.drawString("RADAR // BLUEPRINT", mmX + 8, mmY + 11);

            MuseumMap map = game.getMap();
            if (map != null) {
                int mapW = map.getWidth();
                int mapH = map.getHeight();

                // Coordinate scaling
                double sx = (double) (mmW - 12) / mapW;
                double sy = (double) (mmH - 18) / mapH;
                int offX = mmX + 6;
                int offY = mmY + 14;

                // Draw Solids (Walls)
                g.setColor(new Color(40, 90, 150, 180));
                for (Rectangle solid : map.getSolids()) {
                    int bx = offX + (int) (solid.x * sx);
                    int by = offY + (int) (solid.y * sy);
                    int bw = Math.max(2, (int) (solid.width * sx));
                    int bh = Math.max(2, (int) (solid.height * sy));
                    g.fillRect(bx, by, bw, bh);
                }

                // Draw Exits
                g.setColor(new Color(46, 204, 113));
                for (Rectangle exit : map.getExits()) {
                    int ex = offX + (int) (exit.x * sx);
                    int ey = offY + (int) (exit.y * sy);
                    g.fillRect(ex, ey, Math.max(3, (int) (exit.width * sx)), Math.max(3, (int) (exit.height * sy)));
                }

                // Draw Doors on minimap
                for (InteractiveDoor door : map.getDoors()) {
                    int dmx = offX + (int) (door.getX() * sx);
                    int dmy = offY + (int) (door.getY() * sy);
                    int dmw = Math.max(2, (int) (door.getWidth() * sx));
                    int dmh = Math.max(2, (int) (door.getHeight() * sy));
                    g.setColor(door.isOpen() ? new Color(110, 210, 255, 140) : new Color(225, 175, 95, 220));
                    g.fillRect(dmx, dmy, dmw, dmh);
                }

                // Draw Loot (Valuables)
                for (MuseumLoot item : map.getLoot()) {
                    if (!item.isCollected()) {
                        int lx = offX + (int) ((item.getX() + item.getWidth() / 2.0) * sx);
                        int ly = offY + (int) ((item.getY() + item.getHeight() / 2.0) * sy);
                        g.setColor(new Color(255, 230, 90));
                        g.fillRect(lx - 1, ly - 1, 2, 2);
                    }
                }

                // Draw Paintings (red before copying, green when done copying)
                for (MuseumMap.Painting p : map.getPaintings()) {
                    int px = offX + (int) ((p.getX() + MuseumMap.Painting.WIDTH / 2.0) * sx);
                    int py = offY + (int) ((p.getY() + MuseumMap.Painting.HEIGHT / 2.0) * sy);
                    if (p.isCopied() || p.isStolen()) {
                        g.setColor(new Color(46, 204, 113));
                    } else {
                        g.setColor(new Color(235, 65, 65));
                    }
                    g.fillOval(px - 2, py - 2, 4, 4);
                }

                // Draw Exit in distinct cyan color
                g.setColor(new Color(65, 215, 255));
                for (Rectangle exit : map.getExits()) {
                    int ex = offX + (int) (exit.getCenterX() * sx);
                    int ey = offY + (int) (exit.getCenterY() * sy);
                    g.fillRect(ex - 2, ey - 2, 5, 5);
                }

                // Draw Guards
                for (Guard guard : game.getGuards()) {
                    int gx = offX + (int) (guard.centerX() * sx);
                    int gy = offY + (int) (guard.centerY() * sy);
                    boolean alert = guard.getState() == Guard.State.CHASE;
                    g.setColor(alert ? new Color(255, 60, 60) : new Color(245, 170, 50));
                    g.fillOval(gx - 2, gy - 2, 4, 4);

                    // Fixed Vision cone pointer: use exact facing angle (never raw multiplied coordinates)
                    double angle = guard.getFacingAngle();
                    int fx = (int) Math.round(Math.cos(angle) * 5);
                    int fy = (int) Math.round(Math.sin(angle) * 5);
                    g.drawLine(gx, gy, gx + fx, gy + fy);
                }

                // Draw Cameras
                for (SecurityCamera cam : game.getCameras()) {
                    int cx = offX + (int) (cam.getX() * sx);
                    int cy = offY + (int) (cam.getY() * sy);
                    g.setColor(new Color(75, 200, 240));
                    g.fillOval(cx - 1, cy - 1, 3, 3);
                    double camAngle = cam.getFacingAngle();
                    g.setColor(new Color(75, 200, 240, 120));
                    g.drawLine(cx, cy, (int)(cx + Math.cos(camAngle) * 4), (int)(cy + Math.sin(camAngle) * 4));
                }

                // Camera Viewport box on Radar
                g.setColor(new Color(120, 200, 255, 110));
                int cvx = offX + (int) (camX * sx);
                int cvy = offY + (int) (camY * sy);
                int cvw = Math.max(4, (int) (WIDTH * sx));
                int cvh = Math.max(4, (int) (HEIGHT * sy));
                g.drawRect(cvx, cvy, cvw, cvh);

                // Draw Player Blip
                int plX = offX + (int) (game.getPlayerCenterX() * sx);
                int plY = offY + (int) (game.getPlayerCenterY() * sy);
                if (game.isCctvAlarmActive()) {
                    int pingR = (int) ((animationFrame * 0.4) % 12) + 3;
                    g.setColor(new Color(255, 45, 45, 190));
                    g.drawOval(plX - pingR, plY - pingR, pingR * 2, pingR * 2);
                    g.setColor(new Color(255, 60, 60));
                    g.drawLine(plX - 5, plY, plX + 5, plY);
                    g.drawLine(plX, plY - 5, plX, plY + 5);
                }
                g.setColor(game.isCctvAlarmActive() ? new Color(255, 65, 65) : Color.WHITE);
                g.fillOval(plX - 2, plY - 2, 5, 5);

                // Sonar Radar sweep circle
                double sweep = (animationFrame * 0.08) % (Math.PI * 2);
                int sweepLen = 18;
                g.setColor(new Color(80, 210, 255, 75));
                g.drawLine(plX, plY, (int) (plX + Math.cos(sweep) * sweepLen), (int) (plY + Math.sin(sweep) * sweepLen));
            }
        } finally {
            g.setClip(oldClip);
        }

        // Radar corner frame
        g.setColor(new Color(50, 140, 215, 170));
        g.drawRoundRect(mmX, mmY, mmW, mmH, 8, 8);
    }

    private void drawPrompt(Graphics2D g, GameWorld game) {
        String prompt = game.getPrompt();
        if (prompt.isEmpty()) return;
        int w = 520;
        int x = (WIDTH - w) / 2;
        int y = HEIGHT - 54;

        // Dark frosted glass pill backing
        g.setColor(new Color(12, 14, 20, 240));
        g.fillRoundRect(x, y, w, 38, 12, 12);

        // Gold beveled border
        g.setColor(new Color(215, 170, 85));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, 38, 12, 12);
        g.setStroke(new BasicStroke(1.0f));

        // Floating tactile Keycap icon for [E] if present
        if (prompt.startsWith("E  ")) {
            int kx = x + 16;
            int ky = y + 8;
            g.setColor(new Color(210, 165, 60));
            g.fillRoundRect(kx, ky, 24, 22, 5, 5);
            g.setColor(new Color(255, 238, 150));
            g.fillRoundRect(kx + 1, ky + 1, 22, 18, 4, 4);
            g.setColor(new Color(35, 25, 10));
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.drawString("E", kx + 8, ky + 15);

            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            g.setColor(new Color(255, 245, 220));
            g.drawString(prompt.substring(3).trim(), kx + 34, y + 24);
        } else {
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(new Color(255, 242, 215));
            drawCentered(g, prompt, WIDTH / 2, y + 24);
        }

        if (game.getCopyProgress() > 0 && game.getCopyProgress() < 100) {
            g.setColor(new Color(36, 40, 52));
            g.fillRoundRect(x + 14, y + 31, w - 28, 4, 2, 2);
            g.setColor(new Color(97, 202, 143));
            g.fillRoundRect(x + 14, y + 31, (w - 28) * game.getCopyProgress() / 100, 4, 2, 2);
        }
    }

    private void drawMenu(Graphics2D g) {
        if (uiAssets != null && uiAssets.menuBg != null) {
            // Ornate gold filigree frame framing the interactive menu content
            g.setColor(new Color(177, 133, 78, 175));
            g.drawRect(22, 22, WIDTH - 44, HEIGHT - 44);
            g.setColor(new Color(225, 181, 100, 85));
            g.drawRect(26, 26, WIDTH - 52, HEIGHT - 52);
        } else {
            drawBackdrop(g);
            drawMuseumEmblem(g);
        }
        drawImageButton(g, uiAssets.btnShop, MENU_SHOP_BOUNDS, "SHOP", true);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(231, 190, 105));
        drawCentered(g, "CREDITS: " + levelManager.getTotalRewards(), MENU_SHOP_BOUNDS.x + MENU_SHOP_BOUNDS.width / 2, MENU_SHOP_BOUNDS.y + MENU_SHOP_BOUNDS.height + 15);
        drawBadgeButton(g, uiAssets.frameBadge, MENU_GALLERY_BOUNDS, "GALLERY");

        BufferedImage logo = getGameLogoImage();
        if (logo != null) {
            int maxW = 360;
            int maxH = 110;
            double scale = Math.min((double) maxW / logo.getWidth(), (double) maxH / logo.getHeight());
            int lw = Math.max(1, (int) Math.round(logo.getWidth() * scale));
            int lh = Math.max(1, (int) Math.round(logo.getHeight() * scale));
            g.drawImage(logo, (WIDTH - lw) / 2, 18 + (maxH - lh) / 2, lw, lh, null);
        } else {
            g.setFont(new Font("Monospaced", Font.BOLD, 44));
            g.setColor(new Color(12, 10, 16, 190));
            drawCentered(g, "PAINTHEIST", WIDTH / 2 + 2, 95);
            g.setColor(new Color(255, 219, 142));
            drawCentered(g, "PAINTHEIST", WIDTH / 2, 92);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(new Color(12, 10, 16, 190));
        drawCentered(g, "THE QUIETEST HEIST LEAVES THE BEST STORY", WIDTH / 2 + 1, 121);
        g.setColor(new Color(232, 224, 232));
        drawCentered(g, "THE QUIETEST HEIST LEAVES THE BEST STORY", WIDTH / 2, 120);

        drawImageButton(g, uiAssets.btnPlay, MENU_PLAY_BOUNDS, "PLAY", true);
        drawImageButton(g, uiAssets.btnCustomize, MENU_CUSTOMIZE_BOUNDS, "CUSTOMIZE", false);
        drawImageButton(g, uiAssets.btnSettings, MENU_SETTINGS_BOUNDS, "SETTINGS", false);
        drawImageButton(g, uiAssets.btnQuit, MENU_QUIT_BOUNDS, "QUIT", false);
        drawButton(g, "TUTORIAL", MENU_TUTORIAL_BOUNDS.x, MENU_TUTORIAL_BOUNDS.y, MENU_TUTORIAL_BOUNDS.contains(hoverX, hoverY));
        drawMenuVolumeControl(g);

        g.setColor(new Color(10, 12, 18, 175));
        g.fillRoundRect(WIDTH / 2 - 205, 578, 410, 22, 8, 8);
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(215, 206, 212));
        drawCentered(g, "F11 TO TOGGLE FULL SCREEN   |   404Tulog Productions", WIDTH / 2, 593);
    }

    private void drawMenuVolumeControl(Graphics2D g) {
        Rectangle speaker = MENU_SPEAKER_BOUNDS;
        boolean muted = SoundEffects.isMuted();
        g.setColor(new Color(28, 25, 34, 230));
        g.fillRoundRect(speaker.x, speaker.y, speaker.width, speaker.height, 8, 8);
        g.setColor(MENU_SPEAKER_BOUNDS.contains(hoverX, hoverY) || draggingVolume
            ? new Color(255, 219, 142)
            : (muted ? new Color(150, 140, 150) : new Color(225, 181, 100)));
        g.drawRoundRect(speaker.x, speaker.y, speaker.width, speaker.height, 8, 8);

        int cx = speaker.x + speaker.width / 2;
        int cy = speaker.y + speaker.height / 2;
        g.setColor(muted ? new Color(150, 140, 150) : new Color(225, 181, 100));
        g.fillRect(cx - 8, cy - 5, 6, 10);
        int[] coneX = {cx - 3, cx + 5, cx + 5, cx - 3};
        int[] coneY = {cy - 5, cy - 10, cy + 10, cy + 5};
        g.fillPolygon(coneX, coneY, 4);
        if (!muted) {
            g.drawArc(cx + 2, cy - 8, 13, 16, -55, 110);
            g.drawArc(cx + 4, cy - 12, 18, 24, -55, 110);
        } else {
            g.setStroke(new BasicStroke(2.5f));
            g.drawLine(cx + 1, cy - 9, cx + 14, cy + 9);
            g.drawLine(cx + 14, cy - 9, cx + 1, cy + 9);
        }

        Rectangle track = MENU_VOLUME_TRACK_BOUNDS;
        g.setColor(new Color(75, 68, 80));
        g.fillRoundRect(track.x, track.y, track.width, track.height, 6, 6);
        float volume = Math.max(0.0f, Math.min(1.0f, SoundEffects.getVolume()));
        int fillHeight = (int) Math.round(track.height * volume);
        int fillY = track.y + track.height - fillHeight;
        g.setColor(muted ? new Color(120, 112, 120) : new Color(225, 181, 100));
        g.fillRoundRect(track.x, fillY, track.width, fillHeight, 6, 6);
        g.setColor(new Color(255, 219, 142));
        g.fillOval(track.x - 6, fillY - 6, track.width + 12, 12);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(muted ? new Color(150, 140, 150) : new Color(255, 219, 142));
        drawCentered(g, muted ? "MUTE" : (int) Math.round(SoundEffects.getVolume() * 100) + "%",
            track.x + track.width / 2, track.y - 10);
    }

    private void updateMenuVolume(int y) {
        Rectangle track = MENU_VOLUME_TRACK_BOUNDS;
        float value = (float) ((track.y + track.height - y) / (double) track.height);
        SoundEffects.setVolume(Math.max(0.0f, Math.min(1.0f, value)));
    }

    private void drawLevelSelect(Graphics2D g) {
        drawBackdrop(g);

        // Header Title
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(255, 222, 140));
        drawCentered(g, "EXHIBITION HEIST DOSSIER", WIDTH / 2, 46);

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(195, 185, 205));
        drawCentered(g, "Select target exhibition wing. Bypass guards, secure loot & forge masterworks.", WIDTH / 2, 68);

        // Heist Credits Badge Pill (Top-Right)
        int credW = 190, credH = 22;
        int credX = WIDTH - credW - 48, credY = 34;
        g.setColor(new Color(24, 22, 32, 230));
        g.fillRoundRect(credX, credY, credW, credH, 8, 8);
        g.setColor(new Color(180, 140, 70));
        g.drawRoundRect(credX, credY, credW, credH, 8, 8);
        g.setColor(new Color(255, 215, 0));
        g.fillOval(credX + 8, credY + 3, 16, 16);
        g.setColor(new Color(40, 30, 10));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.drawString("¢", credX + 13, credY + 15);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 235, 175));
        g.drawString("CREDITS: " + levelManager.getTotalRewards() + " CR", credX + 30, credY + 16);

        // Level Cards (5 levels + 1 classified contract slot)
        for (int i = 0; i < 6; i++) {
            Rectangle card = levelCardBounds(i);
            boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);
            boolean selected = (i == selectedLevel);

            if (i < MuseumLevel.all().size()) {
                MuseumLevel level = MuseumLevel.get(i);
                boolean unlocked = levelManager.isUnlocked(i);
                int bestScore = levelManager.getBestScore(i);
                int bestTime = levelManager.getBestTime(i);
                boolean completed = bestScore > 0;

                // Card background & borders
                g.setColor(selected ? new Color(58, 46, 38) : hovered ? new Color(38, 34, 46) : new Color(24, 22, 30));
                g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                g.setColor(selected ? GOLD : hovered ? new Color(220, 180, 95) : unlocked ? (completed ? new Color(110, 160, 120) : new Color(90, 75, 65)) : new Color(50, 46, 55));
                g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                // Selected corner accents
                if (selected) {
                    drawCornerFiligree(g, card.x + 8, card.y + 8, false, false);
                    drawCornerFiligree(g, card.x + card.width - 8, card.y + 8, true, false);
                    drawCornerFiligree(g, card.x + 8, card.y + card.height - 8, false, true);
                    drawCornerFiligree(g, card.x + card.width - 8, card.y + card.height - 8, true, true);
                }

                // Left: Illustrated Museum Blueprint Thumbnail
                drawMuseumThumbnail(g, i, card.x + 8, card.y + 8, 90, card.height - 16, unlocked);

                // Right: Dossier Details
                int tx = card.x + 108;
                int ty = card.y;

                // Title
                g.setFont(new Font("Monospaced", Font.BOLD, 13));
                g.setColor(unlocked ? (selected ? new Color(255, 235, 175) : new Color(255, 222, 150)) : new Color(125, 120, 132));
                g.drawString((i + 1) + ". " + level.getName().toUpperCase(), tx, ty + 19);

                // Security Tier Chip & Targets
                if (unlocked) {
                    drawSecurityChip(g, i, level.getDifficulty(), tx, ty + 24);

                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(210, 205, 225));
                    int badgeX = tx + 124;
                    g.drawString(level.getPaintingCount() + "P  •  " + level.getLoot().size() + "L  •  " + level.getGuards().size() + "G", badgeX, ty + 35);
                } else {
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(220, 110, 110));
                    g.drawString("[SECURITY LOCKDOWN]", tx, ty + 35);
                }

                // Challenge / Intel snippet (2-line word wrap, no '...' truncation)
                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(unlocked ? new Color(188, 182, 200) : new Color(110, 105, 115));
                String challenge = level.getChallenge();
                int maxLineW = card.width - 118;
                java.awt.FontMetrics cfm = g.getFontMetrics();
                String line1 = challenge;
                String line2 = "";
                if (cfm.stringWidth(challenge) > maxLineW) {
                    int split = challenge.length();
                    while (split > 0 && cfm.stringWidth(challenge.substring(0, split)) > maxLineW) {
                        split--;
                    }
                    int spaceIdx = challenge.lastIndexOf(' ', split);
                    if (spaceIdx > 10) split = spaceIdx;
                    line1 = challenge.substring(0, split).trim();
                    line2 = challenge.substring(split).trim();
                }
                g.drawString(line1, tx, ty + 51);
                if (!line2.isEmpty()) {
                    g.drawString(line2, tx, ty + 62);
                }

                // Status / Performance record
                if (completed) {
                    // Star rating
                    int stars = bestScore >= 4500 ? 3 : bestScore >= 2500 ? 2 : 1;
                    g.setColor(new Color(255, 215, 0));
                    g.setFont(new Font("Monospaced", Font.BOLD, 11));
                    String starStr = stars == 3 ? "★★★" : stars == 2 ? "★★☆" : "★☆☆";
                    g.drawString(starStr, tx, ty + 82);

                    // Rank Pill Badge
                    String rank = bestScore >= 4500 ? "RANK S" : bestScore >= 3000 ? "RANK A" : "RANK B";
                    Color rCol = bestScore >= 4500 ? new Color(255, 215, 70) : new Color(100, 230, 150);
                    int rw = 48, rh = 14;
                    int rx = tx + 36, ry = ty + 71;
                    g.setColor(new Color(15, 28, 20));
                    g.fillRoundRect(rx, ry, rw, rh, 4, 4);
                    g.setColor(rCol);
                    g.drawRoundRect(rx, ry, rw, rh, 4, 4);
                    g.setFont(new Font("Monospaced", Font.BOLD, 8));
                    drawCentered(g, rank, rx + rw / 2, ry + 10);

                    // Record stats
                    g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                    g.setColor(new Color(230, 215, 175));
                    g.drawString(bestTime / 60 + ":" + String.format("%02d", bestTime % 60) + " (" + bestScore + " PTS)", rx + rw + 8, ty + 82);
                } else if (unlocked) {
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(selected ? new Color(255, 215, 90) : new Color(120, 225, 160));
                    g.drawString("INFILTRATION READY • [ENTER]", tx, ty + 82);
                } else {
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(140, 135, 145));
                    g.drawString("CLEAR WING " + i + " TO INFILTRATE", tx, ty + 82);
                }
            } else {
                // Card 5: Classified Contract / Special Ops Slot
                g.setColor(new Color(20, 18, 26));
                g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                g.setColor(new Color(75, 45, 50));
                g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                // Left classified icon
                int tx = card.x + 8, ty = card.y + 8, tw = 90, th = card.height - 16;
                g.setColor(new Color(14, 12, 18));
                g.fillRoundRect(tx, ty, tw, th, 6, 6);
                g.setColor(new Color(120, 45, 55));
                g.drawRoundRect(tx, ty, tw, th, 6, 6);
                g.setFont(new Font("Monospaced", Font.BOLD, 22));
                g.setColor(new Color(210, 60, 75));
                drawCentered(g, "☣", tx + tw / 2, ty + th / 2 - 4);
                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                g.setColor(new Color(220, 80, 95));
                drawCentered(g, "RESTRICTED", tx + tw / 2, ty + th - 10);

                // Right text
                int rx = card.x + 108;
                g.setFont(new Font("Monospaced", Font.BOLD, 12));
                g.setColor(new Color(240, 130, 130));
                g.drawString("6. CLASSIFIED // PHANTOM PROTOCOL", rx, card.y + 20);

                g.setFont(new Font("Monospaced", Font.BOLD, 9));
                g.setColor(new Color(200, 75, 85));
                g.drawString("[★ SPECIAL OPS LOCKED]", rx, card.y + 38);

                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(new Color(155, 140, 150));
                g.drawString("Master all 5 museum wings to unlock", rx, card.y + 56);
                g.drawString("midnight phantom contract trials.", rx, card.y + 70);

                g.setColor(new Color(175, 100, 110));
                g.drawString("🔒 REQUIRES 5/5 WINGS CLEARED", rx, card.y + 86);
            }
        }

        // Interactive BACK button
        drawButton(g, "BACK", 390, LEVEL_SELECT_BACK_Y, false);
        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(175, 168, 185));
        drawCentered(g, "[WASD / ARROWS] SELECT EXHIBITION   •   [ENTER] INFILTRATE   •   [ESC] RETURN", WIDTH / 2, 532);
    }

    private void drawSecurityChip(Graphics2D g, int levelIndex, String diff, int x, int y) {
        Color c;
        String label;
        switch (levelIndex) {
            case 0: c = new Color(75, 220, 135); label = "★ CASUAL PATROL"; break;
            case 1: c = new Color(75, 205, 240); label = "★★ SURVEILLANCE"; break;
            case 2: c = new Color(245, 180, 65); label = "★★★ LASER MATRIX"; break;
            case 3: c = new Color(245, 135, 55); label = "★★★★ ANCIENT VAULT"; break;
            default: c = new Color(245, 75, 75); label = "★★★★★ APEX DEFENSE"; break;
        }
        int w = 114, h = 14;
        g.setColor(new Color(18, 22, 28));
        g.fillRoundRect(x, y, w, h, 4, 4);
        g.setColor(c);
        g.drawRoundRect(x, y, w, h, 4, 4);
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        drawCentered(g, label, x + w / 2, y + 10);
    }

    private void drawMuseumThumbnail(Graphics2D g, int levelIndex, int tx, int ty, int tw, int th, boolean unlocked) {
        if (uiAssets != null && uiAssets.stageThumbnails != null
                && levelIndex >= 0 && levelIndex < uiAssets.stageThumbnails.length
                && uiAssets.stageThumbnails[levelIndex] != null) {
            BufferedImage thumb = uiAssets.stageThumbnails[levelIndex];
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.min((double) tw / thumb.getWidth(), (double) th / thumb.getHeight());
            int dw = Math.max(1, (int) Math.round(thumb.getWidth() * scale));
            int dh = Math.max(1, (int) Math.round(thumb.getHeight() * scale));
            int dx = tx + (tw - dw) / 2;
            int dy = ty + (th - dh) / 2;
            g.drawImage(thumb, dx, dy, dw, dh, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);

            if (!unlocked) {
                g.setColor(new Color(10, 10, 14, 175));
                g.fillRoundRect(tx, ty, tw, th, 6, 6);
                g.setFont(new Font("Monospaced", Font.BOLD, 10));
                g.setColor(new Color(220, 110, 110));
                drawCentered(g, "LOCKED", tx + tw / 2, ty + th / 2 + 4);
            }
            return;
        }

        java.awt.Shape oldClip = g.getClip();
        g.clip(new RoundRectangle2D.Float(tx, ty, tw, th, 6, 6));

        if (levelIndex == 0) {
            // The Classic Gallery: Warm mahogany wall, marble columns, Mona Lisa frame, velvet rope
            g.setPaint(new GradientPaint(tx, ty, new Color(55, 34, 25), tx, ty + th, new Color(28, 16, 12)));
            g.fillRect(tx, ty, tw, th);
            // Terracotta floor
            g.setColor(new Color(75, 45, 30));
            g.fillRect(tx, ty + th - 22, tw, 22);
            g.setColor(new Color(50, 30, 20));
            for (int x = tx + 10; x < tx + tw; x += 15) g.drawLine(x, ty + th - 22, x, ty + th);
            // Two White Marble Columns
            g.setColor(new Color(225, 220, 210));
            g.fillRect(tx + 4, ty + 10, 10, th - 32);
            g.fillRect(tx + tw - 14, ty + 10, 10, th - 32);
            g.setColor(new Color(180, 175, 165));
            g.drawRect(tx + 4, ty + 10, 10, th - 32);
            g.drawRect(tx + tw - 14, ty + 10, 10, th - 32);
            // Centerpiece: Gold Framed Mona Lisa Canvas
            int fx = tx + 28, fy = ty + 12, fw = 34, fh = 42;
            g.setColor(new Color(215, 175, 75));
            g.fillRect(fx, fy, fw, fh);
            g.setColor(new Color(140, 100, 35));
            g.drawRect(fx, fy, fw, fh);
            // Painting canvas
            g.setColor(new Color(36, 42, 34));
            g.fillRect(fx + 3, fy + 3, fw - 6, fh - 6);
            // Renaissance portrait head & veil
            g.setColor(new Color(210, 175, 140));
            g.fillOval(fx + 12, fy + 8, 10, 12);
            g.setColor(new Color(20, 18, 16));
            g.fillOval(fx + 10, fy + 6, 14, 10);
            g.fillRect(fx + 9, fy + 18, 16, 14);
            // Velvet Rope
            g.setColor(new Color(190, 30, 45));
            g.setStroke(new BasicStroke(1.5f));
            g.drawArc(tx + 6, ty + th - 26, tw - 12, 16, 190, 160);
            g.setStroke(new BasicStroke(1.0f));
        } else if (levelIndex == 1) {
            // The Grand Museum: Midnight Prussian blue, checkered marble, Starry Night, security camera
            g.setPaint(new GradientPaint(tx, ty, new Color(18, 28, 48), tx, ty + th, new Color(10, 14, 24)));
            g.fillRect(tx, ty, tw, th);
            // Marble checkered floor
            for (int r = 0; r < 2; r++) {
                for (int c = 0; c < 6; c++) {
                    g.setColor((r + c) % 2 == 0 ? new Color(200, 205, 215) : new Color(30, 35, 45));
                    g.fillRect(tx + c * 15, ty + th - 20 + r * 10, 15, 10);
                }
            }
            // Blue spotlight cone
            g.setPaint(new GradientPaint(tx + tw / 2, ty, new Color(80, 170, 255, 70), tx + tw / 2, ty + th - 18, new Color(80, 170, 255, 0)));
            int[] sx = {tx + tw / 2 - 8, tx + tw / 2 + 8, tx + tw - 12, tx + 12};
            int[] sy = {ty, ty, ty + th - 18, ty + th - 18};
            g.fillPolygon(sx, sy, 4);
            // Centerpiece: Starry Night Frame
            int fx = tx + 24, fy = ty + 14, fw = 42, fh = 32;
            g.setColor(new Color(215, 175, 75));
            g.fillRect(fx, fy, fw, fh);
            g.setColor(new Color(15, 25, 60));
            g.fillRect(fx + 3, fy + 3, fw - 6, fh - 6);
            // Swirls & Moon
            g.setColor(new Color(255, 220, 80));
            g.fillOval(fx + fw - 12, fy + 5, 6, 6);
            g.setColor(new Color(90, 180, 255));
            g.drawArc(fx + 6, fy + 12, 18, 10, 0, 180);
            g.setColor(new Color(255, 230, 120));
            g.drawArc(fx + 16, fy + 14, 16, 8, 40, 160);
            // Top-Right Surveillance Camera
            g.setColor(new Color(45, 55, 70));
            g.fillRect(tx + tw - 16, ty + 4, 12, 8);
            g.setColor(new Color(0, 230, 255));
            g.fillOval(tx + tw - 18, ty + 8, 4, 4);
        } else if (levelIndex == 2) {
            // The Royal Exhibition: Crimson damask wall, velvet carpet, golden crown under cloche, laser beams
            g.setPaint(new GradientPaint(tx, ty, new Color(68, 14, 22), tx, ty + th, new Color(32, 6, 10)));
            g.fillRect(tx, ty, tw, th);
            // Scarlet carpet runner
            g.setColor(new Color(160, 20, 35));
            g.fillRect(tx + 18, ty + th - 24, tw - 36, 24);
            g.setColor(new Color(230, 180, 70));
            g.drawLine(tx + 18, ty + th - 24, tx + 18, ty + th);
            g.drawLine(tx + tw - 18, ty + th - 24, tx + tw - 18, ty + th);
            // Pedestal with Gold Crown
            g.setColor(new Color(85, 70, 50));
            g.fillRect(tx + tw / 2 - 14, ty + th - 38, 28, 16);
            // Glass Cloche Dome
            g.setColor(new Color(220, 240, 255, 90));
            g.fillArc(tx + tw / 2 - 12, ty + th - 52, 24, 28, 0, 180);
            // Golden Crown inside
            g.setColor(new Color(255, 215, 0));
            int[] cx = {tx + tw / 2 - 8, tx + tw / 2 - 8, tx + tw / 2 - 4, tx + tw / 2, tx + tw / 2 + 4, tx + tw / 2 + 8, tx + tw / 2 + 8};
            int[] cy = {ty + th - 38, ty + th - 44, ty + th - 41, ty + th - 46, ty + th - 41, ty + th - 44, ty + th - 38};
            g.fillPolygon(cx, cy, 7);
            // Ruby jewel
            g.setColor(new Color(255, 30, 50));
            g.fillOval(tx + tw / 2 - 2, ty + th - 41, 4, 4);
            // Red laser tripwires crossing
            g.setColor(new Color(255, 40, 40, 200));
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(tx + 6, ty + 12, tx + tw - 6, ty + th - 28);
            g.drawLine(tx + tw - 6, ty + 16, tx + 6, ty + th - 24);
            g.setStroke(new BasicStroke(1.0f));
        } else if (levelIndex == 3) {
            // The Museum of Ancient Art: Egyptian sandstone wall, pillars, gold sarcophagus silhouette, torches
            g.setPaint(new GradientPaint(tx, ty, new Color(72, 52, 28), tx, ty + th, new Color(38, 26, 12)));
            g.fillRect(tx, ty, tw, th);
            // Stone slab floor
            g.setColor(new Color(95, 75, 45));
            g.fillRect(tx, ty + th - 20, tw, 20);
            g.setColor(new Color(45, 35, 20));
            for (int x = tx + 14; x < tx + tw; x += 22) g.drawLine(x, ty + th - 20, x, ty + th);
            // Sandstone Pylon Columns
            g.setColor(new Color(110, 85, 50));
            g.fillRect(tx + 4, ty + 6, 12, th - 26);
            g.fillRect(tx + tw - 16, ty + 6, 12, th - 26);
            // Hieroglyphic rings
            g.setColor(new Color(60, 45, 25));
            g.drawLine(tx + 4, ty + 18, tx + 16, ty + 18);
            g.drawLine(tx + 4, ty + 32, tx + 16, ty + 32);
            g.drawLine(tx + tw - 16, ty + 18, tx + tw - 4, ty + 18);
            g.drawLine(tx + tw - 16, ty + 32, tx + tw - 4, ty + 32);
            // Golden Sarcophagus Silhouette
            int sx = tx + tw / 2 - 11, sy = ty + 12, sw = 22, sh = th - 32;
            g.setColor(new Color(225, 180, 50));
            g.fillRoundRect(sx, sy, sw, sh, 10, 10);
            g.setColor(new Color(40, 180, 200));
            g.fillRect(sx + 3, sy + 16, sw - 6, 4);
            g.fillRect(sx + 3, sy + 26, sw - 6, 4);
            // Pharaoh eye / nemes
            g.setColor(new Color(50, 35, 15));
            g.fillOval(sx + 6, sy + 6, 10, 6);
            // Torch flames
            g.setColor(new Color(255, 160, 30, 220));
            g.fillOval(tx + 8, ty + 12, 6, 9);
            g.fillOval(tx + tw - 14, ty + 12, 6, 9);
        } else {
            // The National Art Museum: High-tech cyber vault, blast doors, cyan laser grid, master diamond
            g.setPaint(new GradientPaint(tx, ty, new Color(18, 22, 32), tx, ty + th, new Color(8, 10, 16)));
            g.fillRect(tx, ty, tw, th);
            // Heavy steel vault blast door frame
            g.setColor(new Color(45, 55, 75));
            g.drawRect(tx + 4, ty + 4, tw - 8, th - 8);
            g.drawRect(tx + 8, ty + 8, tw - 16, th - 16);
            // Biometric Cyan Laser Grid
            g.setColor(new Color(0, 220, 255, 160));
            for (int y = ty + 16; y < ty + th - 12; y += 14) g.drawLine(tx + 10, y, tx + tw - 10, y);
            for (int x = tx + 18; x < tx + tw - 10; x += 18) g.drawLine(x, ty + 10, x, ty + th - 10);
            // Floating Master Diamond
            int mx = tx + tw / 2, my = ty + th / 2;
            int[] dx = {mx, mx + 10, mx, mx - 10};
            int[] dy = {my - 12, my, my + 12, my};
            g.setColor(new Color(180, 245, 255));
            g.fillPolygon(dx, dy, 4);
            g.setColor(new Color(255, 255, 255));
            g.drawPolygon(dx, dy, 4);
            // Diamond glint sparkle
            g.fillRect(mx - 1, my - 14, 2, 6);
            g.fillRect(mx - 1, my + 8, 2, 6);
            g.fillRect(mx - 14, my - 1, 6, 2);
            g.fillRect(mx + 8, my - 1, 6, 2);
        }

        // Locked overlay
        if (!unlocked) {
            g.setColor(new Color(8, 10, 16, 210));
            g.fillRect(tx, ty, tw, th);
            // Steel security grate bars
            g.setColor(new Color(75, 80, 95));
            for (int x = tx + 14; x < tx + tw; x += 16) g.drawLine(x, ty, x, ty + th);
            // Heavy Brass Padlock
            int lx = tx + tw / 2, ly = ty + th / 2;
            g.setColor(new Color(200, 195, 210));
            g.drawArc(lx - 9, ly - 16, 18, 18, 0, 180);
            g.setColor(new Color(215, 175, 60));
            g.fillRoundRect(lx - 12, ly - 6, 24, 20, 4, 4);
            g.setColor(new Color(130, 95, 25));
            g.drawRoundRect(lx - 12, ly - 6, 24, 20, 4, 4);
            // Keyhole
            g.setColor(new Color(30, 20, 10));
            g.fillOval(lx - 2, ly - 1, 4, 4);
            g.fillRect(lx - 1, ly + 2, 2, 5);
        }

        // Outer border
        g.setClip(oldClip);
        g.setColor(unlocked ? new Color(175, 138, 75) : new Color(75, 68, 75));
        g.drawRoundRect(tx, ty, tw, th, 6, 6);
    }

    private Rectangle shopTabEquipmentBounds() {
        return new Rectangle(180, 72, 280, 26);
    }

    private Rectangle shopTabDisguisesBounds() {
        return new Rectangle(500, 72, 280, 26);
    }

    private Rectangle shopItemBounds(int index) {
        int col = index / 3;
        int row = index % 3;
        return new Rectangle(64 + col * 432, 108 + row * 122, 400, 112);
    }

    private int shopItemAt(int x, int y) {
        if (shopTabEquipmentBounds().contains(x, y)) return 100;
        if (shopTabDisguisesBounds().contains(x, y)) return 101;
        for (int i = 0; i < 6; i++) {
            if (shopItemBounds(i).contains(x, y)) return i;
        }
        return -1;
    }

    private void handleShopClick(int item) {
        SoundEffects.play(SoundEffects.Cue.CLICK);
        if (item == 100) {
            shopTab = 0;
            repaint();
            return;
        }
        if (item == 101) {
            shopTab = 1;
            repaint();
            return;
        }

        if (shopTab == 0) {
            // Equipment Tab
            if (item >= 0 && item < 5) {
                String key = LevelManager.ALL_EQUIPMENT[item];
                String name = LevelManager.EQUIPMENT_NAMES[item];
                int cost = LevelManager.EQUIPMENT_COSTS[item];
                if (!levelManager.hasUpgrade(key)) {
                    if (levelManager.buyUpgrade(key, cost)) {
                        uiToast = "UNLOCKED & EQUIPPED " + name.toUpperCase() + "!";
                        SoundEffects.play(SoundEffects.Cue.SWAP);
                    } else {
                        uiToast = "NEED " + cost + " CREDITS FOR " + name.toUpperCase() + ".";
                    }
                } else {
                    if (levelManager.isEquipped(key)) {
                        levelManager.toggleEquip(key);
                        uiToast = "UNEQUIPPED " + name.toUpperCase() + " FROM LOADOUT.";
                        SoundEffects.play(SoundEffects.Cue.CLICK);
                    } else {
                        if (levelManager.getEquippedCount() < LevelManager.MAX_EQUIPPED) {
                            levelManager.toggleEquip(key);
                            uiToast = "EQUIPPED " + name.toUpperCase() + " (" + levelManager.getEquippedCount() + "/2)!";
                            SoundEffects.play(SoundEffects.Cue.SWAP);
                        } else {
                            uiToast = "LOADOUT FULL (MAX 2). UNEQUIP AN ITEM TO EQUIP THIS.";
                        }
                    }
                }
            } else if (item == 5) {
                uiToast = "TACTICAL LOADOUT: Max 2 items armed for museum infiltration.";
            }
        } else {
            // Disguises Tab
            if (item >= 0 && item < 5) {
                int outfitIndex = item;
                boolean wasUnlocked = levelManager.isOutfitUnlocked(outfitIndex);
                if (levelManager.selectOrBuyOutfit(outfitIndex)) {
                    uiToast = (wasUnlocked ? "EQUIPPED " : "PURCHASED & EQUIPPED ")
                        + LevelManager.OUTFIT_NAMES[outfitIndex].toUpperCase() + "!";
                    SoundEffects.play(SoundEffects.Cue.SWAP);
                } else {
                    uiToast = "NEED " + LevelManager.OUTFIT_COSTS[outfitIndex] + " CREDITS FOR "
                        + LevelManager.OUTFIT_NAMES[outfitIndex].toUpperCase() + ".";
                }
            } else {
                screen = Screen.CUSTOMIZE;
                updateCursor();
                repaint();
                return;
            }
        }
        updateCursor();
        repaint();
    }

    private final Map<Integer, BufferedImage> shopGadgetIconCache = new HashMap<>();

    private void drawGadgetIcon(Graphics2D g, int id, int cx, int cy, int size) {
        String[] iconFiles = {
            "smoke_bomb.png",
            "distraction_coin.png",
            "lockpick_kit.png",
            "silent_shoes.png",
            "quick_draw_brush.png",
            "arsenal_chest.png"
        };
        if (id >= 0 && id < iconFiles.length) {
            BufferedImage icon = shopGadgetIconCache.computeIfAbsent(id, k -> {
                String[] candidates = {"assets/shop/" + iconFiles[k], "../assets/shop/" + iconFiles[k]};
                for (String path : candidates) {
                    File f = new File(path);
                    if (f.exists()) {
                        try {
                            BufferedImage img = ImageIO.read(f);
                            if (img != null) return img;
                        } catch (IOException ignored) {}
                    }
                }
                return null;
            });
            if (icon != null) {
                int drawSize = Math.max(36, size);
                Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g.drawImage(icon, cx - drawSize / 2, cy - drawSize / 2, drawSize, drawSize, null);
                if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
                return;
            }
        }
        if (id == 0) {
            // Smoke Bomb: Tactical canister with grenade pin & smoke wisps
            g.setColor(new Color(55, 65, 52));
            g.fillRoundRect(cx - 10, cy - 8, 20, 26, 4, 4);
            g.setColor(new Color(120, 140, 115));
            g.drawRoundRect(cx - 10, cy - 8, 20, 26, 4, 4);
            g.setColor(new Color(35, 42, 32));
            g.fillRect(cx - 6, cy - 14, 12, 6);
            g.setColor(new Color(245, 215, 120));
            g.drawOval(cx - 8, cy - 20, 8, 8); // Pin
            // Smoke cloud wisp
            g.setColor(new Color(220, 230, 245, 160));
            g.fillOval(cx + 4, cy - 18, 14, 12);
            g.fillOval(cx + 10, cy - 14, 10, 10);
        } else if (id == 1) {
            // Distraction Device: Weighted acoustic coin with sonic rings
            int cr = size / 3;
            g.setColor(new Color(110, 220, 240, 180));
            g.drawArc(cx - 20, cy - 12, 40, 28, 40, 150);
            g.drawArc(cx - 15, cy - 8, 30, 22, 40, 140);
            g.setColor(new Color(255, 215, 0));
            g.fillOval(cx - cr + 4, cy - cr - 2, cr * 2, cr * 2);
            g.setColor(new Color(180, 130, 20));
            g.drawOval(cx - cr + 4, cy - cr - 2, cr * 2, cr * 2);
            g.setColor(new Color(60, 40, 10));
            g.setFont(new Font("Monospaced", Font.BOLD, 11));
            g.drawString("¢", cx + 1, cy + 4);
        } else if (id == 2) {
            // Lockpick Kit: Crossed tension wrench and skeleton pick
            g.setColor(new Color(205, 215, 230));
            g.setStroke(new BasicStroke(2.0f));
            g.drawLine(cx - 16, cy + 12, cx + 14, cy - 14); // Pick shaft
            g.drawLine(cx + 14, cy - 14, cx + 18, cy - 10); // Pick hook
            g.drawLine(cx - 12, cy - 12, cx + 16, cy + 14); // Wrench shaft
            g.drawLine(cx + 16, cy + 14, cx + 16, cy + 8); // Wrench lip
            g.setStroke(new BasicStroke(1.0f));
            g.setColor(new Color(230, 190, 80));
            g.fillRoundRect(cx - 18, cy + 10, 8, 8, 2, 2);
            g.fillRoundRect(cx - 14, cy - 16, 8, 8, 2, 2);
        } else if (id == 3) {
            // Silent Shoes: Stealth low-profile infiltrator boot with padded sole
            g.setColor(new Color(24, 26, 36));
            int[] sx = {cx - 16, cx - 12, cx - 4, cx + 12, cx + 16, cx + 16, cx - 16};
            int[] sy = {cy + 6, cy - 10, cy - 8, cy - 2, cy + 4, cy + 8, cy + 8};
            g.fillPolygon(sx, sy, 7);
            g.setColor(new Color(65, 80, 105));
            g.drawPolygon(sx, sy, 7);
            // Mint acoustic foam sole
            g.setColor(new Color(110, 235, 170));
            g.fillRect(cx - 16, cy + 8, 32, 4);
            g.setColor(new Color(40, 50, 60));
            for (int k = cx - 12; k < cx + 14; k += 6) {
                g.drawLine(k, cy + 8, k, cy + 12);
            }
        } else if (id == 4) {
            // Quick-Draw Brush: Master sable hair brush
            g.setColor(new Color(145, 65, 40));
            g.setStroke(new BasicStroke(3.0f));
            g.drawLine(cx - 16, cy + 16, cx + 8, cy - 8); // Handle
            g.setStroke(new BasicStroke(1.0f));
            // Brass ferrule
            g.setColor(new Color(255, 215, 95));
            g.fillRect(cx + 6, cy - 10, 6, 6);
            // Sable hair tip
            g.setColor(new Color(45, 32, 25));
            int[] tx = {cx + 10, cx + 18, cx + 14};
            int[] ty = {cy - 12, cy - 18, cy - 8};
            g.fillPolygon(tx, ty, 3);
            // Gold wet pigment drop
            g.setColor(new Color(255, 225, 110));
            g.fillOval(cx + 16, cy - 20, 4, 4);
        } else {
            // Operative Satchel
            g.setColor(new Color(115, 80, 45));
            g.fillRoundRect(cx - 16, cy - 12, 32, 24, 4, 4);
            g.setColor(new Color(175, 130, 80));
            g.drawRoundRect(cx - 16, cy - 12, 32, 24, 4, 4);
            // Flap and brass clasp
            g.setColor(new Color(85, 55, 30));
            g.fillRect(cx - 16, cy - 12, 32, 10);
            g.setColor(new Color(255, 215, 100));
            g.fillRect(cx - 3, cy - 4, 6, 6);
        }
    }

    private void drawDisguiseMannequin(Graphics2D g, int outfitIndex, int cx, int cy) {
        drawDisguiseMannequin(g, outfitIndex, 0, cx, cy);
    }

    private void drawDisguiseMannequin(Graphics2D g, int outfitIndex, int accessoryIndex, int cx, int cy) {
        g.setColor(new Color(10, 10, 14, 180));
        g.fillOval(cx - 18, cy + 18, 36, 10);
        g.setColor(new Color(140, 110, 60));
        g.drawOval(cx - 16, cy + 19, 32, 8);

        if (playerSpriteFrames != null && playerSpriteFrames.length > 0 && playerSpriteFrames[0].length > 0) {
            int frame = (int) (animationFrame / 8 % SPRITE_STRIP_FRAME_COUNT);
            BufferedImage base = playerSpriteFrames[ACTION_ROW_START[WALK_ACTION]][frame];
            BufferedImage tinted = getTintedPlayerFrame(base, outfitIndex);
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(tinted, cx - 24, cy - 30, 48, 56, null);
            drawPlayerAccessory(g, cx - 24, cy - 30, 48, 56, accessoryIndex, 0);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }
    }

    private void drawShop(Graphics2D g) {
        drawBackdrop(g);

        // Header Title
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(255, 222, 140));
        drawCentered(g, "BLACK MARKET FENCE & ATELIER", WIDTH / 2, 46);

        // Heist Credits Badge Pill (Top-Right)
        int credW = 200, credH = 22;
        int credX = WIDTH - credW - 54, credY = 32;
        g.setColor(new Color(24, 22, 32, 230));
        g.fillRoundRect(credX, credY, credW, credH, 8, 8);
        g.setColor(new Color(180, 140, 70));
        g.drawRoundRect(credX, credY, credW, credH, 8, 8);
        g.setColor(new Color(255, 215, 0));
        g.fillOval(credX + 8, credY + 3, 16, 16);
        g.setColor(new Color(40, 30, 10));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.drawString("¢", credX + 13, credY + 15);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 235, 175));
        g.drawString("CREDITS: " + levelManager.getTotalRewards() + " CR", credX + 30, credY + 16);

        // TAB BAR
        Rectangle tab0 = shopTabEquipmentBounds();
        Rectangle tab1 = shopTabDisguisesBounds();
        boolean hoverTab0 = hoverX >= 0 && hoverY >= 0 && tab0.contains(hoverX, hoverY);
        boolean hoverTab1 = hoverX >= 0 && hoverY >= 0 && tab1.contains(hoverX, hoverY);

        g.setColor(shopTab == 0 ? new Color(60, 48, 30) : hoverTab0 ? new Color(36, 32, 42) : new Color(22, 20, 28));
        g.fillRoundRect(tab0.x, tab0.y, tab0.width, tab0.height, 6, 6);
        g.setColor(shopTab == 0 ? GOLD : hoverTab0 ? new Color(180, 160, 130) : new Color(65, 58, 52));
        g.drawRoundRect(tab0.x, tab0.y, tab0.width, tab0.height, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(shopTab == 0 ? new Color(255, 235, 175) : new Color(175, 170, 185));
        drawCentered(g, "⚙ TACTICAL EQUIPMENT (" + levelManager.getEquippedCount() + "/" + LevelManager.MAX_EQUIPPED + " ARMED)",
            tab0.x + tab0.width / 2, tab0.y + 17);

        g.setColor(shopTab == 1 ? new Color(60, 48, 30) : hoverTab1 ? new Color(36, 32, 42) : new Color(22, 20, 28));
        g.fillRoundRect(tab1.x, tab1.y, tab1.width, tab1.height, 6, 6);
        g.setColor(shopTab == 1 ? GOLD : hoverTab1 ? new Color(180, 160, 130) : new Color(65, 58, 52));
        g.drawRoundRect(tab1.x, tab1.y, tab1.width, tab1.height, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(shopTab == 1 ? new Color(255, 235, 175) : new Color(175, 170, 185));
        drawCentered(g, "🎭 OPERATIVE CLOAKS & ATELIER", tab1.x + tab1.width / 2, tab1.y + 17);

        if (shopTab == 0) {
            // --- TACTICAL EQUIPMENT TAB ---
            String[] chips = {
                "[TACTICAL // BLIND SPEC]",
                "[LURE // ACOUSTIC DISTRACTION]",
                "[BURGLARY // SECURITY BYPASS]",
                "[STEALTH // SILENT FOOTWEAR]",
                "[FORGERY // STUDIO DEXTERITY]"
            };
            String[] stats = {
                "BLIND: 7.0s  •  RADIUS: 220px  •  KEY: [G]",
                "THROW: +35%  •  LURE: 220px  •  KEY: [Q]",
                "BYPASS: +50%  •  LOCKPICK: SILENT",
                "FOOTSTEPS: 0% NOISE  •  SPRINT: -50%",
                "STUDIO: +35s BONUS  •  LINE: PRECISION"
            };

            for (int i = 0; i < 6; i++) {
                Rectangle card = shopItemBounds(i);
                boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);

                if (i < 5) {
                    String key = LevelManager.ALL_EQUIPMENT[i];
                    String name = LevelManager.EQUIPMENT_NAMES[i];
                    String desc = LevelManager.EQUIPMENT_DESCRIPTIONS[i];
                    int cost = LevelManager.EQUIPMENT_COSTS[i];
                    boolean owned = levelManager.hasUpgrade(key);
                    boolean equipped = levelManager.isEquipped(key);

                    g.setColor(equipped ? new Color(30, 44, 35) : hovered ? new Color(42, 38, 50) : new Color(26, 24, 32));
                    g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                    g.setColor(equipped ? new Color(85, 225, 140) : hovered ? GOLD : owned ? new Color(110, 160, 120) : new Color(80, 72, 65));
                    g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                    // Left blueprint icon box
                    int ibx = card.x + 8, iby = card.y + 8, ibw = 88, ibh = 96;
                    g.setColor(new Color(14, 18, 28));
                    g.fillRoundRect(ibx, iby, ibw, ibh, 6, 6);
                    g.setColor(new Color(35, 65, 90, 70));
                    for (int gx = ibx + 12; gx < ibx + ibw; gx += 16) g.drawLine(gx, iby, gx, iby + ibh);
                    for (int gy = iby + 12; gy < iby + ibh; gy += 16) g.drawLine(ibx, gy, ibx + ibw, gy);
                    // Corner reticles
                    g.setColor(new Color(75, 200, 240, 120));
                    g.drawLine(ibx + 4, iby + 4, ibx + 10, iby + 4);
                    g.drawLine(ibx + 4, iby + 4, ibx + 4, iby + 10);
                    g.drawLine(ibx + ibw - 4, iby + 4, ibx + ibw - 10, iby + 4);
                    g.drawLine(ibx + ibw - 4, iby + 4, ibx + ibw - 4, iby + 10);
                    // Gadget icon
                    drawGadgetIcon(g, i, ibx + ibw / 2, iby + ibh / 2, 48);
                    g.setColor(equipped ? new Color(85, 225, 140) : owned ? new Color(160, 135, 75) : new Color(60, 55, 65));
                    g.drawRoundRect(ibx, iby, ibw, ibh, 6, 6);

                    // Right content
                    int tx = card.x + 104;
                    g.setFont(new Font("Monospaced", Font.BOLD, 12));
                    g.setColor(new Color(255, 225, 155));
                    g.drawString(name.toUpperCase(), tx, card.y + 20);

                    // Category Chip
                    g.setFont(new Font("Monospaced", Font.BOLD, 8));
                    g.setColor(i == 0 ? new Color(200, 140, 245) : i == 1 ? new Color(245, 190, 80) : i == 2 ? new Color(80, 220, 240) : i == 3 ? new Color(100, 235, 150) : new Color(255, 215, 100));
                    g.drawString(chips[i], tx, card.y + 34);

                    // Stat specs chip
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(215, 210, 230));
                    g.drawString(stats[i], tx, card.y + 48);

                    // Lore description
                    g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                    g.setColor(new Color(165, 160, 175));
                    String fDesc = desc;
                    if (fDesc.length() > 42) fDesc = fDesc.substring(0, 39) + "...";
                    g.drawString(fDesc, tx, card.y + 63);

                    // Interactive Button Pill
                    int btnX = tx;
                    int btnY = card.y + 72;
                    int btnW = 210;
                    int btnH = 26;

                    if (equipped) {
                        g.setColor(new Color(25, 68, 38));
                        g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setColor(new Color(65, 215, 120));
                        g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setFont(new Font("Monospaced", Font.BOLD, 9));
                        g.setColor(new Color(130, 255, 170));
                        drawCentered(g, "✔ ARMED IN LOADOUT (CLICK TO UNEQUIP)", btnX + btnW / 2, btnY + 17);
                    } else if (owned) {
                        g.setColor(hovered ? new Color(75, 62, 42) : new Color(52, 42, 28));
                        g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setColor(new Color(235, 195, 105));
                        g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setFont(new Font("Monospaced", Font.BOLD, 9));
                        g.setColor(new Color(255, 235, 170));
                        drawCentered(g, "✦ ARM TO LOADOUT (CLICK TO EQUIP)", btnX + btnW / 2, btnY + 17);
                    } else {
                        boolean canAfford = levelManager.getTotalRewards() >= cost;
                        if (canAfford) {
                            g.setColor(hovered ? new Color(130, 95, 30) : new Color(100, 72, 20));
                            g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setColor(new Color(255, 215, 100));
                            g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setFont(new Font("Monospaced", Font.BOLD, 9));
                            g.setColor(new Color(255, 245, 210));
                            drawCentered(g, "🪙 UNLOCK GADGET - " + cost + " CR", btnX + btnW / 2, btnY + 17);
                        } else {
                            g.setColor(new Color(28, 26, 32));
                            g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setColor(new Color(70, 65, 75));
                            g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setFont(new Font("Monospaced", Font.BOLD, 9));
                            g.setColor(new Color(145, 140, 150));
                            drawCentered(g, "🔒 NEED " + cost + " CR (LOCKED)", btnX + btnW / 2, btnY + 17);
                        }
                    }
                } else {
                    // Card 5: Operative Tactical Arsenal Loadout Dock
                    g.setColor(new Color(22, 24, 34));
                    g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                    g.setColor(new Color(180, 140, 75));
                    g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                    int ibx = card.x + 8, iby = card.y + 8, ibw = 88, ibh = 96;
                    g.setColor(new Color(16, 18, 26));
                    g.fillRoundRect(ibx, iby, ibw, ibh, 6, 6);
                    g.setColor(new Color(75, 65, 55));
                    g.drawRoundRect(ibx, iby, ibw, ibh, 6, 6);
                    drawGadgetIcon(g, 5, ibx + ibw / 2, iby + ibh / 2, 48);

                    int tx = card.x + 104;
                    g.setFont(new Font("Monospaced", Font.BOLD, 12));
                    g.setColor(new Color(255, 225, 155));
                    g.drawString("OPERATIVE ARSENAL LOADOUT", tx, card.y + 20);

                    // Capacity pill
                    int armedCount = levelManager.getEquippedCount();
                    g.setFont(new Font("Monospaced", Font.BOLD, 8));
                    g.setColor(new Color(100, 235, 150));
                    g.drawString("[CAPACITY: " + armedCount + " / 2 TACTICAL SLOTS ARMED]", tx, card.y + 34);

                    // Equipped items breakdown
                    java.util.List<String> armedList = new java.util.ArrayList<>();
                    for (int k = 0; k < 5; k++) {
                        if (levelManager.isEquipped(LevelManager.ALL_EQUIPMENT[k])) {
                            armedList.add(LevelManager.EQUIPMENT_NAMES[k]);
                        }
                    }
                    g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                    g.setColor(new Color(210, 205, 220));
                    String slot1 = armedList.size() > 0 ? "SLOT 1: " + armedList.get(0).toUpperCase() : "SLOT 1: [EMPTY]";
                    String slot2 = armedList.size() > 1 ? "SLOT 2: " + armedList.get(1).toUpperCase() : "SLOT 2: [EMPTY]";
                    g.drawString(slot1, tx, card.y + 50);
                    g.drawString(slot2, tx, card.y + 64);

                    int btnX = tx;
                    int btnY = card.y + 72;
                    int btnW = 210;
                    int btnH = 26;
                    g.setColor(new Color(20, 52, 32));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                    g.setColor(new Color(65, 215, 120));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(130, 255, 170));
                    drawCentered(g, "✔ ARSENAL READY FOR HEIST", btnX + btnW / 2, btnY + 17);
                }
            }
        } else {
            // --- THIEF CLOAKS ATELIER TAB ---
            String[] names = {
                LevelManager.OUTFIT_NAMES[0].toUpperCase(),
                LevelManager.OUTFIT_NAMES[1].toUpperCase(),
                LevelManager.OUTFIT_NAMES[2].toUpperCase(),
                LevelManager.OUTFIT_NAMES[3].toUpperCase(),
                LevelManager.OUTFIT_NAMES[4].toUpperCase(),
                "SAFEHOUSE ATELIER"
            };
            String[] chips = {
                "[STANDARD STEALTH // SHADOW WEAVE]",
                "[CURATORIAL UNIFORM // SOCIAL STEALTH]",
                "[HIGH-SOCIETY GALA // CRIMSON VELVET]",
                "[DARK OPERATIVE // SILENT THREADS]",
                "[URBAN ROGUE // NIMBLE RUNNER]",
                "[SPECIAL FACILITY // WARDROBE]"
            };
            String[] descs = {
                "Midnight operative cloak blends into gallery shadows",
                "Curatorial uniform cuts guard suspicion build by 25%",
                "Tailored crimson velvet suit for midnight gala heists",
                "Carbon shadow weave reduces sprint vibration ripples",
                "Agile street rogue jacket engineered for high mobility",
                "Operative safehouse mirror & accessories atelier"
            };
            int[] costs = {
                0,
                LevelManager.OUTFIT_COSTS[1],
                LevelManager.OUTFIT_COSTS[2],
                LevelManager.OUTFIT_COSTS[3],
                LevelManager.OUTFIT_COSTS[4],
                0
            };
            boolean[] owned = {
                true,
                levelManager.isOutfitUnlocked(1),
                levelManager.isOutfitUnlocked(2),
                levelManager.isOutfitUnlocked(3),
                levelManager.isOutfitUnlocked(4),
                true
            };

            for (int i = 0; i < 6; i++) {
                Rectangle card = shopItemBounds(i);
                boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);
                boolean equipped = i < 5 && levelManager.getSelectedOutfit() == i;

                g.setColor(equipped ? new Color(52, 42, 34) : hovered ? new Color(42, 38, 50) : new Color(28, 26, 35));
                g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                g.setColor(equipped ? new Color(245, 215, 120) : hovered ? GOLD : owned[i] ? new Color(110, 160, 120) : new Color(90, 75, 65));
                g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                // Left icon / showcase box
                int ibx = card.x + 8, iby = card.y + 8, ibw = 88, ibh = 96;
                g.setColor(new Color(16, 14, 20));
                g.fillRoundRect(ibx, iby, ibw, ibh, 6, 6);
                g.setColor(new Color(60, 50, 45));
                g.drawRoundRect(ibx, iby, ibw, ibh, 6, 6);

                if (i < 5) {
                    drawDisguiseMannequin(g, i, ibx + ibw / 2, iby + ibh / 2 + 10);
                } else {
                    drawGadgetIcon(g, 5, ibx + ibw / 2, iby + ibh / 2, 48);
                }

                // Right content
                int tx = card.x + 104;
                g.setFont(new Font("Monospaced", Font.BOLD, 12));
                g.setColor(new Color(255, 225, 155));
                g.drawString(names[i], tx, card.y + 20);

                g.setFont(new Font("Monospaced", Font.BOLD, 8));
                g.setColor(i < 5 ? new Color(245, 180, 85) : new Color(110, 230, 180));
                g.drawString(chips[i], tx, card.y + 34);

                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(new Color(185, 180, 195));
                String fDesc = descs[i];
                if (fDesc.length() > 42) fDesc = fDesc.substring(0, 39) + "...";
                g.drawString(fDesc, tx, card.y + 54);

                // Interactive Button Pill
                int btnX = tx;
                int btnY = card.y + 72;
                int btnW = 210;
                int btnH = 26;

                if (i < 5) {
                    if (equipped) {
                        g.setColor(new Color(25, 65, 38));
                        g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setColor(new Color(65, 215, 120));
                        g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setFont(new Font("Monospaced", Font.BOLD, 9));
                        g.setColor(new Color(130, 255, 170));
                        drawCentered(g, "✔ CURRENTLY WORN IN HEISTS", btnX + btnW / 2, btnY + 17);
                    } else if (owned[i]) {
                        g.setColor(hovered ? new Color(85, 68, 45) : new Color(60, 48, 32));
                        g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setColor(new Color(235, 195, 105));
                        g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                        g.setFont(new Font("Monospaced", Font.BOLD, 9));
                        g.setColor(new Color(255, 235, 170));
                        drawCentered(g, "✦ WEAR DISGUISE", btnX + btnW / 2, btnY + 17);
                    } else {
                        boolean canAfford = levelManager.getTotalRewards() >= costs[i];
                        if (canAfford) {
                            g.setColor(hovered ? new Color(130, 95, 30) : new Color(100, 72, 20));
                            g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setColor(new Color(255, 215, 100));
                            g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setFont(new Font("Monospaced", Font.BOLD, 9));
                            g.setColor(new Color(255, 245, 210));
                            drawCentered(g, "🪙 UNLOCK DISGUISE - " + costs[i] + " CR", btnX + btnW / 2, btnY + 17);
                        } else {
                            g.setColor(new Color(28, 26, 32));
                            g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setColor(new Color(70, 65, 75));
                            g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                            g.setFont(new Font("Monospaced", Font.BOLD, 9));
                            g.setColor(new Color(145, 140, 150));
                            drawCentered(g, "🔒 NEED " + costs[i] + " CR", btnX + btnW / 2, btnY + 17);
                        }
                    }
                } else {
                    g.setColor(new Color(22, 28, 38));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                    g.setColor(new Color(65, 95, 135));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 6, 6);
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(new Color(175, 205, 245));
                    drawCentered(g, "✦ OPEN CUSTOMIZE ATELIER", btnX + btnW / 2, btnY + 17);
                }
            }
        }

        if (!uiToast.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(new Color(255, 225, 140));
            drawCentered(g, uiToast, WIDTH / 2, 492);
        }
        drawButton(g, "BACK", 390, 508, false);
    }

    private Rectangle customizeRotateLeftBounds() {
        return new Rectangle(96, 418, 106, 28);
    }

    private Rectangle customizeRotateRightBounds() {
        return new Rectangle(212, 418, 106, 28);
    }

    private Rectangle customizeTabBounds(int tab) {
        return new Rectangle(350 + tab * 145, 106, 135, 28);
    }

    private Rectangle customizeCardBounds(int index) {
        int col = index % 2;
        int row = index / 2;
        return new Rectangle(350 + col * 270, 142 + row * 108, 260, 100);
    }

    private int customizeCardAt(int x, int y) {
        int count = customizeTab == 0 ? LevelManager.OUTFIT_NAMES.length : LevelManager.ACCESSORY_NAMES.length;
        for (int i = 0; i < count; i++) {
            if (customizeCardBounds(i).contains(x, y)) return i;
        }
        return -1;
    }

    private void handleCustomizeClick(int outfit) {
        SoundEffects.play(SoundEffects.Cue.CLICK);
        boolean wasUnlocked = levelManager.isOutfitUnlocked(outfit);
        if (levelManager.selectOrBuyOutfit(outfit)) {
            uiToast = (wasUnlocked ? "EQUIPPED " : "UNLOCKED & EQUIPPED ")
                + LevelManager.OUTFIT_NAMES[outfit].toUpperCase() + "!";
        } else {
            uiToast = "LOCKED: NEED " + LevelManager.OUTFIT_COSTS[outfit] + " CREDITS.";
        }
        updateCursor();
        repaint();
    }

    private void handleCustomizeAccessoryClick(int accessory) {
        SoundEffects.play(SoundEffects.Cue.CLICK);
        boolean wasUnlocked = levelManager.isAccessoryUnlocked(accessory);
        if (levelManager.selectOrBuyAccessory(accessory)) {
            uiToast = (wasUnlocked ? "EQUIPPED " : "UNLOCKED & EQUIPPED ")
                + LevelManager.ACCESSORY_NAMES[accessory].toUpperCase() + "!";
        } else {
            uiToast = "LOCKED: NEED " + LevelManager.ACCESSORY_COSTS[accessory] + " CREDITS.";
        }
        updateCursor();
        repaint();
    }

    private void drawCustomize(Graphics2D g) {
        drawBackdrop(g);
        g.setFont(new Font("Monospaced", Font.BOLD, 26));
        g.setColor(new Color(255, 220, 144));
        drawCentered(g, "SAFEHOUSE ATELIER: CUSTOMIZE OPERATIVE", WIDTH / 2, 60);
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(195, 185, 205));
        drawCentered(g, "Rotate operative in mirror. Choose your stealth disguise & headwear.   CREDITS: "
            + levelManager.getTotalRewards() + " CR", WIDTH / 2, 78);

        int selectedOutfit = levelManager.getSelectedOutfit();
        int selectedAccessory = levelManager.getSelectedAccessory();

        // 1. Safehouse Dressing Mirror Frame (Left)
        int mx = 84, my = 106, mw = 246, mh = 356;
        // Deep obsidian background behind mirror glass
        g.setColor(new Color(18, 16, 24));
        g.fillRoundRect(mx, my, mw, mh, 10, 10);

        // Top-down warm golden spotlight cone onto the operative
        g.setPaint(new RadialGradientPaint(
            new Point2D.Float(mx + mw / 2.0f, my + 45.0f),
            mw * 0.75f,
            new float[]{0.0f, 0.55f, 1.0f},
            new Color[]{new Color(255, 235, 175, 75), new Color(200, 160, 90, 25), new Color(18, 16, 24, 0)}
        ));
        g.fillRoundRect(mx + 4, my + 4, mw - 8, mh - 8, 8, 8);

        // Double gold bevel border with corner filigree
        g.setColor(new Color(110, 80, 42));
        g.drawRoundRect(mx, my, mw, mh, 10, 10);
        g.setColor(new Color(225, 180, 95));
        g.drawRoundRect(mx + 3, my + 3, mw - 6, mh - 6, 8, 8);
        g.setColor(new Color(75, 55, 30));
        g.drawRoundRect(mx + 5, my + 5, mw - 10, mh - 10, 6, 6);

        // Mirror Header Ribbon
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(new Color(255, 225, 140));
        drawCentered(g, "SAFEHOUSE ATELIER MIRROR", mx + mw / 2, my + 24);

        // Circular Velvet Rug with Gold Rope Fringe
        int rx = mx + 38, ry = my + 148, rw = 170, rh = 34;
        g.setColor(new Color(85, 20, 32)); // Crimson velvet
        g.fillOval(rx, ry, rw, rh);
        g.setColor(new Color(230, 185, 80)); // Gold rope trim
        g.drawOval(rx, ry, rw, rh);
        g.setColor(new Color(45, 12, 18));
        g.fillOval(rx + 6, ry + 4, rw - 12, rh - 8);

        // Character breathing idle animation
        double bob = Math.sin(animationFrame * 0.12) * 2.0;

        // Soft drop shadow under operative feet
        g.setColor(new Color(10, 8, 14, 180));
        g.fillOval(mx + 85, my + 160, 76, 16);

        // Animated character in the mirror
        if (playerSpriteFrames != null && playerSpriteFrames.length > 0 && playerSpriteFrames[0].length > 0) {
            int frame = (int) (animationFrame / 7 % SPRITE_STRIP_FRAME_COUNT);
            int previewDirRow = PREVIEW_DIR_TO_SPRITE_ROW[customizePreviewDirection];
            int actionRow = ACTION_ROW_START[IDLE_ACTION] + previewDirRow;
            BufferedImage frameImg = getTintedPlayerFrame(playerSpriteFrames[actionRow][frame], selectedOutfit);
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(frameImg, mx + 68, (int)(my + 34 + bob), 110, 146, null);
            drawPlayerAccessory(g, mx + 68, (int)(my + 34 + bob), 110, 146, selectedAccessory, previewDirRow);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }

        // Diagonal glass reflection sheen streak across mirror
        g.setColor(new Color(255, 255, 255, 16));
        g.fillRect(mx + mw - 70, my + 10, 30, mh - 80);

        // Active operative dossier plaque below
        int pqX = mx + 12, pqY = my + 192, pqW = mw - 24, pqH = 110;
        g.setColor(new Color(14, 13, 20));
        g.fillRoundRect(pqX, pqY, pqW, pqH, 6, 6);
        g.setColor(new Color(85, 72, 60));
        g.drawRoundRect(pqX, pqY, pqW, pqH, 6, 6);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(255, 220, 140));
        drawCentered(g, "[ OPERATIVE DOSSIER ]", pqX + pqW / 2, pqY + 16);

        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 235, 175));
        drawCentered(g, LevelManager.OUTFIT_NAMES[selectedOutfit].toUpperCase(), pqX + pqW / 2, pqY + 34);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(190, 210, 240));
        drawCentered(g, "GEAR: " + LevelManager.ACCESSORY_NAMES[selectedAccessory].toUpperCase(), pqX + pqW / 2, pqY + 52);

        g.setColor(new Color(110, 235, 150));
        drawCentered(g, "● DEPLOYED IN MUSEUM RUNS", pqX + pqW / 2, pqY + 70);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(245, 185, 95));
        String viewStr = customizePreviewDirection == 0 ? "FRONT" : customizePreviewDirection == 1 ? "RIGHT PROFILE" : customizePreviewDirection == 2 ? "BACK" : "LEFT PROFILE";
        drawCentered(g, "VIEW: " + viewStr, pqX + pqW / 2, pqY + 90);

        // Rotation Buttons below mirror
        Rectangle rotL = customizeRotateLeftBounds();
        Rectangle rotR = customizeRotateRightBounds();
        boolean rotLHover = hoverX >= 0 && hoverY >= 0 && rotL.contains(hoverX, hoverY);
        boolean rotRHover = hoverX >= 0 && hoverY >= 0 && rotR.contains(hoverX, hoverY);

        g.setColor(rotLHover ? new Color(85, 68, 48) : new Color(42, 36, 48));
        g.fillRoundRect(rotL.x, rotL.y, rotL.width, rotL.height, 5, 5);
        g.setColor(rotLHover ? GOLD : new Color(185, 145, 80));
        g.drawRoundRect(rotL.x, rotL.y, rotL.width, rotL.height, 5, 5);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(255, 235, 185));
        drawCentered(g, "◄ [A] ROTATE", rotL.x + rotL.width / 2, rotL.y + 18);

        g.setColor(rotRHover ? new Color(85, 68, 48) : new Color(42, 36, 48));
        g.fillRoundRect(rotR.x, rotR.y, rotR.width, rotR.height, 5, 5);
        g.setColor(rotRHover ? GOLD : new Color(185, 145, 80));
        g.drawRoundRect(rotR.x, rotR.y, rotR.width, rotR.height, 5, 5);
        drawCentered(g, "ROTATE [D] ►", rotR.x + rotR.width / 2, rotR.y + 18);

        // 2. Atelier Category Tabs (Right)
        String[] tabLabels = {"✦ CHARACTER VARIANTS (5)", "★ ACCESSORIES (6)"};
        for (int t = 0; t < 2; t++) {
            Rectangle tb = customizeTabBounds(t);
            boolean tabHover = hoverX >= 0 && hoverY >= 0 && tb.contains(hoverX, hoverY);
            boolean tabActive = customizeTab == t;
            g.setColor(tabActive ? new Color(60, 48, 36) : tabHover ? new Color(42, 38, 50) : new Color(26, 24, 32));
            g.fillRoundRect(tb.x, tb.y, tb.width, tb.height, 6, 6);
            g.setColor(tabActive ? GOLD : tabHover ? new Color(210, 175, 95) : new Color(75, 68, 75));
            g.drawRoundRect(tb.x, tb.y, tb.width, tb.height, 6, 6);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(tabActive ? new Color(255, 235, 170) : new Color(185, 180, 195));
            drawCentered(g, tabLabels[t], tb.x + tb.width / 2, tb.y + 18);
        }

        // 3. Selection Cards
        if (customizeTab == 0) {
            String[][] outfitFlavors = {
                {"Midnight operative cloak.", "Blends into gallery shadows."},
                {"Museum staff disguise.", "Walk unnoticed past curatorial eyes."},
                {"Formal crimson velvet suit.", "Tailored for midnight gala heists."},
                {"Dark stealth shadow weave.", "Engineered for silent ghost runs."},
                {"Casual street rogue jacket.", "Nimble rogue urban mobility."}
            };

            for (int i = 0; i < LevelManager.OUTFIT_NAMES.length; i++) {
                Rectangle card = customizeCardBounds(i);
                boolean unlocked = levelManager.isOutfitUnlocked(i);
                boolean equipped = selectedOutfit == i;
                boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);

                g.setColor(equipped ? new Color(52, 42, 34) : hovered ? new Color(42, 38, 50) : new Color(28, 26, 35));
                g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                g.setColor(equipped ? GOLD : hovered ? new Color(210, 175, 95) : unlocked ? new Color(110, 150, 115) : new Color(75, 68, 75));
                g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                // Left mini portrait box
                int pbx = card.x + 8, pby = card.y + 8, pbw = 58, pbh = 84;
                g.setColor(new Color(16, 14, 20));
                g.fillRoundRect(pbx, pby, pbw, pbh, 5, 5);
                g.setColor(new Color(55, 48, 58));
                g.drawRoundRect(pbx, pby, pbw, pbh, 5, 5);
                drawDisguiseMannequin(g, i, selectedAccessory, pbx + pbw / 2, pby + pbh / 2 + 10);

                // Right title & perk
                int tx = card.x + 74;
                g.setFont(new Font("Monospaced", Font.BOLD, 11));
                g.setColor(new Color(255, 225, 155));
                g.drawString(LevelManager.OUTFIT_NAMES[i].toUpperCase(), tx, card.y + 20);

                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(new Color(185, 180, 195));
                g.drawString(outfitFlavors[i][0], tx, card.y + 35);
                g.drawString(outfitFlavors[i][1], tx, card.y + 48);

                // Action Button Pill
                int btnX = tx;
                int btnY = card.y + 60;
                int btnW = card.width - 82;
                int btnH = 28;

                if (equipped) {
                    g.setColor(new Color(25, 65, 38));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(new Color(65, 215, 120));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(130, 255, 170));
                    drawCentered(g, "✔ CURRENTLY WORN", btnX + btnW / 2, btnY + 18);
                } else if (unlocked) {
                    g.setColor(hovered ? new Color(85, 68, 45) : new Color(55, 45, 32));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(new Color(235, 195, 105));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(255, 235, 170));
                    drawCentered(g, "✦ EQUIP DISGUISE", btnX + btnW / 2, btnY + 18);
                } else {
                    boolean canAfford = levelManager.getTotalRewards() >= LevelManager.OUTFIT_COSTS[i];
                    g.setColor(canAfford ? (hovered ? new Color(110, 85, 25) : new Color(75, 55, 18)) : new Color(28, 26, 32));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(canAfford ? new Color(255, 215, 100) : new Color(70, 65, 75));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(canAfford ? new Color(255, 245, 210) : new Color(145, 140, 150));
                    drawCentered(g, canAfford ? "💰 UNLOCK - " + LevelManager.OUTFIT_COSTS[i] + " CR" : "🔒 LOCKED - " + LevelManager.OUTFIT_COSTS[i] + " CR", btnX + btnW / 2, btnY + 18);
                }
            }
        } else {
            String[][] accessoryFlavors = {
                {"Bare operative silhouette.", "No accessory worn on head."},
                {"Black bandit eye mask.", "Conceals identity in shadows."},
                {"Polished gold monocle.", "Inspect fine art details."},
                {"Tilted Parisian beret.", "Aesthetic flair of an art auteur."},
                {"Cyan tactical visor.", "Night-vision stealth optic HUD."},
                {"Canvas cross-body bag.", "Roomy storage for museum loot."}
            };

            for (int i = 0; i < LevelManager.ACCESSORY_NAMES.length; i++) {
                Rectangle card = customizeCardBounds(i);
                boolean unlocked = levelManager.isAccessoryUnlocked(i);
                boolean equipped = selectedAccessory == i;
                boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);

                g.setColor(equipped ? new Color(52, 42, 34) : hovered ? new Color(42, 38, 50) : new Color(28, 26, 35));
                g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                g.setColor(equipped ? GOLD : hovered ? new Color(210, 175, 95) : unlocked ? new Color(110, 150, 115) : new Color(75, 68, 75));
                g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                // Left mini portrait box
                int pbx = card.x + 8, pby = card.y + 8, pbw = 58, pbh = 84;
                g.setColor(new Color(16, 14, 20));
                g.fillRoundRect(pbx, pby, pbw, pbh, 5, 5);
                g.setColor(new Color(55, 48, 58));
                g.drawRoundRect(pbx, pby, pbw, pbh, 5, 5);
                drawDisguiseMannequin(g, selectedOutfit, i, pbx + pbw / 2, pby + pbh / 2 + 10);

                // Right title & perk
                int tx = card.x + 74;
                g.setFont(new Font("Monospaced", Font.BOLD, 11));
                g.setColor(new Color(255, 225, 155));
                g.drawString(LevelManager.ACCESSORY_NAMES[i].toUpperCase(), tx, card.y + 20);

                g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                g.setColor(new Color(185, 180, 195));
                g.drawString(accessoryFlavors[i][0], tx, card.y + 35);
                g.drawString(accessoryFlavors[i][1], tx, card.y + 48);

                // Action Button Pill
                int btnX = tx;
                int btnY = card.y + 60;
                int btnW = card.width - 82;
                int btnH = 28;

                if (equipped) {
                    g.setColor(new Color(25, 65, 38));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(new Color(65, 215, 120));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(130, 255, 170));
                    drawCentered(g, "✔ CURRENTLY WORN", btnX + btnW / 2, btnY + 18);
                } else if (unlocked) {
                    g.setColor(hovered ? new Color(85, 68, 45) : new Color(55, 45, 32));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(new Color(235, 195, 105));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(255, 235, 170));
                    drawCentered(g, "✦ EQUIP GEAR", btnX + btnW / 2, btnY + 18);
                } else {
                    boolean canAfford = levelManager.getTotalRewards() >= LevelManager.ACCESSORY_COSTS[i];
                    g.setColor(canAfford ? (hovered ? new Color(110, 85, 25) : new Color(75, 55, 18)) : new Color(28, 26, 32));
                    g.fillRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setColor(canAfford ? new Color(255, 215, 100) : new Color(70, 65, 75));
                    g.drawRoundRect(btnX, btnY, btnW, btnH, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 9));
                    g.setColor(canAfford ? new Color(255, 245, 210) : new Color(145, 140, 150));
                    drawCentered(g, canAfford ? "💰 UNLOCK - " + LevelManager.ACCESSORY_COSTS[i] + " CR" : "🔒 LOCKED - " + LevelManager.ACCESSORY_COSTS[i] + " CR", btnX + btnW / 2, btnY + 18);
                }
            }
        }

        if (!uiToast.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(new Color(255, 225, 140));
            drawCentered(g, uiToast, WIDTH / 2, 492);
        }
        drawButton(g, "BACK", 390, 508, false);
    }

    private Rectangle settingsRowBounds(int row) {
        return new Rectangle(160, 94 + row * 45, 640, 39);
    }

    private Rectangle settingsVolumeTrackBounds() {
        return new Rectangle(500, 106, 120, 14);
    }

    private void updateSettingsVolume(int x) {
        Rectangle track = settingsVolumeTrackBounds();
        float value = (float) ((x - track.x) / (double) track.width);
        SoundEffects.setVolume(Math.max(0.0f, Math.min(1.0f, value)));
    }

    private int settingsRowAt(int x, int y) {
        for (int i = 0; i < 5; i++) {
            if (settingsRowBounds(i).contains(x, y)) return i;
        }
        return -1;
    }

    private void handleSettingsClick(int row) {
        if (row == 0) {
            SoundEffects.toggleMute();
            levelManager.saveSettings();
            if (!SoundEffects.isMuted()) SoundEffects.play(SoundEffects.Cue.CLICK);
            uiToast = SoundEffects.isMuted() ? "SOUND EFFECTS MUTED." : "SOUND EFFECTS ENABLED.";
        } else if (row == 1) {
            SoundEffects.play(SoundEffects.Cue.CLICK);
            Main.toggleFullScreen();
            uiToast = Main.isFullScreen() ? "SWITCHED TO FULL SCREEN." : "SWITCHED TO WINDOWED MODE.";
        } else if (row == 2) {
            SoundEffects.play(SoundEffects.Cue.CLICK);
            levelManager.setLightingEnabled(!levelManager.isLightingEnabled());
            uiToast = levelManager.isLightingEnabled() ? "GALLERY VIGNETTE ENABLED." : "HIGH VISIBILITY LIGHTING ENABLED.";
        } else if (row == 3) {
            SoundEffects.play(SoundEffects.Cue.CLICK);
            levelManager.setVisionConesEnabled(!levelManager.isVisionConesEnabled());
            uiToast = levelManager.isVisionConesEnabled() ? "GUARD VISION CONES VISIBLE." : "GUARD VISION CONES HIDDEN.";
        } else if (row == 4) {
            SoundEffects.play(SoundEffects.Cue.CLICK);
            levelManager.setPromptsEnabled(!levelManager.isPromptsEnabled());
            uiToast = levelManager.isPromptsEnabled() ? "ACTION PROMPTS VISIBLE." : "ACTION PROMPTS HIDDEN.";
        }
        updateCursor();
        repaint();
    }

    private void drawSettings(Graphics2D g) {
        drawBackdrop(g);

        // Header Plaque
        int hw = 580, hh = 50;
        int hx = (WIDTH - hw) / 2, hy = 32;
        g.setPaint(new GradientPaint(hx, hy, new Color(26, 22, 34, 220), hx, hy + hh, new Color(16, 13, 22, 235)));
        g.fillRoundRect(hx, hy, hw, hh, 8, 8);
        g.setColor(new Color(110, 88, 55));
        g.drawRoundRect(hx, hy, hw, hh, 8, 8);
        g.setColor(new Color(210, 170, 95));
        g.drawRoundRect(hx + 3, hy + 3, hw - 6, hh - 6, 6, 6);

        // Corner decorative rivets
        g.setColor(new Color(255, 220, 130));
        g.fillRect(hx + 6, hy + 6, 4, 4);
        g.fillRect(hx + hw - 10, hy + 6, 4, 4);
        g.fillRect(hx + 6, hy + hh - 10, 4, 4);
        g.fillRect(hx + hw - 10, hy + hh - 10, 4, 4);

        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(255, 230, 145));
        drawCentered(g, "SETTINGS & CONTROLS", WIDTH / 2, hy + 24);
        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(205, 195, 215));
        drawCentered(g, "Click any option below to toggle audio, display, and stealth preferences.", WIDTH / 2, hy + 41);

        String[] icons = { "♫", "⛶", "☼", "👁", "✦" };
        String[] labels = {
            "SOUND EFFECTS", "DISPLAY MODE", "GALLERY LIGHTING", "VISION CONES", "ACTION PROMPTS"
        };
        String[] descs = {
            "Master environmental and sneaking audio cues",
            "Toggle between windowed and borderless fullscreen",
            "Atmospheric dark gallery shadows vs high visibility",
            "Show directional guard flashlight sight beams",
            "Display key indicators above loot, targets and hiding spots"
        };
        boolean[] states = {
            !SoundEffects.isMuted(),
            Main.isFullScreen(),
            levelManager.isLightingEnabled(),
            levelManager.isVisionConesEnabled(),
            levelManager.isPromptsEnabled()
        };
        String[] stateLabels = {
            SoundEffects.isMuted() ? "MUTED" : "ENABLED",
            Main.isFullScreen() ? "FULL SCREEN" : "WINDOWED",
            levelManager.isLightingEnabled() ? "VIGNETTE" : "HIGH VISIBILITY",
            levelManager.isVisionConesEnabled() ? "VISIBLE" : "HIDDEN",
            levelManager.isPromptsEnabled() ? "VISIBLE" : "HIDDEN"
        };

        for (int i = 0; i < 5; i++) {
            Rectangle row = settingsRowBounds(i);
            boolean hovered = hoverX >= 0 && hoverY >= 0 && row.contains(hoverX, hoverY);

            // Card background gradient
            g.setPaint(hovered
                ? new GradientPaint(row.x, row.y, new Color(44, 35, 58, 240), row.x, row.y + row.height, new Color(26, 20, 36, 250))
                : new GradientPaint(row.x, row.y, new Color(28, 23, 36, 215), row.x, row.y + row.height, new Color(16, 13, 22, 235)));
            g.fillRoundRect(row.x, row.y, row.width, row.height, 8, 8);

            // Outer frame
            g.setColor(hovered ? new Color(255, 215, 110) : new Color(105, 88, 72));
            g.drawRoundRect(row.x, row.y, row.width, row.height, 8, 8);

            // Inner subtle rim highlight on hover
            if (hovered) {
                g.setColor(new Color(255, 235, 160, 45));
                g.drawRoundRect(row.x + 1, row.y + 1, row.width - 2, row.height - 2, 7, 7);
            }

            // Left icon badge
            int iconBoxX = row.x + 8;
            int iconBoxY = row.y + 7;
            int iconBoxW = 24;
            int iconBoxH = 24;
            g.setColor(hovered ? new Color(60, 48, 76) : new Color(34, 28, 42));
            g.fillRoundRect(iconBoxX, iconBoxY, iconBoxW, iconBoxH, 4, 4);
            g.setColor(hovered ? new Color(255, 215, 120) : new Color(160, 130, 80));
            g.drawRoundRect(iconBoxX, iconBoxY, iconBoxW, iconBoxH, 4, 4);

            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(hovered ? new Color(255, 235, 160) : new Color(230, 195, 120));
            drawCentered(g, icons[i], iconBoxX + iconBoxW / 2, iconBoxY + 17);

            // Left labels
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(hovered ? new Color(255, 240, 185) : new Color(255, 225, 155));
            g.drawString(labels[i], row.x + 40, row.y + 16);

            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.setColor(new Color(185, 180, 200));
            g.drawString(descs[i], row.x + 40, row.y + 30);

            // Right Toggle Switch Pill
            int swW = 144, swH = 26;
            int swX = row.x + row.width - swW - 10, swY = row.y + (row.height - swH) / 2;
            drawHardwareToggleSwitch(g, swX, swY, swW, swH, states[i], stateLabels[i], i == 0);
            if (i == 0) drawSettingsVolumeBar(g);
        }

        // Tactile Keybindings Console
        int kbx = 90, kby = 328, kbw = 780, kbh = 154;
        g.setPaint(new GradientPaint(kbx, kby, new Color(24, 20, 32, 230), kbx, kby + kbh, new Color(14, 12, 20, 245)));
        g.fillRoundRect(kbx, kby, kbw, kbh, 8, 8);
        g.setColor(new Color(110, 92, 70));
        g.drawRoundRect(kbx, kby, kbw, kbh, 8, 8);

        // Header strip
        g.setPaint(new GradientPaint(kbx + 1, kby + 1, new Color(38, 31, 48, 240), kbx + 1, kby + 27, new Color(25, 20, 33, 240)));
        g.fillRoundRect(kbx + 1, kby + 1, kbw - 2, 26, 6, 6);
        g.setColor(new Color(140, 115, 75));
        g.drawLine(kbx + 1, kby + 27, kbx + kbw - 2, kby + 27);

        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 225, 140));
        drawCentered(g, "⌨ TACTICAL INFILTRATION & HEIST DOSSIER CONTROLS", kbx + kbw / 2, kby + 18);

        // Vertical divider lines
        g.setColor(new Color(65, 54, 72));
        g.drawLine(kbx + 258, kby + 32, kbx + 258, kby + kbh - 10);
        g.drawLine(kbx + 518, kby + 32, kbx + 518, kby + kbh - 10);

        // Column 1: Movement & Stealth
        int c1x = kbx + 16;
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(250, 195, 100));
        g.drawString("[MOVEMENT & STEALTH]", c1x, kby + 40);

        drawKeycap(g, "W", c1x, kby + 48, 20, 20, new Color(255, 215, 120));
        drawKeycap(g, "A", c1x + 24, kby + 48, 20, 20, new Color(255, 215, 120));
        drawKeycap(g, "S", c1x + 48, kby + 48, 20, 20, new Color(255, 215, 120));
        drawKeycap(g, "D", c1x + 72, kby + 48, 20, 20, new Color(255, 215, 120));
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(new Color(205, 200, 215));
        g.drawString("Move Operative", c1x + 100, kby + 62);

        drawKeycap(g, "SHIFT", c1x, kby + 76, 52, 20, new Color(245, 175, 80));
        g.drawString("Sprint (Loud, Drains Stamina)", c1x + 60, kby + 90);

        drawKeycap(g, "CTRL", c1x, kby + 104, 46, 20, new Color(100, 235, 150));
        g.drawString("Silent Sneak (0% Footstep Noise)", c1x + 54, kby + 118);

        // Column 2: Heist Actions
        int c2x = kbx + 276;
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(80, 220, 245));
        g.drawString("[TACTICAL HEIST ACTIONS]", c2x, kby + 40);

        drawKeycap(g, "E", c2x, kby + 48, 24, 20, new Color(255, 215, 120));
        g.drawString("Forge, Swap, Steal & Hide", c2x + 32, kby + 62);

        drawKeycap(g, "Q", c2x, kby + 76, 24, 20, new Color(245, 190, 80));
        g.drawString("Throw Acoustic Distraction Coin", c2x + 32, kby + 90);

        drawKeycap(g, "G", c2x, kby + 104, 24, 20, new Color(200, 140, 245));
        g.drawString("Deploy Chemical Smoke Screen", c2x + 32, kby + 118);

        // Column 3: System & Interface
        int c3x = kbx + 536;
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(195, 180, 235));
        g.drawString("[OPERATIONS & SYSTEM]", c3x, kby + 40);

        drawKeycap(g, "ESC / P", c3x, kby + 48, 62, 20, new Color(215, 195, 145));
        g.drawString("Pause / Field Dossier", c3x + 70, kby + 62);

        drawKeycap(g, "F11", c3x, kby + 76, 38, 20, new Color(140, 210, 255));
        g.drawString("Toggle Borderless Fullscreen", c3x + 46, kby + 90);

        drawKeycap(g, "CLICK", c3x, kby + 104, 48, 20, new Color(235, 185, 100));
        g.drawString("Interact & Paintbrush Tool", c3x + 56, kby + 118);

        if (!uiToast.isEmpty()) {
            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(new Color(255, 225, 140));
            drawCentered(g, uiToast, WIDTH / 2, 492);
        }
        drawButton(g, "BACK", 390, 508, false);
    }

    private void drawSettingsVolumeBar(Graphics2D g) {
        Rectangle track = settingsVolumeTrackBounds();
        g.setColor(new Color(70, 64, 76));
        g.fillRoundRect(track.x, track.y + 4, track.width, 6, 6, 6);
        int fillWidth = (int) Math.round(track.width * SoundEffects.getVolume());
        g.setColor(SoundEffects.isMuted() ? new Color(120, 112, 120) : new Color(225, 181, 100));
        g.fillRoundRect(track.x, track.y + 4, fillWidth, 6, 6, 6);
        g.setColor(new Color(255, 219, 142));
        g.fillOval(track.x + fillWidth - 6, track.y, 12, 14);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(230, 195, 120));
        g.drawString((int) Math.round(SoundEffects.getVolume() * 100) + "%",
            track.x + track.width + 8, track.y + 11);
    }

    private void drawHardwareToggleSwitch(Graphics2D g, int x, int y, int w, int h, boolean on, String text, boolean isAudio) {
        // Outer metallic bezel
        g.setColor(new Color(12, 10, 16, 120));
        g.fillRoundRect(x - 1, y, w + 2, h + 2, h + 2, h + 2);

        // Track pill
        g.setPaint(on
            ? new GradientPaint(x, y, new Color(18, 64, 34), x, y + h, new Color(10, 42, 22))
            : new GradientPaint(x, y, new Color(48, 24, 28), x, y + h, new Color(26, 14, 18)));
        g.fillRoundRect(x, y, w, h, h, h);

        // Track border glow
        g.setColor(on ? new Color(60, 215, 115) : new Color(180, 75, 75));
        g.drawRoundRect(x, y, w, h, h, h);

        // Status text label inside track
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        FontMetrics fm = g.getFontMetrics();

        int kd = h - 6; // knob diameter = 20
        int kx = on ? (x + w - kd - 3) : (x + 3);
        int ky = y + 3;

        if (on) {
            g.setColor(new Color(140, 255, 185));
            String displayStr = isAudio ? "ON ▂▃▅" : text;
            int textW = fm.stringWidth(displayStr);
            int availW = (kx - 4) - (x + 6);
            int tx = (x + 6) + Math.max(0, (availW - textW) / 2);
            g.drawString(displayStr, tx, y + 17);
        } else {
            g.setColor(new Color(255, 145, 145));
            String displayStr = isAudio ? "MUTED ✕" : text;
            int textW = fm.stringWidth(displayStr);
            int startX = kx + kd + 4;
            int availW = (x + w - 6) - startX;
            int tx = startX + Math.max(0, (availW - textW) / 2);
            g.drawString(displayStr, tx, y + 17);
        }

        // Knob shadow
        g.setColor(new Color(6, 5, 10, 160));
        g.fillOval(kx + 1, ky + 2, kd, kd);

        // Knob metallic brass gradient
        g.setPaint(new GradientPaint(kx, ky, new Color(255, 235, 170), kx + kd, ky + kd, new Color(160, 130, 70)));
        g.fillOval(kx, ky, kd, kd);
        g.setColor(new Color(90, 70, 35));
        g.drawOval(kx, ky, kd, kd);

        // Inner metallic bevel ring
        g.setColor(new Color(255, 245, 205));
        g.drawOval(kx + 1, ky + 1, kd - 2, kd - 2);

        // Glowing center LED jewel
        g.setColor(on ? new Color(75, 255, 135) : new Color(255, 75, 75));
        g.fillOval(kx + kd / 2 - 3, ky + kd / 2 - 3, 6, 6);
        g.setColor(Color.WHITE);
        g.fillOval(kx + kd / 2 - 1, ky + kd / 2 - 2, 2, 2);
    }

    private void drawKeycap(Graphics2D g, String label, int x, int y, int w, int h, Color accent) {
        // Drop shadow
        g.setColor(new Color(6, 5, 10, 180));
        g.fillRoundRect(x, y + 2, w, h, 4, 4);

        // Keycap body gradient
        g.setPaint(new GradientPaint(x, y, new Color(42, 36, 52), x, y + h, new Color(26, 22, 34)));
        g.fillRoundRect(x, y, w, h, 4, 4);

        // Top highlight bevel
        g.setColor(new Color(88, 80, 105));
        g.drawLine(x + 2, y + 1, x + w - 3, y + 1);

        // Accent outline
        g.setColor(accent != null ? accent : new Color(160, 140, 105));
        g.drawRoundRect(x, y, w, h, 4, 4);

        // Centered Key Label
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(accent != null ? accent : new Color(255, 235, 170));
        drawCentered(g, label, x + w / 2, y + h / 2 + 4);
    }

    private Rectangle galleryWingTabBounds(int wing) {
        int w = 158;
        int gap = 8;
        int startX = (WIDTH - (5 * w + 4 * gap)) / 2;
        return new Rectangle(startX + wing * (w + gap), 82, w, 34);
    }

    private int galleryWingTabAt(int x, int y) {
        for (int i = 0; i < 5; i++) {
            if (galleryWingTabBounds(i).contains(x, y)) return i;
        }
        return -1;
    }

    private Rectangle galleryPaintingBounds(int index, int total) {
        if (total == 1) {
            return new Rectangle(120, 126, 720, 240);
        }
        int col = index % 2;
        int row = index / 2;
        return new Rectangle(64 + col * 428, 124 + row * 174, 404, 162);
    }

    private String galleryPaintingAt(int x, int y) {
        MuseumLevel level = MuseumLevel.get(gallerySelectedWing);
        java.util.List<String> list = level.getPaintingNames();
        for (int i = 0; i < list.size(); i++) {
            if (galleryPaintingBounds(i, list.size()).contains(x, y)) {
                return list.get(i);
            }
        }
        return null;
    }

    private Rectangle galleryInspectCloseBounds() {
        return new Rectangle(370, 485, 220, 36);
    }

    private void drawPictureFrame(Graphics2D g, int fx, int fy, int fw, int fh, String pName, boolean isCollected) {
        // Baroque gold frame
        g.setColor(new Color(135, 100, 45));
        g.fillRoundRect(fx, fy, fw, fh, 6, 6);
        g.setColor(new Color(235, 195, 105));
        g.drawRoundRect(fx, fy, fw, fh, 6, 6);
        g.setColor(new Color(75, 50, 20));
        g.drawRoundRect(fx + 2, fy + 2, fw - 4, fh - 4, 4, 4);

        drawCornerRivet(g, fx + 5, fy + 5);
        drawCornerRivet(g, fx + fw - 5, fy + 5);
        drawCornerRivet(g, fx + 5, fy + fh - 5);
        drawCornerRivet(g, fx + fw - 5, fy + fh - 5);

        // Canvas inset
        int cx = fx + 8, cy = fy + 8, cw = fw - 16, ch = fh - 16;
        g.setColor(new Color(12, 11, 15));
        g.fillRect(cx, cy, cw, ch);

        if (isCollected) {
            BufferedImage art = MasterpieceCatalog.getMasterpiece(pName);
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(art, cx, cy, cw, ch, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);

            // Overhead soft spotlight cone
            g.setPaint(new GradientPaint(cx + cw / 2, cy - 8, new Color(255, 240, 180, 50), cx + cw / 2, cy + ch, new Color(255, 240, 180, 0)));
            int[] spX = {cx + cw / 2 - 14, cx + cw / 2 + 14, cx + cw, cx};
            int[] spY = {cy, cy, cy + ch, cy + ch};
            g.fillPolygon(spX, spY, 4);
        } else {
            // Velvet shadow drape
            g.setColor(new Color(22, 20, 28));
            g.fillRect(cx, cy, cw, ch);
            g.setColor(new Color(36, 32, 44));
            for (int ly = cy + 6; ly < cy + ch; ly += 10) g.drawLine(cx + 4, ly, cx + cw - 4, ly);

            int lcx = cx + cw / 2, lcy = cy + ch / 2 - 6;
            g.setColor(new Color(210, 165, 60));
            g.fillRoundRect(lcx - 10, lcy, 20, 16, 4, 4);
            g.setColor(new Color(255, 230, 140));
            g.drawRoundRect(lcx - 10, lcy, 20, 16, 4, 4);
            g.setColor(new Color(40, 28, 10));
            g.fillOval(lcx - 2, lcy + 5, 4, 4);
            g.drawLine(lcx, lcy + 7, lcx, lcy + 11);

            g.setColor(new Color(210, 165, 60));
            g.setStroke(new BasicStroke(2.0f));
            g.drawArc(lcx - 6, lcy - 10, 12, 14, 0, 180);
            g.setStroke(new BasicStroke(1.0f));

            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.setColor(new Color(185, 175, 165));
            drawCentered(g, "UNCLAIMED HEIST", cx + cw / 2, lcy + 28);
        }
    }

    private void drawMuseumDossierPlaque(Graphics2D g, int px, int py, int pw, int ph, String pName, int wing, boolean isCollected, int score, int time) {
        g.setColor(new Color(32, 28, 38));
        g.fillRoundRect(px, py, pw, ph, 8, 8);
        g.setColor(new Color(190, 150, 80));
        g.drawRoundRect(px, py, pw, ph, 8, 8);
        g.setColor(new Color(75, 55, 30));
        g.drawRoundRect(px + 2, py + 2, pw - 4, ph - 4, 6, 6);

        int tx = px + 20;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(210, 175, 100));
        g.drawString("MUSEUM ACCESSION DOSSIER", tx, py + 26);

        g.setFont(new Font("Monospaced", Font.BOLD, 17));
        g.setColor(new Color(255, 230, 155));
        g.drawString(pName.toUpperCase(), tx, py + 48);

        g.setFont(new Font("Monospaced", Font.ITALIC, 11));
        g.setColor(new Color(205, 195, 215));
        g.drawString(MasterpieceCatalog.getArtist(pName) + "  •  Oil on Belgian Linen", tx, py + 68);

        int estVal = 250000 + (wing * 100000);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(245, 215, 120));
        g.drawString("ESTIMATED BLACK MARKET VALUE: $" + String.format("%,d", estVal), tx, py + 95);

        // Lore description
        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(185, 180, 195));
        g.drawString("Acquired under high-security surveillance in the Classic Gallery.", tx, py + 118);
        g.drawString("The museum staff remains baffled by the swapped counterfeit.", tx, py + 132);

        // Status ribbon
        if (isCollected) {
            g.setColor(new Color(22, 60, 35));
            g.fillRoundRect(tx, py + 150, pw - 40, 32, 6, 6);
            g.setColor(new Color(65, 215, 120));
            g.drawRoundRect(tx, py + 150, pw - 40, 32, 6, 6);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(130, 255, 170));
            g.drawString("✔ SECURED IN VAULT  |  RECORD: " + time / 60 + ":" + String.format("%02d", time % 60) + " (" + score + " PTS)", tx + 14, py + 170);
        } else {
            g.setColor(new Color(50, 28, 30));
            g.fillRoundRect(tx, py + 150, pw - 40, 32, 6, 6);
            g.setColor(new Color(220, 80, 80));
            g.drawRoundRect(tx, py + 150, pw - 40, 32, 6, 6);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(255, 140, 140));
            g.drawString("🔒 HANGING IN THE MUSEUM  |  INFILTRATE & FORGE TO CLAIM", tx + 14, py + 170);
        }

        // Inspect Button
        int bx = tx, by = py + 192, bw = pw - 40, bh = 26;
        g.setColor(new Color(60, 48, 34));
        g.fillRoundRect(bx, by, bw, bh, 5, 5);
        g.setColor(new Color(230, 190, 100));
        g.drawRoundRect(bx, by, bw, bh, 5, 5);
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(255, 235, 175));
        drawCentered(g, "🔍 CLICK TO INSPECT MASTERPIECE CANVAS", bx + bw / 2, by + 17);
    }

    private void drawArtInspectorModal(Graphics2D g, String paintingName) {
        g.setColor(new Color(6, 8, 14, 235));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int mx = 150, my = 35, mw = 660, mh = 530;
        g.setColor(new Color(22, 20, 28));
        g.fillRoundRect(mx, my, mw, mh, 12, 12);
        g.setColor(new Color(215, 175, 90));
        g.drawRoundRect(mx, my, mw, mh, 12, 12);
        g.setColor(new Color(80, 60, 30));
        g.drawRoundRect(mx + 3, my + 3, mw - 6, mh - 6, 10, 10);

        // Header
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(new Color(255, 225, 145));
        drawCentered(g, "MASTERPIECE DOSSIER: " + paintingName.toUpperCase(), mx + mw / 2, my + 26);

        // Large 2x Canvas (448 x 272)
        int cx = mx + (mw - 448) / 2;
        int cy = my + 44;

        // Gold frame
        g.setColor(new Color(140, 105, 45));
        g.fillRoundRect(cx - 8, cy - 8, 448 + 16, 272 + 16, 8, 8);
        g.setColor(new Color(245, 215, 120));
        g.drawRoundRect(cx - 8, cy - 8, 448 + 16, 272 + 16, 8, 8);

        BufferedImage art = MasterpieceCatalog.getMasterpiece(paintingName);
        Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(art, cx, cy, 448, 272, null);
        if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);

        // Lower Dossier Info
        int dy = cy + 272 + 20;
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(new Color(255, 225, 155));
        g.drawString(paintingName, cx, dy + 15);

        g.setFont(new Font("Monospaced", Font.ITALIC, 11));
        g.setColor(new Color(205, 195, 215));
        g.drawString(MasterpieceCatalog.getArtist(paintingName) + "  •  Oil on Belgian Linen", cx, dy + 32);

        // Color Palette Swatches
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(230, 195, 120));
        g.drawString("AUTHENTIC PIGMENTS:", cx, dy + 56);

        Color[] pal = MasterpieceCatalog.getPalette(paintingName);
        for (int p = 0; p < pal.length; p++) {
            int sx = cx + 140 + p * 24;
            g.setColor(pal[p]);
            g.fillRect(sx, dy + 44, 18, 16);
            g.setColor(new Color(240, 220, 160));
            g.drawRect(sx, dy + 44, 18, 16);
        }

        // Close Button
        Rectangle closeBtn = galleryInspectCloseBounds();
        boolean closeHover = hoverX >= 0 && hoverY >= 0 && closeBtn.contains(hoverX, hoverY);
        g.setColor(closeHover ? new Color(90, 42, 42) : new Color(60, 32, 32));
        g.fillRoundRect(closeBtn.x, closeBtn.y, closeBtn.width, closeBtn.height, 6, 6);
        g.setColor(new Color(230, 120, 120));
        g.drawRoundRect(closeBtn.x, closeBtn.y, closeBtn.width, closeBtn.height, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 220, 220));
        drawCentered(g, "✕ CLOSE INSPECTION (ESC)", closeBtn.x + closeBtn.width / 2, closeBtn.y + 22);
    }

    private void drawGallery(Graphics2D g) {
        drawBackdrop(g);

        // Header Title
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(255, 222, 140));
        drawCentered(g, "STOLEN MASTERPIECES VAULT", WIDTH / 2, 56);

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(195, 185, 205));
        drawCentered(g, "Private underground reserve. Click any acquired masterpiece to inspect.", WIDTH / 2, 72);

        // Wing Selection Tabs (5 wings)
        String[] shortNames = {"1. CLASSIC", "2. GRAND", "3. ROYAL", "4. ANCIENT", "5. NATIONAL"};
        int totalTabs = MuseumLevel.all().size();
        for (int i = 0; i < totalTabs; i++) {
            Rectangle tab = galleryWingTabBounds(i);
            boolean selected = i == gallerySelectedWing;
            boolean hovered = hoverX >= 0 && hoverY >= 0 && tab.contains(hoverX, hoverY);
            boolean unlocked = levelManager.isUnlocked(i);
            int bestScore = levelManager.getBestScore(i);
            boolean collected = bestScore > 0;

            g.setColor(selected ? new Color(60, 48, 36) : hovered ? new Color(42, 38, 50) : new Color(26, 24, 32));
            g.fillRoundRect(tab.x, tab.y, tab.width, tab.height, 6, 6);
            g.setColor(selected ? GOLD : hovered ? new Color(210, 175, 100) : collected ? new Color(110, 160, 120) : new Color(75, 65, 60));
            g.drawRoundRect(tab.x, tab.y, tab.width, tab.height, 6, 6);

            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(selected ? new Color(255, 230, 160) : unlocked ? new Color(215, 205, 220) : new Color(120, 115, 125));
            String shortName = i < shortNames.length ? shortNames[i] : ((i + 1) + ". WING " + (i + 1));
            drawCentered(g, shortName, tab.x + tab.width / 2, tab.y + 13);

            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            if (collected) {
                g.setColor(new Color(120, 235, 160));
                drawCentered(g, "★ CLAIMED", tab.x + tab.width / 2, tab.y + 25);
            } else if (unlocked) {
                g.setColor(new Color(235, 195, 110));
                drawCentered(g, "UNCLAIMED", tab.x + tab.width / 2, tab.y + 25);
            } else {
                g.setColor(new Color(130, 125, 135));
                drawCentered(g, "🔒 LOCKED", tab.x + tab.width / 2, tab.y + 25);
            }
        }

        // Active Wing Content
        MuseumLevel level = MuseumLevel.get(gallerySelectedWing);
        java.util.List<String> paintings = level.getPaintingNames();
        int wingBestScore = levelManager.getBestScore(gallerySelectedWing);
        int wingBestTime = levelManager.getBestTime(gallerySelectedWing);
        boolean isWingCollected = wingBestScore > 0;

        if (paintings.size() == 1) {
            // Grand Centerpiece layout for Level 0 (1 painting: Moonlit Orchard)
            String pName = paintings.get(0);
            int fx = 120, fy = 126, fw = 350, fh = 240;

            drawPictureFrame(g, fx, fy, fw, fh, pName, isWingCollected);

            int px = 490, py = 126, pw = 350, ph = 240;
            drawMuseumDossierPlaque(g, px, py, pw, ph, pName, gallerySelectedWing, isWingCollected, wingBestScore, wingBestTime);
        } else {
            // 2x2 Grand Exhibition layout for 3 or 4 paintings
            for (int i = 0; i < 4; i++) {
                Rectangle card = galleryPaintingBounds(i, paintings.size());
                boolean hovered = hoverX >= 0 && hoverY >= 0 && card.contains(hoverX, hoverY);

                if (i < paintings.size()) {
                    String pName = paintings.get(i);
                    g.setColor(hovered ? new Color(38, 34, 46) : new Color(25, 24, 32));
                    g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                    g.setColor(hovered ? GOLD : isWingCollected ? new Color(140, 115, 75) : new Color(75, 65, 60));
                    g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);

                    // Left frame
                    int fx = card.x + 12, fy = card.y + 12, fw = 176, fh = 138;
                    drawPictureFrame(g, fx, fy, fw, fh, pName, isWingCollected);

                    // Right plaque info
                    int tx = card.x + 200;
                    g.setFont(new Font("Monospaced", Font.BOLD, 12));
                    g.setColor(new Color(255, 225, 155));
                    g.drawString(pName, tx, card.y + 26);

                    g.setFont(new Font("Monospaced", Font.PLAIN, 10));
                    g.setColor(new Color(185, 180, 195));
                    g.drawString(MasterpieceCatalog.getArtist(pName), tx, card.y + 42);

                    int estValue = 180000 + (gallerySelectedWing * 90000) + (i * 35000);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(245, 215, 120));
                    g.drawString("EST. VALUE: $" + String.format("%,d", estValue), tx, card.y + 64);

                    if (isWingCollected) {
                        g.setFont(new Font("Monospaced", Font.BOLD, 10));
                        g.setColor(new Color(120, 235, 160));
                        g.drawString("✔ SECURED IN VAULT", tx, card.y + 84);
                    } else {
                        g.setFont(new Font("Monospaced", Font.BOLD, 10));
                        g.setColor(new Color(230, 100, 90));
                        g.drawString("🔒 TARGET IN MUSEUM", tx, card.y + 84);
                    }

                    // Inspect Button Pill
                    int bx = tx, by = card.y + 114, bw = 185, bh = 28;
                    g.setColor(hovered ? new Color(85, 68, 42) : new Color(55, 45, 32));
                    g.fillRoundRect(bx, by, bw, bh, 5, 5);
                    g.setColor(new Color(220, 180, 90));
                    g.drawRoundRect(bx, by, bw, bh, 5, 5);
                    g.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g.setColor(new Color(255, 235, 175));
                    drawCentered(g, "🔍 CLICK TO INSPECT", bx + bw / 2, by + 18);
                } else {
                    // Reserve Exhibition slot
                    g.setColor(new Color(20, 19, 25));
                    g.fillRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                    g.setColor(new Color(55, 50, 58));
                    g.drawRoundRect(card.x, card.y, card.width, card.height, 8, 8);
                    g.setFont(new Font("Monospaced", Font.BOLD, 11));
                    g.setColor(new Color(125, 120, 135));
                    drawCentered(g, "VAULT RESERVE BAY", card.x + card.width / 2, card.y + 70);
                    g.setFont(new Font("Monospaced", Font.PLAIN, 9));
                    drawCentered(g, "Additional contraband displays coming soon.", card.x + card.width / 2, card.y + 90);
                }
            }
        }

        drawButton(g, "BACK", 390, 508, false);

        // Art Inspector Modal if active
        if (galleryInspectedPainting != null) {
            drawArtInspectorModal(g, galleryInspectedPainting);
        }
    }

    private void drawCuratorInspection(Graphics2D g) {
        drawBackdrop(g);

        // Header Title
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(255, 222, 140));
        drawCentered(g, "CURATOR'S AUTHENTICATION LAB", WIDTH / 2, 54);

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(195, 185, 205));
        drawCentered(g, "Interpol Art Division & Museum Curators examining recovered exhibits...", WIDTH / 2, 70);

        MuseumMap.Painting stolen = null;
        if (world != null && world.getMap() != null) {
            for (MuseumMap.Painting p : world.getMap().getPaintings()) {
                if (p.isStolen()) {
                    stolen = p;
                    break;
                }
            }
        }

        String pName = stolen != null ? stolen.getName() : "Moonlit Orchard";
        int quality = stolen != null ? stolen.getQuality() : 85;
        String artist = MasterpieceCatalog.getArtist(pName);
        BufferedImage originalArt = MasterpieceCatalog.getMasterpiece(pName);
        BufferedImage fakeArt = stolen != null && stolen.getFakeImage() != null ? stolen.getFakeImage() : originalArt;

        // --- LEFT FRAME: AUTHENTIC ORIGINAL ---
        int lx = 70, ly = 88, lw = 396, lh = 228;
        drawPictureFrame(g, lx, ly, lw, lh, pName, true);
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(255, 220, 130));
        drawCentered(g, "🏛 ORIGINAL: " + pName.toUpperCase(), lx + lw / 2, ly + 20);

        // --- RIGHT FRAME: OPERATIVE'S RECREATED FORGERY ---
        int rx = 494, ry = 88, rw = 396, rh = 228;
        g.setColor(new Color(135, 100, 45));
        g.fillRoundRect(rx, ry, rw, rh, 6, 6);
        g.setColor(new Color(235, 195, 105));
        g.drawRoundRect(rx, ry, rw, rh, 6, 6);
        g.setColor(new Color(75, 50, 20));
        g.drawRoundRect(rx + 2, ry + 2, rw - 4, rh - 4, 4, 4);
        drawCornerRivet(g, rx + 5, ry + 5);
        drawCornerRivet(g, rx + rw - 5, ry + 5);
        drawCornerRivet(g, rx + 5, ry + rh - 5);
        drawCornerRivet(g, rx + rw - 5, ry + rh - 5);

        int rcx = rx + 8, rcy = ry + 26, rcw = rw - 16, rch = rh - 34;
        g.setColor(new Color(12, 11, 15));
        g.fillRect(rcx, rcy, rcw, rch);
        if (fakeArt != null) {
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(fakeArt, rcx, rcy, rcw, rch, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(130, 240, 175));
        drawCentered(g, "🖌 OPERATIVE'S FORGERY (" + quality + "% MATCH)", rx + rw / 2, ry + 20);

        // Animated Magnifying Loupe Scanner on Forgery Canvas
        double sweep = (Math.sin(animationFrame * 0.05) + 1.0) / 2.0;
        int loupeX = rcx + 28 + (int) (sweep * (rcw - 56));
        int loupeY = rcy + rch / 2 + (int) (Math.sin(animationFrame * 0.08) * 22);

        g.setColor(new Color(255, 255, 255, 35));
        g.fillOval(loupeX - 22, loupeY - 22, 44, 44);
        g.setColor(new Color(255, 215, 100, 210));
        g.setStroke(new BasicStroke(2.0f));
        g.drawOval(loupeX - 22, loupeY - 22, 44, 44);
        g.setStroke(new BasicStroke(1.0f));

        g.setColor(new Color(255, 230, 140, 170));
        g.drawLine(loupeX - 10, loupeY, loupeX + 10, loupeY);
        g.drawLine(loupeX, loupeY - 10, loupeX, loupeY + 10);

        g.setColor(new Color(205, 160, 75));
        g.setStroke(new BasicStroke(3.0f));
        g.drawLine(loupeX + 16, loupeY + 16, loupeX + 30, loupeY + 30);
        g.setStroke(new BasicStroke(1.0f));

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(255, 235, 170));
        drawCentered(g, "🔍 ANALYZING PIGMENT", loupeX, Math.max(ry + 32, loupeY - 26));

        // --- CENTER ASSESSMENT DOSSIER ---
        int cx = 70, cy = 328, cw = 820, ch = 162;
        g.setColor(new Color(25, 23, 33, 240));
        g.fillRoundRect(cx, cy, cw, ch, 8, 8);
        g.setColor(new Color(180, 140, 75));
        g.drawRoundRect(cx, cy, cw, ch, 8, 8);
        g.setColor(new Color(75, 55, 30));
        g.drawRoundRect(cx + 2, cy + 2, cw - 4, ch - 4, 6, 6);

        // Panel 1: Accuracy Gauge (Left, w = 220)
        int p1x = cx + 18, p1y = cy + 12;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(210, 175, 100));
        drawCentered(g, "REPLICATION ACCURACY", p1x + 100, p1y + 12);

        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        Color accColor = quality >= 80 ? new Color(110, 235, 150)
            : quality >= 60 ? new Color(245, 205, 90) : new Color(240, 90, 80);
        g.setColor(accColor);
        drawCentered(g, quality + "%", p1x + 100, p1y + 42);

        int colorScore = stolen != null && stolen.getBreakdown() != null ? stolen.getBreakdown().getColorScore() : quality;
        int shapeScore = stolen != null && stolen.getBreakdown() != null ? stolen.getBreakdown().getShapeScore() : quality;
        int posScore = stolen != null && stolen.getBreakdown() != null ? stolen.getBreakdown().getPositionScore() : quality;

        drawMiniPillarBar(g, "COLOR 35%", colorScore, p1x + 10, p1y + 54, 180);
        drawMiniPillarBar(g, "SHAPE 35%", shapeScore, p1x + 10, p1y + 80, 180);
        drawMiniPillarBar(g, "ALIGN 30%", posScore, p1x + 10, p1y + 106, 180);

        // Panel 2: Curator's Verdict (Center, w = 360)
        int p2x = cx + 240, p2y = cy + 16;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(210, 175, 100));
        g.drawString("CURATOR'S LAB EVALUATION", p2x, p2y + 14);

        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(215, 205, 220));
        if (quality >= 80) {
            g.drawString("Chief Curator: 'The pigment blend and stroke fidelity are", p2x, p2y + 36);
            g.drawString("indistinguishable from the 19th century master.'", p2x, p2y + 50);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(110, 235, 150));
            g.drawString("✔ FOOLED MUSEUM STAFF  —  UNDETECTED ON EXHIBIT", p2x, p2y + 72);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.setColor(new Color(175, 170, 185));
            g.drawString("Security reported zero anomalies during shift change.", p2x, p2y + 92);
        } else if (quality >= 60) {
            g.drawString("Chief Curator: 'The canvas appears authentic at glance,", p2x, p2y + 36);
            g.drawString("though subtle color variations arouse minor suspicion.'", p2x, p2y + 50);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(245, 205, 90));
            g.drawString("⚠️ ACCEPTED WITH INVESTIGATION  —  SECURITY ON ALERT", p2x, p2y + 72);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.setColor(new Color(175, 170, 185));
            g.drawString("Forensic audit scheduled in 48 hours. Operative safe.", p2x, p2y + 92);
        } else {
            g.drawString("Chief Curator: 'A grotesque forgery! The linseed oil is", p2x, p2y + 36);
            g.drawString("still tacky and the brush strokes are completely off!'", p2x, p2y + 50);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(240, 90, 80));
            g.drawString("🚨 FORGERY EXPOSED  —  MUSEUM ALARMS BLARING", p2x, p2y + 72);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.setColor(new Color(175, 170, 185));
            g.drawString("Interpol was alerted immediately. Cut reduced for damage control.", p2x, p2y + 92);
        }

        // Panel 3: Black Market Bounty (Right, w = 190)
        int p3x = cx + 620, p3y = cy + 16;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(210, 175, 100));
        g.drawString("BLACK MARKET FENCE", p3x, p3y + 14);

        int estVal = 250000 + (selectedLevel * 100000);
        int payout = (int) (estVal * (quality / 100.0));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(255, 225, 155));
        g.drawString("VALUATION: $" + String.format("%,d", estVal), p3x, p3y + 36);
        g.setColor(new Color(110, 235, 150));
        g.drawString("FENCE CUT: $" + String.format("%,d", payout), p3x, p3y + 54);

        int rewardCredits = lastResult != null ? lastResult.getReward()
            : (quality >= 80 ? 4 : quality >= 60 ? 2 : 1);
        g.setColor(new Color(255, 215, 0));
        g.drawString("CREDITS:   +" + rewardCredits + " CR", p3x, p3y + 72);

        // Wax seal badge
        int sealW = 160, sealH = 26;
        int sealX = p3x, sealY = p3y + 88;
        g.setColor(quality >= 80 ? new Color(20, 55, 30) : quality >= 60 ? new Color(55, 42, 18) : new Color(55, 20, 20));
        g.fillRoundRect(sealX, sealY, sealW, sealH, 6, 6);
        g.setColor(accColor);
        g.drawRoundRect(sealX, sealY, sealW, sealH, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        drawCentered(g, quality >= 80 ? "✔ AUTHENTICATED" : quality >= 60 ? "⚠️ CAUTION" : "✖ REJECTED",
            sealX + sealW / 2, sealY + 17);

        // Bottom Continue Button
        drawButton(g, "READ CHRONICLE ➔", 390, 508, false);
    }

    private void drawObjectiveWindow(Graphics2D g) {
        g.setColor(new Color(2, 5, 12, 190));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(20, 28, 42));
        g.fillRoundRect(OBJECTIVE_WINDOW_BOUNDS.x, OBJECTIVE_WINDOW_BOUNDS.y,
            OBJECTIVE_WINDOW_BOUNDS.width, OBJECTIVE_WINDOW_BOUNDS.height, 12, 12);
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(225, 181, 100));
        g.drawRoundRect(OBJECTIVE_WINDOW_BOUNDS.x, OBJECTIVE_WINDOW_BOUNDS.y,
            OBJECTIVE_WINDOW_BOUNDS.width, OBJECTIVE_WINDOW_BOUNDS.height, 12, 12);
        g.setFont(new Font("Serif", Font.BOLD, 22));
        g.setColor(new Color(255, 219, 142));
        drawCentered(g, "YOUR HEIST OBJECTIVE", WIDTH / 2, 190);

        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(new Color(235, 230, 215));
        String[] objectives = {
            "1. Find the target paintings inside the museum.",
            "2. Approach a painting and hold E to replicate it.",
            "3. Complete the replication process.",
            "4. Replace the original artwork using F.",
            "5. Avoid guards and security cameras.",
            "6. Reach the exit after replacing all required paintings."
        };
        int y = 218;
        for (String line : objectives) {
            g.drawString(line, 250, y);
            y += 24;
        }

        g.setFont(new Font("Serif", Font.BOLD, 16));
        g.setColor(new Color(255, 219, 142));
        g.drawString("CONTROLS", 250, 382);
        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g.setColor(new Color(205, 215, 225));
        String[] controls = {
            "WASD / Arrows - Move",
            "Shift - Sprint",
            "Ctrl - Sneak",
            "E - Interact / Copy",
            "F - Swap artwork",
            "Q - Distraction",
            "P - Pause"
        };
        y = 402;
        for (int i = 0; i < controls.length; i++) {
            int column = i < 4 ? 250 : 470;
            int row = i < 4 ? y + i * 18 : y + (i - 4) * 18;
            g.drawString(controls[i], column, row);
        }

        g.setColor(new Color(12, 14, 20));
        g.fillRoundRect(OBJECTIVE_CLOSE_BOUNDS.x, OBJECTIVE_CLOSE_BOUNDS.y,
            OBJECTIVE_CLOSE_BOUNDS.width, OBJECTIVE_CLOSE_BOUNDS.height, 8, 8);
        g.setColor(new Color(235, 198, 108));
        g.drawRoundRect(OBJECTIVE_CLOSE_BOUNDS.x, OBJECTIVE_CLOSE_BOUNDS.y,
            OBJECTIVE_CLOSE_BOUNDS.width, OBJECTIVE_CLOSE_BOUNDS.height, 8, 8);
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.drawString("X", 710, 183);
    }

    private void drawTutorialOverlay(Graphics2D g) {
        g.setColor(new Color(8, 10, 18, 225));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int pw = 560, ph = 390;
        int px = (WIDTH - pw) / 2, py = (HEIGHT - ph) / 2;
        g.setColor(new Color(22, 26, 38));
        g.fillRoundRect(px, py, pw, ph, 14, 14);
        g.setColor(new Color(235, 198, 108));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(px, py, pw, ph, 14, 14);

        String[][] steps = {
            {"MOVEMENT", "WASD or Arrow Keys move through the museum."},
            {"SPRINT", "Hold SHIFT to sprint. Running creates noise."},
            {"SNEAK", "Hold CTRL to sneak and move quietly."},
            {"INTERACT", "Hold E near paintings, hiding spots, doors, or passages."},
            {"HIDING SPOTS", "Enter wardrobes and lockers to break visual contact."},
            {"GUARD DETECTION", "Yellow markers mean suspicion. Red markers mean alarm."},
            {"DISTRACTION", "Press Q to throw a distraction and divert guards."},
            {"MUSEUM NAVIGATION", "Study rooms, use cover, and plan a route to the exit."},
            {"REPLICATION", "Approach a painting, hold E, and enter the forgery studio."},
            {"REPLACE & PRACTICE", "Draw the replica, finish it, replace the original with F, then exit."}
        };
        String[] step = steps[Math.max(0, Math.min(tutorialIndex, steps.length - 1))];
        g.setFont(new Font("Serif", Font.BOLD, 24));
        g.setColor(new Color(255, 219, 142));
        drawCentered(g, step[0], WIDTH / 2, py + 46);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(new Color(180, 170, 155));
        drawCentered(g, "BASIC TUTORIAL  " + (tutorialIndex + 1) + " / " + steps.length, WIDTH / 2, py + 72);
        g.setFont(new Font("Monospaced", Font.PLAIN, 15));
        g.setColor(new Color(235, 230, 215));
        drawWrappedText(g, step[1], px + 24, py + 118, pw - 48, 22);
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(125, 205, 235));
        drawCentered(g, tutorialIndex >= 8
            ? "The next page starts the real practice museum."
            : "Tip: Read each control before continuing.", WIDTH / 2, py + 204);

        drawButton(g, "BACK", TUTORIAL_BACK_BOUNDS.x, TUTORIAL_BACK_BOUNDS.y,
            tutorialIndex > 0);
        drawButton(g, "SKIP", TUTORIAL_SKIP_BOUNDS.x, TUTORIAL_SKIP_BOUNDS.y, false);
        drawButton(g, tutorialIndex == 9 ? "PRACTICE" : "NEXT",
            TUTORIAL_NEXT_BOUNDS.x, TUTORIAL_NEXT_BOUNDS.y, true);
    }

    private void drawVictory(Graphics2D g) {
        // Darkened museum backdrop
        g.setColor(new Color(6, 8, 12, 230));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int nx = 195;
        int ny = 22;
        int nw = 570;
        int nh = 495;

        // Vintage newsprint paper backing
        g.setColor(new Color(244, 239, 227));
        g.fillRoundRect(nx, ny, nw, nh, 8, 8);
        g.setColor(new Color(40, 34, 28));
        g.setStroke(new BasicStroke(2.0f));
        g.drawRoundRect(nx, ny, nw, nh, 8, 8);
        g.drawRect(nx + 6, ny + 6, nw - 12, nh - 12);
        g.setStroke(new BasicStroke(1.0f));

        // Newspaper Masthead
        g.setFont(new Font("Serif", Font.BOLD, 26));
        g.setColor(new Color(25, 20, 16));
        drawCentered(g, "THE METROPOLITAN CHRONICLE", nx + nw / 2, ny + 38);

        // Dateline divider
        g.setColor(new Color(60, 50, 40));
        g.drawLine(nx + 14, ny + 46, nx + nw - 14, ny + 46);
        g.drawLine(nx + 14, ny + 49, nx + nw - 14, ny + 49);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(90, 80, 70));
        drawCentered(g, "SPECIAL CRIME REPORT  •  PRICE FIVE CENTS  •  EXTRA EDITION", nx + nw / 2, ny + 59);

        g.setColor(new Color(60, 50, 40));
        g.drawLine(nx + 14, ny + 64, nx + nw - 14, ny + 64);

        // Bold Banner Headline
        g.setFont(new Font("Serif", Font.BOLD, 17));
        g.setColor(new Color(180, 30, 25));
        drawCentered(g, "MASTERPIECE SWAPPED IN DARING MIDNIGHT HEIST!", nx + nw / 2, ny + 85);

        String museumName = (world != null && world.getLevel() != null) ? world.getLevel().getName() : "Museum Gallery";
        g.setFont(new Font("Serif", Font.ITALIC, 11));
        g.setColor(new Color(50, 45, 40));
        drawCentered(g, "Curators baffled at " + museumName + " as hand-painted forgery fools security!", nx + nw / 2, ny + 102);

        // --- LEFT: NEWSPAPER PHOTO OF FORGERY ---
        int photoX = nx + 22;
        int photoY = ny + 115;
        int photoW = 205;
        int photoH = 135;

        g.setColor(new Color(220, 215, 205));
        g.fillRect(photoX, photoY, photoW, photoH);
        g.setColor(new Color(60, 52, 42));
        g.drawRect(photoX, photoY, photoW, photoH);

        // Draw the player's actual hand-painted forgery
        BufferedImage fakePhoto = null;
        if (world != null && world.getMap() != null) {
            for (MuseumMap.Painting p : world.getMap().getPaintings()) {
                if (p.isStolen() && p.getFakeImage() != null) {
                    fakePhoto = p.getFakeImage();
                    break;
                }
            }
        }
        if (fakePhoto != null) {
            g.drawImage(fakePhoto, photoX + 4, photoY + 4, photoW - 8, photoH - 24, null);
        } else {
            g.setColor(new Color(140, 130, 115));
            g.fillRect(photoX + 4, photoY + 4, photoW - 8, photoH - 24);
        }

        g.setFont(new Font("Monospaced", Font.PLAIN, 8));
        g.setColor(new Color(80, 70, 60));
        drawCentered(g, "PHOTO: The replica hung on gallery wall", photoX + photoW / 2, photoY + photoH - 6);

        // --- RIGHT: HEIST LOOT DOSSIER ---
        int dosX = nx + 245;
        int dosY = ny + 115;
        int dosW = 295;
        int dosH = 235;

        g.setColor(new Color(236, 230, 216));
        g.fillRoundRect(dosX, dosY, dosW, dosH, 6, 6);
        g.setColor(new Color(185, 170, 150));
        g.drawRoundRect(dosX, dosY, dosW, dosH, 6, 6);

        // 3 Gold Stars with 3D drop shadow
        int stars = lastResult == null ? 0 : lastResult.getStars();
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.setColor(new Color(60, 45, 20, 80));
        drawCentered(g, starString(stars), dosX + dosW / 2 + 1, dosY + 26);
        g.setColor(new Color(218, 165, 32));
        drawCentered(g, starString(stars), dosX + dosW / 2, dosY + 25);

        // Star criteria legend
        g.setFont(new Font("Monospaced", Font.PLAIN, 8));
        g.setColor(new Color(110, 95, 80));
        String starCriteria = stars == 3 ? "★★★ FLAWLESS GHOST HEIST (MAX RATING)"
            : stars == 2 ? "★★ EXCELLENT FORGERY (CLEARED ≥70%)" : "★ HEIST COMPLETED (CLEARED)";
        drawCentered(g, starCriteria, dosX + dosW / 2, dosY + 38);

        // Ledger breakdown
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(35, 30, 25));
        drawCentered(g, "BLACK-MARKET FENCE LEDGER", dosX + dosW / 2, dosY + 54);

        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(55, 48, 42));
        int rowY = dosY + 70;
        int stolenCount = lastResult != null ? lastResult.getPaintingsStolen() : 1;
        int targetCount = lastResult != null ? lastResult.getTargetPaintings() : 1;
        int avgAcc = lastResult != null ? lastResult.getAverageAccuracy() : 85;
        int colorAcc = lastResult != null ? lastResult.getColorAccuracy() : avgAcc;
        int shapeAcc = lastResult != null ? lastResult.getShapeAccuracy() : avgAcc;
        int posAcc = lastResult != null ? lastResult.getPositionAccuracy() : avgAcc;
        int alertVal = lastResult != null ? lastResult.getDetectionIncidents() : 0;
        int timeVal = lastResult != null ? lastResult.getTimeRemaining() : 60;
        int elapsedVal = lastResult != null ? lastResult.getElapsedSeconds() : 45;

        int stolenLoot = lastResult != null ? lastResult.getStolenLoot() : 0;
        int totalLoot = lastResult != null ? lastResult.getTotalLoot() : 0;
        int bonusLoot = lastResult != null ? lastResult.getBonusLoot() : 0;
        int lootR = lastResult != null ? lastResult.getLootReward() : 0;

        g.drawString("EXHIBITS SECURED", dosX + 14, rowY);
        g.drawString(stolenCount + "/" + targetCount + " SWAPPED", dosX + dosW - 95, rowY);
        rowY += 15;

        g.drawString("FORGERY MATCH", dosX + 14, rowY);
        g.setColor(avgAcc >= 85 ? new Color(25, 120, 50) : avgAcc >= 70 ? new Color(160, 110, 20) : new Color(160, 40, 30));
        g.drawString(avgAcc + "% [C:" + colorAcc + " S:" + shapeAcc + " P:" + posAcc + "]", dosX + dosW - 130, rowY);
        rowY += 15;

        g.setColor(new Color(55, 48, 42));
        g.drawString("VALUABLES LOOTED", dosX + 14, rowY);
        if (totalLoot > 0) {
            g.setColor(stolenLoot == totalLoot ? new Color(25, 120, 50) : new Color(180, 120, 30));
            g.drawString(stolenLoot + "/" + totalLoot + " ($" + bonusLoot + ")", dosX + dosW - 105, rowY);
        } else {
            g.drawString("NONE IN WING", dosX + dosW - 95, rowY);
        }
        rowY += 15;

        g.setColor(new Color(55, 48, 42));
        g.drawString("STEALTH STATUS", dosX + 14, rowY);
        if (alertVal == 0) {
            g.setColor(new Color(25, 120, 50));
            g.drawString("GHOST (0 ALERTS)", dosX + dosW - 110, rowY);
        } else {
            g.setColor(new Color(160, 50, 40));
            g.drawString(alertVal + " DETECTION(S)", dosX + dosW - 105, rowY);
        }
        rowY += 15;

        g.setColor(new Color(55, 48, 42));
        g.drawString("TIME ELAPSED", dosX + 14, rowY);
        g.drawString(elapsedVal + "s (" + timeVal + "s left)", dosX + dosW - 115, rowY);
        rowY += 15;

        g.drawString("BONUS BREAKDOWN", dosX + 14, rowY);
        int baseR = lastResult != null ? lastResult.getBaseReward() : 15;
        int accR = lastResult != null ? lastResult.getAccuracyBonus() : 15;
        int stR = lastResult != null ? lastResult.getStealthBonus() : 15;
        int tmR = lastResult != null ? lastResult.getTimeBonus() : 5;
        g.setColor(new Color(30, 100, 50));
        String bonusStr = "+" + baseR + "B +" + accR + "A +" + stR + "S +" + tmR + "T" + (lootR > 0 ? " +" + lootR + "L" : "");
        g.drawString(bonusStr, dosX + dosW - 145, rowY);
        rowY += 16;

        g.setColor(new Color(35, 30, 25));
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.drawString("TOTAL CREDITS", dosX + 14, rowY);
        int rewardVal = lastResult != null ? lastResult.getReward() : 50;
        g.setColor(new Color(22, 120, 48));
        g.drawString("+" + rewardVal + " CREDITS", dosX + dosW - 105, rowY);

        // Stamped Wax Appraisal Seal on Newspaper
        int sealAcc = lastResult != null ? lastResult.getAverageAccuracy() : 85;
        drawWaxAppraisalSeal(g, photoX + photoW - 14, photoY + photoH - 12, sealAcc);

        // Action Buttons
        String nextLabel = levelManager.isUnlocked(selectedLevel + 1) ? "NEXT MUSEUM" : "REPLAY HEIST";
        drawButton(g, nextLabel, 390, VICTORY_NEXT_Y, true);
        drawButton(g, "REPLAY HEIST", 390, VICTORY_REPLAY_Y, false);
        drawButton(g, "LEVEL SELECT", 390, VICTORY_SELECT_Y, false);
    }

    private void drawMiniPillarBar(Graphics2D g, String label, int score, int x, int y, int w) {
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(185, 180, 195));
        g.drawString(label, x, y + 8);
        g.setColor(new Color(245, 225, 150));
        String scStr = score + "%";
        int sw = g.getFontMetrics().stringWidth(scStr);
        g.drawString(scStr, x + w - sw, y + 8);

        int barY = y + 10;
        int barH = 5;
        g.setColor(new Color(18, 16, 24));
        g.fillRect(x, barY, w, barH);
        Color fillC = score >= 80 ? new Color(110, 235, 150) : score >= 60 ? new Color(245, 205, 90) : new Color(240, 90, 80);
        g.setColor(fillC);
        g.fillRect(x, barY, (int) (w * (Math.max(0, Math.min(100, score)) / 100.0)), barH);
        g.setColor(new Color(60, 50, 42));
        g.drawRect(x, barY, w, barH);
    }

    private static String starString(int stars) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 3; i++) text.append(i < stars ? "★ " : "☆ ");
        return text.toString().trim();
    }

    private void drawBackdrop(Graphics2D g) {
        if (uiAssets != null && uiAssets.menuBg != null) {
            // Draw museum gallery background
            g.drawImage(uiAssets.menuBg, 0, 0, WIDTH, HEIGHT, null);
            // Atmospheric dark noir vignette and gallery shadows framing the screen
            g.setPaint(new RadialGradientPaint(
                new Point2D.Float(WIDTH / 2.0f, HEIGHT / 2.0f),
                WIDTH * 0.70f,
                new float[]{0.0f, 0.55f, 1.0f},
                new Color[]{new Color(12, 10, 16, 45), new Color(10, 8, 14, 115), new Color(4, 3, 7, 185)}
            ));
            g.fillRect(0, 0, WIDTH, HEIGHT);
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(28, 24, 34), WIDTH, HEIGHT, new Color(10, 11, 16)));
            g.fillRect(0, 0, WIDTH, HEIGHT);
        }

        int bx = 22, by = 22, bw = WIDTH - 44, bh = HEIGHT - 44;
        // Inner frosted translucent noir slate board (revealing classical museum artwork & checkered floor)
        g.setPaint(new GradientPaint(
            bx, by, new Color(18, 15, 26, 160),
            bx, by + bh, new Color(10, 8, 16, 185)
        ));
        g.fillRoundRect(bx, by, bw, bh, 8, 8);

        // Overhead museum gallery spotlight beam illuminating the window
        g.setPaint(new RadialGradientPaint(
            new Point2D.Float(WIDTH / 2.0f, by + 12),
            WIDTH * 0.44f,
            new float[]{0.0f, 0.40f, 1.0f},
            new Color[]{new Color(255, 230, 160, 40), new Color(255, 205, 110, 14), new Color(0, 0, 0, 0)}
        ));
        g.fillRoundRect(bx, by, bw, bh, 8, 8);

        // Subtle vertical museum gallery pinstripes
        g.setColor(new Color(255, 235, 180, 8));
        for (int x = bx + 28; x < bx + bw - 10; x += 36) {
            g.drawLine(x, by + 8, x, by + bh - 8);
        }

        // Multi-tier Ornate Gilded Gold Picture Frame
        g.setColor(new Color(0, 0, 0, 140));
        g.drawRoundRect(bx - 1, by - 1, bw + 2, bh + 2, 10, 10);

        g.setColor(new Color(110, 82, 44));
        g.drawRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(new Color(235, 195, 105));
        g.drawRoundRect(bx + 4, by + 4, bw - 8, bh - 8, 6, 6);
        g.setColor(new Color(85, 60, 32));
        g.drawRoundRect(bx + 7, by + 7, bw - 14, bh - 14, 4, 4);

        // Ornate Corner Filigree & Rivets
        drawCornerFiligree(g, bx + 12, by + 12, false, false);
        drawCornerFiligree(g, bx + bw - 12, by + 12, true, false);
        drawCornerFiligree(g, bx + 12, by + bh - 12, false, true);
        drawCornerFiligree(g, bx + bw - 12, by + bh - 12, true, true);
    }

    private void drawCornerFiligree(Graphics2D g, int cx, int cy, boolean flipX, boolean flipY) {
        int sx = flipX ? -1 : 1;
        int sy = flipY ? -1 : 1;
        g.setColor(new Color(235, 195, 105));
        // L-shaped gold bracket
        g.drawLine(cx, cy, cx + sx * 22, cy);
        g.drawLine(cx, cy, cx, cy + sy * 22);
        g.setColor(new Color(150, 110, 50));
        g.drawLine(cx + sx * 3, cy + sy * 3, cx + sx * 16, cy + sy * 3);
        g.drawLine(cx + sx * 3, cy + sy * 3, cx + sx * 3, cy + sy * 16);
        // Diagonal corner strut
        g.setColor(new Color(210, 165, 80));
        g.drawLine(cx + sx * 6, cy + sy * 6, cx + sx * 14, cy + sy * 14);
        // Corner diamond rivet
        int rx = cx + sx * 5;
        int ry = cy + sy * 5;
        int[] dx = {rx, rx + sx * 3, rx, rx - sx * 3};
        int[] dy = {ry - sy * 3, ry, ry + sy * 3, ry};
        g.setColor(new Color(255, 230, 140));
        g.fillPolygon(dx, dy, 4);
        g.setColor(new Color(90, 65, 30));
        g.drawPolygon(dx, dy, 4);
    }

    private void drawCornerRivet(Graphics2D g, int cx, int cy) {
        drawCornerFiligree(g, cx, cy, cx > WIDTH / 2, cy > HEIGHT / 2);
    }

    private void drawMuseumEmblem(Graphics2D g) {
        int x = 405;
        int y = 132;
        g.setColor(new Color(78, 48, 37));
        g.fillRect(x, y, 150, 88);
        g.setColor(new Color(211, 165, 91));
        g.fillRect(x + 6, y + 6, 138, 76);
        g.setColor(new Color(38, 63, 81));
        g.fillRect(x + 13, y + 13, 124, 62);
        g.setColor(new Color(240, 198, 113));
        g.fillRect(x + 26, y + 21, 24, 22);
        g.setColor(new Color(38, 54, 65));
        g.fillRect(x + 16, y + 48, 53, 21);
        g.setColor(new Color(62, 94, 68));
        g.fillRect(x + 66, y + 40, 64, 29);
        g.setColor(new Color(224, 164, 91));
        g.fillRect(x + 83, y + 32, 14, 18);
        g.setColor(new Color(248, 220, 151));
        g.drawRect(x - 2, y - 2, 154, 92);
    }

    private void drawOverlay(Graphics2D g, String title, String subtitle, String first, String second, String third) {
        if (screen == Screen.GAME_OVER) {
            // Police detention room with alternating red/blue emergency siren light
            double strobe = (Math.sin(animationFrame * 0.2) + 1.0) / 2.0;
            g.setColor(new Color((int) (25 + 40 * strobe), 10, (int) (20 + 35 * (1.0 - strobe)), 240));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            int dw = 520;
            int dh = 440;
            int dx = (WIDTH - dw) / 2;
            int dy = (HEIGHT - dh) / 2;

            // Police Dossier Manila Card
            g.setColor(new Color(28, 30, 38));
            g.fillRoundRect(dx, dy, dw, dh, 10, 10);
            g.setColor(new Color(210, 50, 45));
            g.setStroke(new BasicStroke(2.5f));
            g.drawRoundRect(dx, dy, dw, dh, 10, 10);
            g.setStroke(new BasicStroke(1.0f));

            // Distressed "APPREHENDED" Stamp
            g.setFont(new Font("Monospaced", Font.BOLD, 28));
            g.setColor(new Color(225, 45, 40));
            drawCentered(g, "★ BUSTED BY SECURITY ★", WIDTH / 2, dy + 44);

            g.setFont(new Font("Monospaced", Font.BOLD, 12));
            g.setColor(new Color(255, 180, 175));
            drawCentered(g, "POLICE INCIDENT REPORT // ARREST DOSSIER", WIDTH / 2, dy + 68);

            // Mugshot Box on left
            int mx = dx + 30;
            int my = dy + 90;
            int mw = 124;
            int mh = 145;
            g.setColor(new Color(15, 17, 24));
            g.fillRect(mx, my, mw, mh);
            g.setColor(new Color(75, 80, 95));
            g.drawRect(mx, my, mw, mh);

            // Height measurement lines
            g.setColor(new Color(45, 50, 65));
            for (int yl = my + 15; yl < my + mh - 20; yl += 18) {
                g.drawLine(mx + 6, yl, mx + mw - 6, yl);
            }
            // Silhouette
            g.setColor(new Color(22, 25, 34));
            g.fillOval(mx + mw / 2 - 18, my + 25, 36, 42);
            g.fillRoundRect(mx + 20, my + 65, mw - 40, 55, 12, 12);

            // Booking Placard
            g.setColor(Color.WHITE);
            g.fillRect(mx + 12, my + mh - 32, mw - 24, 20);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            drawCentered(g, "CASE #0942", mx + mw / 2, my + mh - 18);

            // Incident Details on right
            int rx = dx + 175;
            int ry = dy + 98;
            g.setFont(new Font("Monospaced", Font.BOLD, 11));
            g.setColor(new Color(245, 215, 140));
            g.drawString("FAILURE LOG:", rx, ry);
            ry += 18;

            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g.setColor(new Color(240, 235, 230));
            g.drawString(subtitle.isEmpty() ? "Detected and cornered by security guards." : subtitle, rx, ry);
            ry += 24;

            g.setColor(new Color(185, 190, 205));
            int alerts = world != null ? world.getDetectionIncidents() : 0;
            g.drawString("DETECTION ALERTS LOGGED: " + alerts, rx, ry);
            ry += 18;
            g.drawString("STATUS: SUSPECT TAKEN INTO CUSTODY", rx, ry);

            // Action Buttons
            drawButton(g, first.isEmpty() ? "TRY AGAIN" : first, 390, GAMEOVER_BTN_RETRY_Y, true);
            drawButton(g, third.isEmpty() ? "LEVEL SELECT" : third, 390, GAMEOVER_BTN_SELECT_Y, false);
        } else {
            // Tactical Blueprint Pause Menu
            g.setColor(new Color(8, 14, 25, 225));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            int pw = 500;
            int ph = 420;
            int px = (WIDTH - pw) / 2;
            int py = (HEIGHT - ph) / 2;

            // Blueprint card
            g.setColor(new Color(16, 28, 48));
            g.fillRoundRect(px, py, pw, ph, 10, 10);

            // Blueprint grid
            g.setColor(new Color(30, 65, 110, 60));
            for (int x = px + 15; x < px + pw; x += 18) g.drawLine(x, py, x, py + ph);
            for (int y = py + 15; y < py + ph; y += 18) g.drawLine(px, y, px + pw, y);

            g.setColor(new Color(64, 185, 255));
            g.setStroke(new BasicStroke(2.0f));
            g.drawRoundRect(px, py, pw, ph, 10, 10);
            g.setStroke(new BasicStroke(1.0f));

            g.setFont(new Font("Monospaced", Font.BOLD, 20));
            g.setColor(new Color(110, 215, 255));
            drawCentered(g, "// HEIST OPERATION PAUSED", WIDTH / 2, py + 36);

            g.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g.setColor(new Color(190, 220, 245));
            drawCentered(g, "Museum guards and cameras frozen in position.", WIDTH / 2, py + 58);

            // Mission briefing stats box
            int bx = px + 28;
            int by = py + 72;
            int bw = pw - 56;
            int bh = 54;
            g.setColor(new Color(10, 18, 32, 220));
            g.fillRoundRect(bx, by, bw, bh, 6, 6);
            g.setColor(new Color(45, 95, 155));
            g.drawRoundRect(bx, by, bw, bh, 6, 6);

            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(255, 215, 120));
            int stolen = world != null ? world.getStolenCount() : 0;
            int total = world != null ? world.getTargetCount() : 0;
            int timeL = world != null ? world.getTimeLeft() : 0;
            int susp = world != null ? world.getSuspicion() : 0;
            drawCentered(g, "ARTWORKS FORGED: " + stolen + "/" + total + "   |   TIME LEFT: " + timeL + "s   |   SUSPICION: " + susp + "%", bx + bw / 2, by + 21);
            g.setColor(new Color(170, 205, 235));
            drawCentered(g, "HEIST OBJECTIVE: FORGE TARGETS & EVADE GUARDS", bx + bw / 2, by + 40);

            if (!first.isEmpty()) drawButton(g, first, 390, PAUSE_BTN_CONTINUE_Y, true);
            if (!second.isEmpty()) drawButton(g, second, 390, PAUSE_BTN_RESTART_Y, false);
            drawButton(g, third, 390, PAUSE_BTN_SELECT_Y, false);
            if (screen == Screen.PAUSED) {
                drawButton(g, "SETTINGS", 390, PAUSE_BTN_SETTINGS_Y, false);
            }

            // Hotkey quick-reference bar
            int kx = bx;
            int ky = py + 386;
            int kw = bw;
            int kh = 34;
            g.setColor(new Color(10, 20, 36, 180));
            g.fillRoundRect(kx, ky, kw, kh, 6, 6);
            g.setColor(new Color(45, 95, 155));
            g.drawRoundRect(kx, ky, kw, kh, 6, 6);
            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.setColor(new Color(200, 230, 255));
            drawCentered(g, "HOTKEYS: [P] RESUME  •  [R] RESTART  •  [ESC] MENU", bx + bw / 2, ky + 21);
        }
    }

    private BufferedImage getTintedPlayerFrame(BufferedImage src, int outfitIndex) {
        if (src == null) return null;
        int accIndex = levelManager.getSelectedAccessory();
        if (accIndex > 0 && accIndex < ACCESSORY_FOLDERS.length && ACCESSORY_FOLDERS[accIndex] != null) {
            if (accessoryVariantFrames == null) {
                accessoryVariantFrames = new BufferedImage[ACCESSORY_FOLDERS.length][VARIANT_FOLDERS.length][][];
            }
            int vIdx = Math.max(0, Math.min(VARIANT_FOLDERS.length - 1, outfitIndex));
            if (accessoryVariantFrames[accIndex][vIdx] == null) {
                accessoryVariantFrames[accIndex][vIdx] = loadPlayerVariantFrames(ACCESSORY_FOLDERS[accIndex][vIdx]);
            }
            if (accessoryVariantFrames[accIndex][vIdx] != null && playerSpriteFrames != null) {
                for (int r = 0; r < playerSpriteFrames.length; r++) {
                    for (int c = 0; c < playerSpriteFrames[r].length; c++) {
                        if (playerSpriteFrames[r][c] == src) {
                            return accessoryVariantFrames[accIndex][vIdx][r][c];
                        }
                    }
                }
            }
        }
        if (outfitIndex <= 0 || outfitIndex >= LevelManager.OUTFIT_NAMES.length) {
            return src;
        }
        if (playerVariantFrames == null) {
            playerVariantFrames = new BufferedImage[VARIANT_FOLDERS.length][][];
            for (int v = 1; v < VARIANT_FOLDERS.length; v++) {
                playerVariantFrames[v] = loadPlayerVariantFrames(VARIANT_FOLDERS[v]);
            }
        }
        if (outfitIndex < playerVariantFrames.length && playerVariantFrames[outfitIndex] != null && playerSpriteFrames != null) {
            for (int r = 0; r < playerSpriteFrames.length; r++) {
                for (int c = 0; c < playerSpriteFrames[r].length; c++) {
                    if (playerSpriteFrames[r][c] == src) {
                        return playerVariantFrames[outfitIndex][r][c];
                    }
                }
            }
        }
        BufferedImage[] variants = tintedPlayerCache.computeIfAbsent(
            src, k -> new BufferedImage[LevelManager.OUTFIT_NAMES.length]);
        if (variants[outfitIndex] != null) {
            return variants[outfitIndex];
        }
        int[] targetRgb = switch (outfitIndex) {
            case 1 -> new int[]{55, 110, 190};  // Museum Staff Disguise
            case 2 -> new int[]{195, 45, 65};   // Formal Suit
            case 3 -> new int[]{42, 145, 95};   // Dark Stealth Outfit
            case 4 -> new int[]{215, 170, 75};  // Casual Outfit
            default -> new int[]{226, 182, 74};
        };
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage tinted = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                int argb = src.getRGB(px, py);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) continue;
                int r = (argb >>> 16) & 0xFF;
                int gr = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                boolean skinTone = r > gr + 22 && gr > b + 14 && r > 150;
                if (skinTone) {
                    tinted.setRGB(px, py, argb);
                    continue;
                }
                double lum = (0.299 * r + 0.587 * gr + 0.114 * b) / 255.0;
                double scale = Math.max(0.28, 0.35 + lum * 0.95);
                int nr = Math.min(255, (int) Math.round(r * 0.25 + targetRgb[0] * scale * 0.75));
                int ng = Math.min(255, (int) Math.round(gr * 0.25 + targetRgb[1] * scale * 0.75));
                int nb = Math.min(255, (int) Math.round(b * 0.25 + targetRgb[2] * scale * 0.75));
                tinted.setRGB(px, py, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        variants[outfitIndex] = tinted;
        return tinted;
    }

    private void drawPlayerAccessory(Graphics2D g, int x, int y, int width, int height, int accessoryIndex, int dirRow) {
        if (accessoryIndex <= 0) return;
        if (accessoryIndex < ACCESSORY_FOLDERS.length && ACCESSORY_FOLDERS[accessoryIndex] != null) {
            return;
        }

        double sx = (double) width;
        double sy = (double) height;

        // Exact measured feature anchors on thief sprite
        double eyeY = y + sy * 0.410;
        double centerX = x + sx * 0.500;

        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        switch (accessoryIndex) {
            case 1 -> { // Burglar Mask
                g.setColor(new Color(18, 16, 24));
                if (dirRow == 0) { // Front view
                    int mw = (int) Math.round(sx * 0.54);
                    int mh = (int) Math.round(sy * 0.11);
                    int mx = (int) Math.round(x + sx * 0.23);
                    int my = (int) Math.round(eyeY - mh * 0.52);

                    // Main bandit mask shape
                    g.fillRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));
                    g.setColor(new Color(10, 8, 14));
                    g.drawRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));

                    // Stylized white bandit eye slits
                    int eyeW = (int) Math.round(sx * 0.09);
                    int eyeH = (int) Math.round(sy * 0.065);
                    int leftEyeX = (int) Math.round(x + sx * 0.355 - eyeW * 0.5);
                    int rightEyeX = (int) Math.round(x + sx * 0.673 - eyeW * 0.5);
                    int eyeCutY = (int) Math.round(eyeY - eyeH * 0.5);

                    g.setColor(new Color(255, 255, 255, 240));
                    g.fillRoundRect(leftEyeX, eyeCutY, eyeW, eyeH, 3, 3);
                    g.fillRoundRect(rightEyeX, eyeCutY, eyeW, eyeH, 3, 3);

                    // Inner pupil (consistent centered circle)
                    g.setColor(new Color(25, 25, 35));
                    int pSize = Math.max(2, Math.min(eyeW - 2, eyeH - 2));
                    g.fillOval(leftEyeX + (eyeW - pSize) / 2, eyeCutY + (eyeH - pSize) / 2, pSize, pSize);
                    g.fillOval(rightEyeX + (eyeW - pSize) / 2, eyeCutY + (eyeH - pSize) / 2, pSize, pSize);
                } else if (dirRow == 2) { // Left Profile (eye at 0.220)
                    int mw = (int) Math.round(sx * 0.25);
                    int mh = (int) Math.round(sy * 0.11);
                    int mx = (int) Math.round(x + sx * 0.12);
                    int my = (int) Math.round(eyeY - mh * 0.52);
                    g.fillRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));
                    g.setColor(new Color(10, 8, 14));
                    g.drawRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));

                    int eyeW = (int) Math.round(sx * 0.08);
                    int eyeH = (int) Math.round(sy * 0.065);
                    int ex = (int) Math.round(x + sx * 0.220 - eyeW * 0.5);
                    int ey = (int) Math.round(eyeY - eyeH * 0.5);
                    g.setColor(new Color(255, 255, 255, 240));
                    g.fillRoundRect(ex, ey, eyeW, eyeH, 3, 3);
                    g.setColor(new Color(25, 25, 35));
                    g.fillOval(ex + eyeW / 2 - 1, ey + 1, (int) Math.max(2, sx * 0.025), eyeH - 2);

                    // Strap going into hair
                    g.setColor(new Color(18, 16, 24));
                    g.fillRect(mx + mw - 2, (int) eyeY - 2, (int)(sx * 0.16), (int) Math.max(2, sy * 0.02));
                } else if (dirRow == 3) { // Right Profile (eye at 0.655)
                    int mw = (int) Math.round(sx * 0.25);
                    int mh = (int) Math.round(sy * 0.11);
                    int mx = (int) Math.round(x + sx * 0.53);
                    int my = (int) Math.round(eyeY - mh * 0.52);
                    g.fillRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));
                    g.setColor(new Color(10, 8, 14));
                    g.drawRoundRect(mx, my, mw, mh, (int)(mh * 0.6), (int)(mh * 0.6));

                    int eyeW = (int) Math.round(sx * 0.08);
                    int eyeH = (int) Math.round(sy * 0.065);
                    int ex = (int) Math.round(x + sx * 0.655 - eyeW * 0.5);
                    int ey = (int) Math.round(eyeY - eyeH * 0.5);
                    g.setColor(new Color(255, 255, 255, 240));
                    g.fillRoundRect(ex, ey, eyeW, eyeH, 3, 3);
                    g.setColor(new Color(25, 25, 35));
                    g.fillOval(ex + eyeW / 2 - 1, ey + 1, (int) Math.max(2, sx * 0.025), eyeH - 2);

                    // Strap going into hair
                    g.setColor(new Color(18, 16, 24));
                    g.fillRect((int)(mx - sx * 0.15), (int) eyeY - 2, (int)(sx * 0.16), (int) Math.max(2, sy * 0.02));
                } else if (dirRow == 1) { // Back view
                    int sw = (int) Math.round(sx * 0.40);
                    int sh = (int) Math.max(2, Math.round(sy * 0.035));
                    int sxPos = (int) Math.round(centerX - sw * 0.5);
                    int syPos = (int) Math.round(eyeY - sh * 0.5);
                    g.fillRect(sxPos, syPos, sw, sh);
                    g.setColor(new Color(10, 8, 14));
                    g.drawRect(sxPos, syPos, sw, sh);
                    g.setColor(new Color(18, 16, 24));
                    g.fillOval((int)(centerX - 3), syPos - 2, 6, sh + 4);
                }
            }
            case 2 -> { // Gold Monocle
                if (dirRow == 0) { // Front view (viewer's right eye at 0.673)
                    int md = (int) Math.round(sx * 0.15);
                    int mx = (int) Math.round(x + sx * 0.673 - md * 0.5);
                    int my = (int) Math.round(eyeY - md * 0.5);

                    // Translucent glass lens
                    g.setColor(new Color(165, 230, 255, 110));
                    g.fillOval(mx, my, md, md);
                    // Lens glint
                    g.setColor(new Color(255, 255, 255, 220));
                    g.drawLine(mx + 3, my + 3, mx + md / 2, my + 3);
                    g.drawLine(mx + 3, my + 4, mx + 3, my + md / 2);

                    // Polished gold rim
                    g.setColor(new Color(255, 215, 60));
                    g.setStroke(new BasicStroke((float) Math.max(1.2, sx * 0.016)));
                    g.drawOval(mx, my, md, md);

                    // Chain curving down to collar
                    g.setColor(new Color(230, 185, 45));
                    int startX = mx + md;
                    int startY = my + md / 2;
                    int endX = (int) Math.round(x + sx * 0.62);
                    int endY = (int) Math.round(y + sy * 0.54);
                    g.drawLine(startX, startY, startX + 2, startY + (endY - startY) / 2);
                    g.drawLine(startX + 2, startY + (endY - startY) / 2, endX, endY);
                } else if (dirRow == 3) { // Right profile view (eye at 0.655)
                    int md = (int) Math.round(sx * 0.14);
                    int mx = (int) Math.round(x + sx * 0.655 - md * 0.5);
                    int my = (int) Math.round(eyeY - md * 0.5);
                    g.setColor(new Color(165, 230, 255, 110));
                    g.fillOval(mx, my, md, md);
                    g.setColor(new Color(255, 255, 255, 220));
                    g.drawLine(mx + 2, my + 2, mx + md / 2, my + 2);
                    g.setColor(new Color(255, 215, 60));
                    g.setStroke(new BasicStroke((float) Math.max(1.2, sx * 0.016)));
                    g.drawOval(mx, my, md, md);

                    g.setColor(new Color(230, 185, 45));
                    g.drawLine(mx + md, my + md / 2, (int)(x + sx * 0.64), (int)(y + sy * 0.54));
                }
            }
            case 3 -> { // Velvet Beret (brooch & golden trim on beret)
                double bx = dirRow == 2 ? x + sx * 0.28 : dirRow == 3 ? x + sx * 0.62 : x + sx * 0.36;
                double by = y + sy * 0.21;
                int pw = (int) Math.round(sx * 0.11);
                int ph = (int) Math.round(sy * 0.09);

                // Velvet plumage cockade
                g.setColor(new Color(175, 25, 45));
                g.fillOval((int)(bx - pw * 0.4), (int)(by - ph * 0.7), (int)(pw * 0.8), (int)(ph * 1.3));
                g.setColor(new Color(235, 55, 75));
                g.fillOval((int)(bx - pw * 0.2), (int)(by - ph * 0.5), (int)(pw * 0.5), (int)(ph * 0.9));

                // Polished gold rosette brooch
                g.setColor(new Color(255, 220, 75));
                g.fillOval((int)(bx - pw * 0.35), (int)(by - pw * 0.35), (int)(pw * 0.7), (int)(pw * 0.7));
                g.setColor(new Color(145, 105, 30));
                g.drawOval((int)(bx - pw * 0.35), (int)(by - pw * 0.35), (int)(pw * 0.7), (int)(pw * 0.7));

                // Sparkling diamond center
                g.setColor(Color.WHITE);
                g.fillOval((int)(bx - pw * 0.12), (int)(by - pw * 0.12), (int) Math.max(2, pw * 0.24), (int) Math.max(2, pw * 0.24));

                // Fine golden atelier piping along beret brim
                g.setColor(new Color(255, 215, 60, 190));
                g.setStroke(new BasicStroke((float) Math.max(1.0, sx * 0.015)));
                if (dirRow == 0) {
                    int rimY = (int) Math.round(y + sy * 0.31);
                    int rimW = (int) Math.round(sx * 0.46);
                    g.drawArc((int)(centerX - rimW * 0.5), rimY - 4, rimW, 10, 0, 180);
                } else if (dirRow == 2) {
                    int rimW = (int) Math.round(sx * 0.38);
                    g.drawArc((int)(x + sx * 0.18), (int)(y + sy * 0.30), rimW, 10, 0, 180);
                } else if (dirRow == 3) {
                    int rimW = (int) Math.round(sx * 0.38);
                    g.drawArc((int)(x + sx * 0.44), (int)(y + sy * 0.30), rimW, 10, 0, 180);
                } else if (dirRow == 1) {
                    int rimW = (int) Math.round(sx * 0.44);
                    g.drawArc((int)(centerX - rimW * 0.5), (int)(y + sy * 0.29), rimW, 10, 0, 180);
                }
            }
            case 4 -> { // Tactical Visor
                int vh = (int) Math.round(sy * 0.08);
                int vy = (int) Math.round(eyeY - vh * 0.5);

                if (dirRow == 0) { // Front view
                    int vw = (int) Math.round(sx * 0.56);
                    int vx = (int) Math.round(x + sx * 0.22);

                    // Dark titanium frame
                    g.setColor(new Color(25, 30, 40));
                    g.fillRoundRect(vx - 2, vy - 2, vw + 4, vh + 4, 3, 3);

                    // Glowing cyan holographic visor
                    g.setColor(new Color(0, 245, 220, 215));
                    g.fillRoundRect(vx, vy, vw, vh, 2, 2);

                    // Specular highlight
                    g.setColor(new Color(220, 255, 250, 240));
                    g.drawLine(vx + 3, vy + 1, vx + vw - 4, vy + 1);

                    // HUD reticle line
                    g.setColor(new Color(255, 255, 255, 210));
                    g.drawLine((int)centerX - 4, vy + vh / 2, (int)centerX + 4, vy + vh / 2);

                    // LED nodes
                    g.setColor(new Color(60, 255, 120));
                    g.fillRect(vx - 1, vy + 2, 2, 2);
                    g.fillRect(vx + vw - 1, vy + 2, 2, 2);
                } else if (dirRow == 2) { // Left profile (eye at 0.220)
                    int vw = (int) Math.round(sx * 0.26);
                    int vx = (int) Math.round(x + sx * 0.12);
                    g.setColor(new Color(25, 30, 40));
                    g.fillRoundRect(vx - 2, vy - 2, vw + 4, vh + 4, 3, 3);
                    g.setColor(new Color(0, 245, 220, 215));
                    g.fillRoundRect(vx, vy, vw, vh, 2, 2);
                    g.setColor(new Color(220, 255, 250, 240));
                    g.drawLine(vx + 2, vy + 1, vx + vw - 3, vy + 1);
                    g.setColor(new Color(60, 255, 120));
                    g.fillRect(vx + vw, vy + 2, 2, 2);
                } else if (dirRow == 3) { // Right profile (eye at 0.655)
                    int vw = (int) Math.round(sx * 0.26);
                    int vx = (int) Math.round(x + sx * 0.52);
                    g.setColor(new Color(25, 30, 40));
                    g.fillRoundRect(vx - 2, vy - 2, vw + 4, vh + 4, 3, 3);
                    g.setColor(new Color(0, 245, 220, 215));
                    g.fillRoundRect(vx, vy, vw, vh, 2, 2);
                    g.setColor(new Color(220, 255, 250, 240));
                    g.drawLine(vx + 2, vy + 1, vx + vw - 3, vy + 1);
                    g.setColor(new Color(60, 255, 120));
                    g.fillRect(vx - 2, vy + 2, 2, 2);
                } else if (dirRow == 1) { // Back view
                    int vw = (int) Math.round(sx * 0.44);
                    int vx = (int) Math.round(centerX - vw * 0.5);
                    g.setColor(new Color(25, 30, 40));
                    g.fillRect(vx, vy + 1, vw, (int) Math.max(2, vh * 0.45));
                    g.setColor(new Color(0, 235, 215));
                    g.fillRect((int)centerX - 3, vy, 6, (int)(vh * 0.65));
                }
            }
            case 5 -> { // Canvas Satchel
                g.setColor(new Color(90, 58, 32));
                g.setStroke(new BasicStroke((float) Math.max(1.5, sx * 0.022)));

                if (dirRow == 0) { // Front view
                    int sx1 = (int) Math.round(x + sx * 0.36);
                    int sy1 = (int) Math.round(y + sy * 0.46);
                    int sx2 = (int) Math.round(x + sx * 0.68);
                    int sy2 = (int) Math.round(y + sy * 0.66);
                    g.drawLine(sx1, sy1, sx2, sy2);
                    g.setStroke(new BasicStroke(1.0f));

                    int pw = (int) Math.round(sx * 0.20);
                    int ph = (int) Math.round(sy * 0.16);
                    int px = (int) Math.round(x + sx * 0.62);
                    int py = (int) Math.round(y + sy * 0.60);
                    g.setColor(new Color(130, 85, 45));
                    g.fillRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(85, 50, 25));
                    g.drawRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(105, 68, 35));
                    g.fillRect(px, py, pw, (int)(ph * 0.55));
                    g.setColor(new Color(255, 215, 60));
                    g.fillRect((int)(px + pw * 0.5 - 2), (int)(py + ph * 0.45), 5, 4);
                } else if (dirRow == 2) { // Left profile
                    int pw = (int) Math.round(sx * 0.18);
                    int ph = (int) Math.round(sy * 0.15);
                    int px = (int) Math.round(x + sx * 0.58);
                    int py = (int) Math.round(y + sy * 0.58);
                    g.setColor(new Color(130, 85, 45));
                    g.fillRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(85, 50, 25));
                    g.drawRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(255, 215, 60));
                    g.fillRect((int)(px + pw * 0.5 - 2), (int)(py + ph * 0.45), 4, 3);
                } else if (dirRow == 3) { // Right profile
                    int pw = (int) Math.round(sx * 0.18);
                    int ph = (int) Math.round(sy * 0.15);
                    int px = (int) Math.round(x + sx * 0.22);
                    int py = (int) Math.round(y + sy * 0.58);
                    g.setColor(new Color(130, 85, 45));
                    g.fillRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(85, 50, 25));
                    g.drawRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(255, 215, 60));
                    g.fillRect((int)(px + pw * 0.5 - 2), (int)(py + ph * 0.45), 4, 3);
                } else if (dirRow == 1) { // Back view
                    int pw = (int) Math.round(sx * 0.20);
                    int ph = (int) Math.round(sy * 0.16);
                    int px = (int) Math.round(x + sx * 0.58);
                    int py = (int) Math.round(y + sy * 0.58);
                    g.setColor(new Color(120, 78, 40));
                    g.fillRoundRect(px, py, pw, ph, 4, 4);
                    g.setColor(new Color(75, 45, 22));
                    g.drawRoundRect(px, py, pw, ph, 4, 4);
                }
            }
        }
        g.setStroke(new BasicStroke(1.0f));
        if (oldAA != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
    }

    private void drawImageButton(Graphics2D g, BufferedImage sprite, Rectangle bounds, String fallbackLabel, boolean highlighted) {
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        if (sprite != null) {
            int dx = hovered ? bounds.x - 2 : bounds.x;
            int dy = hovered ? bounds.y - 2 : bounds.y;
            int dw = hovered ? bounds.width + 4 : bounds.width;
            int dh = hovered ? bounds.height + 4 : bounds.height;
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(sprite, dx, dy, dw, dh, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
            if (hovered) {
                g.setColor(new Color(255, 226, 150, 55));
                g.fillRoundRect(dx + 4, dy + 4, dw - 8, dh - 8, 8, 8);
                g.setColor(new Color(255, 224, 146, 190));
                g.drawRoundRect(dx + 2, dy + 2, dw - 4, dh - 4, 8, 8);
            }
            return;
        }
        g.setColor(highlighted
            ? (hovered ? new Color(145, 96, 54) : new Color(119, 79, 45))
            : (hovered ? new Color(75, 65, 78) : new Color(55, 48, 57)));
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setColor(highlighted || hovered ? new Color(231, 190, 105) : new Color(127, 105, 78));
        g.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        g.setColor(new Color(255, 237, 199));
        drawCentered(g, fallbackLabel, bounds.x + bounds.width / 2, bounds.y + bounds.height / 2 + 5);
    }

    private void drawBadgeButton(Graphics2D g, BufferedImage frameSprite, Rectangle bounds, String label) {
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        if (frameSprite != null) {
            int dx = hovered ? bounds.x - 2 : bounds.x;
            int dy = hovered ? bounds.y - 1 : bounds.y;
            int dw = hovered ? bounds.width + 4 : bounds.width;
            int dh = hovered ? bounds.height + 2 : bounds.height;
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(frameSprite, dx, dy, dw, dh, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
            if (hovered) {
                g.setColor(new Color(255, 224, 146, 45));
                g.fillRoundRect(dx + 5, dy + 5, dw - 10, dh - 10, 6, 6);
            }
        } else {
            g.setColor(hovered ? new Color(75, 65, 78) : new Color(55, 48, 57));
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g.setColor(hovered ? GOLD : new Color(127, 105, 78));
            g.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(hovered ? new Color(255, 244, 212) : new Color(255, 231, 182));
        drawCentered(g, label, bounds.x + bounds.width / 2, bounds.y + bounds.height / 2 + 4);
    }

    private void drawButton(Graphics2D g, String label, int x, int y, boolean highlighted) {
        Rectangle bounds = buttonBounds(x, y);
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        BufferedImage frame = highlighted ? uiAssets.framePrimary : uiAssets.frameSecondary;
        if (frame != null) {
            int dx = hovered ? bounds.x - 2 : bounds.x;
            int dy = hovered ? bounds.y - 1 : bounds.y;
            int dw = hovered ? bounds.width + 4 : bounds.width;
            int dh = hovered ? bounds.height + 2 : bounds.height;
            Object oldHint = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(frame, dx, dy, dw, dh, null);
            if (oldHint != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
            if (hovered) {
                g.setColor(new Color(255, 224, 146, 45));
                g.fillRoundRect(dx + 4, dy + 4, dw - 8, dh - 8, 6, 6);
            }
        } else {
            g.setColor(highlighted
                ? (hovered ? new Color(145, 96, 54) : new Color(119, 79, 45))
                : (hovered ? new Color(75, 65, 78) : new Color(55, 48, 57)));
            g.fillRect(x, y, 180, 46);
            g.setColor(highlighted || hovered ? new Color(231, 190, 105) : new Color(127, 105, 78));
            g.drawRect(x, y, 180, 46);
        }
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(hovered ? new Color(255, 246, 218) : new Color(255, 237, 199));
        drawCentered(g, label, x + 90, y + 28);
    }

    private static void drawWrappedText(Graphics2D g, String text, int x, int baseline,
            int maxWidth, int lineHeight) {
        FontMetrics metrics = g.getFontMetrics();
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
            } else {
                if (line.length() > 0) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                String remaining = word;
                while (metrics.stringWidth(remaining) > maxWidth) {
                    int split = remaining.length();
                    while (split > 1 && metrics.stringWidth(remaining.substring(0, split)) > maxWidth) {
                        split--;
                    }
                    lines.add(remaining.substring(0, split));
                    remaining = remaining.substring(split);
                }
                if (!remaining.isEmpty()) line.append(remaining);
            }
        }
        if (line.length() > 0) lines.add(line.toString());

        int startBaseline = baseline;
        for (int i = 0; i < lines.size(); i++) {
            drawCentered(g, lines.get(i), x + maxWidth / 2, startBaseline + i * lineHeight);
        }
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }

    private static final int FORGERY_CANVAS_W = 340;
    private static final int FORGERY_CANVAS_H = 208;
    private static final int ORIGINAL_W = 340;
    private static final int ORIGINAL_H = 208;
    private static final int ORIGINAL_X = 86;
    private static final int ORIGINAL_Y = 114;
    private static final int FORGERY_CANVAS_X = 534;
    private static final int FORGERY_CANVAS_Y = 114;

    private Rectangle getForgeryCanvasScreenBounds() {
        return new Rectangle(FORGERY_CANVAS_X, FORGERY_CANVAS_Y, FORGERY_CANVAS_W, FORGERY_CANVAS_H);
    }

    private Rectangle getOriginalScreenBounds() {
        return new Rectangle(ORIGINAL_X, ORIGINAL_Y, ORIGINAL_W, ORIGINAL_H);
    }

    private Rectangle getForgeryUndoButtonBounds() {
        return new Rectangle(528, 344, 55, 28);
    }

    private Rectangle getForgeryRedoButtonBounds() {
        return new Rectangle(587, 344, 55, 28);
    }

    private Rectangle getForgeryClearButtonBounds() {
        return new Rectangle(646, 344, 55, 28);
    }

    private Rectangle getForgeryZoomButtonBounds() {
        return new Rectangle(705, 344, 55, 28);
    }

    private Rectangle getForgeryBrushButtonBounds() {
        return new Rectangle(764, 344, 58, 28);
    }

    private Rectangle getForgeryFillButtonBounds() {
        return new Rectangle(826, 344, 54, 28);
    }

    private Rectangle getForgeryMixButtonBounds() {
        return new Rectangle(528, 378, 55, 28);
    }

    private Rectangle getForgeryTintButtonBounds() {
        return new Rectangle(587, 378, 55, 28);
    }

    private Rectangle getForgeryShadeButtonBounds() {
        return new Rectangle(646, 378, 55, 28);
    }

    private Rectangle getBrushSizeBounds(int sizeIndex) {
        int[] widths = {28, 28, 30, 32};
        int[] xs = {705, 736, 767, 800};
        return new Rectangle(xs[sizeIndex], 378, widths[sizeIndex], 28);
    }

    private Rectangle getForgeryGridButtonBounds() {
        return new Rectangle(836, 378, 44, 28);
    }

    private Rectangle getPaletteSwatchBounds(int index) {
        int col = index % 6;
        int row = index / 6;
        return new Rectangle(82 + col * 58, 346 + row * 34, 52, 30);
    }

    private Rectangle getForgeryCancelButtonBounds() {
        return new Rectangle(524, 498, 144, 56);
    }

    private Rectangle getForgeryReplaceButtonBounds() {
        return new Rectangle(678, 498, 206, 56);
    }

    private boolean isForgeryClickable(int x, int y) {
        if (getForgeryReplaceButtonBounds().contains(x, y)) return true;
        if (getForgeryCancelButtonBounds().contains(x, y)) return true;
        if (getForgeryUndoButtonBounds().contains(x, y)) return true;
        if (getForgeryRedoButtonBounds().contains(x, y)) return true;
        if (getForgeryClearButtonBounds().contains(x, y)) return true;
        if (getForgeryZoomButtonBounds().contains(x, y)) return true;
        if (getForgeryBrushButtonBounds().contains(x, y)) return true;
        if (getForgeryFillButtonBounds().contains(x, y)) return true;
        if (getForgeryMixButtonBounds().contains(x, y)) return true;
        if (getForgeryTintButtonBounds().contains(x, y)) return true;
        if (getForgeryShadeButtonBounds().contains(x, y)) return true;
        if (getForgeryGridButtonBounds().contains(x, y)) return true;
        for (int i = 0; i < 4; i++) {
            if (getBrushSizeBounds(i).contains(x, y)) return true;
        }
        Color[] availableColors = getForgeryPaletteList();
        for (int i = 0; i < availableColors.length; i++) {
            if (getPaletteSwatchBounds(i).contains(x, y)) return true;
        }
        return false;
    }

    private Color[] getForgeryPaletteList() {
        Color[] p = (forgeryPainting != null) ? forgeryPainting.getPalette() : null;
        Color[] standards = {
            Color.BLACK, Color.WHITE, ForgeryEvaluator.BLANK_CANVAS_COLOR,
            new Color(192, 57, 43), new Color(41, 128, 185), new Color(39, 174, 96),
            new Color(243, 156, 18), new Color(142, 68, 173), new Color(100, 70, 50),
            new Color(52, 73, 94), new Color(244, 208, 111), new Color(26, 188, 156)
        };
        Color[] result = new Color[12];
        int idx = 0;
        if (p != null) {
            for (Color c : p) {
                if (idx < 12 && c != null) result[idx++] = c;
            }
        }
        for (Color s : standards) {
            if (idx >= 12) break;
            boolean exists = false;
            for (int j = 0; j < idx; j++) {
                if (result[j] != null && result[j].equals(s)) { exists = true; break; }
            }
            if (!exists) result[idx++] = s;
        }
        return result;
    }

    private void startForgery(MuseumMap.Painting painting) {
        if (painting == null) return;
        this.forgeryPainting = painting;
        this.forgeryCanvas = new BufferedImage(
            MasterpieceCatalog.CANVAS_WIDTH, MasterpieceCatalog.CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D cg = forgeryCanvas.createGraphics();
        cg.setColor(ForgeryEvaluator.BLANK_CANVAS_COLOR);
        cg.fillRect(0, 0, MasterpieceCatalog.CANVAS_WIDTH, MasterpieceCatalog.CANVAS_HEIGHT);
        cg.dispose();

        forgeryUndoList.clear();
        forgeryRedoList.clear();
        forgeryUndoList.add(cloneCanvas(forgeryCanvas));

        Color[] pal = painting.getPalette();
        this.forgerySelectedColor = (pal != null && pal.length > 0) ? pal[0] : Color.BLACK;
        this.forgeryPreviousColor = Color.WHITE;
        this.forgeryBrushSize = 7;
        this.forgeryFillMode = false;
        this.forgeryZoomed = false;
        this.forgeryIsDrawing = false;
        this.forgeryLastDrawPoint = null;

        String levelDiff = (world != null && world.getMap() != null && world.getMap().getLevel() != null)
            ? world.getMap().getLevel().getDifficulty() : "EASY";
        double baseTime = MasterpieceCatalog.getReplicationTimeSeconds(painting.getName(), levelDiff);
        if (levelManager.hasUpgrade(LevelManager.UPGRADE_FAST_COPY)) {
            baseTime += 30.0; // +30s bonus with Quick Forger upgrade
        }
        this.forgeryMaxTime = baseTime;
        this.forgeryTimeRemaining = baseTime;
        updateForgeryEvaluation();

        this.screen = Screen.FORGERY;
        pressedKeys.clear();
        updateCursor();
        SoundEffects.play(SoundEffects.Cue.CLICK);
    }

    private void updateForgery(double dt) {
        if (screen != Screen.FORGERY || forgeryPainting == null) return;
        forgeryTimeRemaining -= dt;
        if (forgeryTimeRemaining <= 0) {
            forgeryTimeRemaining = 0;
            finishForgery();
        }
    }

    private void updateForgeryEvaluation() {
        if (forgeryPainting != null && forgeryPainting.getOriginalImage() != null && forgeryCanvas != null) {
            forgeryBreakdownPreview = ForgeryEvaluator.evaluateBreakdown(
                forgeryPainting.getOriginalImage(), forgeryCanvas, forgeryPainting.getPalette()
            );
            forgeryAccuracyPreview = forgeryBreakdownPreview.getOverallScore();
        }
    }

    private void finishForgery() {
        if (forgeryPainting == null || forgeryCanvas == null) {
            screen = Screen.PLAYING;
            return;
        }
        updateForgeryEvaluation();
        int accuracy = forgeryAccuracyPreview;
        world.applyCompletedForgery(forgeryPainting, forgeryCanvas, accuracy, forgeryBreakdownPreview);
        screen = Screen.PLAYING;
        forgeryPainting = null;
        forgeryCanvas = null;
        forgeryUndoList.clear();
        forgeryRedoList.clear();
        updateCursor();
        repaint();
    }

    private void abortForgery() {
        screen = Screen.PLAYING;
        forgeryPainting = null;
        forgeryCanvas = null;
        forgeryUndoList.clear();
        forgeryRedoList.clear();
        updateCursor();
        SoundEffects.play(SoundEffects.Cue.CLICK);
        repaint();
    }

    private void undoForgeryStroke() {
        if (!forgeryUndoList.isEmpty()) {
            forgeryRedoList.add(cloneCanvas(forgeryCanvas));
            forgeryCanvas = forgeryUndoList.remove(forgeryUndoList.size() - 1);
            updateForgeryEvaluation();
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
        }
    }

    private void redoForgeryStroke() {
        if (!forgeryRedoList.isEmpty()) {
            BufferedImage next = forgeryRedoList.remove(forgeryRedoList.size() - 1);
            forgeryUndoList.add(cloneCanvas(next));
            forgeryCanvas = cloneCanvas(next);
            updateForgeryEvaluation();
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
        }
    }

    private void clearForgeryCanvas() {
        if (forgeryCanvas == null) return;
        forgeryUndoList.add(cloneCanvas(forgeryCanvas));
        if (forgeryUndoList.size() > 20) forgeryUndoList.remove(0);
        forgeryRedoList.clear();
        Graphics2D cg = forgeryCanvas.createGraphics();
        cg.setColor(ForgeryEvaluator.BLANK_CANVAS_COLOR);
        cg.fillRect(0, 0, MasterpieceCatalog.CANVAS_WIDTH, MasterpieceCatalog.CANVAS_HEIGHT);
        cg.dispose();
        updateForgeryEvaluation();
        SoundEffects.play(SoundEffects.Cue.CLICK);
        repaint();
    }

    private static BufferedImage cloneCanvas(BufferedImage src) {
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), src.getType());
        Graphics2D g = copy.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return copy;
    }

    // DSA CONCEPT: QUEUE AND ARRAY-BASED FLOOD FILL
    // An array-based queue visits connected canvas pixels in breadth-first order.
    private void floodFill(BufferedImage img, int startX, int startY, Color targetColor) {
        int targetRgb = targetColor.getRGB();
        int srcRgb = img.getRGB(startX, startY);
        if (srcRgb == targetRgb) return;
        int w = img.getWidth();
        int h = img.getHeight();
        boolean[] visited = new boolean[w * h];
        int[] queue = new int[w * h];
        int head = 0, tail = 0;
        queue[tail++] = startY * w + startX;
        visited[startY * w + startX] = true;
        while (head < tail) {
            int idx = queue[head++];
            int x = idx % w;
            int y = idx / w;
            img.setRGB(x, y, targetRgb);
            if (x > 0 && !visited[idx - 1] && img.getRGB(x - 1, y) == srcRgb) {
                visited[idx - 1] = true;
                queue[tail++] = idx - 1;
            }
            if (x < w - 1 && !visited[idx + 1] && img.getRGB(x + 1, y) == srcRgb) {
                visited[idx + 1] = true;
                queue[tail++] = idx + 1;
            }
            if (y > 0 && !visited[idx - w] && img.getRGB(x, y - 1) == srcRgb) {
                visited[idx - w] = true;
                queue[tail++] = idx - w;
            }
            if (y < h - 1 && !visited[idx + w] && img.getRGB(x, y + 1) == srcRgb) {
                visited[idx + w] = true;
                queue[tail++] = idx + w;
            }
        }
    }

    private void handleForgeryMouseDown(int x, int y) {
        if (getForgeryReplaceButtonBounds().contains(x, y)) {
            finishForgery();
            return;
        }
        if (getForgeryCancelButtonBounds().contains(x, y)) {
            abortForgery();
            return;
        }
        if (getForgeryUndoButtonBounds().contains(x, y)) {
            undoForgeryStroke();
            return;
        }
        if (getForgeryRedoButtonBounds().contains(x, y)) {
            redoForgeryStroke();
            return;
        }
        if (getForgeryClearButtonBounds().contains(x, y)) {
            clearForgeryCanvas();
            return;
        }
        if (getForgeryZoomButtonBounds().contains(x, y)) {
            Rectangle zb = getForgeryZoomButtonBounds();
            forgeryZoomed = x >= zb.x + zb.width / 2;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        if (getForgeryBrushButtonBounds().contains(x, y)) {
            forgeryFillMode = false;
            forgeryBlurMode = false;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        if (getForgeryFillButtonBounds().contains(x, y)) {
            forgeryFillMode = true;
            forgeryBlurMode = false;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        Rectangle blurB = getForgeryMixButtonBounds();
        blurB.width = 96;
        if (blurB.contains(x, y)) {
            forgeryBlurMode = !forgeryBlurMode;
            if (forgeryBlurMode) forgeryFillMode = false;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        if (new Rectangle(88, 344, 68, 68).contains(x, y)) {
            forgeryDraggingWheel = true;
            updateColorFromWheel(x, y, 88, 344, 68);
            repaint();
            return;
        }
        if (new Rectangle(168, 348, 18, 60).contains(x, y)) {
            forgeryDraggingBri = true;
            updateBrightnessFromBar(y, 348, 60);
            repaint();
            return;
        }
        if (new Rectangle(636, 384, 174, 24).contains(x, y)) {
            forgeryDraggingSize = true;
            updateBrushSizeFromSlider(x, 636, 174);
            repaint();
            return;
        }
        if (getForgeryMixButtonBounds().contains(x, y)) {
            if (forgeryPreviousColor != null) {
                int mr = (forgerySelectedColor.getRed() + forgeryPreviousColor.getRed()) / 2;
                int mg = (forgerySelectedColor.getGreen() + forgeryPreviousColor.getGreen()) / 2;
                int mb = (forgerySelectedColor.getBlue() + forgeryPreviousColor.getBlue()) / 2;
                forgeryPreviousColor = forgerySelectedColor;
                forgerySelectedColor = new Color(mr, mg, mb);
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            }
            return;
        }
        if (getForgeryTintButtonBounds().contains(x, y)) {
            int tr = Math.min(255, (int)(forgerySelectedColor.getRed() * 0.75 + 255 * 0.25));
            int tg = Math.min(255, (int)(forgerySelectedColor.getGreen() * 0.75 + 255 * 0.25));
            int tb = Math.min(255, (int)(forgerySelectedColor.getBlue() * 0.75 + 255 * 0.25));
            forgeryPreviousColor = forgerySelectedColor;
            forgerySelectedColor = new Color(tr, tg, tb);
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        if (getForgeryShadeButtonBounds().contains(x, y)) {
            int sr = (int)(forgerySelectedColor.getRed() * 0.75);
            int sg = (int)(forgerySelectedColor.getGreen() * 0.75);
            int sb = (int)(forgerySelectedColor.getBlue() * 0.75);
            forgeryPreviousColor = forgerySelectedColor;
            forgerySelectedColor = new Color(sr, sg, sb);
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        if (getForgeryGridButtonBounds().contains(x, y)) {
            forgeryGridEnabled = !forgeryGridEnabled;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        int[] sizes = {3, 7, 14, 24};
        for (int i = 0; i < sizes.length; i++) {
            if (getBrushSizeBounds(i).contains(x, y)) {
                forgeryBrushSize = sizes[i];
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
                return;
            }
        }
        Color[] availableColors = getForgeryPaletteList();
        for (int i = 0; i < availableColors.length; i++) {
            if (getPaletteSwatchBounds(i).contains(x, y)) {
                forgeryPreviousColor = forgerySelectedColor;
                forgerySelectedColor = availableColors[i];
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
                return;
            }
        }
        // Eyedropper: Click on original masterpiece to sample its color
        if (getOriginalScreenBounds().contains(x, y) && forgeryPainting != null && forgeryPainting.getOriginalImage() != null) {
            int ox = (x - ORIGINAL_X) * MasterpieceCatalog.CANVAS_WIDTH / ORIGINAL_W;
            int oy = (y - ORIGINAL_Y) * MasterpieceCatalog.CANVAS_HEIGHT / ORIGINAL_H;
            ox = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_WIDTH - 1, ox));
            oy = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_HEIGHT - 1, oy));
            int rgb = forgeryPainting.getOriginalImage().getRGB(ox, oy);
            forgeryPreviousColor = forgerySelectedColor;
            forgerySelectedColor = new Color(rgb, false);
            SoundEffects.play(SoundEffects.Cue.CLICK);
            repaint();
            return;
        }
        // Draw or fill on forgery canvas
        if (getForgeryCanvasScreenBounds().contains(x, y) && forgeryCanvas != null) {
            int cx, cy;
            if (forgeryZoomed) {
                int viewX = MasterpieceCatalog.CANVAS_WIDTH / 4;
                int viewY = MasterpieceCatalog.CANVAS_HEIGHT / 4;
                int viewW = MasterpieceCatalog.CANVAS_WIDTH / 2;
                int viewH = MasterpieceCatalog.CANVAS_HEIGHT / 2;
                cx = viewX + (x - FORGERY_CANVAS_X) * viewW / FORGERY_CANVAS_W;
                cy = viewY + (y - FORGERY_CANVAS_Y) * viewH / FORGERY_CANVAS_H;
            } else {
                cx = (x - FORGERY_CANVAS_X) * MasterpieceCatalog.CANVAS_WIDTH / FORGERY_CANVAS_W;
                cy = (y - FORGERY_CANVAS_Y) * MasterpieceCatalog.CANVAS_HEIGHT / FORGERY_CANVAS_H;
            }
            cx = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_WIDTH - 1, cx));
            cy = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_HEIGHT - 1, cy));

            forgeryUndoList.add(cloneCanvas(forgeryCanvas));
            if (forgeryUndoList.size() > 20) forgeryUndoList.remove(0);
            forgeryRedoList.clear();

            if (forgeryFillMode) {
                floodFill(forgeryCanvas, cx, cy, forgerySelectedColor);
                updateForgeryEvaluation();
                SoundEffects.play(SoundEffects.Cue.CLICK);
                repaint();
            } else {
                forgeryIsDrawing = true;
                forgeryLastDrawPoint = new Point(cx, cy);
                Graphics2D cg = forgeryCanvas.createGraphics();
                cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                cg.setColor(forgerySelectedColor);
                cg.fillOval(cx - forgeryBrushSize / 2, cy - forgeryBrushSize / 2, forgeryBrushSize, forgeryBrushSize);
                cg.dispose();
                SoundEffects.play(SoundEffects.Cue.BRUSH);
                brushSoundCooldown = 0.14;
                repaint();
            }
        }
    }

    private void handleForgeryMouseDrag(int x, int y) {
        if (forgeryDraggingWheel) {
            updateColorFromWheel(x, y, 88, 344, 68);
            repaint();
            return;
        }
        if (forgeryDraggingBri) {
            updateBrightnessFromBar(y, 348, 60);
            repaint();
            return;
        }
        if (forgeryDraggingSize) {
            updateBrushSizeFromSlider(x, 636, 174);
            repaint();
            return;
        }
        if (!forgeryIsDrawing || forgeryCanvas == null || forgeryLastDrawPoint == null) return;
        int cx, cy;
        if (forgeryZoomed) {
            int viewX = MasterpieceCatalog.CANVAS_WIDTH / 4;
            int viewY = MasterpieceCatalog.CANVAS_HEIGHT / 4;
            int viewW = MasterpieceCatalog.CANVAS_WIDTH / 2;
            int viewH = MasterpieceCatalog.CANVAS_HEIGHT / 2;
            cx = viewX + (x - FORGERY_CANVAS_X) * viewW / FORGERY_CANVAS_W;
            cy = viewY + (y - FORGERY_CANVAS_Y) * viewH / FORGERY_CANVAS_H;
        } else {
            cx = (x - FORGERY_CANVAS_X) * MasterpieceCatalog.CANVAS_WIDTH / FORGERY_CANVAS_W;
            cy = (y - FORGERY_CANVAS_Y) * MasterpieceCatalog.CANVAS_HEIGHT / FORGERY_CANVAS_H;
        }
        cx = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_WIDTH - 1, cx));
        cy = Math.max(0, Math.min(MasterpieceCatalog.CANVAS_HEIGHT - 1, cy));

        if (forgeryBlurMode) {
            applyBlurBrush(forgeryCanvas, cx, cy, forgeryBrushSize);
        } else {
            Graphics2D cg = forgeryCanvas.createGraphics();
            cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            cg.setColor(forgerySelectedColor);
            cg.setStroke(new BasicStroke(forgeryBrushSize, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            cg.drawLine(forgeryLastDrawPoint.x, forgeryLastDrawPoint.y, cx, cy);
            cg.fillOval(cx - forgeryBrushSize / 2, cy - forgeryBrushSize / 2, forgeryBrushSize, forgeryBrushSize);
            cg.dispose();
        }

        if (brushSoundCooldown <= 0) {
            SoundEffects.play(SoundEffects.Cue.BRUSH);
            brushSoundCooldown = 0.14;
        }

        forgeryLastDrawPoint = new Point(cx, cy);
        repaint();
    }

    private void handleForgeryMouseUp(int x, int y) {
        forgeryDraggingWheel = false;
        forgeryDraggingBri = false;
        forgeryDraggingSize = false;
        if (forgeryIsDrawing) {
            forgeryIsDrawing = false;
            forgeryLastDrawPoint = null;
            updateForgeryEvaluation();
            repaint();
        }
    }

    private void drawColorWheelWidget(Graphics2D g, int wx, int wy, int size, int bx, int by, int bw, int bh) {
        if (colorWheelImage == null || colorWheelImage.getWidth() != size) {
            colorWheelImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            double r = size / 2.0;
            for (int py = 0; py < size; py++) {
                for (int px = 0; px < size; px++) {
                    double dx = px - r + 0.5;
                    double dy = py - r + 0.5;
                    double dist = Math.hypot(dx, dy);
                    if (dist <= r) {
                        float hue = (float) ((Math.atan2(dy, dx) / (2.0 * Math.PI)) + 1.0) % 1.0f;
                        float sat = (float) Math.min(1.0, dist / r);
                        colorWheelImage.setRGB(px, py, Color.HSBtoRGB(hue, sat, 1.0f));
                    }
                }
            }
        }
        g.drawImage(colorWheelImage, wx, wy, null);
        g.setColor(new Color(145, 105, 55));
        g.drawOval(wx, wy, size, size);

        double angle = forgeryHue * 2.0 * Math.PI;
        double rad = forgerySat * (size / 2.0);
        int selX = (int) Math.round(wx + size / 2.0 + Math.cos(angle) * rad);
        int selY = (int) Math.round(wy + size / 2.0 + Math.sin(angle) * rad);
        g.setColor(Color.WHITE);
        g.drawOval(selX - 4, selY - 4, 8, 8);
        g.setColor(Color.BLACK);
        g.drawOval(selX - 3, selY - 3, 6, 6);

        // Brightness bar
        for (int i = 0; i < bh; i++) {
            float bri = 1.0f - (float) i / Math.max(1, bh - 1);
            g.setColor(Color.getHSBColor(forgeryHue, forgerySat, bri));
            g.drawLine(bx, by + i, bx + bw, by + i);
        }
        g.setColor(new Color(145, 105, 55));
        g.drawRect(bx, by, bw, bh);
        int markerY = by + (int) Math.round((1.0f - forgeryBri) * bh);
        g.setColor(Color.WHITE);
        g.drawRect(bx - 2, markerY - 2, bw + 4, 4);

        // Selected color preview + label
        g.setColor(forgerySelectedColor);
        g.fillRoundRect(202, 348, 52, 42, 6, 6);
        g.setColor(new Color(255, 225, 90));
        g.drawRoundRect(202, 348, 52, 42, 6, 6);
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(220, 200, 170));
        g.drawString(String.format("#%02X%02X%02X",
            forgerySelectedColor.getRed(), forgerySelectedColor.getGreen(), forgerySelectedColor.getBlue()), 200, 405);
    }

    private void updateColorFromWheel(int x, int y, int wx, int wy, int size) {
        double r = size / 2.0;
        double dx = x - (wx + r);
        double dy = y - (wy + r);
        forgeryHue = (float) ((Math.atan2(dy, dx) / (2.0 * Math.PI)) + 1.0) % 1.0f;
        forgerySat = (float) Math.min(1.0, Math.hypot(dx, dy) / r);
        if (forgeryBri < 0.05f) forgeryBri = 1.0f;
        forgerySelectedColor = Color.getHSBColor(forgeryHue, forgerySat, forgeryBri);
    }

    private void updateBrightnessFromBar(int y, int by, int bh) {
        forgeryBri = 1.0f - (float) Math.max(0, Math.min(bh, y - by)) / Math.max(1, bh);
        forgerySelectedColor = Color.getHSBColor(forgeryHue, forgerySat, forgeryBri);
    }

    private void drawBrushSizeSlider(Graphics2D g, int sx, int sy, int sw, int sh) {
        g.setColor(new Color(35, 26, 20));
        g.fillRoundRect(sx, sy, sw, sh, 6, 6);
        g.setColor(new Color(145, 105, 55));
        g.drawRoundRect(sx, sy, sw, sh, 6, 6);

        int trackX = sx + 12;
        int trackW = sw - 54;
        int trackY = sy + sh / 2;
        g.setColor(new Color(90, 72, 56));
        g.fillRoundRect(trackX, trackY - 2, trackW, 4, 2, 2);

        double norm = Math.max(0.0, Math.min(1.0, (forgeryBrushSize - 2) / 28.0));
        int knobX = trackX + (int) Math.round(norm * trackW);
        g.setColor(new Color(235, 198, 108));
        g.fillOval(knobX - 6, trackY - 6, 12, 12);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(235, 225, 205));
        g.drawString(forgeryBrushSize + "px", sx + sw - 34, sy + 16);
    }

    private void updateBrushSizeFromSlider(int x, int sx, int sw) {
        int trackX = sx + 12;
        int trackW = sw - 54;
        double norm = Math.max(0.0, Math.min(1.0, (double) (x - trackX) / Math.max(1, trackW)));
        forgeryBrushSize = 2 + (int) Math.round(norm * 28.0);
    }

    private void applyBlurBrush(BufferedImage img, int cx, int cy, int radius) {
        int w = img.getWidth();
        int h = img.getHeight();
        int r = Math.max(2, radius / 2);
        BufferedImage src = cloneCanvas(img);
        for (int py = Math.max(1, cy - r); py <= Math.min(h - 2, cy + r); py++) {
            for (int px = Math.max(1, cx - r); px <= Math.min(w - 2, cx + r); px++) {
                if ((px - cx) * (px - cx) + (py - cy) * (py - cy) > r * r) continue;
                int sumR = 0, sumG = 0, sumB = 0;
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        int rgb = src.getRGB(px + kx, py + ky);
                        sumR += (rgb >> 16) & 0xFF;
                        sumG += (rgb >> 8) & 0xFF;
                        sumB += rgb & 0xFF;
                    }
                }
                int avg = (0xFF << 24) | ((sumR / 9) << 16) | ((sumG / 9) << 8) | (sumB / 9);
                img.setRGB(px, py, avg);
            }
        }
    }

    private void drawForgeryStudio(Graphics2D g) {
        if (forgeryPainting == null || forgeryCanvas == null) return;

        // Dark dim backdrop over the live museum heist
        g.setColor(new Color(6, 8, 14, 238));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int ww = 880;
        int wh = 560;
        int wx = (WIDTH - ww) / 2;
        int wy = (HEIGHT - wh) / 2;

        // Mahogany wood drafting table base
        g.setPaint(new GradientPaint(wx, wy, new Color(44, 28, 20), wx, wy + wh, new Color(26, 16, 12)));
        g.fillRoundRect(wx, wy, ww, wh, 14, 14);

        // Fine horizontal wood grain lines
        g.setColor(new Color(255, 220, 180, 10));
        for (int gy = wy + 8; gy < wy + wh - 8; gy += 6) {
            g.drawLine(wx + 8, gy, wx + ww - 8, gy);
        }

        // Chamfered brass outer table rim
        g.setColor(new Color(195, 155, 75));
        g.setStroke(new BasicStroke(2.0f));
        g.drawRoundRect(wx, wy, ww, wh, 14, 14);
        g.setStroke(new BasicStroke(1.0f));
        g.setColor(new Color(110, 80, 35));
        g.drawRoundRect(wx + 2, wy + 2, ww - 4, wh - 4, 12, 12);

        // 4 Brass corner brackets with rivets
        drawBrassBracket(g, wx + 6, wy + 6, true, true);
        drawBrassBracket(g, wx + ww - 26, wy + 6, false, true);
        drawBrassBracket(g, wx + 6, wy + wh - 26, true, false);
        drawBrassBracket(g, wx + ww - 26, wy + wh - 26, false, false);

        // --- HEADER BAR ---
        int hx = wx + 14, hy = wy + 10, hw = ww - 28, hh = 50;
        g.setPaint(new GradientPaint(hx, hy, new Color(34, 24, 18), hx, hy + hh, new Color(18, 12, 10)));
        g.fillRoundRect(hx, hy, hw, hh, 8, 8);
        g.setColor(new Color(165, 125, 60));
        g.drawRoundRect(hx, hy, hw, hh, 8, 8);

        String pName = forgeryPainting.getName().toUpperCase();
        String pArtist = MasterpieceCatalog.getArtist(forgeryPainting.getName());
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(new Color(255, 225, 140));
        g.drawString("ATELIER FORGERY STUDIO: \"" + pName + "\" (" + pArtist + ")", hx + 16, hy + 22);

        String levelDiff = (world != null && world.getMap() != null && world.getMap().getLevel() != null)
            ? world.getMap().getLevel().getDifficulty() : "EASY";
        String diffLabel = MasterpieceCatalog.getDifficultyLabel(forgeryPainting.getName(), levelDiff);
        int totalSecs = (int) Math.round(forgeryMaxTime);
        String headerSub = String.format("DIFFICULTY: %s (%d:%02d)  •  CLICK ORIGINAL TO SAMPLE COLOR  •  MATCH ARTWORK TO DECEIVE GUARDS",
            diffLabel, totalSecs / 60, totalSecs % 60);

        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.setColor(new Color(205, 195, 185));
        g.drawString(headerSub, hx + 16, hy + 40);

        // Timer bar & digital readout
        double ratio = Math.max(0.0, Math.min(1.0, forgeryTimeRemaining / Math.max(1.0, forgeryMaxTime)));
        int timerBarW = 180;
        int timerBarX = hx + hw - 192;
        int timerBarY = hy + 11;
        int timerBarH = 28;

        g.setColor(new Color(12, 10, 8));
        g.fillRoundRect(timerBarX - 3, timerBarY - 3, timerBarW + 6, timerBarH + 6, 6, 6);
        g.setColor(new Color(75, 58, 38));
        g.drawRoundRect(timerBarX - 3, timerBarY - 3, timerBarW + 6, timerBarH + 6, 6, 6);

        Color timerColor = forgeryTimeRemaining > 30.0 ? new Color(46, 204, 113)
            : forgeryTimeRemaining > 15.0 ? new Color(241, 196, 15) : new Color(231, 76, 60);
        g.setColor(timerColor);
        g.fillRoundRect(timerBarX, timerBarY, (int) (timerBarW * ratio), timerBarH, 4, 4);

        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        String timerStr;
        if (forgeryTimeRemaining >= 60.0) {
            int mins = (int) forgeryTimeRemaining / 60;
            int secs = (int) forgeryTimeRemaining % 60;
            timerStr = String.format("TIMER %d:%02d", mins, secs);
        } else {
            timerStr = String.format("TIMER %.1fs", forgeryTimeRemaining);
        }
        drawCentered(g, timerStr, timerBarX + timerBarW / 2, timerBarY + 18);

        // --- SECTION TITLES ABOVE FRAMES ---
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(255, 225, 140));
        drawCentered(g, "✦ ORIGINAL MASTERPIECE ✦", ORIGINAL_X + ORIGINAL_W / 2, 101);
        drawCentered(g, "✎ REPLICA CANVAS", FORGERY_CANVAS_X + FORGERY_CANVAS_W / 2, 101);

        // --- LEFT: ORIGINAL MASTERPIECE ---
        // Drop shadow behind museum frame
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(ORIGINAL_X - 6 + 4, ORIGINAL_Y - 5 + 4, ORIGINAL_W + 12, ORIGINAL_H + 10);

        // Gilded ornate museum frame
        g.setColor(new Color(26, 18, 12));
        g.fillRect(ORIGINAL_X - 6, ORIGINAL_Y - 5, ORIGINAL_W + 12, ORIGINAL_H + 10);
        g.setColor(new Color(212, 175, 75));
        g.drawRect(ORIGINAL_X - 5, ORIGINAL_Y - 4, ORIGINAL_W + 9, ORIGINAL_H + 7);
        g.setColor(new Color(145, 105, 38));
        g.drawRect(ORIGINAL_X - 3, ORIGINAL_Y - 2, ORIGINAL_W + 5, ORIGINAL_H + 3);
        g.setColor(new Color(255, 230, 140));
        g.drawRect(ORIGINAL_X - 1, ORIGINAL_Y - 1, ORIGINAL_W + 1, ORIGINAL_H + 1);

        if (forgeryPainting.getOriginalImage() != null) {
            g.drawImage(forgeryPainting.getOriginalImage(), ORIGINAL_X, ORIGINAL_Y, ORIGINAL_W, ORIGINAL_H, null);
        }

        // --- RIGHT: FORGERY CANVAS ---
        // Drop shadow behind canvas
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(FORGERY_CANVAS_X - 6 + 4, FORGERY_CANVAS_Y - 5 + 4, FORGERY_CANVAS_W + 12, FORGERY_CANVAS_H + 10);

        // Canvas wooden stretcher frame
        g.setColor(new Color(38, 28, 20));
        g.fillRect(FORGERY_CANVAS_X - 6, FORGERY_CANVAS_Y - 5, FORGERY_CANVAS_W + 12, FORGERY_CANVAS_H + 10);
        g.setColor(new Color(165, 130, 85));
        g.drawRect(FORGERY_CANVAS_X - 4, FORGERY_CANVAS_Y - 3, FORGERY_CANVAS_W + 7, FORGERY_CANVAS_H + 5);
        g.setColor(new Color(110, 85, 55));
        g.drawRect(FORGERY_CANVAS_X - 2, FORGERY_CANVAS_Y - 1, FORGERY_CANVAS_W + 3, FORGERY_CANVAS_H + 1);

        if (forgeryZoomed) {
            int viewX = MasterpieceCatalog.CANVAS_WIDTH / 4;
            int viewY = MasterpieceCatalog.CANVAS_HEIGHT / 4;
            int viewW = MasterpieceCatalog.CANVAS_WIDTH / 2;
            int viewH = MasterpieceCatalog.CANVAS_HEIGHT / 2;
            g.drawImage(forgeryCanvas, FORGERY_CANVAS_X, FORGERY_CANVAS_Y, FORGERY_CANVAS_X + FORGERY_CANVAS_W, FORGERY_CANVAS_Y + FORGERY_CANVAS_H,
                viewX, viewY, viewX + viewW, viewY + viewH, null);

            // Zoom indicator badge
            g.setColor(new Color(25, 20, 35, 220));
            g.fillRoundRect(FORGERY_CANVAS_X + 6, FORGERY_CANVAS_Y + 6, 92, 16, 4, 4);
            g.setColor(new Color(255, 215, 120));
            g.drawRoundRect(FORGERY_CANVAS_X + 6, FORGERY_CANVAS_Y + 6, 92, 16, 4, 4);
            g.setFont(new Font("Monospaced", Font.BOLD, 8));
            drawCentered(g, "🔍 ZOOM 2X ACTIVE", FORGERY_CANVAS_X + 52, FORGERY_CANVAS_Y + 17);
        } else {
            g.drawImage(forgeryCanvas, FORGERY_CANVAS_X, FORGERY_CANVAS_Y, FORGERY_CANVAS_W, FORGERY_CANVAS_H, null);
        }

        if (forgeryGridEnabled) {
            drawStudioGrid(g, ORIGINAL_X, ORIGINAL_Y, ORIGINAL_W, ORIGINAL_H, false);
            drawStudioGrid(g, FORGERY_CANVAS_X, FORGERY_CANVAS_Y, FORGERY_CANVAS_W, FORGERY_CANVAS_H, forgeryZoomed);
        }

        // 4 Canvas spring clips
        drawCanvasClip(g, FORGERY_CANVAS_X + 18, FORGERY_CANVAS_Y - 5);
        drawCanvasClip(g, FORGERY_CANVAS_X + FORGERY_CANVAS_W - 36, FORGERY_CANVAS_Y - 5);
        drawCanvasClip(g, FORGERY_CANVAS_X + 18, FORGERY_CANVAS_Y + FORGERY_CANVAS_H - 7);
        drawCanvasClip(g, FORGERY_CANVAS_X + FORGERY_CANVAS_W - 36, FORGERY_CANVAS_Y + FORGERY_CANVAS_H - 7);

        // Hover cursor circle on canvas
        if (hoverX >= FORGERY_CANVAS_X && hoverX < FORGERY_CANVAS_X + FORGERY_CANVAS_W
            && hoverY >= FORGERY_CANVAS_Y && hoverY < FORGERY_CANVAS_Y + FORGERY_CANVAS_H) {
            int r = Math.max(3, (int) Math.round(forgeryBrushSize * (double) FORGERY_CANVAS_W / MasterpieceCatalog.CANVAS_WIDTH));
            g.setColor(new Color(forgerySelectedColor.getRed(), forgerySelectedColor.getGreen(), forgerySelectedColor.getBlue(), 170));
            g.fillOval(hoverX - r / 2, hoverY - r / 2, r, r);
            g.setColor(Color.WHITE);
            g.drawOval(hoverX - r / 2, hoverY - r / 2, r, r);
            g.setColor(new Color(0, 0, 0, 180));
            g.drawOval(hoverX - r / 2 - 1, hoverY - r / 2 - 1, r + 2, r + 2);
        }

        // --- COLOR WHEEL (Bottom Left) ---
        g.setColor(new Color(22, 14, 10, 240));
        g.fillRoundRect(76, 340, 360, 76, 8, 8);
        g.setColor(new Color(145, 105, 55));
        g.drawRoundRect(76, 340, 360, 76, 8, 8);

        drawColorWheelWidget(g, 88, 344, 68, 168, 348, 18, 60);

        // --- TOOLS & BRUSHWORK (Bottom Right) ---
        // Walnut tool tray backdrop (x=524, y=340, w=360, h=78)
        g.setColor(new Color(22, 14, 10, 240));
        g.fillRoundRect(524, 340, 360, 78, 8, 8);
        g.setColor(new Color(145, 105, 55));
        g.drawRoundRect(524, 340, 360, 78, 8, 8);

        // Row 1: Actions
        drawStudioToolButton(g, getForgeryUndoButtonBounds(), "⟲ UNDO", false);
        drawStudioToolButton(g, getForgeryRedoButtonBounds(), "↷ REDO", false);
        drawStudioToolButton(g, getForgeryClearButtonBounds(), "✕ CLEAR", false);
        Rectangle zb = getForgeryZoomButtonBounds();
        Rectangle zoomOutB = new Rectangle(zb.x, zb.y, zb.width / 2 - 1, zb.height);
        Rectangle zoomInB = new Rectangle(zb.x + zb.width / 2 + 1, zb.y, zb.width / 2 - 1, zb.height);
        drawStudioToolButton(g, zoomOutB, "🔍 -", !forgeryZoomed);
        drawStudioToolButton(g, zoomInB, "🔍 +", forgeryZoomed);
        drawStudioToolButton(g, getForgeryBrushButtonBounds(), "✎ BRUSH", !forgeryFillMode && !forgeryBlurMode);
        drawStudioToolButton(g, getForgeryFillButtonBounds(), "⯭ FILL", forgeryFillMode);

        // Row 2: Blur tool + Brush Size Scroll Bar + Grid
        Rectangle blurB = getForgeryMixButtonBounds();
        blurB.width = 96;
        drawStudioToolButton(g, blurB, "💧 BLUR", forgeryBlurMode);
        drawBrushSizeSlider(g, 636, 384, 174, 24);
        drawStudioToolButton(g, getForgeryGridButtonBounds(), "# GRID", forgeryGridEnabled);

        // --- FORENSIC APPRAISAL STATION (Bottom Left: y = 428 to 566) ---
        int appX = 76, appY = 428, appW = 360, appH = 138;
        g.setColor(new Color(20, 15, 18, 240));
        g.fillRoundRect(appX, appY, appW, appH, 8, 8);
        g.setColor(new Color(125, 95, 55));
        g.drawRoundRect(appX, appY, appW, appH, 8, 8);

        // 3D Wax Appraisal Seal
        drawWaxAppraisalSeal(g, appX + 54, appY + appH / 2, 38, forgeryAccuracyPreview);

        // Match meter bar on right of wax seal
        int mX = appX + 112, mY = appY + 12, mW = appW - 124, mH = 26;
        g.setColor(new Color(10, 10, 14));
        g.fillRoundRect(mX, mY, mW, mH, 5, 5);
        g.setColor(new Color(65, 55, 45));
        g.drawRoundRect(mX, mY, mW, mH, 5, 5);

        int fillW = (int) (mW * Math.min(100, Math.max(0, forgeryAccuracyPreview)) / 100.0);
        Color statusColor = (forgeryAccuracyPreview >= 80) ? new Color(46, 204, 113)
            : (forgeryAccuracyPreview >= 60) ? new Color(243, 156, 18) : new Color(231, 76, 60);

        g.setPaint(new GradientPaint(mX, mY, statusColor.brighter(), mX + fillW, mY, statusColor));
        g.fillRoundRect(mX + 1, mY + 1, Math.max(0, fillW - 2), mH - 2, 4, 4);

        // 60% and 80% tolerance threshold notch lines
        int tick60 = mX + (int) (mW * 0.60);
        int tick80 = mX + (int) (mW * 0.80);
        g.setColor(new Color(255, 255, 255, 140));
        g.drawLine(tick60, mY + 2, tick60, mY + mH - 3);
        g.drawLine(tick80, mY + 2, tick80, mY + mH - 3);

        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(Color.WHITE);
        drawCentered(g, "ACCURACY MATCH: " + forgeryAccuracyPreview + "%", mX + mW / 2, mY + 17);

        // Threat Analysis Verdict pill under meter
        int vX = mX, vY = appY + 44, vW = mW, vH = 82;
        Color vBg = (forgeryAccuracyPreview >= 80) ? new Color(20, 50, 30, 220)
            : (forgeryAccuracyPreview >= 60) ? new Color(50, 42, 16, 220) : new Color(55, 20, 20, 220);
        Color vBorder = (forgeryAccuracyPreview >= 80) ? new Color(52, 199, 89)
            : (forgeryAccuracyPreview >= 60) ? new Color(245, 180, 40) : new Color(235, 75, 75);

        g.setColor(vBg);
        g.fillRoundRect(vX, vY, vW, vH, 6, 6);
        g.setColor(vBorder);
        g.drawRoundRect(vX, vY, vW, vH, 6, 6);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(statusColor);
        String verdictTitle = (forgeryAccuracyPreview >= 80) ? "✔ AUTHENTIC MASTERPIECE"
            : (forgeryAccuracyPreview >= 60) ? "⚠ PASSABLE FORGERY" : "✖ FLAWED COUNTERFEIT";
        g.drawString(verdictTitle, vX + 8, vY + 16);

        // 3-Pillar Breakdown Bars
        int colScore = forgeryBreakdownPreview != null ? forgeryBreakdownPreview.getColorScore() : 10;
        int shpScore = forgeryBreakdownPreview != null ? forgeryBreakdownPreview.getShapeScore() : 10;
        int posScore = forgeryBreakdownPreview != null ? forgeryBreakdownPreview.getPositionScore() : 10;

        drawPillarRow(g, "COLOR 35%", colScore, vX + 8, vY + 24, vW - 16);
        drawPillarRow(g, "SHAPE 35%", shpScore, vX + 8, vY + 42, vW - 16);
        drawPillarRow(g, "POS   30%", posScore, vX + 8, vY + 60, vW - 16);

        // --- HEIST BRIEFING & ACTION BUTTONS (Bottom Right: y = 428 to 566) ---
        int rightX = 524, rightY = 428, rightW = 360;

        // Strategy Briefing Card
        int infoH = 60;
        g.setColor(new Color(24, 20, 26, 230));
        g.fillRoundRect(rightX, rightY, rightW, infoH, 8, 8);
        g.setColor(new Color(110, 85, 55));
        g.drawRoundRect(rightX, rightY, rightW, infoH, 8, 8);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(255, 215, 120));
        g.drawString("HEIST STRATEGY BRIEFING", rightX + 12, rightY + 18);
        g.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g.setColor(new Color(210, 205, 200));
        g.drawString("• Swap before timer expires to avoid detection.", rightX + 12, rightY + 34);
        g.drawString("• High match replicates deceive guards upon inspection.", rightX + 12, rightY + 48);

        // Action Buttons
        drawCustomActionButton(g, getForgeryCancelButtonBounds(), "CANCEL", "ESC", false, new Color(90, 38, 38));
        drawCustomActionButton(g, getForgeryReplaceButtonBounds(), "SWAP & REPLACE", "ENTER", true, new Color(34, 120, 65));
    }

    private void drawPillarRow(Graphics2D g, String label, int score, int x, int y, int width) {
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(215, 205, 195));
        g.drawString(label, x, y + 8);

        int barX = x + 58;
        int barW = width - 90;
        int barH = 5;
        g.setColor(new Color(15, 12, 18));
        g.fillRoundRect(barX, y + 2, barW, barH, 2, 2);
        g.setColor(new Color(60, 50, 40));
        g.drawRoundRect(barX, y + 2, barW, barH, 2, 2);

        int fillW = (int) (barW * Math.min(100, Math.max(0, score)) / 100.0);
        Color barCol = score >= 80 ? new Color(46, 204, 113) : score >= 60 ? new Color(243, 156, 18) : new Color(231, 76, 60);
        g.setColor(barCol);
        g.fillRoundRect(barX, y + 2, fillW, barH, 2, 2);

        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.drawString(score + "%", barX + barW + 6, y + 8);
    }

    private void drawBrassBracket(Graphics2D g, int x, int y, boolean left, boolean top) {
        int w = 20, h = 20, thick = 6;
        g.setColor(new Color(195, 155, 75));
        if (left && top) {
            g.fillRect(x, y, w, thick);
            g.fillRect(x, y, thick, h);
            drawBrassRivet(g, x + 3, y + 3);
            drawBrassRivet(g, x + w - 4, y + 3);
            drawBrassRivet(g, x + 3, y + h - 4);
        } else if (!left && top) {
            g.fillRect(x, y, w, thick);
            g.fillRect(x + w - thick, y, thick, h);
            drawBrassRivet(g, x + w - 4, y + 3);
            drawBrassRivet(g, x + 3, y + 3);
            drawBrassRivet(g, x + w - 4, y + h - 4);
        } else if (left && !top) {
            g.fillRect(x, y + h - thick, w, thick);
            g.fillRect(x, y, thick, h);
            drawBrassRivet(g, x + 3, y + h - 4);
            drawBrassRivet(g, x + w - 4, y + h - 4);
            drawBrassRivet(g, x + 3, y + 3);
        } else {
            g.fillRect(x, y + h - thick, w, thick);
            g.fillRect(x + w - thick, y, thick, h);
            drawBrassRivet(g, x + w - 4, y + h - 4);
            drawBrassRivet(g, x + 3, y + h - 4);
            drawBrassRivet(g, x + w - 4, y + 3);
        }
    }

    private void drawBrassRivet(Graphics2D g, int cx, int cy) {
        g.setColor(new Color(65, 45, 18));
        g.fillOval(cx - 3, cy - 3, 6, 6);
        g.setColor(new Color(245, 215, 125));
        g.fillOval(cx - 2, cy - 2, 4, 4);
        g.setColor(new Color(110, 80, 30));
        g.drawLine(cx - 1, cy - 1, cx + 1, cy + 1);
    }

    private void drawCanvasClip(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 0, 0, 100));
        g.fillRoundRect(x + 1, y + 2, 18, 12, 3, 3);
        g.setColor(new Color(175, 155, 125));
        g.fillRoundRect(x, y, 18, 12, 3, 3);
        g.setColor(new Color(230, 220, 200));
        g.drawRoundRect(x, y, 18, 12, 3, 3);
        g.setColor(new Color(85, 75, 65));
        g.fillOval(x + 7, y + 4, 4, 4);
    }

    private void drawWaxAppraisalSeal(Graphics2D g, int cx, int cy, int accuracy) {
        drawWaxAppraisalSeal(g, cx, cy, 32, accuracy);
    }

    private void drawWaxAppraisalSeal(Graphics2D g, int cx, int cy, int radius, int accuracy) {
        g.setColor(new Color(0, 0, 0, 110));
        g.fillOval(cx - radius + 3, cy - radius + 3, radius * 2, radius * 2);

        Color waxDark = accuracy >= 80 ? new Color(110, 20, 20) : accuracy >= 60 ? new Color(130, 65, 15) : new Color(100, 25, 25);
        Color waxMid = accuracy >= 80 ? new Color(175, 35, 35) : accuracy >= 60 ? new Color(195, 115, 30) : new Color(155, 40, 40);
        Color waxLight = accuracy >= 80 ? new Color(225, 75, 75) : accuracy >= 60 ? new Color(245, 165, 60) : new Color(205, 70, 70);

        int scallops = 14;
        int scallopR = radius / 3;
        g.setColor(waxDark);
        for (int i = 0; i < scallops; i++) {
            double angle = i * (Math.PI * 2 / scallops);
            int sx = cx + (int) Math.round(Math.cos(angle) * (radius - scallopR / 2));
            int sy = cy + (int) Math.round(Math.sin(angle) * (radius - scallopR / 2));
            g.fillOval(sx - scallopR, sy - scallopR, scallopR * 2, scallopR * 2);
        }

        g.setPaint(new RadialGradientPaint(
            new Point(cx - radius / 3, cy - radius / 3),
            radius,
            new float[]{0.0f, 0.7f, 1.0f},
            new Color[]{waxLight, waxMid, waxDark}
        ));
        g.fillOval(cx - radius + 4, cy - radius + 4, (radius - 4) * 2, (radius - 4) * 2);

        g.setColor(new Color(60, 10, 10, 160));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(cx - radius + 10, cy - radius + 10, (radius - 10) * 2, (radius - 10) * 2);
        g.setColor(new Color(255, 200, 200, 90));
        g.drawOval(cx - radius + 11, cy - radius + 11, (radius - 11) * 2, (radius - 11) * 2);
        g.setStroke(new BasicStroke(1.0f));

        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(255, 230, 200));
        drawCentered(g, "★ SEAL ★", cx, cy - 13);

        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(Color.WHITE);
        drawCentered(g, accuracy + "%", cx, cy + 2);

        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        String stamp = accuracy >= 80 ? "MASTER" : accuracy >= 60 ? "PASS" : "FAKE";
        g.setColor(accuracy >= 80 ? new Color(255, 235, 160) : new Color(255, 210, 195));
        drawCentered(g, stamp, cx, cy + 14);
    }

    private void drawStudioGrid(Graphics2D g, int x, int y, int w, int h, boolean zoomed) {
        int cols = zoomed ? 4 : 8;
        int rows = zoomed ? 3 : 6;
        for (int i = 1; i < cols; i++) {
            int gx = x + (int) Math.round(w * (i / (double) cols));
            boolean isCenter = (i * 2 == cols);
            g.setColor(new Color(20, 20, 30, isCenter ? 75 : 42));
            g.drawLine(gx + 1, y, gx + 1, y + h);
            g.setColor(isCenter ? new Color(255, 215, 110, 120) : new Color(255, 255, 255, 65));
            g.drawLine(gx, y, gx, y + h);
        }
        for (int j = 1; j < rows; j++) {
            int gy = y + (int) Math.round(h * (j / (double) rows));
            boolean isCenter = (j * 2 == rows);
            g.setColor(new Color(20, 20, 30, isCenter ? 75 : 42));
            g.drawLine(x, gy + 1, x + w, gy + 1);
            g.setColor(isCenter ? new Color(255, 215, 110, 120) : new Color(255, 255, 255, 65));
            g.drawLine(x, gy, x + w, gy);
        }
    }

    private void drawStudioBrushSizeButton(Graphics2D g, Rectangle bounds, int size, String label, boolean highlighted) {
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        Color bg = highlighted ? new Color(175, 130, 60)
            : (hovered ? new Color(52, 60, 78) : new Color(32, 38, 50));
        g.setColor(bg);
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 5, 5);
        g.setColor(highlighted || hovered ? new Color(255, 220, 130) : new Color(70, 80, 100));
        g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 5, 5);

        // Brush diameter dot preview
        int dotR = Math.max(2, Math.min(6, size / 3 + 1));
        int dotX = bounds.x + 8;
        int dotY = bounds.y + bounds.height / 2;
        g.setColor(forgerySelectedColor != null ? forgerySelectedColor : Color.WHITE);
        g.fillOval(dotX - dotR, dotY - dotR, dotR * 2, dotR * 2);
        g.setColor(Color.WHITE);
        g.drawOval(dotX - dotR, dotY - dotR, dotR * 2, dotR * 2);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(highlighted ? Color.WHITE : (hovered ? new Color(255, 240, 200) : new Color(205, 215, 228)));
        g.drawString(label, bounds.x + 16 + (bounds.width - 24 - g.getFontMetrics().stringWidth(label)) / 2, bounds.y + bounds.height / 2 + 3);
    }

    private void drawStudioToolButton(Graphics2D g, Rectangle bounds, String text, boolean highlighted) {
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        Color bg = highlighted ? new Color(175, 130, 60)
            : (hovered ? new Color(52, 60, 78) : new Color(32, 38, 50));
        g.setColor(bg);
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, 6);

        // Top edge bevel
        g.setColor(new Color(255, 255, 255, highlighted ? 55 : (hovered ? 35 : 15)));
        g.fillRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height / 2 - 1, 4, 4);

        g.setColor(highlighted || hovered ? new Color(255, 220, 130) : new Color(70, 80, 100));
        g.setStroke(new BasicStroke(highlighted ? 1.8f : 1.0f));
        g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 6, 6);
        g.setStroke(new BasicStroke(1.0f));

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(highlighted ? Color.WHITE : (hovered ? new Color(255, 240, 200) : new Color(200, 210, 225)));
        drawCentered(g, text, bounds.x + bounds.width / 2, bounds.y + bounds.height / 2 + 4);
    }

    private void drawCustomActionButton(Graphics2D g, Rectangle bounds, String text, String shortcut, boolean primary, Color baseColor) {
        boolean hovered = hoverX >= 0 && hoverY >= 0 && bounds.contains(hoverX, hoverY);
        int dx = hovered ? bounds.x - 1 : bounds.x;
        int dy = hovered ? bounds.y - 1 : bounds.y;
        int dw = hovered ? bounds.width + 2 : bounds.width;
        int dh = hovered ? bounds.height + 2 : bounds.height;

        // Drop shadow
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(dx + 2, dy + 3, dw, dh, 8, 8);

        // Main fill
        Color bg = hovered ? baseColor.brighter() : baseColor;
        g.setColor(bg);
        g.fillRoundRect(dx, dy, dw, dh, 8, 8);

        // Bevel highlight
        g.setColor(new Color(255, 255, 255, hovered ? 60 : 35));
        g.fillRoundRect(dx + 2, dy + 2, dw - 4, dh / 2 - 2, 6, 6);

        Color border = primary ? (hovered ? new Color(255, 240, 160) : new Color(235, 195, 110))
            : (hovered ? new Color(215, 170, 170) : new Color(145, 100, 100));
        g.setColor(border);
        g.setStroke(new BasicStroke(primary ? 2.0f : 1.5f));
        g.drawRoundRect(dx, dy, dw, dh, 8, 8);
        g.setStroke(new BasicStroke(1.0f));

        // Main text & shortcut badge
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.setColor(hovered ? Color.WHITE : new Color(250, 245, 235));
        int textW = g.getFontMetrics().stringWidth(text);
        int totalW = textW + (shortcut.isEmpty() ? 0 : 42);
        int startX = bounds.x + (bounds.width - totalW) / 2;
        g.drawString(text, startX, bounds.y + bounds.height / 2 + 4);

        if (!shortcut.isEmpty()) {
            int kx = startX + textW + 8;
            int ky = bounds.y + bounds.height / 2 - 9;
            int kw = Math.max(26, g.getFontMetrics().stringWidth(shortcut) + 12);
            int kh = 18;

            g.setColor(new Color(18, 22, 30, 210));
            g.fillRoundRect(kx, ky, kw, kh, 4, 4);
            g.setColor(primary ? new Color(255, 215, 110) : new Color(200, 170, 170));
            g.drawRoundRect(kx, ky, kw, kh, 4, 4);

            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            g.setColor(Color.WHITE);
            drawCentered(g, shortcut, kx + kw / 2, ky + 12);
        }
    }
}
