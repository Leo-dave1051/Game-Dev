# Design Document: PaintHeist Unified Stealth & Gameplay Overhaul

- **Date:** 2026-11-30
- **Status:** Proposed (Ready for Human Approval)
- **Author:** Antigravity (Google DeepMind)
- **Target Platform:** Java Swing / Desktop (960x600 fixed native viewport)

---

## 1. Intent & The "Why"
PaintHeist's core fantasy is that of an agile art thief sneaking through prestigious museum galleries, carefully outmaneuvering guard patrols and surveillance grids, stealing high-value masterworks, forging replicas in a field studio, and escaping with the loot.

Currently, the experience is hindered by:
1. Sprawling, empty corridors that dilute tension and make navigation tedious.
2. Rigid guard routes and stationary sentries with narrow sightlines that fail to react realistically.
3. Frustrating freehand gradient painting requirements with strict pixel-matching that punish players.
4. Decorative-only cameras and generic placeholder brown rectangles for hiding spots.

This overhaul unifies gameplay, sensory AI, level layout, artist tools, and visual presentation into a cohesive, high-tension stealth experience inspired by classics like *Robbery Bob*.

---

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- **Compact & Dynamic Level Geometry**: Downsize Level 0 (The Classic Gallery) by ~28% ($980 \times 620$ px), replacing long barren corridors with distinct themed rooms (Foyer, Sculpture Atrium, Renaissance Gallery, East Vault) and dual infiltration routes to every key objective.
- **Guard AI 2.0**: Implement a responsive 6-state finite state machine (`PATROLLING`, `SUSPICIOUS`, `INVESTIGATING`, `SEARCHING`, `CHASING`, `RETURN` + art inspection subroutine) with realistic $250\text{ px}$ / $100^\circ$ vision cones, wall/obstacle line-of-sight raycasting, and $1.3\times$ chase acceleration.
- **Authentic Museum Furniture & 4 Hiding Types**: Slice and render authentic pixel art props from the provided museum sprite sheet (`media_1796029697260_e21808c5.jpg`) and support 4 hiding/cover mechanics (wardrobe concealment, table ducking, statue LoS breaking, plant camouflage).
- **Streamlined Painting Studio**: Replace tedious freehand gradient painting with an **Auto-Gradient Tool** (start/end colors + direction), Shape Tools (Rect/Circle), Eyedropper Color Picker, Eraser, and Multi-Step Painting Sections.
- **Fair Painting Evaluation**: Replace brittle single-pixel comparison with multi-factor scoring (color distribution 30%, composition 35%, shapes 20%, detail 15%) across 3 difficulty tiers with gameplay-integrated rank thresholds.
- **Active Security Cameras & Fuse Panels**: Continuous camera sweeps ($350\text{ px}$ range), gradual suspicion buildup, alarm siren triggers revealing player coordinates, and interactive security fuse panels to temporarily deactivate surveillance.
- **Visual Atmosphere**: Polished parquet/marble floor tiling, soft actor/furniture drop shadows, exhibit spotlights, velvet rope barriers, and royal carpet runners.

### Non-Goals
- Multiplayer or network functionality.
- Procedural level generation (levels remain handcrafted for tight puzzle design).
- Replacing the core pixel art thief character sprite.

### Anti-Goals
- Making painting so automated that it becomes a one-click pass without artistic input.
- Creating unavoidable "gotcha" guard traps without hiding spots or alternate routes.
- Increasing map size or camera zoom beyond the readable $960 \times 600$ screen framing.

---

## 3. Approaches Considered

| Dimension | Approach A (Staged Priority 1 Only) | Approach B: Full Unified Overhaul (Selected) |
| :--- | :--- | :--- |
| **Scope** | Guard AI 2.0 + Map Redesign + Painting Studio only; furniture & cameras left for later. | All 6 systems updated together in a cohesive, synchronized architecture. |
| **Pros** | Smaller individual step. | Seamless integration: map redesign directly places the new furniture sprites, security fuse panels, and revised guard routes together, avoiding rework. |
| **Cons** | Requires two separate level rewrites (first with old rectangles, then with new sprites). | Larger implementation footprint requiring thorough multi-system verification. |
| **Decision** | Rejected by user preference ("go option 2"). | **Selected**: Eliminates redundant rework and delivers the complete stealth loop immediately. |

