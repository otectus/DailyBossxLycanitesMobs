# Daily Boss × Lycanites Mobs

**Bring the demons of Lycanites Mobs into your daily ritual.**

This add-on plugs **Lycanites Mobs'** three apocalyptic group bosses straight into
[**Daily Boss**](https://www.curseforge.com/minecraft/mc-mods/daily-boss) — so
**Rahovart**, **Asmodeus**, and **Amalgalich** join the daily-boss rotation,
first-kill unlock progression, and Treasure Bag rewards alongside every other
boss in your pack. No config wrestling, no datapacks to hand-write: install it
and the three bosses show up on the ritual stone.

---

## ⚔️ The Bosses

| Boss | Type · Element | In the encounter |
|------|----------------|------------------|
| **Rahovart** | Demon · Nether | A towering, stationary arena demon — anchored to the ritual stone, where it belongs. |
| **Asmodeus** | Aberration · Azure | A roaming mechanical horror, kept in check by Daily Boss's encounter leash. |
| **Amalgalich** | Undead · Nether | An immobile pillar of devoured souls that fights right at the altar. |

Each spawns at **full health (4000 HP)**, never despawns mid-fight, and drops a
high-tier Treasure Bag on death — on top of its usual Lycanites loot.

---

## ✨ Features

- **Full Daily Boss integration** — rotation, first-kill unlocks, cooldowns, and
  the boss-selection screen all work out of the box.
- **Arena-aware spawning** — these are arena bosses, and they're handled like it.
  Rahovart and Amalgalich are pinned to the ritual stone (their natural stationary
  design), while Asmodeus free-roams within Daily Boss's leash instead of fighting
  it. No bosses stuck in walls, teleporting erratically, or wandering off.
- **No despawns** — bosses stay until you win or the encounter times out
  (10-minute default per fight).
- **Treasure Bag rewards** — themed high-tier loot tables per boss.
- **Custom selection posters** — each boss gets its own card in the Daily Boss GUI.
- **Lightweight & self-contained** — one tiny add-on jar; zero changes to Daily
  Boss or Lycanites Mobs.

---

## 📦 Requirements

- **Minecraft 1.20.1** · **Forge 47.3.0+**
- [**Daily Boss**](https://www.curseforge.com/minecraft/mc-mods/daily-boss)
- **Lycanites Mobs** for 1.20.1 (built against the **0.9.0 alpha**)

> ℹ️ Lycanites Mobs' 1.20.1 support is currently an **alpha**. If a future Lycanites
> build changes things, grab the matching version of this add-on.

---

## 🔧 Installation

1. Install **Forge 1.20.1**.
2. Drop **Daily Boss**, **Lycanites Mobs (1.20.1)**, and **this add-on** into your
   `mods` folder.
3. Launch. The three bosses appear in the Daily Boss selection screen and rotation
   automatically — defeat one to unlock it like any other Daily Boss entry.

Works on **both client and server** (and in modpacks).

---

## ❓ FAQ

**Do I need to configure anything?**
No. Install the three mods and you're done.

**Why is Rahovart/Amalgalich standing still?**
That's by design — they're stationary arena bosses in Lycanites Mobs. The add-on
anchors them to the ritual stone so the fight happens at the altar.

**Can I change the loot?**
Yes — the boss rewards are standard Daily Boss JSON entries
(`data/pladailyboss/dailyboss/lycanitesmobs/<boss>.json`) and can be overridden by
a datapack.

**Can I use my own boss posters?**
Absolutely. They're 1414×2000 PNGs under
`assets/pladailyboss/textures/gui/entity_posters/lycanitesmobs/<boss>/`.

---

## 🙏 Credits

- **Daily Boss** by *pla_is_me* — the system this builds on.
- **Lycanites Mobs** by *Lycanite* — the bosses.

This is an unofficial compatibility add-on; all boss content and assets belong to
their respective mod authors.

---

*Source & issues: https://github.com/otectus/DailyBossxLycanitesMobs*
