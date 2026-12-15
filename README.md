# MaliBoost 1.0.0

**Minecraft Java 1.20.1 · Fabric · Android / Mali-G57**

MaliBoost is a client-side performance utility designed to preserve the game's visual output and coexist with Sodium, Iris, Lithium, FerriteCore, C2ME, and Entity Culling.

## Included in 1.0.0

- Requests a slightly elevated Java priority for Minecraft's client/game thread (default priority 7 of 10).
- Reapplies the requested priority every 10 seconds if another component changes it.
- Does not force V-Sync, change the FPS cap, lower render distance, remove entities/particles, disable animations, or alter textures/lighting.
- Includes a low-overhead frame callback monitor with average frame interval, estimated 1% low proxy, and hitch count.
- Press F8 to toggle the performance HUD.

## Configuration

After first launch, edit `.minecraft/config/maliboost.properties`:

```properties
client-thread-priority=7
frame-monitor=true
```

Valid Java thread priorities are 1–10. Default 7 is intentionally moderate; higher values are not automatically faster and can starve other threads. Restart Minecraft after changing the priority.

## Important limitations

A Fabric mod cannot directly control Android SurfaceFlinger or the OpenLTW EGL buffer-swap pipeline. The HUD measures Minecraft's render callback intervals, not physical display presentation. This release does not claim to fix presentation pacing or guarantee a specific FPS increase. The thread-priority adjustment is a conservative scheduling optimization; its benefit depends on the Android runtime and device load.

## Compatibility

Client-side only. Intended for Minecraft 1.20.1, Java 17, Fabric Loader 0.15+, and Fabric API 0.92.2+1.20.1. It does not replace the optimizations provided by Sodium, Lithium, Starlight, FerriteCore, C2ME, Entity Culling, or Iris.

## Build

```bash
gradle --no-daemon clean build
```

The distributable JAR is in `build/libs/`.