---

## 4. System Architecture & Detailed Specifications

```mermaid
flowchart TD
    subgraph Level Layout [Compact Museum Architecture]
        L0[Level 0: 980x620 px] --> WestFoyer[West Foyer & Security Panel]
        L0 --> Atrium[Central Sculpture Atrium]
        L0 --> NorthGal[North Renaissance Gallery: Mona Lisa]
        L0 --> EastVault[East Wing: Loot & Safe]
        WestFoyer -->|Route A: Main Hall| Atrium --> NorthGal
        WestFoyer -->|Route B: Side Corridor| EastVault --> NorthGal
    end

    subgraph Guard AI 2.0 [Sensory State Machine]
        PATROL[PATROLLING: 70 px/s, Waypoint Sweeps] -->|Suspicion > 25%| SUSP[SUSPICIOUS: Pauses & Turns]
        SUSP -->|Suspicion > 65% / Noise| INVEST[INVESTIGATING: Brisk Walk 85 px/s]
        INVEST -->|Sight Confirmed 100%| CHASE[CHASING: 1.3x Speed 95 px/s, Alarm Alert]
        CHASE -->|Loses Sight| SEARCH[SEARCHING: Checks Hiding Spots 5s]
        SEARCH -->|Timeout| RET[RETURN: Resumes Waypoint Patrol]
        RET --> PATROL
        PATROL -.->|Inspect Waypoint| ART[INSPECTING_ART: Checks Replaced Forgery]
        ART -->|Forgery Rank < 60%| CHASE
    end

    subgraph Hiding & Cover [4 Furniture Types]
        W[Wardrobe / Cabinet] -->|Conceal| FullHide[100% Blind to Guards]
        T[Display Desk / Table] -->|Duck Under| TempHide[Hidden unless Guard < 60px]
        S[Marble Statue / Pedestal] -->|Solid Collider| LoSBreak[Blocks Vision Rays Completely]
        P[Potted Plants / Screens] -->|Camouflage| SoftCover[Reduces Suspicion Accumulation 65%]
    end

    subgraph Studio Forgery [Accessible Masterpiece Recreation]
        Tools[Brush, Eraser, Fill Bucket, Eyedropper]
        AutoGrad[Auto-Gradient: Start + End Color + Direction]
        Shapes[Shape Tool: Rectangles & Circles]
        FairEval[Fair Evaluator: Color 30%, Composition 35%, Shapes 20%, Coverage 15%]
    end
```

### 4.1 Compact Map Redesign (Level 0: The Classic Gallery)
- **Map Dimensions**: $980 \times 620$ px (downsized ~28% from $1360 \times 800$ as the primary vertical slice showcase).
- **Scope & Compatibility**: Level 0 is completely re-architected with the new compact geometry, authentic furniture sprites, and security panels. Levels 1–4 seamlessly inherit the new Guard AI 2.0, expanded vision cones, and painting tools without breaking existing regression tests.
- **Room Topology**:
  1. **West Foyer & Security Office** ($x \in [40, 280], y \in [360, 580]$): Player spawn, entrance archway, wall-mounted fuse panel, single security camera scanning the entry corridor.
  2. **Central Sculpture Atrium** ($x \in [320, 680], y \in [240, 580]$): High-ceiling hall with marble statues, velvet rope stanchions, center red carpet runner, and 2 patrolling guards.
  3. **North Masterpiece Sanctuary** ($x \in [320, 680], y \in [40, 220]$): Elevated pedestal displaying the primary target **Mona Lisa**, guarded by a vigilant senior sentry and laser barrier.
  4. **East Exhibition & Vault** ($x \in [720, 940], y \in [100, 540]$): Houses secondary loot (Antique Silver Clock & Museum Donation Box), storage wardrobes, and emergency extraction door.
