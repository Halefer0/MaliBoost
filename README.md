# MaliBoost

**Alpha 2 · Minecraft Java 1.17.1 · Fabric · Android / Mali-G57**

MaliBoost is a client-side performance toolkit designed to complement existing optimization mods while preserving visual quality.

## Alpha 2 — frame pacing diagnostics

- Adds a rolling 120-frame timing history.
- Shows average render-callback interval, estimated 1% low, and hitch count.
- Uses a fixed-size history buffer and avoids creating objects on every frame.
- Keeps the HUD text cached and updates it once per second.
- F8 toggles the HUD.

**Important limitation:** the Java Fabric HUD can measure intervals between Minecraft HUD render callbacks, but it cannot observe the exact time each buffer is presented by Android SurfaceFlinger. It therefore cannot guarantee that the visible display cadence is smooth. Android's official Frame Pacing (Swappy) requires native integration around the EGL buffer-swap call; a normal Fabric Java mod cannot safely replace that pipeline from the HUD callback. We do not force VSync or change the user's frame cap because that can increase input latency or conflict with the launcher.

## What the HUD means

- **FPS:** render callbacks counted during the latest one-second sample.
- **ms:** average interval between recent render callbacks.
- **1% low:** estimated low-end rate from the slowest 1% of the rolling frame intervals.
- **Hitches:** intervals longer than 25 ms during the latest sample.
- **Heap:** Java heap usage relative to the configured maximum.

These are render-thread diagnostics, not Android-presented-frame measurements.

## Installation

1. Use Fabric Loader for Minecraft 1.17.1.
2. Install Fabric API for 1.17.1.
3. Put the MaliBoost JAR in the instance's `mods` folder.

## Compatibility

MaliBoost detects Sodium, Lithium, Starlight, Phosphor, FerriteCore, C2ME, Entity Culling, Iris, Indium, Enhanced Block Entities, and Dynamic FPS. Alpha 2 does not duplicate their rendering or simulation patches.

## Build

Requires JDK 17 and Gradle 8.6.

```bash
gradle build
```

Textures, lighting, particles, animations, render distance, simulation, and resolution are not reduced as a shortcut.
