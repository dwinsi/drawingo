# Drawingo app overview

Drawingo is a native Android drawing, animation, and local creative studio app. Its direction is a calm, universal, silent (haptics-only) tool for all ages with an **Atelier Liquid Ceramic** pure-white interface, sculpted obsidian/porcelain glossy controls, private local storage, and on-device creative processing.

## Current user-facing features

### Drawing canvas
- Freehand drawing with **Pen**, **Brush**, **Watercolor**, **Crayon**, **Spray**, **Flood Fill**, **Eraser**, **Text**, and **Lasso Select** tools.
- Dedicated local renderers for Watercolor (wet edges, granulation, pigment blooms), Crayon (canvas-anchored wax/paper grain), and Spray (GPU-batched droplets), plus pressure-sensitive smooth curves for Pen/Brush.
- Pure Gallery White (`#FFFFFF`) default studio theme with **Atelier Liquid Ceramic** glossy obsidian & porcelain controls (`Light`, `System`, and `Dark` modes persisted locally) and independent canvas paper styles (**Plain white**, **Square grid**, **Lined paper**, **Kraft paper**).
- Sculpted **2-capsule floating top HUD** (`[Gallery | Undo | Redo]` and `[Layers | Animate | Studio Menu]`) with smart center micro-pills (auto-fading `Saved` whisper + `Zoom % · Reset` pill when zoomed/panned) and **Focus mode**.
- Bespoke **Atelier Physical Tool Island**: collapsed shows the active illustrated physical art tool (dipped in your active color), 6 luminous 3D color orbs, and 1-tap physical Eraser toggle; expanded reveals all 9 lifting physical art tools, the hue-organized palette with a luminous Rainbow HSV Picker orb, custom **`GlossySlider`** size scrubbing with a floating live brush-size ring preview, and `S / M / L` presets.
- Visual **Atelier Studio Menu Sheet**: 2-column studio cards (**Cutout Stickers**, **Passport Photo**), 1-tap **Drop a saved sticker** tray, live mini paper surface cards, instant 4-way **Symmetry** selector, PNG/JPEG export, Appearance switcher, `GlossySwitch` **Reduced motion** toggle, and Clear frame.
- Multi-layer management (Porcelain Gloss Layers bottom sheet with live vector thumbnails, add, select, toggle visibility, opacity slider, delete), 4-mode **Symmetry** drawing (`Off`, `Horizontal`, `Vertical`, `4-way`), 2-finger pan/pinch-zoom (`0.5×–5×`), 30-step Undo/Redo (covering strokes and movable stickers), and a **Reduced motion** accessibility toggle (calm, silent, haptics-only experience).
- **Movable Canvas Stickers:** Drop transparent photo cutouts onto an active drawing without erasing existing strokes; drag to move, drag the bottom-right corner handle to scale and rotate, use the floating Porcelain Gloss sticker bar (**Duplicate**, **Bring to front**, **Delete**, **Done**), and doodle or erase freely on top of stickers.

### Local animation suite
- Mutually exclusive bottom **Animation Dock** with 3 clean tabs:
  - **Flipbook:** Multi-frame timeline across layers (add, duplicate, delete frames), onion skinning, and looping playback (`1–24 fps`).
  - **Replay:** Sequential stroke replay with play/pause, scrubber, and restart.
  - **Motion:** 6 stackable local stroke effects (**Dance**, **Swim**, **Sparkle**, **Twirl**, **Bounce**, **Rainbow**) that animate the full drawing or a lasso selection.

### Photo Cutout Studio & Passport Photo Studio
- **AR Sticker & Photo Cutout Studio** (dedicated route accessible from Gallery and Canvas): Capture or import a photo, isolate subjects on-device via **Auto cutout** (ML Kit Subject Segmentation) or **Trace manually** (hybrid smart lasso with cosine edge feathering), and enter the interactive **Live AR Sticker Camera** (back world camera or front selfie camera). Place multiple cutouts in the same live camera scene; drag to position, pinch to zoom (`25%–400%`), two-finger twist or slider-dial to rotate (`-180°–+180°`), flip horizontally, apply on-device sticker looks (**Natural**, **Vinyl** crisp white die-cut outline, **Glow** aura, **Ghost** double-exposure), toggle 3D ground shadows, blend opacity, sketch AR doodles over the scene, and snap composite AR photos (with optional `3s`/`5s` self-timer) to **Save to Photos** or **Paint in Canvas** — or drop transparent cutouts directly onto your active drawing as movable stickers.
- **Passport Photo Studio** (dedicated route accessible from Gallery and Canvas): Guided live CameraX capture with transparent oval/eye/shoulder alignment overlay and 5-second auto-capture hold (or gallery import). Uses single-pass on-device ML Kit background replacement to generate all 3 official formats simultaneously — **2 × 2 in (`51 × 51 mm`)**, **35 × 45 mm**, and **Digital (`630 × 810 px`)** — under a strict **2 MB** JPEG limit, with 3 clean adjustment tabs (`Size & BG`, `Lighting`, `Details`), Auto-enhance, framing guidance, posing guide, batch save to `Pictures/Drawingo`, and **Open in canvas**.

### Projects gallery & export
- Pure White Projects Gallery backed by a local Room database (`v8`, non-destructive migrations with cascading foreign keys for layers, strokes, and movable canvas stickers, plus R8-safe `@SerializedName` stroke serialization).
- Quick-Create glossy action strip (**New canvas**, **From photo**, **Cutout Studio**, **Passport Studio**), auto-save (`750 ms` debounce + immediate save on `onStop`), auto-restore of the latest project on launch, and per-project **Rename** & **Delete** (with local file cleanup).
- Async off-main-thread flattened **PNG** and **JPEG** export to `Pictures/Drawingo` with Toast confirmation and live/export fill-hole parity (`EVEN_ODD`).

## Data and privacy status
- 100% local-first: `AndroidManifest.xml` declares no `INTERNET` permission, `allowBackup="false"`, and `usesCleartextTraffic="false"`. No accounts, analytics, ads, or cloud uploads.
- Optional `CAMERA` permission is used strictly on-device for the guided Passport Camera and Photo Cutout live preview; on-device ML Kit Subject Segmentation is provisioned via Google Play Services.
- See [privacy-policy.md](privacy-policy.md) for the aligned user disclosure.

## Technical overview
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, CameraX, and unbundled ML Kit Subject Segmentation.
- Design system tokens and reusable glossy components live in `app/src/main/java/com/example/drawingo/theme/` and `app/src/main/java/com/example/drawingo/designsystem/components/glossy/`.
- Related docs: [AI_COWORKER_GUIDE.md](AI_COWORKER_GUIDE.md), [privacy-policy.md](privacy-policy.md), [Drawingo Feature Plan.md](Drawingo%20Feature%20Plan.md).
