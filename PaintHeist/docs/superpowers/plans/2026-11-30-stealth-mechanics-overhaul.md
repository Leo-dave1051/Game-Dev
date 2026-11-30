# PaintHeist Unified Stealth & Gameplay Overhaul Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Overhaul PaintHeist into a high-tension stealth game by implementing Guard AI 2.0 (6 states, $250\text{ px}$ / $100^\circ$ vision, raycasted LoS), a compact multi-route Level 0 redesign ($980 \times 620\text{ px}$), 4 museum furniture hiding types sliced from pixel art props, accessible Painting Studio tools (Auto-Gradient, Shapes, Eyedropper, 3-Step Workflow), fair multi-factor forgery evaluation, active security cameras with interactive fuse panels, and rich visual atmosphere.

**Architecture:** 
- The sensory AI is driven by a 6-state FSM in `Guard.java` with Raycast line-of-sight checks against `MuseumMap` obstacles.
- Museum props from `assets/museum_props.png` are sliced and rendered via `MuseumProps.java` with distinct cover properties (solid LoS blocker, full wardrobe concealment, table ducking, soft foliage camouflage).
- `SecurityCamera.java` sweeps continuously and tracks gradual suspicion, triggering alarm sirens and guard chase alerts at $100\%$, with interactive wall fuse panels in `GameWorld.java` providing temporary power bypasses.
- The Forgery Studio in `GamePanel.java` introduces an Auto-Gradient generator, vector shape stampers, and eyedropper color picker, evaluated by `ForgeryEvaluator.java` using color, composition, shape, and coverage heuristics.
- `MuseumLevel.java` establishes a compact $980 \times 620\text{ px}$ 4-room gallery with dual infiltration paths to the Mona Lisa, drop shadows, exhibit spotlights, and tiled museum flooring.

**Tech Stack:** Java 17+, Java Swing / AWT Graphics2D, standard headless BufferedImage rendering.

**Spec:** `docs/superpowers/specs/2026-11-30-stealth-mechanics-overhaul-design.md`

---

## Global Constraints
- Target native canvas resolution is strictly fixed at $960 \times 600$ px (Swing JPanel).
- All new systems must maintain backward compatibility with existing campaign levels (Levels 1–4) and pass all existing regression suites (`TestAllBackButtons`, `VerifyPriority1Mechanics`).
- Code must compile with standard `javac -d out src/*.java; javac -d src src/*.java` without external 3rd-party maven/gradle dependencies.
- Visual props must preserve crisp pixel art aesthetics using `VALUE_INTERPOLATION_NEAREST_NEIGHBOR` where appropriate and anti-aliased geometry overlays.

## Review Focus
1. **Raycast Corner Leaks:** Guard line-of-sight rays passing through diagonal wall seams or corner vertices must be strictly occluded.
2. **Exhaustion & Hiding Interaction:** Player entering a wardrobe or table duck while exhausted must maintain stamina recovery without locking into an unrecoverable state.
3. **Fuse Panel Timer Expiration:** When the 25-second camera bypass timer expires, cameras must reactivate smoothly without causing instant detection if the player is currently hidden.
4. **Auto-Gradient Boundary Fill:** Generating an auto-gradient must constrain cleanly to canvas bounds without spilling into UI borders.
5. **C-Rank Forgery Guard Alert:** Swapping a shoddy forgery (< 60%) must immediately transition inspecting guards into `CHASE` and alert nearby sentries.

---

### Task 1: Museum Props Sprite Extractor & Data Model

**Files:**
- Create: `assets/museum_props.png` (copy/converted from `media_1796029697260_e21808c5.jpg`)
- Create: `src/MuseumProps.java`
- Test: `scratch/TestMuseumProps.java`

