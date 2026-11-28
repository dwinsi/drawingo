# Drawingo Object & AR Feature Specification

## Overview

**Drawingo Object** is a local-first Augmented Reality (AR) feature that allows users of all ages to snap a photo of any real-world item (a toy, stuffed animal, paper origami, coffee mug, or pet), automatically isolate it from its background using on-device Machine Learning, paint or doodle over it in Drawingo's canvas, and spawn it into their real room in AR with interactive motion and sounds.

This document outlines the product direction, user experience flow, technical architecture, privacy safeguards, and binary size optimization strategy for **Drawingo Object** and the broader Drawingo AR suite.

---

## Core Product & Privacy Principles

1. **100% Local-First & Private:** Camera frames, captured object bitmaps, and spatial anchors never leave the user's device. No cloud APIs, no network uploads, and no analytics.
2. **Calm, Recreational Focus:** Keeps drawing and creative customization at the heart of the experience. No score tracking, timer pressure, or forced sharing.
3. **Hardware Accessibility (`arOptional`):** ARCore is declared as optional in `AndroidManifest.xml`. Devices without ARCore support can still capture and customize 2D cutout stickers in standard Drawingo canvas mode without crashing or blocking installation on Google Play.
4. **Zero Bloat App Delivery:** Uses unbundled Google Play Services model delivery and Android App Bundles (`.aab`) to keep base download size impact under ~5–7 MB.

---

## User Experience Flow (Step-by-Step)

```
┌─────────────────┐      ┌─────────────────────────┐      ┌───────────────────────┐      ┌────────────────────────┐
│  1. Photo Snap  │ ───► │  2. On-Device Cutout    │ ───► │ 3. Draw & Customize   │ ───► │ 4. AR Placement & Play │
│ (Camera/Gallery)│      │(ML Kit Subject Segment) │      │ (Drawingo Canvas Dock)│      │  (ARCore + Magic Anim) │
└─────────────────┘      └─────────────────────────┘      └───────────────────────┘      └────────────────────────┘
```

### 1. Photo Capture
- Users tap the **Drawingo Object** button in the canvas action rail or gallery screen.
- Users capture a picture of a physical object via system camera intent or select an image from the local photo picker.

### 2. On-Device Subject Isolation (Cutout)
- Google ML Kit Subject Segmentation processes the image locally in ~50ms.
- Background pixels are automatically stripped away, outputting a high-resolution PNG bitmap with transparent background.

### 3. Creative Canvas Overlay
- The isolated object opens on Drawingo's canvas as a distinct layer.
- Users can draw over the real object using Drawingo's suite of creative tools:
  - Add watercolor patterns, crayon textures, or glowing neon accents.
  - Draw superhero capes, funny hats, or magic sparkle effects.
  - Apply stroke replay or multi-frame flipbook animations to parts of the object.

### 4. AR World Placement & Interaction
- User taps **Place in AR**.
- ARCore detects horizontal surfaces (floors, desks, tables) or vertical surfaces (walls).
- User taps a surface to drop their customized **Drawingo Object** into the real world.
- **Rendering Modes:**
  - *Billboard Standee:* Crisp 2D upright cutout.
  - *3D Plushie Puff / Cardboard Extrusion:* Soft 3D volumetric extrusion giving the object physical thickness.
- **Magic Motion & Sound:**
  - Apply Drawingo's **Magic Motion** paths: *Bounce*, *Float/Fly*, *Swim*, *Twirl*, or *Rainbow Wave*.
  - Tap the object in AR to trigger tap sound effects (via `SoundPool`) or jump animations.

---

## Technical Architecture & Dependencies

### Dependencies & Delivery Strategy

| Dependency | Purpose | Delivery Mode | Size Impact |
| :--- | :--- | :--- | :--- |
| `com.google.mlkit:subject-segmentation` | On-device background removal | Unbundled via Play Services | ~2 MB |
| `com.google.ar:core` | Motion tracking & surface anchoring | Play Services for AR bridge | ~1.5 MB |
| `io.github.sceneview:sceneview` (or Filament) | 3D / AR rendering engine | App Bundle (`.aab`) per-ABI | ~3.5 MB |

### Android Manifest Setup

```xml
<!-- Optional AR feature declaration -->
<uses-feature android:name="android.hardware.camera.ar" android:required="false" />

<application>
    <!-- Mark ARCore as optional -->
    <meta-data
        android:name="com.google.ar.core"
        android:value="optional" />

    <!-- Download ML Kit Subject Segmentation model on demand -->
    <meta-data
        android:name="com.google.mlkit.vision.DEPENDENCIES"
        android:value="segment" />
</application>
```

### Data Model & Persistence

Captured objects and spatial metadata are stored locally in Room:

```kotlin
@Entity(tableName = "drawingo_objects")
data class DrawingoObjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val originalImagePath: String,
    val cutoutImagePath: String,
    val drawingLayerPath: String,
    val isExtruded3D: Boolean = false,
    val motionType: String = "NONE", // BOUNCE, SWIM, FLOAT, TWIRL
    val soundEffectId: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
```

---

## Broader Drawingo AR Suite Roadmap

While **Drawingo Object** is the primary flagship feature, the underlying ARCore architecture enables three complementary local AR features:

1. **🖼️ AR Paper Tracing Desk:** Anchor digital sketches onto physical paper on a desk with opacity controls, allowing kids and artists to trace onto physical paper with real pencils.
2. **🏛️ AR Wall Gallery:** Hang saved Drawingo canvas projects in 3D framed displays on physical room walls using vertical plane detection.
3. **🌌 3D Air Drawing:** Draw continuous 3D glowing neon or watercolor ribbon strokes in physical space using phone motion or depth planes.

---

## Implementation Milestones

### Phase 1: Local Cutout & Canvas Integration
- Add ML Kit Subject Segmentation dependency (unbundled).
- Build the `DrawingoObjectProcessor` service to isolate image backgrounds into transparent Bitmaps.
- Integrate cutout bitmaps as a top layer inside Drawingo's existing `DrawingCanvas` Compose view.

### Phase 2: ARCore Setup & Surface Placement
- Configure `arOptional` manifest metadata and runtime AR permission checks.
- Integrate `ArSceneView` / Sceneview Compose wrapper.
- Implement plane detection and surface anchoring (`AnchorNode`) to place 2D standees on real floor/table planes.

### Phase 3: Extrusion & Magic Motion Interop
- Implement procedural 3D polygon extrusion for "Pillowy / Cardboard" depth mode.
- Wire Drawingo's existing `MagicMotion` engine into AR node frame transforms.
- Add tap interaction raycasting with `SoundPool` sound triggers.
