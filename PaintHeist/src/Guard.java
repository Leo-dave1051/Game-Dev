import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public final class Guard {
    // OOP CONCEPT: ENCAPSULATION
    // Guard position, route, suspicion, and state are private fields with controlled getters.
    // === Guard States and Types ===
    public enum State { PATROL, SUSPICIOUS, INVESTIGATING, INSPECT, ALERT, CHASE, SEARCH, RETURN, INSPECTING_ART }

    public enum DetectionStage {
        UNAWARE,        // 0% - 24%: Calm routine patrol
        SUSPICIOUS,     // 25% - 64%: Pauses, turns toward disturbance, yellow "?"
        INVESTIGATING,  // 65% - 94%: Walks to investigate suspicious spot, orange "?"
        ALERT,          // 95% - 99%: Intently identifying intruder, bright red "!"
        CHASE           // 100%: Confirmed intruder! Full sprint chase
    }

    public enum GuardType {
        REGULAR,
        ELITE,
        SUPERVISOR,
        CURATOR
    }

    public static final int WIDTH = 24;
    public static final int HEIGHT = 24;
    // === Guard Instance Variables ===
    // DSA CONCEPT: ARRAYLIST
    // The patrol route and planned path store ordered Point values for guard movement.
    private final List<Point> patrolRoute;
    private final int patrolSpeed;
    private final String name;
    private final GuardType guardType;
    private double x;
    private double y;
    private double facingX = 1;
    private double facingY;
    private int patrolIndex;
    private State state = State.PATROL;
    private DetectionStage detectionStage = DetectionStage.UNAWARE;
    private double suspicion; // 0.0 to 100.0
    private double stateTimer;
    private double lostSightTimer;
    private double replanTimer;
    private double searchTimer;
    private double searchOffset;
    private double goalX;
    private double goalY;
    private double searchAnchorX;
    private double searchAnchorY;
    private double pathEndX;
    private double pathEndY;
    private boolean pathCalculated;
    private boolean pathReachable;
    private boolean moving;
    private List<Point> path = new ArrayList<>();
    private boolean playerVisible;

    private MuseumMap.Painting inspectingPainting;
    private double artInspectTimer;
    private String speechBubbleText;
    private Color speechBubbleColor = Color.WHITE;
    private double speechBubbleTimer;
    private double lastSeenPlayerX;
    private double lastSeenPlayerY;
    private MuseumMap.HideSpot targetedHideSpot;
    private double checkHideSpotTimer;
    private double inspectLookAroundTimer;
    private double inspectBaseAngle;
    private double waypointWaitTimer;
    private double sentrySweepTimer;
    private double sentryTurnTimer;
    private double baseFacingAngle;
    private boolean isStationarySentry;
    private int sentryTurnPhase;
    private double patrolStuckTimer;

    // === Constructors and Camera Alerts ===
    public Guard(String name, double x, double y, int speed, Point... route) {
        this(name, GuardType.REGULAR, x, y, speed, route);
    }

    // === Guard AI Update ===
    public Guard(String name, GuardType guardType, double x, double y, int speed, Point... route) {
        this.name = name;
        this.guardType = guardType != null ? guardType : GuardType.REGULAR;
        this.x = x;
        this.y = y;
        this.patrolSpeed = speed;
        this.patrolRoute = new ArrayList<>();
        for (Point point : route) patrolRoute.add(new Point(point));
        this.isStationarySentry = patrolRoute.size() <= 1;
        if (!patrolRoute.isEmpty()) {
            goalX = patrolRoute.get(0).x;
            goalY = patrolRoute.get(0).y;
            double dx = goalX - x;
            double dy = goalY - y;
            if (Math.hypot(dx, dy) > 0.1) {
                baseFacingAngle = Math.atan2(dy, dx);
                facingX = Math.cos(baseFacingAngle);
                facingY = Math.sin(baseFacingAngle);
            }
        }
    }

    public void setFacingDirection(double angleRadians) {
        this.baseFacingAngle = angleRadians;
        this.facingX = Math.cos(angleRadians);
        this.facingY = Math.sin(angleRadians);
    }

    public void alertFromCamera(double intruderX, double intruderY, String cameraName) {
        lastSeenPlayerX = intruderX;
        lastSeenPlayerY = intruderY;
        lostSightTimer = 0;
        goalX = intruderX;
        goalY = intruderY;
        suspicion = 100.0;
        detectionStage = DetectionStage.CHASE;
        state = State.CHASE;
        stateTimer = 0;
        searchTimer = 0;
        path.clear();
        String msg = (cameraName != null && !cameraName.isEmpty())
            ? "CCTV ALERT: INTRUDER SPOTTED!"
            : "CCTV ALARM! INTERCEPTING!";
        setSpeechBubble(msg, new Color(255, 50, 50), 2.5);
    }

    // OOP CONCEPT: POLYMORPHISM (METHOD OVERLOADING)
    // Several update overloads provide common and detailed guard update calls.
    public void update(double dt, MuseumMap map, double playerX, double playerY, boolean hidden,
                       boolean sprinting, boolean sneaking, boolean hasNoise, double noiseX, double noiseY,
                       double noiseRadius) {
        update(dt, map, playerX, playerY, hidden, sprinting, sneaking, hasNoise, noiseX, noiseY, noiseRadius, false, 0, 0);
    }

    public void update(double dt, MuseumMap map, double playerX, double playerY, boolean hidden,
                       boolean sprinting, boolean sneaking, boolean hasNoise, double noiseX, double noiseY,
                       double noiseRadius, boolean cctvAlert, double cctvX, double cctvY) {
        double previousX = x;
        double previousY = y;
        double playerCenterX = playerX + 10;
        double playerCenterY = playerY + 12;
        double dx = playerCenterX - centerX();
        double dy = playerCenterY - centerY();
        double distance = Math.hypot(dx, dy);

        double angleToPlayer = Math.atan2(dy, dx);
        double facingAngle = getFacingAngle();
        double angleDiffDeg = Math.abs(Math.toDegrees(normalizeAngle(angleToPlayer - facingAngle)));
        double visionMaxDist = getVisionRadius();

        boolean inCone = distance <= visionMaxDist && angleDiffDeg <= getVisionHalfAngleDegrees();
        boolean nearTouch = distance <= 22; // Thief touching guard from behind
        boolean hasLoS = map.hasLineOfSight(centerX(), centerY(), playerCenterX, playerCenterY);

        playerVisible = !hidden && (inCone || nearTouch) && hasLoS;

        if (speechBubbleTimer > 0) {
            speechBubbleTimer = Math.max(0, speechBubbleTimer - dt);
        }

        // --- Suspicion & Detection Stage Evaluation ---
        DetectionStage prevStage = detectionStage;

        if (playerVisible) {
            if (state == State.INSPECTING_ART) {
                inspectingPainting = null;
            }
            lastSeenPlayerX = playerX;
            lastSeenPlayerY = playerY;
            lostSightTimer = 0;

            // Direct core sightline vs peripheral
            boolean inDirectCore = (angleDiffDeg <= 18.0) || (distance <= 48.0);
            double detectionRate;
            if (inDirectCore) {
                detectionRate = sprinting ? 240.0 : 160.0;
            } else {
                if (sneaking) {
                    detectionRate = 26.0; // Sneaking gives ~3.5s in peripheral vision!
                } else if (sprinting) {
                    detectionRate = 120.0;
                } else {
                    detectionRate = 56.0;
                }
            }

            double camouflage = map != null ? map.getFoliageCamouflageFactor(playerCenterX, playerCenterY) : 1.0;
            detectionRate *= camouflage;

            // If already chasing, stay at 100%
            if (state == State.CHASE) {
                suspicion = 100.0;
                goalX = playerX;
                goalY = playerY;
            } else {
                suspicion = Math.min(100.0, suspicion + dt * detectionRate);
            }

            // Turn towards player
            if (distance > 0.001) {
                facingX = dx / distance;
                facingY = dy / distance;
            }

            if (suspicion >= 95.0) {
                suspicion = 100.0;
                detectionStage = DetectionStage.CHASE;
                goalX = playerX;
                goalY = playerY;
                if (state != State.CHASE) {
                    state = State.CHASE;
                    stateTimer = 0;
                    searchTimer = 0;
                    setSpeechBubble("HALT! INTRUDER!", new Color(255, 60, 60), 2.2);
                }
            } else if (suspicion >= 65.0) {
                detectionStage = DetectionStage.INVESTIGATING;
                goalX = playerX;
                goalY = playerY;
                if (state == State.PATROL || state == State.SUSPICIOUS) {
                    state = State.INVESTIGATING;
                    stateTimer = 0;
                    inspectLookAroundTimer = 0;
                    inspectBaseAngle = angleToPlayer;
                    setSpeechBubble("Who's there?!", new Color(255, 160, 40), 1.5);
                }
            } else if (suspicion >= 25.0) {
                detectionStage = DetectionStage.SUSPICIOUS;
                if (state == State.PATROL) {
                    state = State.SUSPICIOUS;
                    stateTimer = 0;
                }
                if (speechBubbleTimer <= 0) {
                    setSpeechBubble("...?", new Color(255, 215, 80), 0.8);
                }
            } else {
                detectionStage = DetectionStage.UNAWARE;
            }
        } else {
            // Player is not directly visible to this guard's eyes
            if (cctvAlert) {
                // CCTV camera is actively tracking the intruder and broadcasting live coordinates!
                lastSeenPlayerX = cctvX;
                lastSeenPlayerY = cctvY;
                lostSightTimer = 0;
                goalX = cctvX;
                goalY = cctvY;
                suspicion = 100.0;
                detectionStage = DetectionStage.CHASE;
                if (state != State.CHASE) {
                    state = State.CHASE;
                    stateTimer = 0;
                    searchTimer = 0;
                    setSpeechBubble("CCTV ALERT! HEADING TO INTRUDER!", new Color(255, 50, 50), 2.5);
                }
            } else if (state == State.CHASE) {
                lostSightTimer += dt;
                goalX = lastSeenPlayerX;
                goalY = lastSeenPlayerY;
                if (lostSightTimer >= 2.5 || hasReachedGoal(lastSeenPlayerX, lastSeenPlayerY)) {
                    state = State.SEARCH;
                    searchAnchorX = lastSeenPlayerX;
                    searchAnchorY = lastSeenPlayerY;
                    searchTimer = 0;
                    searchOffset = 0;
                    stateTimer = 0;
                    setSpeechBubble("Lost sight! Check corners!", new Color(245, 175, 50), 2.0);
                }
                suspicion = Math.max(0.0, suspicion - dt * 14.0);
            } else if (state == State.INSPECT) {
                stateTimer += dt;
                if (hasReachedGoal(goalX, goalY) || stateTimer >= 4.0) {
                    inspectLookAroundTimer += dt;
                    double sweep = Math.sin(inspectLookAroundTimer * 4.0) * 0.7;
                    facingX = Math.cos(inspectBaseAngle + sweep);
                    facingY = Math.sin(inspectBaseAngle + sweep);
                    if (inspectLookAroundTimer >= 1.6) {
                        state = State.RETURN;
                        stateTimer = 0;
                        inspectLookAroundTimer = 0;
                        setSpeechBubble("Nothing here... false alarm.", new Color(180, 210, 180), 2.0);
                    }
                }
                suspicion = Math.max(0.0, suspicion - dt * 8.0);
            } else if (state == State.SEARCH) {
                double decayRate = 10.0;
                suspicion = Math.max(0.0, suspicion - dt * decayRate);
            } else {
                double decayRate = 22.0;
                suspicion = Math.max(0.0, suspicion - dt * decayRate);
            }

            if (suspicion >= 95.0) detectionStage = DetectionStage.CHASE;
            else if (suspicion >= 60.0) detectionStage = DetectionStage.INVESTIGATING;
            else if (suspicion >= 22.0) detectionStage = DetectionStage.SUSPICIOUS;
            else detectionStage = DetectionStage.UNAWARE;
        }

        // --- Noise reaction ---
        if (!playerVisible && hasNoise && state != State.CHASE && state != State.SEARCH
            && state != State.INSPECTING_ART) {
            double noiseDist = Point.distance(centerX(), centerY(), noiseX, noiseY);
            if (noiseDist <= noiseRadius) {
                goalX = noiseX - WIDTH / 2.0;
                goalY = noiseY - HEIGHT / 2.0;
                double proximityFactor = Math.max(0.0, 1.0 - (noiseDist / Math.max(1.0, noiseRadius)));
                double riseRate = 22.0 + 32.0 * proximityFactor;
                if (sprinting) riseRate *= 1.4;

                suspicion = Math.min(85.0, suspicion + riseRate);
                detectionStage = suspicion >= 60.0 ? DetectionStage.INVESTIGATING : DetectionStage.SUSPICIOUS;
                if (state != State.INSPECT) {
                    state = State.INSPECT;
                    stateTimer = 0;
                    inspectLookAroundTimer = 0;
                    inspectBaseAngle = Math.atan2(noiseY - centerY(), noiseX - centerX());
                    setSpeechBubble("What was that noise?!", new Color(255, 215, 80), 1.8);
                }
            }
        }

        // --- State Machine Updates ---
        switch (state) {
            case PATROL:
                if (detectionStage == DetectionStage.SUSPICIOUS && playerVisible) {
                    // Pause briefly to inspect the disturbance
                    moving = false;
                } else {
                    updatePatrol(dt, map);
                }
                break;
            case INSPECTING_ART:
                moving = false;
                artInspectTimer += dt;
                if (inspectingPainting != null) {
                    double targetCenterX = inspectingPainting.getX() + MuseumMap.Painting.WIDTH / 2.0;
                    double targetCenterY = inspectingPainting.getY() + MuseumMap.Painting.HEIGHT / 2.0;
                    double pdx = targetCenterX - centerX();
                    double pdy = targetCenterY - centerY();
                    double dist = Math.hypot(pdx, pdy);
                    if (dist > 0.001) {
                        facingX = pdx / dist;
                        facingY = pdy / dist;
                    }
                }
                break;
            case SUSPICIOUS:
                moving = false;
                stateTimer += dt;
                if (stateTimer >= 2.0 && !playerVisible) {
                    state = State.PATROL;
                    stateTimer = 0;
                }
                break;
            case ALERT:
                moving = false;
                stateTimer += dt;
                if (stateTimer >= 0.6) {
                    state = suspicion >= 95.0 ? State.CHASE : State.INVESTIGATING;
                    stateTimer = 0;
                }
                break;
            case INVESTIGATING:
            case INSPECT:
                moveTo(dt, map, goalX, goalY, patrolSpeed + 15);
                stateTimer += dt;
                if (stateTimer >= 5.0 || hasReachedGoal(goalX, goalY)) {
                    state = State.RETURN;
                    stateTimer = 0;
                }
                break;
            case CHASE:
                double chaseSpeed = Math.max(patrolSpeed * 1.3, guardType == GuardType.ELITE ? 120.0 : 95.0);
                moveTo(dt, map, goalX, goalY, chaseSpeed);
                break;
            case SEARCH:
                searchTimer += dt;
                if (searchTimer < 2.5) {
                    moveTo(dt, map, goalX, goalY, patrolSpeed + 10);
                } else if (searchTimer < 5.8) {
                    if (searchTimer - searchOffset > 1.0) {
                        searchOffset = searchTimer;
                        // Search for a nearby hiding spot or sweep sector
                        MuseumMap.HideSpot nearbySpot = null;
                        for (MuseumMap.HideSpot spot : map.getHideSpots()) {
                            double sDist = Point.distance(centerX(), centerY(),
                                spot.getBounds().getCenterX(), spot.getBounds().getCenterY());
                            if (sDist <= 85.0) {
                                nearbySpot = spot;
                                break;
                            }
                        }
                        if (nearbySpot != null && targetedHideSpot == null) {
                            targetedHideSpot = nearbySpot;
                            setGoal(nearbySpot.getBounds().getCenterX(), nearbySpot.getBounds().getCenterY());
                            setSpeechBubble("Checking locker...", new Color(255, 185, 70), 1.6);
                        } else {
                            double angle = searchTimer * 2.25;
                            setGoal(searchAnchorX + Math.cos(angle) * 55, searchAnchorY + Math.sin(angle) * 42);
                        }
                    }
                    moveTo(dt, map, goalX, goalY, patrolSpeed);
                } else {
                    state = State.RETURN;
                    stateTimer = 0;
                    targetedHideSpot = null;
                    setSpeechBubble("Area clear. Back to patrol.", new Color(180, 210, 180), 2.0);
                }
                break;
            case RETURN:
                if (patrolRoute.isEmpty()) {
                    state = State.PATROL;
                    stateTimer = 0;
                    break;
                }
                Point waypoint = patrolRoute.get(patrolIndex);
                moveTo(dt, map, waypoint.x, waypoint.y, patrolSpeed + 4);
                stateTimer += dt;
                if (hasReachedGoal(waypoint.x, waypoint.y) || stateTimer >= 5.0) {
                    state = State.PATROL;
                    stateTimer = 0;
                }
                break;
        }
        moving = Math.abs(x - previousX) > 0.01 || Math.abs(y - previousY) > 0.01;
    }

    public void update(double dt, MuseumMap map, double playerX, double playerY, boolean hidden,
                       boolean sprinting, boolean hasNoise, double noiseX, double noiseY,
                       double noiseRadius) {
        update(dt, map, playerX, playerY, hidden, sprinting, false, hasNoise, noiseX, noiseY, noiseRadius);
    }

    private boolean inVisionCone(double px, double py) {
        double dx = px - centerX();
        double dy = py - centerY();
        double magnitude = Math.hypot(dx, dy);
        if (magnitude < 0.001) return true;
        double dot = (dx * facingX + dy * facingY) / magnitude;
        return dot >= Math.cos(Math.toRadians(getVisionHalfAngleDegrees()));
    }

    private void updatePatrol(double dt, MuseumMap map) {
        if (isStationarySentry || patrolRoute.isEmpty()) {
            // Sentry scanning & looking AI: smoothly sweeps vision cone across sector
            moving = false;
            sentrySweepTimer += dt;
            sentryTurnTimer += dt;

            double sweep = Math.sin(sentrySweepTimer * 1.1) * Math.toRadians(55.0);
            double currentAngle = baseFacingAngle + sweep;
            facingX = Math.cos(currentAngle);
            facingY = Math.sin(currentAngle);

            if (sentryTurnTimer >= 9.0) {
                sentryTurnTimer = 0;
                sentryTurnPhase = (sentryTurnPhase + 1) % 4;
                if (Math.random() < 0.35 && speechBubbleTimer <= 0) {
                    String[] sentryLines = {"Sector secure.", "Scanning gallery.", "All clear on post.", "Watching corridor."};
                    setSpeechBubble(sentryLines[(int)(Math.random() * sentryLines.length)], new Color(175, 205, 185), 1.8);
                }
            }
            return;
        }

        // Guard is on a patrol route
        if (waypointWaitTimer > 0) {
            waypointWaitTimer -= dt;
            moving = false;
            // Snappy glance left and right while pausing briefly at waypoint
            double glance = Math.sin((0.7 - waypointWaitTimer) * 7.0) * 0.45;
            double curAngle = baseFacingAngle + glance;
            facingX = Math.cos(curAngle);
            facingY = Math.sin(curAngle);
            if (waypointWaitTimer <= 0) {
                patrolIndex = (patrolIndex + 1) % patrolRoute.size();
                Point nextWp = patrolRoute.get(patrolIndex);
                setGoal(nextWp.x, nextWp.y);
                double ndx = nextWp.x - x;
                double ndy = nextWp.y - y;
                if (Math.hypot(ndx, ndy) > 0.1) {
                    baseFacingAngle = Math.atan2(ndy, ndx);
                }
            }
            return;
        }

        Point waypoint = patrolRoute.get(patrolIndex);
        moveTo(dt, map, waypoint.x, waypoint.y, patrolSpeed);

        // Anti-stuck watchdog: if moving towards waypoint for > 4.5s without reaching, advance to next waypoint
        patrolStuckTimer += dt;
        if (patrolStuckTimer > 4.5) {
            patrolStuckTimer = 0;
            patrolIndex = (patrolIndex + 1) % patrolRoute.size();
            path.clear();
        }

        if (hasReachedGoal(waypoint.x, waypoint.y)) {
            // Snappy pause of 0.35s - 0.70s before resuming patrol
            waypointWaitTimer = 0.35 + Math.random() * 0.35;
            patrolStuckTimer = 0;
            baseFacingAngle = getFacingAngle();
        }
    }

    private void moveTo(double dt, MuseumMap map, double targetX, double targetY, double speed) {
        replanTimer -= dt;
        if (path.isEmpty() || replanTimer <= 0) {
            path = map.findPath(x, y, targetX, targetY, WIDTH, HEIGHT);
            replanTimer = 0.75;
            pathCalculated = true;
            pathReachable = !path.isEmpty();
            if (pathReachable) {
                Point endpoint = path.get(path.size() - 1);
                pathEndX = endpoint.x;
                pathEndY = endpoint.y;
            }
            if (!path.isEmpty() && Point.distance(x, y, path.get(0).x, path.get(0).y) < 8) path.remove(0);
        }
        while (!path.isEmpty() && Point.distance(x, y, path.get(0).x, path.get(0).y) < 5) path.remove(0);
        if (path.isEmpty()) return;
        Point point = path.get(0);
        double dx = point.x - x;
        double dy = point.y - y;
        double distance = Math.hypot(dx, dy);
        if (distance < 0.01) return;
        double step = Math.min(distance, speed * dt);
        double vx = dx / distance * step;
        double vy = dy / distance * step;
        double previousX = x;
        double previousY = y;
        moveAxis(vx, 0, map);
        moveAxis(0, vy, map);
        double movedX = x - previousX;
        double movedY = y - previousY;
        double movedDistance = Math.hypot(movedX, movedY);
        if (movedDistance > 0.001) {
            facingX = movedX / movedDistance;
            facingY = movedY / movedDistance;
        }
    }

    private void moveAxis(double dx, double dy, MuseumMap map) {
        if (dx == 0 && dy == 0) return;
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)) / 3.0));
        double sx = dx / steps;
        double sy = dy / steps;
        for (int i = 0; i < steps; i++) {
            double nextX = x + sx;
            double nextY = y + sy;
            if (map.canStandAt(nextX, nextY, WIDTH, HEIGHT)) {
                x = nextX;
                y = nextY;
            } else {
                java.awt.Rectangle testRect = new java.awt.Rectangle((int) Math.round(nextX), (int) Math.round(nextY), WIDTH, HEIGHT);
                InteractiveDoor door = map.tryPushDoor(testRect, state == State.CHASE);
                if (door != null) {
                    door.open(state == State.CHASE);
                    x = nextX;
                    y = nextY;
                } else {
                    path.clear();
                    return;
                }
            }
        }
    }

    private static double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }

    public void targetWitnessedHideSpot(MuseumMap.HideSpot spot) {
        this.targetedHideSpot = spot;
        this.checkHideSpotTimer = 0;
        this.state = State.CHASE;
        this.goalX = spot.getBounds().getCenterX() - WIDTH / 2.0;
        this.goalY = spot.getBounds().getCenterY() - HEIGHT / 2.0;
        this.suspicion = 100.0;
        this.detectionStage = DetectionStage.CHASE;
        setSpeechBubble("I saw you jump in there!", new Color(255, 60, 60), 2.5);
    }

    public MuseumMap.HideSpot getTargetedHideSpot() { return targetedHideSpot; }
    public double getCheckHideSpotTimer() { return checkHideSpotTimer; }
    public void incrementCheckHideSpotTimer(double dt) { checkHideSpotTimer += dt; }
    public void clearTargetedHideSpot() { this.targetedHideSpot = null; this.checkHideSpotTimer = 0; }

    private boolean atGoal(double targetX, double targetY) {
        return Point.distance(x, y, targetX, targetY) <= 14;
    }

    private boolean hasReachedGoal(double targetX, double targetY) {
        return atGoal(targetX, targetY)
            || (pathCalculated && pathReachable && path.isEmpty()
                && Point.distance(x, y, pathEndX, pathEndY) <= 8);
    }

    private void setGoal(double x, double y) {
        goalX = x;
        goalY = y;
        path.clear();
        pathCalculated = false;
        pathReachable = false;
        replanTimer = 0;
    }

    public void setSearchTarget(double x, double y) {
        searchAnchorX = x;
        searchAnchorY = y;
        setGoal(x, y);
        searchTimer = 0;
        searchOffset = 0;
        if (state != State.CHASE) {
            state = State.SEARCH;
            stateTimer = 0;
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double centerX() { return x + WIDTH / 2.0; }
    public double centerY() { return y + HEIGHT / 2.0; }
    public State getState() { return state; }
    public String getName() { return name; }
    public boolean isPlayerVisible() { return playerVisible; }
    public boolean isMoving() { return moving; }
    public Point getFacing() { return new Point((int) Math.round(facingX * 100), (int) Math.round(facingY * 100)); }

    public void startInspectingArt(MuseumMap.Painting painting) {
        this.inspectingPainting = painting;
        this.state = State.INSPECTING_ART;
        this.artInspectTimer = 0;
        this.moving = false;
        this.path.clear();
        double targetCenterX = painting.getX() + MuseumMap.Painting.WIDTH / 2.0;
        double targetCenterY = painting.getY() + MuseumMap.Painting.HEIGHT / 2.0;
        double dx = targetCenterX - centerX();
        double dy = targetCenterY - centerY();
        double dist = Math.hypot(dx, dy);
        if (dist > 0.001) {
            facingX = dx / dist;
            facingY = dy / dist;
        }
    }

    public boolean isInspectingArt() {
        return state == State.INSPECTING_ART;
    }

    public double getInspectProgress() {
        return Math.min(1.0, artInspectTimer / 2.0);
    }

    public double getArtInspectTimer() {
        return artInspectTimer;
    }

    public MuseumMap.Painting getInspectingPainting() {
        return inspectingPainting;
    }

    public void finishArtInspection(boolean continuePatrol) {
        inspectingPainting = null;
        artInspectTimer = 0;
        if (continuePatrol) {
            state = State.RETURN;
            stateTimer = 0;
        }
    }

    public void setState(State state) {
        this.state = state;
        this.stateTimer = 0;
    }

    public void reactToForgeryRank(String rank) {
        if ("S".equals(rank) || "A".equals(rank)) {
            String praise = "S".equals(rank)
                ? "★ Exceptional provenance and glaze!"
                : "★ Magnificent! A true masterwork!";
            setSpeechBubble(praise, new Color(70, 240, 130), 3.5);
            finishArtInspection(true);
        } else if ("B".equals(rank)) {
            setSpeechBubble("❓ Hmm... something looks odd here...", new Color(255, 215, 80), 3.5);
            finishArtInspection(false);
            this.state = State.SEARCH;
            this.stateTimer = 0;
            setSearchTarget(centerX(), centerY());
        } else {
            setSpeechBubble("🚨 COUNTERFEIT! THIS IS A FAKE!!", new Color(255, 80, 80), 4.0);
            finishArtInspection(false);
            this.state = State.CHASE;
            this.suspicion = 100.0;
        }
    }

    public void setSpeechBubble(String text, Color color, double duration) {
        this.speechBubbleText = text;
        this.speechBubbleColor = color;
        this.speechBubbleTimer = duration;
    }

    public String getSpeechBubbleText() {
        return speechBubbleTimer > 0 ? speechBubbleText : null;
    }

    public Color getSpeechBubbleColor() {
        return speechBubbleColor;
    }

    public double getSpeechBubbleTimer() {
        return speechBubbleTimer;
    }

    public double getSuspicion() {
        return suspicion;
    }

    public DetectionStage getDetectionStage() {
        return detectionStage;
    }

    public GuardType getGuardType() {
        return guardType;
    }

    public double getVisionDistance() {
        return getVisionRadius();
    }

    public double getVisionRadius() {
        double base;
        switch (guardType) {
            case ELITE:
            case SUPERVISOR:
                base = 165.0;
                break;
            case CURATOR:
                base = 150.0;
                break;
            case REGULAR:
            default:
                base = 140.0;
                break;
        }
        return state == State.CHASE ? (base + 20.0) : base;
    }

    public double getVisionAngleDegrees() {
        return 56.0;
    }

    public double getVisionHalfAngleDegrees() {
        return getVisionAngleDegrees() / 2.0;
    }

    public double getCurrentSpeed() {
        if (state == State.CHASE) {
            return Math.max(patrolSpeed * 1.3, guardType == GuardType.ELITE ? 120.0 : 95.0);
        }
        if (state == State.INVESTIGATING || state == State.INSPECT) {
            return patrolSpeed + 15.0;
        }
        return moving ? patrolSpeed : 0.0;
    }

    public void update(double dt, MuseumMap map, double playerX, double playerY,
                       boolean sneaking, boolean hidden) {
        update(dt, map, playerX, playerY, hidden, false, sneaking, false, 0, 0, 0, false, 0, 0);
        if (hidden) {
            playerVisible = false;
            if (state == State.CHASE) {
                state = State.SEARCH;
                searchTimer = 0;
                searchAnchorX = lastSeenPlayerX;
                searchAnchorY = lastSeenPlayerY;
            }
        }
    }

    public double getFacingAngle() {
        return Math.atan2(facingY, facingX);
    }
}