**Interfaces:**
- Consumes: `assets/museum_props.png` image file
- Produces: `MuseumProps.getSprite(PropType type) -> BufferedImage`, `MuseumProps.drawProp(Graphics2D g, PropType type, int x, int y)`

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestMuseumProps.java` verifying that `MuseumProps.loadAssets()` loads the prop sheet and extracts distinct non-null subimages for:
  `CABINET_VASE`, `CABINET_CROWN`, `STATUE_MARBLE`, `STATUE_LION`, `BENCH_RED`, `TABLE_DESK`, `WARDROBE_OAK`, `PLANT_FICUS`, `PLANT_URN`, `ROPE_BARRIER`, `RUG_RED`, `RUG_BLUE`, `SECURITY_PANEL`, `CAMERA_WALL`.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestMuseumProps`
  Expected: FAIL (class `MuseumProps` not found).
- [ ] **Step 3: Implement `MuseumProps.java` and copy prop sheet to `assets/`**
  Copy `media_1796029697260_e21808c5.jpg` to `assets/museum_props.png`. Implement `MuseumProps` enum and subimage slicing coordinates corresponding to each prop category on the $1024 \times 682$ sheet. Include drop shadow rendering helper.
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestMuseumProps.java; java -cp "src;.;scratch" TestMuseumProps`
  Expected: PASS with 14/14 props successfully extracted and rendered.
- [ ] **Step 5: Commit**
  `git add assets/museum_props.png src/MuseumProps.java scratch/TestMuseumProps.java; git commit -m "Add MuseumProps sprite extractor and pixel art prop definitions"`

---

### Task 2: Guard AI 2.0 Sensory Engine & 6-State FSM

**Files:**
- Modify: `src/Guard.java`
- Modify: `src/MuseumMap.java`
- Test: `scratch/TestGuardAI2.java`

**Interfaces:**
- Consumes: `MuseumMap.hasLineOfSight(x1, y1, x2, y2)`, `NoiseSystem`
- Produces: `Guard.State`: `PATROL`, `SUSPICIOUS`, `INVESTIGATING`, `CHASE`, `SEARCH`, `RETURN`, `INSPECTING_ART`. `Guard.update(dt, map, playerX, playerY, isSneaking, isHidden)`.

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestGuardAI2.java` verifying:
  - Guard normal vision range = $250\text{ px}$, angle = $100^\circ$ ($ \pm 50^\circ $). Senior guard = $300\text{ px}$.
  - Guard transitions:
    - Suspicion > 25% $\to$ `SUSPICIOUS` (halts, faces disturbance, speech cue `?`).
    - Suspicion > 65% / Noise heard $\to$ `INVESTIGATING` (moves to target at $85\text{ px/s}$).
    - Suspicion = 100% $\to$ `CHASE` (siren alert, alerts nearby guards within $220\text{ px}$, runs at $95\text{ px/s}$).
    - Sight lost $\to$ `SEARCH` (searches last known spot and nearby hiding spots for $5.0\text{s}$).
    - Search expired $\to$ `RETURN` $\to$ `PATROL`.
  - Waypoint pause: Waits $1.5\text{s}$ at waypoints with $\pm 30^\circ$ look-around sweep.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestGuardAI2`
  Expected: FAIL on missing 6-state behavior and $250\text{ px}$ vision parameters.
- [ ] **Step 3: Implement Guard AI 2.0 in `src/Guard.java`**
  Update `Guard.java` constants and state update logic. Expand vision range from $160\text{ px} \to 250\text{ px}$ (seniors $300\text{ px}$) and field of view to $100^\circ$. Implement look-around sweep at waypoints, investigate navigation, search timer, and $1.3\times$ chase acceleration ($95\text{ px/s}$).
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestGuardAI2.java; java -cp "src;.;scratch" TestGuardAI2`
  Expected: PASS (all states, vision cone calculations, and transitions verified).
- [ ] **Step 5: Commit**
  `git add src/Guard.java src/MuseumMap.java scratch/TestGuardAI2.java; git commit -m "Implement Guard AI 2.0 with 6-state sensory machine and 250px/100deg vision cones"`

