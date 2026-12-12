[![](https://cf.way2muchnoise.eu/title/1011434.svg)![](http://cf.way2muchnoise.eu/versions/1011434.svg)![](https://cf.way2muchnoise.eu/full_1011434_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/anitexlib)[![](https://img.shields.io/badge/AGNYA--License-blue)](https://github.com/SashaKYotoz/AniTexLib/blob/master/LICENSE)[![](https://img.shields.io/discord/1155188824360624148?color=Green&label=Discord&logo=Discord&style=flat-square)](https://discord.gg/vjyzphNywy)

# About

A light-weight library mod for Minecraft 1.19+, providing API for texture animations and tweaks for custom particle types and fx.

<hr>

Since AniTexLib v1.0, project was repacked into multiloader project with reconstructed guide on workflow with this library:
[Wiki](https://github.com/SashaKYotoz/AniTexLib/wiki)

## Contributing

AniTexLib is open to contributions: bug fixes, new effects, particles, ports, docs and wiki edits are all welcome.

- Found a bug or want a feature? [Open an issue](https://github.com/SashaKYotoz/AniTexLib/issues).
- Want to code? Fork the repo, branch from `main` (1.20.1) or `1.21.1`, and open a pull request.

## What's new in 1.1.0

Boss and visual effects from Unseen World, available to any mod on (Neo)Forge and Fabric. Everything is client-only except particle shapes.

**FX geometry and composites** ([Wiki: FX Rendering](https://github.com/SashaKYotoz/AniTexLib/wiki/FX-Rendering), [Entity FX](https://github.com/SashaKYotoz/AniTexLib/wiki/Entity-FX))
```java
EntityFxRegistry.register(MyBoss.class, (context, boss) ->
        FxEffects.shockwave(context.consumer(), context.pose(), new Vec3(0, 0.08, 0), boss.impactAge(context.partialTick()), FxEffects.ShockwaveStyle.of(5.0F, 0x9B4DFF)));
```

**Motion trails** ([Wiki: Motion Trails](https://github.com/SashaKYotoz/AniTexLib/wiki/Motion-Trails))
```java
EntityTrails.play(player, SwingArcs.SPIN_CCW, TrailStyle.tint(0xC8102E));
```

**Render layers and beams** ([Wiki: Render Layers](https://github.com/SashaKYotoz/AniTexLib/wiki/Render-Layers))
```java
this.addLayer(new GlowingPartsLayer<>(this, GLOW_TEXTURE));
        this.addLayer(OutlineLayer.owned(this, 0xFFA500));
```

**Screen overlays** ([Wiki: Screen Overlays](https://github.com/SashaKYotoz/AniTexLib/wiki/Screen-Overlays))
```java
ScreenOverlays.register(VIGNETTE, (minecraft, partialTick) -> myStatus(minecraft.player) * 0.1F);
```

**Particle shapes and new particles** ([Wiki: Particle Shapes](https://github.com/SashaKYotoz/AniTexLib/wiki/Particle-Shapes), [Particles](https://github.com/SashaKYotoz/AniTexLib/wiki/Particles))
```java
ParticleShapes.ring(level, ParticleColors.dust(0xFFC83D, 1.0F), center, 3.0D, 48, 0.05D, 0.0D);
        level.addParticle(GroundFlashParticleOption.of(0xFF5030), x, y + 0.1, z, 0, 0, 0);
        ParticleShapes.ring(level, BurstLikeParticleOption.of(0xFFC83D), center, 0.5D, 16, 0.35D, 0.05D);
```

In a development environment, `/anitexlib fx`, `/anitexlib trail` and `/anitexlib particles` preview all of the above ([Wiki: Developer Commands](https://github.com/SashaKYotoz/AniTexLib/wiki/Developer-Commands)).

## Authors

[SashaKYotoz](https://www.github.com/sashakyotoz)