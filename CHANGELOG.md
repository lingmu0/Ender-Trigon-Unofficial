# 1.0.4 | Minecraft 1.21.1 Fabric

- Fixed a fight loop where the dragon could keep firing breath and fail to follow up. With the crystals gone, a clear shot starts a targeted strafe that can lead to a custom attack.
- Fixed airborne charge-up being interrupted by the vanilla perch damage limit when the dragon has low maximum health.
- Added optional Savage Ender Dragon compatibility. Trigon uses the landing approach with Savage installed so its crystal, mob spawn, and difficulty mechanics can track a normal landing.

# 1.0.3 | Minecraft 1.21.1 Fabric

- Added the client option `useCustomDragonModel`. Turn it off to render the vanilla adult Ender Dragon.
- Placed Baby Dragon Eggs hatch for their placer. Right-clicking an unclaimed egg claims it without teleporting or restarting its hatch countdown. A falling egg carries its hatch data.
- If the baby dragon cannot spawn, the egg stays in place and retries. The egg is removed after the dragon successfully joins the world.

[Tamed hatching report](https://github.com/lingmu0/Ender-Trigon-Unofficial/issues/1) · [Hatching crash report](https://github.com/lingmu0/Ender-Trigon-Unofficial/issues/3)

# 1.0.1 — Minecraft 1.21.1 Fabric

- Port the three-headed dragon, custom combat phases, dragon flame, baby dragon egg/companion and dragon horn to 1.21.1 Fabric.
- Adapt loader registration, configuration, resources and version-specific Minecraft APIs.
- Include static Mixin bytecode verification in the build.

Validation: compilation, packaging, resource checks and Mixin bytecode checks. Minecraft was not launched; in-game and multiplayer behavior remain unverified. This is a beta port.
