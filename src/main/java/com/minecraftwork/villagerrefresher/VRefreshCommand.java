package com.minecraftwork.villagerrefresher;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /vrefresh —— 无参数给自己一个刷新器(需 admin),另有 give / reload / help。
 */
public final class VRefreshCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN = "villagerrefresher.admin";
    private static final List<String> SUBCOMMANDS = List.of("give", "reload", "help");

    private final VillagerRefresherPlugin plugin;

    public VRefreshCommand(VillagerRefresherPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // 无参数:有 admin 权限的玩家直接拿一个,否则看帮助。
            if (sender instanceof Player player && player.hasPermission(ADMIN)) {
                giveTo(sender, player, 1);
            } else {
                sendHelp(sender);
            }
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "give":
                return give(sender, args);
            case "reload":
                return reload(sender);
            case "help":
                sendHelp(sender);
                return true;
            default:
                sendHelp(sender);
                return true;
        }
    }

    private boolean give(CommandSender sender, String[] args) {
        if (!sender.hasPermission(ADMIN)) {
            plugin.message(sender, "no-permission");
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Text.color("&c找不到在线玩家 &f" + args[1] + "&c。"));
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            plugin.message(sender, "player-only");
            return true;
        }

        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException ignored) {
                amount = 1;
            }
        }
        amount = Math.max(1, Math.min(64, amount));

        giveTo(sender, target, amount);
        return true;
    }

    private void giveTo(CommandSender sender, Player target, int amount) {
        plugin.refresherItem().give(target, amount);
        plugin.message(sender, "gave", "player", target.getName());
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission(ADMIN)) {
            plugin.message(sender, "no-permission");
            return true;
        }
        plugin.reloadEverything();
        plugin.message(sender, "reloaded");
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Text.color("&8&m----------&r &a村民刷新器 &8&m----------"));
        sender.sendMessage(Text.color("&f/vrefresh &7- 获取一个村民刷新器(需要 admin)"));
        sender.sendMessage(Text.color("&f/vrefresh give [玩家] [数量] &7- 给予刷新器"));
        sender.sendMessage(Text.color("&f/vrefresh reload &7- 重载 config.yml"));
        sender.sendMessage(Text.color("&f/vrefresh help &7- 显示这份帮助"));
        sender.sendMessage(Text.color("&7手持刷新器右键一个未被交易过的村民即可刷新交易"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(prefix)) {
                    result.add(sub);
                }
            }
            return result;
        }
        if (args.length == 2 && "give".equalsIgnoreCase(args[0])
                && sender.hasPermission(ADMIN)) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    result.add(player.getName());
                }
            }
            return result;
        }
        if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            result.add("1");
            result.add("8");
            result.add("16");
        }
        return result;
    }
}
