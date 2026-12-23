package de.ayont.lpctags;

import de.ayont.lpctags.command.LPCTagsCommand;
import de.ayont.lpctags.listener.PlayerTagListener;
import de.ayont.lpctags.luckperms.LuckPermsBridge;
import de.ayont.lpctags.scheduler.Scheduler;
import de.ayont.lpctags.scheduler.Schedulers;
import de.ayont.lpctags.service.TagService;
import net.luckperms.api.event.EventSubscription;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

/**
 * LPC Tags — Zero-config LuckPerms Tablist & Nametag formatter with MiniMessage support.
 */
public final class LPCTags extends JavaPlugin {

    private boolean folia;
    private Scheduler scheduler;
    private LuckPermsBridge luckPermsBridge;
    private TagService tagService;
    private List<EventSubscription<?>> luckPermsSubscriptions = List.of();
    private String buildTarget = "universal";
    private String supportedMcRange = "1.21.x–26.4.x";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadBuildMetadata();

        this.folia = detectFolia();
        this.scheduler = Schedulers.create(this);

        try {
            this.luckPermsBridge = new LuckPermsBridge();
        } catch (IllegalStateException ex) {
            getLogger().severe("LuckPerms API is not loaded — disabling LPC Tags.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.tagService = new TagService(this, luckPermsBridge);
        this.luckPermsSubscriptions = luckPermsBridge.subscribe(
                this,
                tagService::refreshPlayer,
                tagService::refreshAllPlayers
        );

        getServer().getPluginManager().registerEvents(new PlayerTagListener(tagService), this);
        registerCommand();

        getLogger().info("LPC Tags v" + getPluginVersion() + " enabled on " + getServer().getName()
                + " (API " + getServer().getBukkitVersion() + ") on Java " + System.getProperty("java.version")
                + (folia ? " [Folia]" : "")
                + " [nametags=" + tagService.getNametagMode() + "]"
                + (tagService.isPapiAvailable() ? " [PlaceholderAPI]" : ""));
    }

    @Override
    public void onDisable() {
        for (EventSubscription<?> sub : luckPermsSubscriptions) {
            try {
                sub.close();
            } catch (Exception ignored) {
                // Best-effort cleanup on shutdown.
            }
        }
        luckPermsSubscriptions = List.of();
        if (tagService != null) {
            tagService.shutdown();
        } else if (scheduler != null) {
            scheduler.cancelAll();
        }
    }

    public boolean isFolia() {
        return folia;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public TagService getTagService() {
        return tagService;
    }

    public String getPluginVersion() {
        return getPluginMeta().getVersion();
    }

    public String getBuildTarget() {
        return buildTarget;
    }

    public String getSupportedMcRange() {
        return supportedMcRange;
    }

    private void registerCommand() {
        PluginCommand cmd = getCommand("lpctags");
        if (cmd == null) {
            getLogger().warning("Command 'lpctags' is missing from plugin.yml.");
            return;
        }
        LPCTagsCommand handler = new LPCTagsCommand(this);
        cmd.setExecutor(handler);
        cmd.setTabCompleter(handler);
    }

    private void loadBuildMetadata() {
        try (InputStream in = getResource("lpctags-build.properties")) {
            if (in == null) {
                return;
            }
            Properties props = new Properties();
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
            this.buildTarget = props.getProperty("build.target", this.buildTarget);
            this.supportedMcRange = props.getProperty("build.mc", this.supportedMcRange);
        } catch (IOException ignored) {
            // Fall back to defaults.
        }
    }

    private static boolean detectFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException notFolia) {
            return false;
        }
    }
}