---

### Task 3: Security Cameras & Interactive Fuse Panels

**Files:**
- Modify: `src/SecurityCamera.java`
- Modify: `src/MuseumMap.java`
- Modify: `src/GameWorld.java`
- Test: `scratch/TestCameraAndFusePanel.java`

**Interfaces:**
- Consumes: `SecurityCamera.update(dt, map, targetX, targetY, hidden, disabled)`
- Produces: `GameWorld.interactFusePanel() -> boolean`, `GameWorld.getFusePanelRemainingCooldown() -> double`, `SecurityCamera.isAlarmTriggered() -> boolean`.

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestCameraAndFusePanel.java` verifying:
  - Camera range = $350\text{ px}$, continuous $90^\circ$ sweep.
  - Gradual suspicion buildup (Green $\to$ Yellow $\to$ Orange $\to$ Red at 100%).
  - At 100% suspicion, camera raises museum alert siren and broadcasts player position to guards.
  - Wall obstacles block camera detection rays.
  - Interacting with Fuse Panel disables all cameras and laser barriers for $25.0\text{s}$.
  - Fuse panel enters $35.0\text{s}$ cooldown before it can be re-tripped.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestCameraAndFusePanel`
  Expected: FAIL on missing fuse panel methods and camera range/properties.
- [ ] **Step 3: Implement Camera enhancements and Fuse Panel in `SecurityCamera.java`, `MuseumMap.java`, and `GameWorld.java`**
  - Set default camera radius to $350.0$ and cone to $90^\circ$.
  - Add interactive Fuse Panel data object and interaction trigger in `GameWorld.java` (`bypassSecurityGrid()`, timer countdown, cooldown).
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestCameraAndFusePanel.java; java -cp "src;.;scratch" TestCameraAndFusePanel`
  Expected: PASS.
- [ ] **Step 5: Commit**
  `git add src/SecurityCamera.java src/MuseumMap.java src/GameWorld.java scratch/TestCameraAndFusePanel.java; git commit -m "Upgrade Security Cameras to 350px continuous sweep and add interactive Wall Fuse Panels"`

---

### Task 4: Interactive Furniture & 4 Hiding Mechanics

**Files:**
- Modify: `src/MuseumMap.java`
- Modify: `src/GameWorld.java`
- Modify: `src/GamePanel.java`
- Test: `scratch/TestHidingMechanics.java`

**Interfaces:**
- Consumes: `MuseumProps`
- Produces: `MuseumMap.CoverType`: `WARDROBE` (full hide), `TABLE` (duck under), `STATUE` (solid LoS blocker), `FOLIAGE` (soft camouflage).

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestHidingMechanics.java` verifying:
  - `WARDROBE`: Player hidden with `[E]`, completely invisible to patrolling guards.
  - `TABLE`: Player ducks under with `[E]`, invisible to guards unless guard distance $< 60\text{ px}$.
  - `STATUE`: Solid collision obstacle; `map.hasLineOfSight` returns `false` across statue bounds.
  - `FOLIAGE`: Passable volume; suspicion accumulation rate reduced by $65\%$ when moving behind/inside.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestHidingMechanics`
  Expected: FAIL on table ducking and foliage camouflage logic.
- [ ] **Step 3: Implement cover types in `MuseumMap.java` and `GameWorld.java`**
  - Define `CoverObject` model with types (`WARDROBE`, `TABLE`, `STATUE`, `FOLIAGE`).
  - Wire interaction `[E]` for tables and wardrobes.
  - Update `hasLineOfSight` to test both walls and solid statue bounding boxes.
  - Update guard suspicion rate when target is within foliage bounds.
  - Render furniture sprites from `MuseumProps` with drop shadows in `GamePanel.java`.
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestHidingMechanics.java; java -cp "src;.;scratch" TestHidingMechanics`
  Expected: PASS.