- **Dual Routes to Masterpiece**:
  - *Route 1 (Stealth Walkthrough)*: Slip into the Sculpture Atrium, weave behind marble pedestals to break line-of-sight, duck beneath display desks when guards cross.
  - *Route 2 (Security Infiltration)*: Access the West Foyer fuse box to disable the cameras, move through the East Vault corridor, bypass the laser switch, and approach the sanctuary from the side entrance.

### 4.2 Guard AI 2.0 & Sensory Detection
- **Field of View & Range**:
  - Regular Guard: Vision distance $250\text{ px}$, Cone angle $100^\circ$ ($ \pm 50^\circ $ from facing direction).
  - Senior / Sentry Guard: Vision distance $300\text{ px}$, Cone angle $100^\circ$.
  - Obstacle Raycasting: Casts rays against walls, closed doors, and solid props (statues, cabinets). Line of sight is severed if blocked.
- **State Specifications**:
  - `PATROLLING`: Traverses assigned waypoints. At each stop, waits $1.5\text{s}$ and performs an authentic $60^\circ$ sweeping look-around.
  - `SUSPICIOUS`: Triggered when suspicion exceeds $25\%$. Guard halts, displays a yellow `?` cue, and snaps to face the detected origin.
  - `INVESTIGATING`: Triggered when suspicion exceeds $65\%$ or on loud sound ripples (sprint / coin throw). Walks toward target spot at $85\text{ px/s}$.
  - `CHASING`: Visual contact reaches $100\%$. Emits red `!` alert, sounds siren whistle, alerts all guards within $220\text{ px}$, and pursues at $95\text{ px/s}$ ($1.3\times$ speed).
  - `SEARCHING`: If player disappears into cover or round a corner, guard rushes to the last confirmed coordinate and actively inspects adjacent hiding spots and doors for $5.0\text{s}$.
  - `RETURN`: De-escalates to patrol path once search timer expires.
  - `INSPECTING_ART`: Retained from current engine as a patrol waypoint action. When inspecting a swapped frame, an S or A-Rank replica completely fools the guard ("*A true masterpiece!*"). A B-Rank pauses the guard with mild curiosity ("*Hmm, varnish looks fresh...*"). A C-Rank (< 60%) immediately triggers `CHASE` alert ("*FAKE! THIEF IN THE GALLERY!*").

### 4.3 Museum Furniture & 4 Hiding Mechanics
Extract sprites from `media_1796029697260_e21808c5.jpg` and integrate:
1. **Storage Cabinets & Wardrobes** ($46 \times 54\text{ px}$): Full concealment. `[E]` toggles hide. Guard cannot detect player inside unless chase was active with direct sightline when entering.
2. **Exhibition Tables & Desks** ($64 \times 36\text{ px}$): Low cover. `[E]` ducks underneath. Undetected by regular vision sweeps unless guard approaches within point-blank proximity ($< 60\text{ px}$).
3. **Statues & Pedestals** ($32 \times 52\text{ px}$): Solid physical collision. Blocks guard vision rays completely, enabling tactical "circling the pillar" stealth.
4. **Potted Urns & Foliage** ($36 \times 44\text{ px}$): Passable soft cover. Player walking or sneaking through/behind greenery accumulates suspicion at only $35\%$ normal rate, and guard vision range into foliage is halved.

