# MaliBoost

**Minecraft Java 1.17.1 · Fabric · Android / Mali-G57**

MaliBoost is a client-side performance project focused on improving CPU and GPU efficiency without deliberately lowering visual quality.

## Current status

Version 0.1.0 is the project foundation: Fabric initialization, runtime detection of common optimization mods, and a Gradle build pipeline. **No performance optimization is active yet.** The goal is to establish a reliable build and compatibility baseline before adding mixins.

## Design rules

- Preserve textures, lighting, particles, animations, render distance, resolution, and other visual settings.
- Keep each optimization isolated so it can be disabled independently.
- Detect existing optimization mods before implementing overlapping behavior.
- Avoid replacing whole renderer or world classes.
- Prefer small, version-specific hooks with clear compatibility boundaries.
- Never claim an FPS gain without a repeatable before/after test.

## Compatibility

Target: Minecraft 1.17.1 with Fabric Loader. Startup detection includes Sodium, Lithium, Starlight, FerriteCore, C2ME, Entity Culling, Iris, Indium, Enhanced Block Entities, and Dynamic FPS.

Detection is informational at this stage; it is not yet a guarantee of integration with every mod.

## Build

Requires JDK 17 and Gradle 8.6.

```bash
gradle build
```

The distributable JAR is generated in `build/libs/`.

## Roadmap

1. Establish a reproducible performance baseline.
2. Add diagnostics for frame time, tick time, memory pressure, and loaded optimization mods.
3. Implement isolated optimizations only where profiling identifies real overhead.
4. Test with vanilla Fabric and common optimization combinations.
5. Benchmark on the target Android/Mali device before publishing performance claims.
