# DailyBoss × Lycanites Mobs Compatibility — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship a standalone Forge 1.20.1 mod `DailyBoss_LycanitesMobs` that registers Rahovart, Asmodeus, and Amalgalich as DailyBoss daily-boss entries with tuned arena behavior, loot, and placeholder posters.

**Architecture:** Mirror the existing `DailyBoss_Cataclysm` sub-mod exactly — a thin Forge mod whose value is (a) datapack JSON boss definitions under `data/pladailyboss/dailyboss/lycanitesmobs/`, (b) a `KeyEntityMixin` that sets each Lycanites boss's arena center / persistence / health at spawn time, and (c) GUI poster textures. No core DailyBoss changes.

**Tech Stack:** Java 17 (toolchain), MinecraftForge 1.20.1 (47.3.0), SpongePowered Mixin, ForgeGradle, Parchment mappings, Pillow (poster generation).

**Verification model:** This is a datapack + mixin + resource artifact, not testable business logic. "Tests" = structural verification (valid JSON, correct resource paths, mixin references matching the researched Lycanites API, internally consistent gradle config) plus a best-effort `./gradlew build`. The build requires network access to fetch the JDK 17 toolchain, the DailyBoss jar, and the installed Lycanites 1.20.1 jar from CurseMaven; where those are unavailable, structural verification is authoritative.

**Reference module:** `/home/joshua/Documents/GitHub/DailyBoss/DailyBoss_Cataclysm` (copy its scaffold).
**Researched Lycanites API source:** `Lycanite/LycanitesMobs` GitLab branch `1.20.1-dev` (see design doc).

---

## File structure (all paths relative to repo root `DailyBossxLycanitesMobs/`)

Working module dir: `DailyBoss_LycanitesMobs/`

```
DailyBoss_LycanitesMobs/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew, gradlew.bat
├── gradle/wrapper/{gradle-wrapper.jar,gradle-wrapper.properties}
└── src/main/
    ├── java/com/pla/dailyboss_lycanitesmobs/
    │   ├── DailyBoss_LycanitesMobs.java        # empty lifecycle main class
    │   └── mixins/KeyEntityMixin.java          # arena/persistence/health setup
    └── resources/
        ├── META-INF/mods.toml
        ├── pack.mcmeta
        ├── dailyboss_lycanitesmobs.mixins.json
        ├── data/pladailyboss/dailyboss/lycanitesmobs/
        │   ├── rahovart.json
        │   ├── asmodeus.json
        │   └── amalgalich.json
        └── assets/pladailyboss/textures/gui/entity_posters/lycanitesmobs/
            ├── rahovart/{rahovart_enabled.png,rahovart_disabled.png}
            ├── asmodeus/{asmodeus_enabled.png,asmodeus_disabled.png}
            └── amalgalich/{amalgalich_enabled.png,amalgalich_disabled.png}
```

Also: `README.md` (root), documenting install + the Lycanites CurseMaven coordinate caveat.

---

### Task 1: Scaffold — copy & retarget gradle/Forge skeleton

**Files:**
- Create: `DailyBoss_LycanitesMobs/{build.gradle,gradle.properties,settings.gradle,gradlew,gradlew.bat}`
- Create: `DailyBoss_LycanitesMobs/gradle/wrapper/{gradle-wrapper.jar,gradle-wrapper.properties}`

- [ ] **Step 1:** Copy the Cataclysm module's gradle wrapper + scripts verbatim:

```bash
cd /home/joshua/Documents/GitHub/DailyBossxLycanitesMobs
SRC=/home/joshua/Documents/GitHub/DailyBoss/DailyBoss_Cataclysm
mkdir -p DailyBoss_LycanitesMobs/gradle/wrapper DailyBoss_LycanitesMobs/src/main/java/com/pla/dailyboss_lycanitesmobs/mixins
cp "$SRC/gradlew" "$SRC/gradlew.bat" DailyBoss_LycanitesMobs/
cp "$SRC/gradle/wrapper/gradle-wrapper.jar" "$SRC/gradle/wrapper/gradle-wrapper.properties" DailyBoss_LycanitesMobs/gradle/wrapper/
cp "$SRC/settings.gradle" DailyBoss_LycanitesMobs/
```

- [ ] **Step 2:** Write `gradle.properties` (retargeted from Cataclysm):

```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=false
minecraft_version=1.20.1
minecraft_version_range=[1.20.1,1.21)
forge_version=47.3.0
forge_version_range=[47,)
loader_version_range=[47,)
mapping_channel=parchment
mapping_version=2023.06.26-1.20.1
mod_id=dailyboss_lycanitesmobs
mod_name=Daily Boss x Lycanites Mobs
mod_license=All Rights Reserved
mod_version=1.0
mod_group_id=com.pla.dailyboss_lycanitesmobs
mod_authors=pla_is_me
mod_description=Compatibility between Daily Boss and Lycanites Mobs.
```

