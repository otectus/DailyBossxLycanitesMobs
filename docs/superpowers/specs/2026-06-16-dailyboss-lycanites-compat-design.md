# DailyBoss × Lycanites Mobs — Compatibility Module Design

**Date:** 2026-06-16
**Status:** Approved for planning

## Goal

Make the three Lycanites Mobs group bosses fully compatible with the **DailyBoss**
mod (`pladailyboss`, Forge 1.20.1) so they appear in the daily-boss rotation,
first-kill unlock system, encounter/leash handling, and Treasure Bag rewards —
delivered as a standalone Forge compatibility mod that mirrors DailyBoss's
existing sub-mods (Cataclysm, Iron's Spellbooks, etc.).

## Scope

In scope — the three `IGroupBoss` bosses only:

| Boss | Entity ID | Entity class |
|---|---|---|
| Rahovart | `lycanitesmobs:rahovart` | `com.lycanitesmobs.core.entity.creature.demon.EntityRahovart` |
| Asmodeus | `lycanitesmobs:asmodeus` | `com.lycanitesmobs.core.entity.creature.aberration.EntityAsmodeus` |
| Amalgalich | `lycanitesmobs:amalgalich` | `com.lycanitesmobs.core.entity.creature.undead.EntityAmalgalich` |

Out of scope: lesser Lycanites mobs, elemental/rare variants as separate
entries, dungeon mini-bosses. (Possible future work.)

## How DailyBoss integrations work (context)

- A boss is registered by dropping a JSON file at
  `data/pladailyboss/dailyboss/<namespace>/<boss>.json` inside any mod's
  resources. DailyBoss's reload listener loads them and gates availability on
  `ModList.isLoaded("<namespace>")`.
- `BossLootData` schema fields (all optional): `loot_table` (string or list),
  `nbt` (entity NBT compound), `phases` (multi-phase *entity swaps*), `is_water`,
  `encounter_timeout_ms`, `disable_mob_loot`, `custom_loot`, `loot_table_rolls`
  (default 5), `custom_loot_rolls` (default 2).
- A `KeyEntity` (ritual stone) spawns the chosen boss via `processMob(...)`.
  Spawn path branches on `nbt`: **non-empty `nbt`** → `EntityType.loadEntityRecursive`
  (NBT load path, `onFirstSpawn` NOT invoked); **empty `nbt`** → `MobSpawnType.COMMAND`
  spawn (`finalizeSpawn` → `onFirstSpawn` runs).
- `KeyEntity` leashes the boss back if it wanders >30 blocks from the stone.
- Sub-mods extend behavior via a mixin into `KeyEntity.processMob` at `TAIL`
  (see `DailyBoss_Cataclysm`'s `KeyEntityMixin`).
- Client GUI (`BossScreen`) shows a poster per boss at
  `assets/pladailyboss/textures/gui/entity_posters/<ns>/<boss>/<boss>_{enabled,disabled,missing}.png`
  (1414×2000). Missing textures fall back to a generic `not_found` card — posters
  are polish, not load-bearing.

## Key technical finding: arena anchoring

From the Lycanites source (`BaseCreatureEntity`, branch `1.20.1-dev`):

- All three bosses have a single `arenaCenter` (`BlockPos`) field with
  `getArenaCenter()` / `setArenaCenter(BlockPos)` / `hasArenaCenter()`.
- **Rahovart** and **Amalgalich** snap their X/Z to `arenaCenter` *every tick* —
  they are effectively **immobile pillar bosses**. **Asmodeus** roams a 60-block
  `ArenaNodeNetworkGrid` built around its arena center.
- On normal first spawn, `onFirstSpawn` self-assigns `arenaCenter` to the spawn
  position — but only on the `finalizeSpawn` path, so anchoring is unreliable
  when spawned via NBT. Therefore arena anchoring **must be set at runtime in the
  mixin**, not from JSON.
- Bosses never despawn (`canDespawnNaturally()` returns false when
  `creatureInfo.isBoss()` — true for all three). `ForceNoDespawn`/`setPersistenceRequired()`
  is belt-and-suspenders only.
- Phases are **health-driven internal** (`battlePhase` 0/1/2 at 60%/20% HP), not
  entity swaps → DailyBoss `phases` field is NOT used.
- Variants (Lux/Dark/Verdant/Azure/Russet/Ashen) are set via `"Variant"` byte
  (and `"Subspecies"` byte) NBT / `applyVariant(int)`. We spawn **base form**
  (no variant NBT) by default.
- Full heal idiom: `entity.setHealth(entity.getMaxHealth())`.

## Design

A standalone Forge 1.20.1 mod `DailyBoss_LycanitesMobs` (mod id
`dailyboss_lycanitesmobs`), structurally identical to `DailyBoss_Cataclysm`.

### Component 1 — Gradle/Forge scaffold (mechanical)

Copy Cataclysm's scaffold, retargeted:

- `gradle.properties`: `mod_id=dailyboss_lycanitesmobs`,
  `mod_name=Daily Boss x Lycanites Mobs`, `mod_group_id=com.pla.dailyboss_lycanitesmobs`,
  `mod_description`, version `1.0`; same MC/Forge/parchment versions.
- `build.gradle`: same as Cataclysm; `archivesName = "DailyBoss-LycanitesMobs-1.20.1"`;
  mixin refmap `dailyboss_lycanitesmobs.mixins.refmap.json`; dependencies =
  forge + DailyBoss (`curse.maven:daily-boss-1297381:7880476`) + Lycanites Mobs
  (`curse.maven:lycanites-mobs-224770:8154432`, the 1.20.1 alpha 0.9.0 build).
- `settings.gradle`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*` — copied verbatim.
- `META-INF/mods.toml`: depends on `forge`, `minecraft`, `pladailyboss` `[1.6,)`,
  `lycanitesmobs` `[0,)`.
- `pack.mcmeta`, main mod class `DailyBoss_LycanitesMobs.java` (empty lifecycle,
  same as Cataclysm), `dailyboss_lycanitesmobs.mixins.json`.

### Component 2 — Boss JSON definitions

`data/pladailyboss/dailyboss/lycanitesmobs/{rahovart,asmodeus,amalgalich}.json`.

Each:
- `loot_table`: high-tier vanilla chest tables themed to the boss (Nether/End/
  ancient-city flavor), in the spirit of Cataclysm's loot sourcing. Tuned per boss.
- `encounter_timeout_ms`: generous window for a 4000-HP fight (proposed 600000 = 10 min).
- `nbt`: `{ "ForceNoDespawn": 1b }` (belt-and-suspenders). No `Variant`/`Subspecies`
  (base form). No `ArenaX/Y/Z` (set at runtime by mixin). No `phases`, no `is_water`.

  Note: including `nbt` forces the NBT load path (skipping `onFirstSpawn`), which
  is fine and intended — the mixin sets arena state explicitly regardless of path.

### Component 3 — `KeyEntityMixin`

`@Mixin(KeyEntity.class)`, `@Inject(method="processMob", at=@At("TAIL"))`, mirroring
Cataclysm. For the spawned `mob`:

- `EntityRahovart` / `EntityAmalgalich` → `setArenaCenter(self.blockPosition())`
  (anchor at the ritual stone — their natural stationary design; leash never triggers).
- `EntityAsmodeus` → `setArenaCenter(null)` (free-roam; contained by DailyBoss's
  existing 30-block leash; avoids the 60-block grid fighting the leash).
- All three → `setPersistenceRequired()` and `setHealth(getMaxHealth())`.

Imports reference the three Lycanites entity classes; mixin compiled against the
CurseMaven Lycanites dependency (`remap = false`, like Cataclysm).

### Component 4 — Placeholder poster textures

Programmatically generate 1414×2000 PNGs per boss: `_enabled` and `_disabled`
variants (the `_missing` state uses the core `not_found` fallback). Each shows the
boss name and an element-themed background (Rahovart=Nether/red, Asmodeus=azure,
Amalgalich=undead/green), clearly a placeholder, to be swapped for real art later.

Paths:
`assets/pladailyboss/textures/gui/entity_posters/lycanitesmobs/<boss>/<boss>_{enabled,disabled}.png`

## Error handling / edge cases

- If Lycanites isn't installed, DailyBoss marks the entries `NOT_INSTALLED` and
  greys them out — no crash (existing behavior).
- The mixin guards `self.level() instanceof ServerLevel` and uses `instanceof`
  per entity, so non-Lycanites spawns are untouched.
- `remap = false` on the mixin since Lycanites methods are not SRG-mapped.

## Testing / verification

- Build: `./gradlew build` produces the jar without errors (mixin compiles
  against Lycanites + DailyBoss deps).
- In-game (manual, post-build): with DailyBoss + Lycanites installed, the three
  bosses appear in the boss GUI with placeholder posters; force-spawn each via
  `/pladailyboss spawn lycanitesmobs:rahovart` (etc.); confirm Rahovart/Amalgalich
  fight at the stone, Asmodeus roams but is leashed, all three don't despawn, and
  Treasure Bag drops on kill.

## Out of scope / future work

- Real poster art.
- Variant-specific entries (Lux/Dark/etc.) via `Variant` NBT.
- Lycanites-native loot (treasure items) via `custom_loot`.
- Additional Lycanites bosses/mini-bosses.
