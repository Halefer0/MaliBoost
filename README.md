# MaliBoost

**Alpha 1 · Minecraft Java 1.17.1 · Fabric · Android / Mali-G57**

MaliBoost is a client-side performance toolkit. It is designed to complement existing optimization mods and preserve the game's visual quality.

## Alpha 1

This first usable build provides:

- Runtime detection of common optimization mods to avoid overlapping implementations.
- A lightweight performance HUD showing FPS, average frame time, and Java heap usage.
- F8 toggles the HUD on and off.
- A GitHub Actions build that produces a downloadable JAR artifact.

**Important:** Alpha 1 is a measurement and compatibility baseline. It does not yet claim or apply an FPS-boosting patch. The HUD lets us measure the tablet's real bottlenecks before choosing optimizations instead of adding risky changes that reduce visual quality or break mod compatibility.

## Installation

1. Install Fabric Loader for Minecraft 1.17.1.
2. Install Fabric API for 1.17.1.
3. Download the MaliBoost JAR from the repository's GitHub Actions artifact.
4. Put the JAR in the instance's `mods` folder.

## HUD

Press **F8** to show or hide the overlay.

- FPS: frames rendered during the last measurement interval.
- Frame: average frame time in milliseconds during that interval.
- Heap: currently used Java heap relative to the configured maximum.

## Compatibility

MaliBoost detects Sodium, Lithium, Starlight, Phosphor, FerriteCore, C2ME, Entity Culling, Iris, Indium, Enhanced Block Entities, and Dynamic FPS.

Detection is informational. Alpha 1 does not replace or patch those mods.

## Build

Requires JDK 17 and Gradle 8.6.

```bash
gradle build
```

The distributable JAR is generated in `build/libs/`.

## Next

The next optimization will be selected from measurements and implemented as an isolated, compatibility-aware patch. Textures, lighting, particles, animations, render distance, and resolution are not to be reduced as a shortcut.
