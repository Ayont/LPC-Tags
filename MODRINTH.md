# LPC Tags — LuckPerms Tablist & Nametags (MiniMessage)

**Zero-config LuckPerms prefixes, suffixes, weight-based Tablist sorting and above-head Nametags with native MiniMessage support.**

Built by **Veylor Development** as the lightweight sister plugin to [**LPC Minimessage**](https://modrinth.com/plugin/lpc-chat) (97,000+ downloads). One universal ~43 KB jar (zero shaded dependencies) for **Paper, Purpur & Folia 1.21 – 26.4.x** (Java 21+).

## Why LPC Tags?

- **Works out of the box:** Drop it in next to LuckPerms and your existing prefixes, suffixes and group weights show up in the Tablist and above players' heads immediately — no sprawling multi-file config.
- **Native MiniMessage + Legacy:** `<gradient:#B754F4:#FC00FF>`, `<#FFAA00>`, `&#FFAA00`, `&a`, and `§b` all work side by side.
- **Instant live updates:** Listens directly to LuckPerms user & group recalculation events. Changing a rank or prefix updates the Tablist and Nametag immediately with no relog.
- **LuckPerms weight sorting:** Higher-weight groups automatically appear at the top of the Tablist, with alphabetical tie-breaking inside each rank.
- **Optional Tablist Header & Footer:** Multi-line MiniMessage headers and footers with built-in `{online}` and `{max_players}` placeholders plus optional PlaceholderAPI support.
- **Automatic conflict protection:** Detects `TAB`, `NametagEdit` and `UnlimitedNameTags` on startup and auto-disables Scoreboard-Team nametags so scoreboards never clash.
- **Folia-ready:** Built on Paper's regionized schedulers (`EntityScheduler` & `GlobalRegionScheduler`). On Folia servers where the Bukkit Scoreboard API is not yet available, Tablist prefixes and Header/Footer remain active with zero errors.

## Compatibility

- **Server:** Paper, Purpur, Folia **1.21 – 26.4.x** (Java 21+)
- **Required:** [LuckPerms](https://modrinth.com/plugin/luckperms)
- **Optional:** [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)

## Commands & Permissions

| Command | Permission | Default | Description |
|---|---|---|---|
| `/lpctags reload` | `lpctags.admin` | `op` | Reload `config.yml` and refresh all online players |
| `/lpctags status` | `lpctags.admin` | `op` | Inspect platform, hooks, Tablist & Nametag runtime mode |
| `/lpctags version` | `lpctags.admin` | `op` | Display version and supported Minecraft range |

## Support LPC & Veylor Development

- **Sister plugin for chat:** [**LPC Minimessage — Chat Formatter**](https://modrinth.com/plugin/lpc-chat)
- **Support open-source development:** [Patreon (incl. Server-Partner tier)](https://www.patreon.com/Veylor)
- **Community & Support:** [Veylor Development Discord](https://discord.gg/ZPyb9g6Gs4)
- **Source & Issues:** GitHub (MIT licensed)
