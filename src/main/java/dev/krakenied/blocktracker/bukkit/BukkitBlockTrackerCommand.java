package dev.krakenied.blocktracker.bukkit;

import dev.krakenied.blocktracker.api.object.AbstractTrackedWorld;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public final class BukkitBlockTrackerCommand extends Command {

    private final BukkitBlockTrackerPlugin plugin;

    public BukkitBlockTrackerCommand(final @NotNull BukkitBlockTrackerPlugin plugin) {
        super("blocktracker");
        this.setPermission("blocktracker.command");
        this.plugin = plugin;
    }

    @Override
    public boolean execute(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String @NotNull [] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("stats")) {
            int totalCached = 0;
            int totalNonEmpty = 0;
            long totalBlocks = 0L;
            for (final World world : Bukkit.getWorlds()) {
                final AbstractTrackedWorld<Chunk, Block, BlockState> tw = this.plugin.getTrackingManager().getTrackedWorld(world);
                if (tw == null) {
                    continue;
                }
                final int cached = tw.getCachedChunkCount();
                final int nonEmpty = tw.getNonEmptyChunkCount();
                final long blocks = tw.getTrackedBlockCount();
                totalCached += cached;
                totalNonEmpty += nonEmpty;
                totalBlocks += blocks;
                sender.sendMessage(Component.text(
                        "  " + world.getName() + ": " + cached + " chunks cached (" + nonEmpty + " non-empty, " + blocks + " blocks)",
                        NamedTextColor.GRAY
                ));
            }
            sender.sendMessage(Component.text(
                    "BlockTracker Total: " + totalCached + " chunks cached (" + totalNonEmpty + " non-empty, " + totalBlocks + " tracked blocks)",
                    TextColor.color(0x4CBB17)
            ));
            return true;
        }
        this.plugin.reloadConfig();
        sender.sendMessage(Component.text("BlockTracker configuration reloaded!", TextColor.color(0x4CBB17)));
        return true;
    }
}