### 4.4 Painting Studio Overhaul & Fair Evaluation
- **UI & Toolkit**:
  - **Guided 3-Step Layer Workflow (Selected by User)**: Fast, uncluttered single-buffer canvas with 3 guided step selector tabs:
    1. `[Step 1: Background & Sky Gradient]`: Recommends using the Auto-Gradient tool and large fill bucket to set atmospheric horizon, sky, and floor colors.
    2. `[Step 2: Base Shapes & Architecture]`: Unlocks Shape Tool (Rectangles/Circles) and medium brush to block out building structures, hills, trees, and major silhouettes.
    3. `[Step 3: Details & Foreground]`: Fine detail brush, eraser, and color picker to add accents, windows, shadows, and subtle brush highlights.
  - **Auto-Gradient Tool**: Player chooses `Start Color`, `End Color`, and `Direction` (`Top-Down`, `Left-Right`, `Diagonal`). Clicking "Render Gradient" paints a flawless sky/horizon background instantly.
  - **Shape Tool**: Vector-drawn Rectangles (for buildings, frames, horizon lines) and Circles/Ovals (for suns, moons, faces).
  - **Eyedropper Tool**: Sample exact hex colors from reference painting with one click.
  - **Brush & Eraser**: $3\text{ px}$, $7\text{ px}$, $15\text{ px}$, $25\text{ px}$.
  - **Fill Bucket**: 4-way flood fill with contiguous boundary detection.
  - **Undo / Redo**: 20-step history stack.
- **Difficulty Tiers**:
  - *Tier 1: Simple (Easy)*: Flat backgrounds, basic geometric silhouettes (3–5 layers/sections).
  - *Tier 2: Intermediate (Medium)*: Gradient backgrounds, multi-part objects, contrasting accents (6–9 layers/sections).
  - *Tier 3: Masterpiece (Hard)*: Elaborate composition, nuanced palettes (10–15 layers/sections).
- **Fair Scoring Breakdown**:
  $$\text{Score} = (\text{Color Match} \times 0.30) + (\text{Composition} \times 0.35) + (\text{Shape Silhouettes} \times 0.20) + (\text{Canvas Coverage} \times 0.15)$$
  Awards S-Rank ($\ge 90\%$), A-Rank ($\ge 75\%$), B-Rank ($\ge 60\%$), or C-Rank ($< 60\%$) with corresponding monetary bonuses and guard deception thresholds.

### 4.5 Security Cameras & Interactive Fuse Panels
- **Continuous Camera Sweep**: Rotational scan across $90^\circ$ arc with $350\text{ px}$ reach.
- **Gradual Suspicion & Alarm**: Floor cone changes color dynamically (Green $\to$ Yellow $\to$ Orange $\to$ Red). At $100\%$, triggers museum alert siren and broadcasts thief coordinates to all active guards (survivable via fleeing and hiding, not an instant game over).
- **Interactive Fuse Panels**: Placed on museum walls (`[E] Bypass Security Grid`). Interacting for $1.5\text{s}$ trips the circuit, disabling cameras and laser tripwires for $25.0\text{s}$. Fuse panels are reusable after a $35\text{s}$ cooldown.

### 4.6 Visual Atmosphere
- **Tiled Museum Floors**: Rendered procedural dark hardwood parquet and polished marble checkering with subtle grout seams.
- **Dynamic Actor & Prop Shadows**: Soft translucent oval shadows under characters and furniture.
- **Exhibition Spotlighting**: Radial spotlight illumination highlighting paintings and statue pedestals against moody dark ambient gallery lighting.

---

## 5. Verification Plan
1. **AI & Vision Unit Tests**:
   - Verify guard vision cone reaches $250\text{ px}$ with $100^\circ$ spread.
   - Verify solid walls and statues block vision rays.
   - Verify transition through all 6 states (`PATROL` $\to$ `SUSPICIOUS` $\to$ `INVESTIGATING` $\to$ `CHASE` $\to$ `SEARCH` $\to$ `RETURN` + `INSPECTING_ART`).
2. **Camera & Fuse Panel Tests**:
   - Verify camera $350\text{ px}$ sweep and alarm trigger upon $100\%$ suspicion.
   - Verify interaction with fuse panel temporarily deactivates camera detection.
3. **Studio Painting Tool & Evaluation Tests**:
   - Verify Auto-Gradient generator creates smooth color transitions.
   - Verify Shape tool draws rectangles and circles correctly.
   - Verify fair evaluator yields appropriate scores on Tier 1, 2, and 3 artwork.
4. **Gameplay & Regression Tests**:
   - Run `VerifyPriority1Mechanics` and `TestAllBackButtons`.
   - Capture gameplay and UI screenshots confirming visual polish and map layout.