- [ ] **Step 5: Commit**
  `git add src/MuseumMap.java src/GameWorld.java src/GamePanel.java scratch/TestHidingMechanics.java; git commit -m "Implement 4 museum furniture cover and hiding mechanics with pixel art prop rendering"`

---

### Task 5: Painting Studio Overhaul (Auto-Gradient, Shapes, Eyedropper, 3-Step Workflow)

**Files:**
- Modify: `src/GamePanel.java`
- Test: `scratch/TestPaintingTools.java`

**Interfaces:**
- Consumes: `Screen.FORGERY`, `forgeryCanvas`
- Produces: `applyAutoGradient(Color start, Color end, GradientDirection dir)`, `stampShape(ShapeType type, Rectangle bounds, Color color, boolean fill)`, `sampleColorFromReference(int refX, int refY) -> Color`, `setForgeryWorkflowStep(int step)`.

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestPaintingTools.java` verifying:
  - Auto-Gradient tool applies vertical, horizontal, and diagonal interpolated gradients across canvas without manual brushing.
  - Shape tool draws vector rectangles and circles with crisp outlines/fills.
  - Eyedropper tool accurately samples colors from target painting frames.
  - 3-Step Workflow selector switches active step (`1: Background & Gradient`, `2: Base Shapes`, `3: Details`).
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestPaintingTools`
  Expected: FAIL on missing tools in `GamePanel.java`.
- [ ] **Step 3: Implement new studio tools in `src/GamePanel.java`**
  - Add gradient generator UI controls (Start Color, End Color, Vertical/Horizontal toggle, Apply button).
  - Add Shape Tool (Rectangle / Circle mode with drag-to-size preview).
  - Add Eyedropper tool (click reference preview to set active paint color).
  - Add 3-Step Guided Workflow tabs at top of Studio screen.
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestPaintingTools.java; java -cp "src;.;scratch" TestPaintingTools`
  Expected: PASS.
- [ ] **Step 5: Commit**
  `git add src/GamePanel.java scratch/TestPaintingTools.java; git commit -m "Overhaul Painting Studio with Auto-Gradient generator, Shape tool, Eyedropper, and 3-step workflow"`

---

### Task 6: Multi-Factor Forgery Evaluator & Guard Art Deception

**Files:**
- Modify: `src/ForgeryEvaluator.java`
- Modify: `src/Guard.java`
- Modify: `src/GamePanel.java`
- Test: `scratch/TestFairForgeryEvaluation.java`

**Interfaces:**
- Consumes: `forgeryCanvas`, `referenceImage`
- Produces: `ForgeryEvaluator.evaluate(userCanvas, targetImage) -> EvaluationBreakdown`, `EvaluationBreakdown.getScore()`, `EvaluationBreakdown.getRank() -> "S" | "A" | "B" | "C"`.

- [ ] **Step 1: Write the failing test**
  Create `scratch/TestFairForgeryEvaluation.java` verifying:
  - Evaluation weights: Color Match (30%), Composition (35%), Shapes (20%), Coverage (15%).
  - Produces Rank S ($\ge 90\%$), Rank A ($\ge 75\%$), Rank B ($\ge 60\%$), Rank C ($< 60\%$).
  - Guard art inspection reaction:
    - S and A-Rank fool guard completely.
    - B-Rank pauses guard with inspection dialog.
    - C-Rank triggers `CHASE` alert instantly.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" TestFairForgeryEvaluation`
  Expected: FAIL on missing multi-factor evaluator and rank assignment.
