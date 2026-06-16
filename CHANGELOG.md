# Changelog

All notable changes to **Daily Boss × Lycanites Mobs** are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-06-16

Initial release.

### Added
- Daily Boss integration for the three Lycanites Mobs group bosses: **Rahovart**,
  **Asmodeus**, and **Amalgalich** — registered as daily-boss entries with
  first-kill unlock, rotation, and cooldown handling.
- Per-boss Treasure Bag loot tables (Nether/End/ancient-city themed) and a
  10-minute encounter timeout.
- `KeyEntityMixin` for arena-aware spawning: Rahovart and Amalgalich are anchored
  to the ritual stone, Asmodeus free-roams under Daily Boss's 30-block leash; all
  three spawn at full health and are flagged to never despawn mid-encounter.
- Selection-screen posters (1414×2000) for all three bosses.

### Requires
- Minecraft 1.20.1, Forge 47.3.0+
- Daily Boss (`pladailyboss`)
- Lycanites Mobs 1.20.1 **alpha 0.9.0** (`curse.maven:lycanites-mobs-224770:8154432`)

[Unreleased]: https://github.com/otectus/DailyBossxLycanitesMobs/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/otectus/DailyBossxLycanitesMobs/releases/tag/v1.0.0
