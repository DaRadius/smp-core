package dev.smp.core.command;

import dev.smp.core.SMPCore;
import dev.smp.core.feature.Feature;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.List;

/** /smpcore [reload | features | version] */
public final class SMPCoreCommand implements TabExecutor {

    private final SMPCore plugin;

    public SMPCoreCommand(SMPCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "version" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                plugin.reload();
                plugin.messages().send(sender, "core.reloaded");
            }
            case "features" -> {
                plugin.messages().send(sender, "core.features-header");
                for (Feature feature : plugin.features().all()) {
                    plugin.messages().send(sender,
                            feature.isEnabled() ? "core.feature-on" : "core.feature-off",
                            "feature", feature.key());
                }
            }
            case "version" -> plugin.messages().send(sender, "core.version",
                    "version", plugin.getPluginMeta().getVersion());
            default -> plugin.messages().send(sender, "core.usage", "label", label);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return List.of("reload", "features", "version").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