- [ ] **Step 3: Implement multi-factor evaluation in `src/ForgeryEvaluator.java` and guard reactions in `Guard.java`**
  - Implement histogram color matching, quadrant center-of-mass composition scoring, edge shape detection, and coverage percentage.
  - Wire rank-based guard speech and alert triggers during `INSPECTING_ART`.
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/TestFairForgeryEvaluation.java; java -cp "src;.;scratch" TestFairForgeryEvaluation`
  Expected: PASS.
- [ ] **Step 5: Commit**
  `git add src/ForgeryEvaluator.java src/Guard.java src/GamePanel.java scratch/TestFairForgeryEvaluation.java; git commit -m "Implement fair multi-factor forgery evaluation and rank-based guard deception"`

---

### Task 7: Compact Level 0 Architecture Redesign & Visual Atmosphere

**Files:**
- Modify: `src/MuseumLevel.java`
- Modify: `src/GamePanel.java`
- Test: `scratch/VerifyFullOverhaul.java`

**Interfaces:**
- Consumes: `MuseumLevel.get(0)`, `MuseumProps`
- Produces: Redesigned Level 0 layout ($980 \times 620\text{ px}$), dual routes, procedural parquet/marble tiled floor, exhibit spotlights, and actor drop shadows.

- [ ] **Step 1: Write the failing test**
  Create `scratch/VerifyFullOverhaul.java` verifying:
  - Level 0 map dimensions = $980 \times 620$ px.
  - Level 0 contains 4 distinct rooms (West Foyer, Sculpture Atrium, Renaissance Gallery, East Vault).
  - Two distinct path corridors connect Spawn ($x=60, y=520$) to Mona Lisa ($x=500, y=100$).
  - Level 0 contains active security camera, wall fuse panel, 4 furniture cover types, and 4 patrolling guards.
- [ ] **Step 2: Run test to verify it fails**
  Run: `java -cp "src;.;scratch" VerifyFullOverhaul`
  Expected: FAIL (Level 0 still $1360 \times 800$).
- [ ] **Step 3: Re-architect Level 0 in `src/MuseumLevel.java` and enhance visual rendering in `src/GamePanel.java`**
  - Update Level 0 bounds to $980 \times 620$.
  - Place room dividing walls with wide archways.
  - Position marble statues, display desks, wardrobes, and plants.
  - Add procedural parquet wood floor pattern in galleries and marble checker in atrium.
  - Add soft radial spotlight cones above paintings and pedestals.
  - Add soft actor and furniture drop shadows.
- [ ] **Step 4: Run test to verify it passes**
  Run: `javac -d out src/*.java; javac -d src src/*.java; javac -cp "src;." scratch/VerifyFullOverhaul.java; java -cp "src;.;scratch" VerifyFullOverhaul`
  Expected: PASS.
- [ ] **Step 5: Commit**
  `git add src/MuseumLevel.java src/GamePanel.java scratch/VerifyFullOverhaul.java; git commit -m "Redesign Level 0 to compact 980x620 layout with dual routes, tiled flooring, and atmospheric lighting"`

---

### Task 8: End-to-End Regression Verification & Screen Capture

**Files:**
- Modify: `scratch/CaptureScreens.java`
- Run test suites

**Interfaces:**
- Consumes: Entire compiled game
- Produces: Updated screenshots of gameplay, studio, and all menus, verifying zero regressions.

- [ ] **Step 1: Run complete automated test suite**
  Run:
  - `TestAllBackButtons`
  - `VerifyPriority1Mechanics`
  - `TestCctvDetectionAndAlert`
  - `TestGuardAI2`
  - `TestCameraAndFusePanel`
  - `TestHidingMechanics`
  - `TestPaintingTools`
  - `TestFairForgeryEvaluation`
  - `VerifyFullOverhaul`
- [ ] **Step 2: Capture visual verification screenshots**
  Run `CaptureScreens` to generate:
  - `gameplay_overhaul_overview.png` (compact map, tiled floor, furniture props, spotlights)
  - `forgery_studio_new_tools.png` (auto-gradient, shapes, eyedropper, 3-step workflow)
  - `camera_fuse_panel_preview.png` (continuous sweep, bypass timer)
- [ ] **Step 3: Commit visual artifacts and test harnesses**
  `git add scratch/CaptureScreens.java; git commit -m "Verify complete overhaul test suite and update screen capture harnesses"`