- [ ] **Step 3:** Write `build.gradle` — identical to Cataclysm's except `archivesName`, mixin refmap/config names, and dependencies (DailyBoss + Lycanites instead of Cataclysm). Full file content in Task 1 of execution. Key differences:
  - `base { archivesName = "DailyBoss-LycanitesMobs-1.20.1" }`
  - `mixin { add sourceSets.main, 'dailyboss_lycanitesmobs.mixins.refmap.json'; config 'dailyboss_lycanitesmobs.mixins.json' }`
  - dependencies: `implementation fg.deobf("curse.maven:daily-boss-1297381:7880476")` and `implementation fg.deobf("curse.maven:lycanites-mobs-224770:8154432")` (Lycanites 1.20.1 alpha 0.9.0)

- [ ] **Step 4 (verify):** `python3 -c "print(open('DailyBoss_LycanitesMobs/gradle.properties').read())"` shows retargeted ids; `grep -c dailyboss_lycanitesmobs DailyBoss_LycanitesMobs/build.gradle` ≥ 2.

---

### Task 2: Forge metadata + mixin config + main class

**Files:**
- Create: `DailyBoss_LycanitesMobs/src/main/resources/META-INF/mods.toml`
- Create: `DailyBoss_LycanitesMobs/src/main/resources/pack.mcmeta`
- Create: `DailyBoss_LycanitesMobs/src/main/resources/dailyboss_lycanitesmobs.mixins.json`
- Create: `DailyBoss_LycanitesMobs/src/main/java/com/pla/dailyboss_lycanitesmobs/DailyBoss_LycanitesMobs.java`

- [ ] **Step 1:** `mods.toml` — copy Cataclysm's, replacing the `dailyboss_cataclysm` dependency block label with `dailyboss_lycanitesmobs` and the `cataclysm` dependency with `lycanitesmobs`.
- [ ] **Step 2:** `pack.mcmeta` — verbatim copy (uses `${mod_id}`, `pack_format: 15`).
- [ ] **Step 3:** `dailyboss_lycanitesmobs.mixins.json` — copy Cataclysm's, retargeting `package` to `com.pla.dailyboss_lycanitesmobs.mixins` and `refmap` to `dailyboss_lycanitesmobs.mixins.refmap.json`.
- [ ] **Step 4:** Main class `DailyBoss_LycanitesMobs.java` — copy Cataclysm's main class, rename class + `MOD_ID = "dailyboss_lycanitesmobs"` + package.
- [ ] **Step 5 (verify):** `python3 -m json.tool` succeeds on `pack.mcmeta` and `dailyboss_lycanitesmobs.mixins.json`.

---

### Task 3: Boss JSON definitions

**Files:**
- Create: `.../data/pladailyboss/dailyboss/lycanitesmobs/{rahovart,asmodeus,amalgalich}.json`

- [ ] **Step 1:** `rahovart.json` (Nether-themed loot, 10-min timeout, no-despawn nbt):

```json
{
  "loot_table": [
    "minecraft:chests/bastion_treasure",
    "minecraft:chests/bastion_other",
    "minecraft:chests/nether_bridge"
  ],
  "encounter_timeout_ms": 600000,
  "nbt": { "ForceNoDespawn": 1 }
}
```

- [ ] **Step 2:** `asmodeus.json`:

```json
{
  "loot_table": [
    "minecraft:chests/bastion_treasure",
    "minecraft:chests/end_city_treasure",
    "minecraft:chests/stronghold_crossing"
  ],
  "encounter_timeout_ms": 600000,
  "nbt": { "ForceNoDespawn": 1 }
}
```

- [ ] **Step 3:** `amalgalich.json`:

```json
{
  "loot_table": [
    "minecraft:chests/ancient_city",
    "minecraft:chests/bastion_treasure",
    "minecraft:chests/woodland_mansion"
  ],
  "encounter_timeout_ms": 600000,
  "nbt": { "ForceNoDespawn": 1 }
}
```

- [ ] **Step 4 (verify):** `for f in rahovart asmodeus amalgalich; do python3 -m json.tool .../$f.json >/dev/null && echo "$f ok"; done` prints three `ok` lines.

Note: `ForceNoDespawn` is read as a boolean by Lycanites; the value `1` deserializes to true. The presence of `nbt` routes spawning through `loadEntityRecursive`; arena anchoring is therefore handled entirely by the mixin (Task 4), independent of the spawn path.

---

### Task 4: KeyEntityMixin — arena/persistence/health setup

**Files:**
- Create: `DailyBoss_LycanitesMobs/src/main/java/com/pla/dailyboss_lycanitesmobs/mixins/KeyEntityMixin.java`

Researched API (from `BaseCreatureEntity`, branch `1.20.1-dev`):
- `void setArenaCenter(BlockPos)` / `BlockPos getArenaCenter()` — Rahovart & Amalgalich snap X/Z to it each tick (immobile); Asmodeus builds a 60-block roam grid from it.
- `void setPersistenceRequired()` — sets `forceNoDespawn`.
- Vanilla `LivingEntity.setHealth(float)` / `getMaxHealth()` — full heal idiom.
- Entity classes: `com.lycanitesmobs.core.entity.creature.demon.EntityRahovart`, `...aberration.EntityAsmodeus`, `...undead.EntityAmalgalich`.
- Inject target (from Cataclysm mixin + `KeyEntity.java:663`): `private void processMob(String spawnedMobId, Mob mob, ServerPlayer player)`.

