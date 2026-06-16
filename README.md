# Daily Boss × Lycanites Mobs

A compatibility add-on that registers **Lycanites Mobs'** three group bosses as
[**Daily Boss**](https://www.curseforge.com/minecraft/mc-mods/daily-boss)
(`pladailyboss`) daily-boss encounters — complete with arena-aware spawning,
loot, and selection-screen posters.

Built as a standalone Forge 1.20.1 mod, structured identically to Daily Boss's
other compatibility sub-mods (Cataclysm, Iron's Spellbooks, …). It contains no
gameplay code of its own beyond a single mixin — bosses are declared as datapack
JSON that Daily Boss loads automatically.

## Bosses

| Boss | Entity ID | Type / Element | Spawn behavior under Daily Boss |
|---|---|---|---|
| **Rahovart** | `lycanitesmobs:rahovart` | Demon · Nether | Anchored at the ritual stone (stationary arena boss) |
| **Asmodeus** | `lycanitesmobs:asmodeus` | Aberration · Azure | Free-roams, contained by Daily Boss's 30-block leash |
| **Amalgalich** | `lycanitesmobs:amalgalich` | Undead · Nether | Anchored at the ritual stone (stationary arena boss) |

All three are summoned at full health, flagged to never despawn, and drop a
high-tier vanilla Treasure Bag loot table (Nether/End/ancient-city themed) on
death, in addition to their normal Lycanites drops.

### Why the mixin?

Rahovart and Amalgalich snap to an internal "arena center" every tick (they're
designed as immobile pillar bosses); Asmodeus roams a 60-block arena-node grid
built from that center. Because Daily Boss spawns bosses via an NBT load path,
the entities' own `onFirstSpawn` arena self-assignment is skipped — so the mixin
(`KeyEntityMixin`, injected at `KeyEntity.processMob` TAIL) sets each boss's arena
center, persistence, and health explicitly. Rahovart/Amalgalich get pinned to the
stone; Asmodeus gets its arena center cleared so Daily Boss's leash governs it.

## Requirements

- Minecraft 1.20.1, Forge 47.3.0+
- [Daily Boss](https://www.curseforge.com/minecraft/mc-mods/daily-boss) (`pladailyboss`)
- **Lycanites Mobs 1.20.1 alpha `0.9.0`** (namespace `lycanitesmobs`)

## Building

```bash
cd DailyBoss_LycanitesMobs
./gradlew build      # output: build/libs/DailyBoss-LycanitesMobs-1.20.1-1.0.jar
```

The build needs network access on first run to fetch the Forge toolchain and the
CurseMaven dependencies (Daily Boss + Lycanites Mobs).

### Lycanites dependency coordinate

The mixin compiles against the Lycanites Mobs jar, pinned in
`DailyBoss_LycanitesMobs/build.gradle` to the **1.20.1 alpha 0.9.0** build:

```groovy
implementation fg.deobf("curse.maven:lycanites-mobs-224770:8154432")
```

- Project id **224770** (slug `lycanites-mobs`); file id **8154432** = the
  1.20.1 alpha 0.9.0 release. (The project's *stable* CurseForge releases are
  still 1.16.5; the 1.20.1 line is the alpha that matches the GitLab
  `Lycanite/LycanitesMobs` `1.20.1-dev` branch.)
- If you target a different 1.20.1 build, change the file id — the entity class
  paths the mixin imports
  (`com.lycanitesmobs.core.entity.creature.{demon.EntityRahovart,
  aberration.EntityAsmodeus, undead.EntityAmalgalich}` and
  `com.lycanitesmobs.core.entity.base.BaseCreatureEntity`) must match the jar.

## Selection-screen posters

The boss posters are **1414×2000** PNGs at the paths below. Replace them anytime
(the `_missing` state falls back to Daily Boss's generic card automatically):

```
src/main/resources/assets/pladailyboss/textures/gui/entity_posters/lycanitesmobs/
  rahovart/rahovart_{enabled,disabled}.png
  asmodeus/asmodeus_{enabled,disabled}.png
  amalgalich/amalgalich_{enabled,disabled}.png
```

`_enabled` shows after the boss is first defeated; `_disabled` before.

## Design & plan

See `docs/superpowers/specs/2026-06-16-dailyboss-lycanites-compat-design.md` and
`docs/superpowers/plans/2026-06-16-dailyboss-lycanites-compat.md`.
