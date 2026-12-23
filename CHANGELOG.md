# Changelog

## 1.0.0

Initial public release — one universal jar for Paper, Purpur and Folia 1.21 – 26.4.x (Java 21+).

- LuckPerms Tablist prefix & suffix formatting with MiniMessage and legacy colour codes (`&a`, `§b`, `&#RRGGBB`, `&x&R&R&G&G&B&B`)
- Native Paper Scoreboard-Team nametags above players' heads with configurable `name-color` (named colours, legacy codes, hex nearest match, or `auto`)
- Automatic Tablist sorting by LuckPerms primary group weight (descending) with alphabetical tie-breaking
- Instant live updates via LuckPerms `UserDataRecalculateEvent` and `GroupDataRecalculateEvent` (no relog required)
- Optional multi-line Tablist Header & Footer with built-in `{online}` / `{max_players}` placeholders and optional PlaceholderAPI support
- Automatic conflict detection for `TAB`, `NametagEdit` and `UnlimitedNameTags`
- Safe Folia regionized scheduling with graceful fallback when Scoreboard API is unavailable
- Per-group overrides (`groups:`), `disabled-worlds`, and `/lpctags <reload|status|version|help>`