- [ ] **Step 1:** Write the mixin:

```java
package com.pla.dailyboss_lycanitesmobs.mixins;

import com.lycanitesmobs.core.entity.base.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.creature.aberration.EntityAsmodeus;
import com.lycanitesmobs.core.entity.creature.demon.EntityRahovart;
import com.lycanitesmobs.core.entity.creature.undead.EntityAmalgalich;
import com.pla.pladailyboss.entity.KeyEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {KeyEntity.class}, remap = false)
public class KeyEntityMixin {

    @Inject(method = "processMob", at = @At("TAIL"))
    private void dailyboss_lycanitesmobs$addCompat(String spawnedMobId, Mob mob, ServerPlayer player, CallbackInfo ci) {
        KeyEntity self = (KeyEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel)) return;

        // Rahovart and Amalgalich are stationary arena bosses: pin them to the
        // ritual stone so they fight at the altar (DailyBoss's 30-block leash
        // then never triggers).
        if (mob instanceof EntityRahovart || mob instanceof EntityAmalgalich) {
            ((BaseCreatureEntity) mob).setArenaCenter(self.blockPosition());
        }
        // Asmodeus normally roams a 60-block arena-node grid, which fights the
        // 30-block leash. Clear its arena center so it free-roams and the leash
        // governs containment.
        if (mob instanceof EntityAsmodeus) {
            ((BaseCreatureEntity) mob).setArenaCenter(null);
        }

        if (mob instanceof BaseCreatureEntity boss) {
            boss.setPersistenceRequired();   // belt-and-suspenders no-despawn
            boss.setHealth(boss.getMaxHealth());
        }
    }
}
```

- [ ] **Step 2 (verify):** mixin references only methods/classes confirmed present in the researched API; package matches `dailyboss_lycanitesmobs.mixins.json`'s `package`; injected method name/signature matches the Cataclysm reference (`processMob`).

---

### Task 5: Placeholder poster textures

**Files:**
- Create: 6 PNGs under `.../entity_posters/lycanitesmobs/<boss>/<boss>_{enabled,disabled}.png` at 1414×2000.

- [ ] **Step 1:** Generate with Pillow — element-themed background, boss name, big "LYCANITES MOBS" + "PLACEHOLDER" labels; `_enabled` = vivid, `_disabled` = desaturated/darkened. Element colors: rahovart `#8b1a1a` (Nether), asmodeus `#1a6f8b` (azure), amalgalich `#2e7d46` (undead). Script writes all six files.
- [ ] **Step 2 (verify):** `for d in rahovart asmodeus amalgalich; do for s in enabled disabled; do file .../$d/${d}_$s.png; done; done` reports `PNG image data, 1414 x 2000` for all six.

---

### Task 6: README + final verification

**Files:**
- Create: `README.md` (repo root)

- [ ] **Step 1:** README documents: what the mod does, the three bosses, build instructions, and the **Lycanites CurseMaven coordinate** (`curse.maven:lycanites-mobs-224770:8154432` = the 1.20.1 alpha 0.9.0 build; the project's stable releases are 1.16.5). Note the posters and how to replace them (1414×2000 PNGs at the documented paths).
- [ ] **Step 2 (full structural verification):** run the checklist:
  - all JSON files parse;
  - resource paths match DailyBoss's expectations (`data/pladailyboss/dailyboss/lycanitesmobs/<boss>.json`, poster paths);
  - mixin package == mixins.json package; mixin listed in mixins.json `mixins[]`;
  - gradle ids consistent across `gradle.properties`, `build.gradle`, `mods.toml`, `mixins.json`, main class, `pack.mcmeta`.
- [ ] **Step 3 (best-effort build):** `cd DailyBoss_LycanitesMobs && ./gradlew build --offline` (or online if available); report outcome honestly — success, or which dependency/toolchain it could not resolve in this environment.

---

## Self-review

- **Spec coverage:** scaffold (T1–2) ✓, 3 boss JSONs with loot/timeout/nbt (T3) ✓, mixin arena/persistence/health for all three with Asmodeus roam vs anchor (T4) ✓, placeholder posters (T5) ✓, install/caveat docs (T6) ✓.
- **Placeholder scan:** none. The Lycanites coordinate is resolved to
  `curse.maven:lycanites-mobs-224770:8154432` (1.20.1 alpha 0.9.0).
- **Type consistency:** mixin uses `BaseCreatureEntity.setArenaCenter/setPersistenceRequired/setHealth/getMaxHealth` and entity classes exactly as researched; method `processMob` matches the Cataclysm reference and `KeyEntity.java:663`.
