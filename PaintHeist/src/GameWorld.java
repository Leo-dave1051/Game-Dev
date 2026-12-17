import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public final class GameWorld {
    // OOP CONCEPT: ENCAPSULATION
    // Player, mission, and tactical state are private and accessed through public methods.
    // === Player and World Configuration ===
    private static final int PLAYER_WIDTH = 20;
    private static final int PLAYER_HEIGHT = 24;
    private static final double WALK_SPEED = 132;
    private static final double SPRINT_SPEED = 204;
    private final MuseumMap map;
    // DSA CONCEPT: ARRAYLIST
    // Dynamic lists hold the guards and cameras active in the current museum.
    private final List<Guard> guards = new ArrayList<>();
    private final List<SecurityCamera> cameras = new ArrayList<>();
    private final NoiseSystem noiseSystem = new NoiseSystem();
    private final int missionSeconds;
    private double playerX;
    private double playerY;
    private double suspicion;
    private double elapsed;
    private double noiseCooldown;
    private double objectNoiseCooldown;
    private double laserAlarmCooldown;
    private double distractionCooldown;
    private double distractionEffectTimer;
    private double passageCooldown;
    private double hideCooldown;
    private double distractionX;
    private double distractionY;
    private double facingX;
    private double facingY = -1;
    private int timeLeft;
    private MuseumMap.Painting activePainting;
    private MuseumMap.HideSpot nearbyHideSpot;
    private InteractiveDoor nearbyDoor;
    private MovableObject nearbyMovableObject;
    private SecretPassage nearbySecretPassage;
    private MuseumMap.HideSpot hidingIn;
    private boolean interactPressed;
    private boolean stealPressed;
    private boolean distractPressed;
    private boolean moving;
    private boolean sprinting;
    private boolean sneaking;
    private double stamina = 100.0;
    private static final double MAX_STAMINA = 100.0;
    private boolean exhausted = false;
    private double exhaustedTimer = 0.0;
    private double heartbeatTimer = 0.0;
    private boolean cctvAlarmActive = false;
    private double cctvSpottedX = -1;
    private double cctvSpottedY = -1;
    private String cctvAlarmCameraName;
    private double cctvAlarmBuzzerCooldown;
    private boolean gameOver;
    private boolean won;
    private int detectionIncidents;
    private int stolenLootCount;
    private int bonusLootMoney;
    private double copySpeedMultiplier = 1.0;
    private double throwRange = 190.0;
    private double switchDisableSeconds = 12.0;
    private String endReason = "Security found you in the gallery.";
    private String message = "";
    private double messageTimer;

    // Tactical Equipment
    private boolean hasSmokeBomb;
    private int smokeBombsRemaining;
    private double smokeActiveTimer;
    private double smokeX;
    private double smokeY;
    private boolean hasSilentShoes;
    private boolean hasLockpickKit;
    private boolean hasQuickDrawBrush;
    private boolean hasDistractionDevice;
    private Rectangle fusePanelBounds = new Rectangle(150, 400, 32, 40);
    private double fusePanelCooldown;
    private boolean isDuckingUnderTable;

    private double footstepTimer;

    // === Constructors ===
    public GameWorld() {
        this(0);
    }

    // === Main Game Update ===
    public GameWorld(int levelIndex) {
        MuseumLevel level = MuseumLevel.get(levelIndex);
        map = new MuseumMap(level);
        missionSeconds = level.getMissionSeconds();
        timeLeft = missionSeconds;
        Point start = level.getPlayerStart();
        playerX = start.x;
        playerY = start.y;
        for (MuseumLevel.GuardRoute route : level.getGuards()) {
            Point position = route.getStart();
            guards.add(new Guard(route.getName(), route.getGuardType(), position.x, position.y, route.getSpeed(),
                route.getWaypoints().toArray(new Point[0])));
        }
        for (MuseumLevel.CameraData data : level.getCameras()) {
            cameras.add(new SecurityCamera(data.getName(), data.getX(), data.getY(), data.getFacing(),
                data.getSweep(), data.getRadius(), data.getSpeed(), data.getDetectionSeconds()));
        }
        if (!level.getFusePanels().isEmpty()) {
            fusePanelBounds = new Rectangle(level.getFusePanels().get(0));
        }
    }

    public void update(double dt, Input input) {
        if (gameOver || won) return;
        dt = Math.min(dt, 0.05);
        elapsed += dt;
        fusePanelCooldown = Math.max(0, fusePanelCooldown - dt);
        timeLeft = Math.max(0, missionSeconds - (int) elapsed);
        if (timeLeft == 0) {
            gameOver = true;
            endReason = "The museum locks down before your escape.";
            SoundEffects.play(SoundEffects.Cue.BUSTED);
            return;
        }
        noiseCooldown = Math.max(0, noiseCooldown - dt);
        objectNoiseCooldown = Math.max(0, objectNoiseCooldown - dt);
        laserAlarmCooldown = Math.max(0, laserAlarmCooldown - dt);
        distractionCooldown = Math.max(0, distractionCooldown - dt);
        distractionEffectTimer = Math.max(0, distractionEffectTimer - dt);
        passageCooldown = Math.max(0, passageCooldown - dt);
        hideCooldown = Math.max(0, hideCooldown - dt);
        noiseSystem.update(dt);
        messageTimer = Math.max(0, messageTimer - dt);
        if (messageTimer == 0) message = "";

        map.updateSecurity(dt);
        activePainting = findNearbyPainting();
        nearbyHideSpot = findNearbyHideSpot();
        nearbyDoor = map.getNearbyDoor(getPlayerCenterX(), getPlayerCenterY());
        nearbyMovableObject = map.getNearbyMovableObject(getPlayerCenterX(), getPlayerCenterY());
        nearbySecretPassage = map.getNearbyPassage(getPlayerCenterX(), getPlayerCenterY());
        SecretPassage approachedPassage = map.discoverPassageByApproach(
            getPlayerCenterX(), getPlayerCenterY());
        if (approachedPassage != null) {
            makeNoise(75, 0.25);
            SoundEffects.play(SoundEffects.Cue.PASSAGE);
            showMessage("Hidden passage discovered: " + approachedPassage.getName() + ".", 2.8);
        }
        interactPressed = interactPressed || input.interactPressed;
        stealPressed = stealPressed || input.stealPressed;
        distractPressed = distractPressed || input.distractPressed;

        if (hidingIn != null) {
            Rectangle bounds = hidingIn.getBounds();
            playerX = bounds.getCenterX() - PLAYER_WIDTH / 2.0;
            playerY = bounds.getCenterY() - PLAYER_HEIGHT / 2.0;
            moving = false;
            sprinting = false;
            sneaking = false;
            stamina = Math.min(MAX_STAMINA, stamina + dt * 26.0);

            // Heartbeat suspense when guards walk near your hiding spot
            double closestGuardDist = Double.MAX_VALUE;
            for (Guard guard : guards) {
                double dist = Point.distance(guard.centerX(), guard.centerY(), bounds.getCenterX(), bounds.getCenterY());
                if (dist < closestGuardDist) closestGuardDist = dist;

                if (guard.getTargetedHideSpot() == hidingIn) {
                    if (dist <= 36) {
                        guard.incrementCheckHideSpotTimer(dt);
                        if (guard.getCheckHideSpotTimer() >= 0.85) {
                            gameOver = true;
                            endReason = "A guard saw you hide and pulled you out of the " + hidingIn.getName() + "!";
                            SoundEffects.play(SoundEffects.Cue.BUSTED);
                        }
                    }
                }
            }

            if (closestGuardDist <= 85) {
                heartbeatTimer -= dt;
                if (heartbeatTimer <= 0) {
                    heartbeatTimer = 0.85;
                    SoundEffects.play(SoundEffects.Cue.HEARTBEAT);
                }
            } else {
                heartbeatTimer = 0.2;
            }

            boolean moveKey = input.up || input.down || input.left || input.right;
            if (hideCooldown <= 0 && (interactPressed || moveKey)) {
                hidingIn = null;
                hideCooldown = 0.35;
                interactPressed = false;
                makeNoise(80, 0.3);
                SoundEffects.play(SoundEffects.Cue.HIDE);
                showMessage("Stepped out of hiding. Keep to the shadows.", 1.8);
                if (moveKey) {
                    movePlayer(dt, input);
                }
            }
        } else if (interactPressed && nearbyDoor != null) {
            nearbyDoor.toggle(sprinting);
            interactPressed = false;
            if (nearbyDoor.isOpen()) {
                if (sprinting) {
                    makeNoise(185, 0.9);
                    SoundEffects.play(SoundEffects.Cue.DOOR_SLAM);
                    showMessage("DOOR SLAMMED OPEN! The loud bang alerted guards!", 2.2);
                } else {
                    SoundEffects.play(SoundEffects.Cue.DOOR_OPEN);
                    showMessage("Door opened quietly.", 1.5);
                }
            } else {
                SoundEffects.play(SoundEffects.Cue.DOOR_OPEN);
                showMessage("Door closed.", 1.5);
            }
        } else if (interactPressed && nearbySecretPassage != null
            && !nearbySecretPassage.isDiscovered()) {
            SecretPassage discovered = map.discoverNearbyPassage(getPlayerCenterX(), getPlayerCenterY());
            if (discovered != null) {
                makeNoise(115, 0.5);
                SoundEffects.play(SoundEffects.Cue.PASSAGE);
                showMessage("Hidden passage discovered: " + discovered.getName() + ".", 2.8);
            }
        } else if (interactPressed && nearbyHideSpot != null && hideCooldown <= 0) {
            hidingIn = nearbyHideSpot;
            hideCooldown = 0.35;
            interactPressed = false;
            makeNoise(75, 0.25);
            SoundEffects.play(SoundEffects.Cue.HIDE);
            moving = false;

            // Check if any guard witnessed the player entering this hiding spot!
            boolean witnessed = false;
            for (Guard guard : guards) {
                if (guard.isPlayerVisible()
                    || (guard.getState() == Guard.State.CHASE && Point.distance(guard.centerX(), guard.centerY(), getPlayerCenterX(), getPlayerCenterY()) <= 260)) {
                    guard.targetWitnessedHideSpot(nearbyHideSpot);
                    witnessed = true;
                }
            }
            if (witnessed) {
                showMessage("A guard saw you jump into the " + nearbyHideSpot.getName() + "!", 2.5);
                SoundEffects.play(SoundEffects.Cue.ALERT);
            } else {
                showMessage("Hidden in " + nearbyHideSpot.getName() + ". Guards cannot see you here.", 2.0);
            }
        } else if (interactPressed && getNearbyLoot() != null) {
            MuseumLoot nearLoot = getNearbyLoot();
            nearLoot.collect();
            stolenLootCount++;
            bonusLootMoney += nearLoot.getValue();
            interactPressed = false;
            SoundEffects.play(SoundEffects.Cue.CLICK);
            showMessage("COLLECTED: " + nearLoot.getName() + " (+$" + nearLoot.getValue() + ")", 2.2);
        } else if (interactPressed && interactFusePanel()) {
            interactPressed = false;
        } else if (interactPressed && toggleDuckUnderTable()) {
            interactPressed = false;
        } else {
            if (interactPressed && map.activateNearbySwitch(
                getPlayerCenterX(), getPlayerCenterY(), switchDisableSeconds)) {
                makeNoise(95, 0.4);
                SoundEffects.play(SoundEffects.Cue.SWITCH);
                showMessage("Security disabled for " + (int) Math.round(switchDisableSeconds) + " seconds.", 2.2);
            }
            movePlayer(dt, input);
        }
        if (hidingIn == null && passageCooldown <= 0) {
            List<Point> candidates = map.traversePassageCandidates(playerBounds());
            if (!candidates.isEmpty()) {
                boolean moved = false;
                for (Point passageExit : candidates) {
                    double exitX = passageExit.x - PLAYER_WIDTH / 2.0;
                    double exitY = passageExit.y - PLAYER_HEIGHT / 2.0;
                    if (map.canStandAt(exitX, exitY, PLAYER_WIDTH, PLAYER_HEIGHT)) {
                        playerX = exitX;
                        playerY = exitY;
                        passageCooldown = 0.6;
                        makeNoise(85, 0.3);
                        SoundEffects.play(SoundEffects.Cue.PASSAGE);
                        showMessage("You slipped through the hidden passage.", 1.8);
                        moved = true;
                        break;
                    }
                }
                if (!moved) {
                    showMessage("The far side of the passage is obstructed.", 1.8);
                }
            }
        }

        smokeActiveTimer = Math.max(0, smokeActiveTimer - dt);
        if (input.smokePressed && hidingIn == null) {
            deploySmokeBomb();
        }

        boolean covered = hidingIn != null || isCoveredBySmoke();
        boolean cameraDetecting = false;
        double currentSpottedX = -1;
        double currentSpottedY = -1;
        String detectingCamName = null;

        for (SecurityCamera camera : cameras) {
            camera.update(dt, map, getPlayerCenterX(), getPlayerCenterY(),
                covered, map.areSecuritySystemsDisabled());
            if (camera.isDetecting()) {
                cameraDetecting = true;
                currentSpottedX = getPlayerCenterX();
                currentSpottedY = getPlayerCenterY();
                detectingCamName = camera.getName();
            }
            if (camera.hasNewDetection()) {
                detectionIncidents++;
                suspicion = 100;
                makeNoiseAt(camera.getX(), camera.getY(), 480, 1.5, "camera alarm");
                SoundEffects.play(SoundEffects.Cue.ALERT);
                showMessage("⚠ CCTV ALARM! INTRUDER POSITION REVEALED TO ALL GUARDS!", 3.2);
            }
        }

        cctvAlarmActive = cameraDetecting;
        if (cameraDetecting) {
            cctvSpottedX = currentSpottedX;
            cctvSpottedY = currentSpottedY;
            cctvAlarmCameraName = detectingCamName;
            suspicion = 100;
            cctvAlarmBuzzerCooldown -= dt;
            if (cctvAlarmBuzzerCooldown <= 0) {
                SoundEffects.play(SoundEffects.Cue.ALERT);
                cctvAlarmBuzzerCooldown = 1.2;
            }
            // Broadcast live coordinates to all guards!
            for (Guard guard : guards) {
                guard.alertFromCamera(currentSpottedX, currentSpottedY, detectingCamName);
            }
        }

        if (distractPressed && hidingIn == null) {
            throwDistraction();
        }

        activePainting = findNearbyPainting();
        if (activePainting != null && !activePainting.isStolen() && hidingIn == null) {
            if (interactPressed) {
                pendingForgeryPainting = activePainting;
                forgeryRequested = true;
                interactPressed = false;
            }
        } else if (activePainting != null && activePainting.isStolen() && hidingIn == null && interactPressed) {
            String verdict = activePainting.isGuardAdmired() ? "Guards were completely fooled!"
                : activePainting.isGuardAlarmed() ? "Guards sounded the alarm on this fake!"
                : "Guards have not closely inspected this yet.";
            showMessage("Replica inspection: " + activePainting.getQuality()
                + "% match. " + verdict, 3.0);
        }

        updateFakeDiscoveries(dt);
        int visibleGuards = 0;
        boolean anyGuardInvestigating = false;
        boolean anyGuardChasing = false;

        for (Guard guard : guards) {
            Guard.State previousState = guard.getState();
            Guard.DetectionStage previousStage = guard.getDetectionStage();
            NoiseSystem.NoiseEvent noise = noiseSystem.loudestAt(guard.centerX(), guard.centerY());

            guard.update(dt, map, playerX, playerY, covered, sprinting, sneaking,
                noise != null, noise == null ? 0 : noise.getX(),
                noise == null ? 0 : noise.getY(), noise == null ? 0 : noise.getRadius(),
                cctvAlarmActive, cctvSpottedX, cctvSpottedY);

            if ((previousState != Guard.State.CHASE && guard.getState() == Guard.State.CHASE)
                || (previousStage != Guard.DetectionStage.CHASE && guard.getDetectionStage() == Guard.DetectionStage.CHASE)) {
                detectionIncidents++;
                showMessage("INTRUDER DETECTED! Guards are chasing you!", 3.0);

                // If guard is a supervisor or alert, coordinate nearby guards to converge
                for (Guard other : guards) {
                    if (other != guard && other.getState() != Guard.State.CHASE && other.getState() != Guard.State.INSPECTING_ART) {
                        double d = Point.distance(guard.centerX(), guard.centerY(), other.centerX(), other.centerY());
                        if (d <= 320) {
                            other.setSearchTarget(playerX, playerY);
                        }
                    }
                }
            } else if (previousStage != Guard.DetectionStage.SUSPICIOUS && guard.getDetectionStage() == Guard.DetectionStage.SUSPICIOUS) {
                SoundEffects.play(SoundEffects.Cue.CLICK);
            }

            if (guard.getState() == Guard.State.CHASE) anyGuardChasing = true;
            if (guard.getDetectionStage() == Guard.DetectionStage.INVESTIGATING || guard.getState() == Guard.State.INSPECT) {
                anyGuardInvestigating = true;
            }

            if (guard.isPlayerVisible()) visibleGuards++;
            if (hidingIn == null && playerBounds().intersects(
                new Rectangle((int) guard.getX(), (int) guard.getY(), Guard.WIDTH, Guard.HEIGHT))) {
                gameOver = true;
                endReason = "A guard caught you in the gallery.";
                SoundEffects.play(SoundEffects.Cue.BUSTED);
            }
        }
        LaserBarrier activeLaser = map.getActiveLaserContact(playerBounds());
        if (activeLaser != null) triggerLaserAlarm(activeLaser);
        if (anyGuardChasing || cameraDetecting) {
            suspicion = Math.min(100, suspicion + dt * (sprinting ? 20 : 14));
        } else if (anyGuardInvestigating || visibleGuards > 0) {
            suspicion = Math.min(100, suspicion + dt * 8);
        } else {
            suspicion = Math.max(0, suspicion - dt * 7);
        }
        if (hidingIn == null && getStolenCount() == map.getPaintingCount() && isAtAnyExit()) {
            won = true;
            SoundEffects.play(SoundEffects.Cue.VICTORY);
        }
        interactPressed = false;
        stealPressed = false;
        distractPressed = false;
    }

    private void movePlayer(double dt, Input input) {
        double dx = (input.right ? 1 : 0) - (input.left ? 1 : 0);
        double dy = (input.down ? 1 : 0) - (input.up ? 1 : 0);
        double length = Math.hypot(dx, dy);
        moving = length > 0;
        if (isDuckingUnderTable && moving) {
            isDuckingUnderTable = false;
        }

        if (exhausted) {
            exhaustedTimer -= dt;
            if (exhaustedTimer <= 0) {
                exhausted = false;
            }
        }

        sprinting = moving && input.sprint && !exhausted && stamina > 0;
        sneaking = moving && input.sneak && !sprinting;

        if (sprinting) {
            stamina = Math.max(0, stamina - dt * 24.0);
            if (stamina <= 0) {
                exhausted = true;
                exhaustedTimer = 1.8;
                sprinting = false;
            }
        } else if (!exhausted) {
            double recoveryRate = sneaking ? 28.0 : (!moving ? 32.0 : 16.0);
            stamina = Math.min(MAX_STAMINA, stamina + dt * recoveryRate);
        }

        if (length == 0) return;
        facingX = dx / length;
        facingY = dy / length;
        double speed = sprinting ? SPRINT_SPEED : sneaking ? WALK_SPEED * 0.60 : WALK_SPEED;
        dx = dx / length * speed * dt;
        dy = dy / length * speed * dt;
        moveAxis(dx, 0);
        moveAxis(0, dy);

        footstepTimer -= dt;
        if (footstepTimer <= 0) {
            if (sprinting) {
                footstepTimer = 0.28;
                SoundEffects.play(SoundEffects.Cue.FOOTSTEP);
                double rad = hasSilentShoes ? 72.0 : 155.0;
                double str = hasSilentShoes ? 0.35 : 0.85;
                makeNoise(rad, str);
            } else if (!sneaking) {
                footstepTimer = 0.48;
                if (!hasSilentShoes) {
                    SoundEffects.play(SoundEffects.Cue.FOOTSTEP);
                }
            } else {
                footstepTimer = 0.62;
                // Sneaking emits 0 noise!
            }
        }
    }

    private void moveAxis(double dx, double dy) {
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / 3.0));
        double sx = dx / steps;
        double sy = dy / steps;
        for (int i = 0; i < steps; i++) {
            double nextX = playerX + sx;
            double nextY = playerY + sy;
            if (map.canStandAt(nextX, nextY, PLAYER_WIDTH, PLAYER_HEIGHT)) {
                playerX = nextX;
                playerY = nextY;
            } else {
                Rectangle nextBounds = new Rectangle((int) Math.round(nextX), (int) Math.round(nextY),
                    PLAYER_WIDTH, PLAYER_HEIGHT);
                InteractiveDoor door = map.tryPushDoor(nextBounds, sprinting);
                if (door != null) {
                    if (sprinting) {
                        makeNoise(190, 0.95);
                        SoundEffects.play(SoundEffects.Cue.DOOR_SLAM);
                        showMessage("DOOR KICKED OPEN! Guards heard the loud slam!", 2.2);
                    } else {
                        SoundEffects.play(SoundEffects.Cue.DOOR_OPEN);
                        showMessage("Door pushed open.", 1.5);
                    }
                    playerX = nextX;
                    playerY = nextY;
                } else {
                    MovableObject object = map.getMovableObjectIntersecting(nextBounds);
                    if (object != null && map.tryPushObject(nextBounds, sx, sy, sprinting)
                        && map.canStandAt(nextX, nextY, PLAYER_WIDTH, PLAYER_HEIGHT)) {
                        playerX = nextX;
                        playerY = nextY;
                        if (objectNoiseCooldown <= 0 && object.getNoiseRadius() > 0) {
                            Rectangle bounds = object.getBounds();
                            makeNoiseAt(bounds.getCenterX(), bounds.getCenterY(),
                                object.getNoiseRadius(), 0.75, object.getName());
                            objectNoiseCooldown = 0.7;
                        }
                    } else {
                        LaserBarrier barrier = map.getActiveLaserContact(nextBounds);
                        if (barrier != null) triggerLaserAlarm(barrier);
                    }
                }
            }
        }
    }

    private void makeNoise(double radius, double strength) {
        makeNoiseAt(getPlayerCenterX(), getPlayerCenterY(), radius, strength, sprinting ? "sprint" : "noise");
    }

    private void makeNoiseAt(double x, double y, double radius, double strength, String source) {
        noiseSystem.emit(x, y, radius, strength, source);
    }

    private void triggerLaserAlarm(LaserBarrier barrier) {
        if (laserAlarmCooldown > 0) return;
        Rectangle bounds = barrier.getBounds();
        makeNoiseAt(bounds.getCenterX(), bounds.getCenterY(), 390, 1.2, "laser alarm");
        SoundEffects.play(SoundEffects.Cue.ALERT);
        suspicion = Math.min(100, suspicion + 18);
        detectionIncidents++;
        laserAlarmCooldown = 1.25;
        showMessage("LASER ALARM! Wait for the barrier to power down.", 2.8);
    }

    private void throwDistraction() {
        if (distractionCooldown > 0) {
            showMessage("No distraction ready for " + (int) Math.ceil(distractionCooldown) + "s.", 1.5);
            return;
        }
        Point2D.Double target = map.getThrowTarget(
            getPlayerCenterX(), getPlayerCenterY(), facingX, facingY, throwRange);
        distractionX = target.x;
        distractionY = target.y;
        makeNoiseAt(distractionX, distractionY, 360, 1.1, "thrown distraction");
        SoundEffects.play(SoundEffects.Cue.DISTRACT);
        distractionEffectTimer = 1.2;
        distractionCooldown = 5.0;
        showMessage("Distraction thrown. Guards will investigate the sound.", 2.2);
    }

    private MuseumMap.Painting findNearbyPainting() {
        MuseumMap.Painting nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (MuseumMap.Painting painting : map.getPaintings()) {
            Rectangle bounds = painting.getBounds();
            double x = Math.max(bounds.x, Math.min(playerX + PLAYER_WIDTH / 2.0, bounds.getMaxX()));
            double y = Math.max(bounds.y, Math.min(playerY + PLAYER_HEIGHT / 2.0, bounds.getMaxY()));
            double distance = Point.distance(playerX + PLAYER_WIDTH / 2.0, playerY + PLAYER_HEIGHT / 2.0, x, y);
            if (distance < 42 && distance < nearestDistance) {
                nearest = painting;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private MuseumMap.HideSpot findNearbyHideSpot() {
        for (MuseumMap.HideSpot spot : map.getHideSpots()) {
            Rectangle bounds = spot.getBounds();
            if (bounds.intersects(new Rectangle((int) playerX - 10, (int) playerY - 10,
                PLAYER_WIDTH + 20, PLAYER_HEIGHT + 20))) return spot;
        }
        return null;
    }

    private boolean forgeryRequested;
    private MuseumMap.Painting pendingForgeryPainting;

    public MuseumMap.Painting pollForgeryRequest() {
        if (!forgeryRequested) return null;
        forgeryRequested = false;
        MuseumMap.Painting target = pendingForgeryPainting;
        pendingForgeryPainting = null;
        return target;
    }

    // OOP CONCEPT: POLYMORPHISM (METHOD OVERLOADING)
    // This overload supplies a breakdown-free call to the detailed forgery method.
    public void applyCompletedForgery(MuseumMap.Painting painting, java.awt.image.BufferedImage fake, int quality) {
        applyCompletedForgery(painting, fake, quality, null);
    }

    public void applyCompletedForgery(MuseumMap.Painting painting, java.awt.image.BufferedImage fake, int quality, ForgeryEvaluator.EvaluationBreakdown breakdown) {
        if (painting == null) return;
        painting.setFake(fake, quality, breakdown);
        painting.discoveryTime = Math.max(16.0, 36.0 - quality * 0.16);
        makeNoise(180, 0.75);
        SoundEffects.play(SoundEffects.Cue.SWAP);
        if (quality >= 80) {
            showMessage("Masterpiece replica placed (" + quality + "% match)! Guards will be fooled.", 3.2);
        } else if (quality >= 60) {
            showMessage("Passable fake placed (" + quality + "% match). Watch out for alert guards.", 3.2);
        } else {
            showMessage("Crude fake placed (" + quality + "% match)! If a guard inspects this, you will be caught!", 3.5);
        }
        activePainting = null;
    }

    private void updateFakeDiscoveries(double dt) {
        for (MuseumMap.Painting painting : map.getPaintings()) {
            if (!painting.isStolen() || painting.isDiscovered()) continue;
            for (Guard guard : guards) {
                if (guard.isInspectingArt() && guard.getInspectingPainting() == painting) {
                    if (guard.getInspectProgress() >= 1.0) {
                        painting.guardInspected = true;
                        int passThreshold = (guard.getGuardType() == Guard.GuardType.CURATOR) ? 85 : 80;
                        if (painting.getQuality() >= passThreshold) {
                            painting.guardAdmired = true;
                            String praise = (guard.getGuardType() == Guard.GuardType.CURATOR)
                                ? "★ Exceptional provenance and glaze!" : "★ Magnificent! A true masterwork!";
                            guard.setSpeechBubble(praise, new java.awt.Color(70, 240, 130), 3.5);
                            guard.finishArtInspection(true);
                            suspicion = Math.max(0, suspicion - 10);
                            SoundEffects.play(SoundEffects.Cue.CLICK);
                            showMessage(guard.getName() + " inspected '" + painting.getName() + "': Fooled by master forgery! Suspicion dropped.", 3.5);
                        } else if (painting.getQuality() >= 60) {
                            painting.guardSuspected = true;
                            guard.setSpeechBubble("❓ Hmm... something looks odd here...", new java.awt.Color(255, 215, 80), 3.5);
                            guard.finishArtInspection(false);
                            guard.setSearchTarget(guard.getX(), guard.getY());
                            suspicion = Math.min(100, suspicion + 14);
                            SoundEffects.play(SoundEffects.Cue.ALERT);
                            showMessage("Guard inspected '" + painting.getName() + "': Suspicious brushwork! Guard investigating area.", 3.5);
                        } else {
                            painting.guardAlarmed = true;
                            painting.discovered = true;
                            guard.setSpeechBubble("🚨 COUNTERFEIT! THIS IS A FAKE!!", new java.awt.Color(255, 80, 80), 4.0);
                            guard.finishArtInspection(false);
                            suspicion = Math.min(100, suspicion + 45);
                            alertNearestGuardToFake(painting);
                            guard.setSearchTarget(playerX, playerY);
                            makeNoiseAt(painting.getX(), painting.getY(), 420, 1.0, "fake alarm");
                            SoundEffects.play(SoundEffects.Cue.ALERT);
                            showMessage("ALARM! Guard discovered counterfeit '" + painting.getName() + "' (" + painting.getQuality() + "%)! RUN!", 4.0);
                        }
                    }
                    break;
                }

                if (!painting.guardInspected && (guard.getState() == Guard.State.PATROL || guard.getState() == Guard.State.RETURN)) {
                    double distance = Point.distance(guard.centerX(), guard.centerY(),
                        painting.getX() + MuseumMap.Painting.WIDTH / 2.0,
                        painting.getY() + MuseumMap.Painting.HEIGHT / 2.0);
                    if (distance < 82 && map.hasLineOfSight(guard.centerX(), guard.centerY(),
                        painting.getX() + MuseumMap.Painting.WIDTH / 2.0,
                        painting.getY() + MuseumMap.Painting.HEIGHT / 2.0)) {
                        guard.startInspectingArt(painting);
                        SoundEffects.play(SoundEffects.Cue.CLICK);
                        showMessage("Guard stopped to examine '" + painting.getName() + "'...", 2.0);
                        break;
                    }
                }
            }
            if (painting.getQuality() < 60 && !painting.isDiscovered()) {
                painting.discoveryTime -= dt;
                if (painting.discoveryTime <= 0) {
                    painting.discovered = true;
                    painting.guardAlarmed = true;
                    suspicion = Math.min(100, suspicion + 25);
                    alertNearestGuardToFake(painting);
                    SoundEffects.play(SoundEffects.Cue.ALERT);
                    showMessage("Museum staff identified the poor fake '" + painting.getName() + "'!", 3.2);
                }
            }
        }
    }

    private void alertNearestGuardToFake(MuseumMap.Painting painting) {
        double targetX = painting.getX() + MuseumMap.Painting.WIDTH / 2.0 - Guard.WIDTH / 2.0;
        double targetY = painting.getY() + MuseumMap.Painting.HEIGHT + 12.0;
        Guard nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (Guard guard : guards) {
            if (guard.getState() == Guard.State.CHASE) continue;
            double dist = Point.distance(guard.centerX(), guard.centerY(), targetX, targetY);
            if (dist < bestDist) {
                bestDist = dist;
                nearest = guard;
            }
        }
        if (nearest != null) nearest.setSearchTarget(targetX, targetY);
    }

    private void showMessage(String text, double seconds) {
        message = text;
        messageTimer = seconds;
    }

    public boolean isNear(MuseumMap.HideSpot spot) { return nearbyHideSpot == spot; }
    public void setInteractPressed(boolean pressed) { interactPressed = pressed; }
    public void setStealPressed(boolean pressed) { stealPressed = pressed; }
    public void setDistractPressed(boolean pressed) { distractPressed = pressed; }
    public MuseumMap getMap() { return map; }
    public List<Guard> getGuards() { return guards; }
    public List<SecurityCamera> getCameras() { return cameras; }
    public boolean isCctvAlarmActive() { return cctvAlarmActive; }
    public double getCctvSpottedX() { return cctvSpottedX; }
    public double getCctvSpottedY() { return cctvSpottedY; }
    public String getCctvAlarmCameraName() { return cctvAlarmCameraName; }
    public double getPlayerX() { return playerX; }
    public double getPlayerY() { return playerY; }
    public double getPlayerCenterX() { return playerX + PLAYER_WIDTH / 2.0; }
    public double getPlayerCenterY() { return playerY + PLAYER_HEIGHT / 2.0; }
    public double getPlayerBottomY() { return playerY + PLAYER_HEIGHT; }
    public double getPlayerFacingX() { return facingX; }
    public double getPlayerFacingY() { return facingY; }
    public boolean isMoving() { return moving; }
    public boolean isSprinting() { return sprinting; }
    public boolean isSneaking() { return sneaking; }
    public double getStamina() { return stamina; }
    public double getMaxStamina() { return MAX_STAMINA; }
    public boolean isExhausted() { return exhausted; }
    public InteractiveDoor getNearbyDoor() { return nearbyDoor; }
    public boolean isHidden() { return hidingIn != null; }
    public boolean hasDistractionEffect() { return distractionEffectTimer > 0; }
    public double getDistractionX() { return distractionX; }
    public double getDistractionY() { return distractionY; }
    public double getDistractionEffectProgress() { return distractionEffectTimer / 1.2; }
    public double getDistractionCooldown() { return distractionCooldown; }
    public NoiseSystem getNoiseSystem() { return noiseSystem; }
    public int getSuspicion() { return (int) Math.round(suspicion); }
    public int getTimeLeft() { return timeLeft; }
    public void applyUpgrades(boolean fastCopy, boolean longThrow, boolean longSwitch) {
        copySpeedMultiplier = fastCopy ? 1.25 : 1.0;
        throwRange = longThrow ? 250.0 : 190.0;
        switchDisableSeconds = longSwitch ? 16.0 : 12.0;
    }

    public void applyEquipmentLoadout(java.util.Set<String> equipped) {
        if (equipped == null) return;
        hasSmokeBomb = equipped.contains(LevelManager.EQUIP_SMOKE_BOMB);
        smokeBombsRemaining = hasSmokeBomb ? 2 : 0;
        hasDistractionDevice = equipped.contains(LevelManager.EQUIP_DISTRACTION_DEVICE)
            || equipped.contains(LevelManager.UPGRADE_LONG_THROW);
        hasLockpickKit = equipped.contains(LevelManager.EQUIP_LOCKPICK_KIT)
            || equipped.contains(LevelManager.UPGRADE_LONG_SWITCH);
        hasSilentShoes = equipped.contains(LevelManager.EQUIP_SILENT_SHOES);
        hasQuickDrawBrush = equipped.contains(LevelManager.EQUIP_QUICK_DRAW_BRUSH)
            || equipped.contains(LevelManager.UPGRADE_FAST_COPY);

        throwRange = hasDistractionDevice ? 275.0 : 190.0;
        switchDisableSeconds = hasLockpickKit ? 18.0 : 12.0;
    }

    public boolean deploySmokeBomb() {
        if (!hasSmokeBomb || smokeBombsRemaining <= 0 || smokeActiveTimer > 0) {
            if (hasSmokeBomb && smokeBombsRemaining <= 0) {
                showMessage("No smoke bombs remaining in loadout.", 1.5);
            }
            return false;
        }
        smokeBombsRemaining--;
        smokeActiveTimer = 6.5;
        smokeX = getPlayerCenterX();
        smokeY = getPlayerCenterY();
        SoundEffects.play(SoundEffects.Cue.SMOKE);
        showMessage("SMOKE SCREEN DEPLOYED! Sightlines obscured.", 2.5);
        return true;
    }

    public boolean hasSmokeBomb() { return hasSmokeBomb; }
    public int getSmokeBombsRemaining() { return smokeBombsRemaining; }
    public boolean isSmokeActive() { return smokeActiveTimer > 0; }
    public double getSmokeActiveTimer() { return smokeActiveTimer; }
    public double getSmokeX() { return smokeX; }
    public double getSmokeY() { return smokeY; }
    public boolean isCoveredBySmoke() {
        return smokeActiveTimer > 0 && Point.distance(getPlayerCenterX(), getPlayerCenterY(), smokeX, smokeY) <= 80;
    }
    public boolean hasSilentShoes() { return hasSilentShoes; }
    public boolean hasLockpickKit() { return hasLockpickKit; }
    public boolean hasQuickDrawBrush() { return hasQuickDrawBrush; }
    public boolean hasDistractionDevice() { return hasDistractionDevice; }

    public int getCopyProgress() {
        return activePainting != null && !activePainting.isCopied() ? activePainting.getCopyProgress() : 0;
    }
    public MuseumMap.Painting getActivePainting() { return activePainting; }
    public MuseumMap.HideSpot getHidingIn() { return hidingIn; }

    public int getStolenCount() {
        int count = 0;
        for (MuseumMap.Painting painting : map.getPaintings()) if (painting.isStolen()) count++;
        return count;
    }

    private boolean isAtAnyExit() {
        for (Rectangle exit : map.getExits()) {
            if (playerBounds().intersects(exit)) return true;
        }
        return false;
    }

    public int getLevelIndex() { return map.getLevel().getId(); }
    public int getDetectionIncidents() { return detectionIncidents; }
    public int getElapsedSeconds() { return (int) elapsed; }
    public MuseumLevel getLevel() { return map.getLevel(); }
    public int getTargetCount() { return map.getPaintingCount(); }
    public MuseumLoot getNearbyLoot() {
        Rectangle pb = playerBounds();
        for (MuseumLoot item : map.getLoot()) {
            if (!item.isCollected() && item.getInteractionBounds().intersects(pb)) {
                return item;
            }
        }
        return null;
    }

    public boolean isNearLoot(MuseumLoot item) {
        return item != null && !item.isCollected() && item.getInteractionBounds().intersects(playerBounds());
    }

    public int getStolenLootCount() { return stolenLootCount; }
    public int getTotalLootCount() { return map.getLoot().size(); }
    public int getBonusLootMoney() { return bonusLootMoney; }

    public int getScorePreview() {
        return timeLeft * 15 + getStolenCount() * 400 + bonusLootMoney * 2 + Math.max(0, 100 - getSuspicion()) * 5
            + (detectionIncidents == 0 ? 500 : 0);
    }

    public boolean isWon() { return won; }
    public boolean isGameOver() { return gameOver; }
    public String getEndReason() { return endReason; }

    public String getAlertStatus() {
        String result = "CALM";
        for (SecurityCamera camera : cameras) {
            if (camera.isDetecting()) return "CAMERA ALERT";
            if (camera.isTracking()) result = "CAMERA TRACKING";
        }
        for (Guard guard : guards) {
            if (guard.getState() == Guard.State.CHASE) return "CHASE";
            if (guard.getState() == Guard.State.ALERT || guard.getState() == Guard.State.INSPECT
                || guard.getState() == Guard.State.SEARCH) result = "INVESTIGATING";
        }
        return result;
    }

    public String getPrompt() {
        if (!message.isEmpty()) return message;
        if (hidingIn != null) return "E  EXIT " + hidingIn.getName().toUpperCase() + "  (OR MOVE TO STEP OUT)";
        if (nearbyHideSpot != null) return "E  HIDE IN " + nearbyHideSpot.getName().toUpperCase();
        if (nearbyDoor != null) {
            return "E  " + (nearbyDoor.isOpen() ? "CLOSE " : "OPEN ") + nearbyDoor.getName().toUpperCase()
                + (nearbyDoor.isOpen() ? "" : " (OR PUSH THROUGH)");
        }
        MuseumLoot nearLoot = getNearbyLoot();
        if (nearLoot != null) return "E  STEAL " + nearLoot.getName().toUpperCase() + "  (+$" + nearLoot.getValue() + ")";
        if (nearbySecretPassage != null) {
            if (nearbySecretPassage.isDiscovered()) return "HIDDEN ROUTE: " + nearbySecretPassage.getName().toUpperCase()
                + "  -  WALK INTO THE BOOKCASE";
            return "E  SEARCH THE SUSPICIOUS BOOKCASE";
        }
        if (activePainting != null) {
            if (activePainting.isStolen()) {
                String repTag = activePainting.isGuardAdmired() ? "FLAWLESS"
                    : activePainting.isGuardAlarmed() ? "COMPROMISED"
                    : (activePainting.getQuality() >= 80 ? "MASTERPIECE" : activePainting.getQuality() >= 60 ? "PASSABLE" : "POOR");
                return "E  INSPECT REPLICA  -  " + activePainting.getQuality() + "% (" + repTag + ")";
            }
            return "E  FORGE & SWAP " + activePainting.getName().toUpperCase();
        }
        if (isAtAnyExit() && getStolenCount() < map.getPaintingCount()) {
            return "EXIT LOCKED  -  SWAP ALL " + map.getPaintingCount() + " PAINTINGS FIRST";
        }
        if (map.isNearSwitch(getPlayerCenterX(), getPlayerCenterY())) {
            return map.areSecuritySystemsDisabled()
                ? "SECURITY DISABLED  -  " + (int) Math.ceil(map.getSecurityDisabledSeconds()) + "s"
                : "E  DISABLE LASERS AND CAMERAS FOR 12 SECONDS";
        }
        LaserBarrier nearbyLaser = map.getNearbyLaser(getPlayerCenterX(), getPlayerCenterY());
        if (nearbyLaser != null) {
            if (nearbyLaser.getState() == LaserBarrier.State.WARNING) {
                return nearbyLaser.getName().toUpperCase() + "  -  WARNING";
            }
            if (nearbyLaser.getState() == LaserBarrier.State.ACTIVE) {
                return nearbyLaser.getName().toUpperCase() + "  -  ACTIVE";
            }
            if (nearbyLaser.getState() == LaserBarrier.State.DISABLED) {
                return nearbyLaser.getName().toUpperCase() + "  -  DISABLED";
            }
            return nearbyLaser.getName().toUpperCase() + "  -  INACTIVE";
        }
        if (nearbyMovableObject != null) {
            if (!nearbyMovableObject.isMovable()) {
                return nearbyMovableObject.getName().toUpperCase() + "  -  TOO HEAVY TO MOVE";
            }
            if (nearbyMovableObject.requiresSprint()) {
                return "SPRINT INTO " + nearbyMovableObject.getName().toUpperCase() + " TO PUSH";
            }
            return "WALK INTO " + nearbyMovableObject.getName().toUpperCase() + " TO PUSH";
        }
        if (distractionCooldown > 0) {
            return "Q  DISTRACTION RECHARGING  -  " + (int) Math.ceil(distractionCooldown) + "s";
        }
        return "Q  THROW DISTRACTION";
    }

    private Rectangle playerBounds() {
        return new Rectangle((int) Math.round(playerX), (int) Math.round(playerY), PLAYER_WIDTH, PLAYER_HEIGHT);
    }

    public boolean isSecurityGridDisabled() {
        return map != null && map.areSecuritySystemsDisabled();
    }

    public double getSecurityDisabledRemainingTime() {
        return map != null ? map.getSecurityDisabledSeconds() : 0.0;
    }

    public double getFusePanelRemainingCooldown() {
        return fusePanelCooldown;
    }

    public Rectangle getFusePanelBounds() {
        return fusePanelBounds;
    }

    public void setPlayerPositionForTest(double x, double y) {
        this.playerX = x;
        this.playerY = y;
    }

    public boolean interactFusePanel() {
        double dist = Point.distance(getPlayerCenterX(), getPlayerCenterY(),
            fusePanelBounds.getCenterX(), fusePanelBounds.getCenterY());
        if (dist <= 48.0 && fusePanelCooldown <= 0) {
            if (map != null) {
                map.disableSecurity(25.0);
            }
            fusePanelCooldown = 35.0;
            makeNoise(95, 0.4);
            SoundEffects.play(SoundEffects.Cue.SWITCH);
            showMessage("⚡ SECURITY GRID BYPASSED! Cameras & Lasers offline for 25s!", 3.0);
            return true;
        }
        return false;
    }

    public boolean isPlayerHiding() {
        return isHidden();
    }

    public boolean isPlayerDucking() {
        return isDuckingUnderTable;
    }

    public boolean isNearTable() {
        if (map == null) return false;
        for (Rectangle table : map.getTables()) {
            if (Point.distance(getPlayerCenterX(), getPlayerCenterY(), table.getCenterX(), table.getCenterY()) <= 65.0) {
                return true;
            }
        }
        return false;
    }

    public boolean isGuardWithinTableDiscoveryRadius() {
        for (Guard guard : guards) {
            double d = Point.distance(guard.centerX(), guard.centerY(), getPlayerCenterX(), getPlayerCenterY());
            if (d <= 60.0) return true;
        }
        return false;
    }

    public boolean toggleHiding() {
        if (hidingIn != null) {
            hidingIn = null;
            return false;
        }
        MuseumMap.HideSpot nearby = findNearbyHideSpot();
        if (nearby != null) {
            hidingIn = nearby;
            return true;
        }
        return false;
    }

    public boolean toggleDuckUnderTable() {
        if (isDuckingUnderTable) {
            isDuckingUnderTable = false;
            return false;
        }
        if (map != null) {
            for (Rectangle table : map.getTables()) {
                double dist = Point.distance(getPlayerCenterX(), getPlayerCenterY(),
                    table.getCenterX(), table.getCenterY());
                if (dist <= 65.0) {
                    isDuckingUnderTable = true;
                    SoundEffects.play(SoundEffects.Cue.CLICK);
                    showMessage("Ducked under table. Guards walking past won't spot you.", 2.2);
                    return true;
                }
            }
        }
        return false;
    }

    public static final class Input {
        public final boolean up, down, left, right, sprint, sneak, interact, steal;
        public final boolean interactPressed, stealPressed, distractPressed, smokePressed;
        public Input(boolean up, boolean down, boolean left, boolean right, boolean sprint, boolean interact, boolean steal) {
            this(up, down, left, right, sprint, interact, steal, false, false, false, false);
        }
        public Input(boolean up, boolean down, boolean left, boolean right, boolean sprint, boolean interact, boolean steal,
                     boolean interactPressed, boolean stealPressed) {
            this(up, down, left, right, sprint, interact, steal, interactPressed, stealPressed, false, false);
        }
        public Input(boolean up, boolean down, boolean left, boolean right, boolean sprint, boolean interact, boolean steal,
                     boolean interactPressed, boolean stealPressed, boolean distractPressed) {
            this(up, down, left, right, sprint, false, interact, steal,
                interactPressed, stealPressed, distractPressed, false);
        }
        public Input(boolean up, boolean down, boolean left, boolean right, boolean sprint, boolean sneak,
                     boolean interact, boolean steal, boolean interactPressed, boolean stealPressed,
                     boolean distractPressed) {
            this(up, down, left, right, sprint, sneak, interact, steal, interactPressed, stealPressed, distractPressed, false);
        }
        public Input(boolean up, boolean down, boolean left, boolean right, boolean sprint, boolean sneak,
                     boolean interact, boolean steal, boolean interactPressed, boolean stealPressed,
                     boolean distractPressed, boolean smokePressed) {
            this.up = up;
            this.down = down;
            this.left = left;
            this.right = right;
            this.sprint = sprint;
            this.sneak = sneak;
            this.interact = interact;
            this.steal = steal;
            this.interactPressed = interactPressed;
            this.stealPressed = stealPressed;
            this.distractPressed = distractPressed;
            this.smokePressed = smokePressed;
        }
    }
}
