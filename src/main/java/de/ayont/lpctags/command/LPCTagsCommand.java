package de.ayont.lpctags.command;

import de.ayont.lpctags.LPCTags;
import de.ayont.lpctags.config.TagsConfig;
import de.ayont.lpctags.service.NametagMode;
import de.ayont.lpctags.service.TagService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Locale;

/**
 * Handles {@code /lpctags <reload|status|version|help>}.
 */
public final class LPCTagsCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION_ADMIN = "lpctags.admin";
    private static final List<String> SUBCOMMANDS = List.of("reload", "status", "version", "help");

    private final LPCTags plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public LPCTagsCommand(LPCTags plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION_ADMIN)) {
            sender.sendMessage(mm.deserialize(plugin.getTagService().getConfig().noPermissionMessage()));
            return true;
        }
        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> handleReload(sender);
            case "status" -> handleStatus(sender);
            case "version" -> handleVersion(sender);
            default -> handleHelp(sender, label);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION_ADMIN) || args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream()
                .filter(cmd -> cmd.startsWith(prefix))
                .toList();
    }

    private void handleReload(CommandSender sender) {
        plugin.reloadConfig();
        plugin.getTagService().reload();
        int online = plugin.getServer().getOnlinePlayers().size();
        String msg = plugin.getTagService().getConfig().reloadedMessage()
                .replace("{count}", Integer.toString(online));
        sender.sendMessage(mm.deserialize(msg));
    }

    private void handleStatus(CommandSender sender) {
        TagService svc = plugin.getTagService();
        TagsConfig cfg = svc.getConfig();
        String nametagSummary = switch (svc.getNametagMode()) {
            case ACTIVE -> "<green>Active</green> <gray>(teams: " + svc.getActiveTeamCount()
                    + ", sort-by-weight: " + cfg.sortByWeight() + ")</gray>";
            case DISABLED_BY_CONFIG -> "<yellow>Disabled in config.yml</yellow>";
            case DISABLED_BY_CONFLICT -> "<yellow>Auto-disabled</yellow> <gray>(detected "
                    + svc.getDetectedConflictPlugin() + ")</gray>";
            case UNAVAILABLE_PLATFORM -> "<yellow>Unavailable on " + plugin.getServer().getName()
                    + "</yellow> <gray>(Tablist remains active)</gray>";
        };
        String tablistSummary = cfg.tablistEnabled()
                ? "<green>Active</green>" + (cfg.headerFooterEnabled()
                ? " <gray>(header/footer every " + cfg.headerFooterIntervalTicks() + " ticks)</gray>"
                : " <gray>(header/footer off)</gray>")
                : "<yellow>Disabled</yellow>";

        sendLines(sender, List.of(
                "<dark_gray>── <gradient:#B754F4:#FC00FF><bold>LPC Tags</bold></gradient> <gray>v" + plugin.getPluginVersion() + "</gray> <dark_gray>──",
                "<gray>Platform: <white>" + plugin.getServer().getName() + " " + plugin.getServer().getBukkitVersion()
                        + "</white> <dark_gray>|</dark_gray> <white>Java " + System.getProperty("java.version") + "</white>"
                        + (plugin.isFolia() ? " <aqua>[Folia]</aqua>" : ""),
                "<gray>Tablist: " + tablistSummary,
                "<gray>Nametags: " + nametagSummary,
                "<gray>Hooks: <green>LuckPerms</green><gray>, PlaceholderAPI: "
                        + (svc.isPapiAvailable() ? "<green>detected</green>" : "<gray>not installed</gray>"),
                "<gray>Online players: <white>" + plugin.getServer().getOnlinePlayers().size() + "</white>"
        ));
    }

    private void handleVersion(CommandSender sender) {
        sendLines(sender, List.of(
                "<dark_gray>[<gradient:#B754F4:#FC00FF>LPC Tags</gradient>] <white>v" + plugin.getPluginVersion()
                        + "</white> <gray>(MC " + plugin.getSupportedMcRange() + ", " + plugin.getBuildTarget() + " jar)</gray>",
                "<gray>Sister plugin to LPC Minimessage · by Veylor Development"
        ));
    }

    private void handleHelp(CommandSender sender, String label) {
        sendLines(sender, List.of(
                "<dark_gray>── <gradient:#B754F4:#FC00FF><bold>LPC Tags</bold></gradient> <gray>v" + plugin.getPluginVersion() + "</gray> <dark_gray>──",
                "<white>/" + label + " reload</white> <dark_gray>-</dark_gray> <gray>Reload config.yml and refresh all online players",
                "<white>/" + label + " status</white> <dark_gray>-</dark_gray> <gray>Show runtime status, hooks and nametag mode",
                "<white>/" + label + " version</white> <dark_gray>-</dark_gray> <gray>Show plugin version and supported MC range"
        ));
    }

    private void sendLines(CommandSender sender, List<String> lines) {
        for (String line : lines) {
            Component comp = mm.deserialize(line);
            sender.sendMessage(comp);
        }
    }
}
