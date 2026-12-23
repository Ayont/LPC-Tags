# LPC Tags — LuckPerms Tablist & Nametags (MiniMessage)

Zero-config **LuckPerms** prefixes, suffixes, Tablist sorting and above-head Nametags with native **MiniMessage** support.  
Sister plugin to [**LPC Minimessage**](https://modrinth.com/plugin/lpc-chat) (97,000+ downloads) — built by **Veylor Development**.

One lightweight universal jar (~30 KB, zero shaded dependencies) for **Paper, Purpur & Folia 1.21 – 26.4.x** (Java 21+).

## Features

- **Zero-config LuckPerms integration:** Drop it into `plugins/` alongside LuckPerms and your existing prefixes, suffixes and group weights appear in the Tablist and above players' heads immediately.
- **Full MiniMessage + Legacy support:** Gradients (`<gradient:#B754F4:#FC00FF>`), hex (`<#FFAA00>`, `&#FFAA00`), and legacy colour codes (`&a`, `§b`) all work seamlessly.
- **Instant live updates:** Subscribes to LuckPerms user & group recalculation events — rank changes (`/lp user ... parent set ...`) and prefix edits update immediately without relogging.
- **LuckPerms weight-based Tablist sorting:** Higher-weight ranks automatically sort to the top of the Tablist, with alphabetical tie-breaking inside each rank.
- **Optional Tablist Header & Footer:** Multi-line MiniMessage headers and footers with built-in `{online}` / `{max_players}` placeholders plus full PlaceholderAPI support.
- **Automatic conflict protection:** Detects `TAB`, `NametagEdit` or `UnlimitedNameTags` at startup and disables Scoreboard-Team nametags automatically so your scoreboards never flicker or conflict.
- **Folia-ready:** Built on Paper's regionized schedulers (`EntityScheduler` / `GlobalRegionScheduler`). On Folia builds without Scoreboard API support, Tablist formatting and Header/Footer stay active with zero errors.
- **Per-group overrides & disabled worlds:** Override Tablist or Nametag formatting per LuckPerms group and exclude specific worlds.

## Requirements

- **Server:** Paper, Purpur or Folia **1.21 – 26.4.x** (Java 21 or newer)
- **Required plugin:** [LuckPerms](https://modrinth.com/plugin/luckperms)
- **Optional plugin:** [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)

## Commands & Permissions

| Command | Permission | Default | Description |
|---|---|---|---|
| `/lpctags reload` | `lpctags.admin` | `op` | Reload `config.yml` and refresh all online players |
| `/lpctags status` | `lpctags.admin` | `op` | Show platform, hooks, Tablist & Nametag runtime status |
| `/lpctags version` | `lpctags.admin` | `op` | Show plugin version and supported Minecraft range |

Alias: `/lpct`

## Configuration

```yaml
tablist:
  enabled: true
  format: "{prefix}<gray>{name}</gray>{suffix}"
  sort-by-weight: true
  refresh-interval-ticks: 0
  header-footer:
    enabled: false
    update-interval-ticks: 40
    header:
      - ""
      - "<gradient:#B754F4:#FC00FF><bold>Your Server</bold></gradient>"
      - "<gray>Welcome, <white>{name}</white>!</gray>"
      - ""
    footer:
      - ""
      - "<gray>Online: <white>{online}</white><dark_gray>/</dark_gray><white>{max_players}</white></gray>"
      - ""

nametag:
  enabled: true
  auto-disable-on-conflict: true
  prefix: "{prefix}"
  suffix: "{suffix}"
  name-color: "white"

groups: {}
disabled-worlds: []
```

## Support LPC & Veylor Development

LPC Tags is free and MIT-licensed, developed by **Veylor Development** and running on `veylor.net`.

- Support ongoing open-source updates on [Patreon](https://www.patreon.com/Veylor) (incl. Server-Partner tier)
- Need help or have feature ideas? Join our [Discord](https://discord.gg/ZPyb9g6Gs4) or open a GitHub Issue.
- Looking for matching chat formatting? Check out our sister plugin [**LPC Minimessage**](https://modrinth.com/plugin/lpc-chat).
