package com.minecraftwork.villagerrefresher;

import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * VillagerRefresher —— 村民刷新器。
 *
 * <p>添加一个可合成的木棍:中间一根木棍、外圈 8 个任意职业方块。
 * 手持它右键"有职业且从未被交易过"的村民,即可重新生成该村民的交易,
 * 效果等同于挖掉并重新放下他的职业方块。</p>
 */
public final class VillagerRefresherPlugin extends JavaPlugin {

    private Settings settings;
    private RefresherItem refresherItem;
    private RefresherRecipe refresherRecipe;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.settings = new Settings(this);
        this.refresherItem = new RefresherItem(this);
        this.refresherRecipe = new RefresherRecipe(this);

        // 配方:onEnable 注册,onDisable 注销,reload 时重注册。
        this.refresherRecipe.register();

        getServer().getPluginManager().registerEvents(new RefresherListener(this), this);

        PluginCommand command = getCommand("vrefresh");
        if (command != null) {
            VRefreshCommand executor = new VRefreshCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().warning("plugin.yml 里找不到 vrefresh 指令,指令将不可用。");
        }

        getLogger().info("VillagerRefresher 已启用 (Paper 1.20.1)。");
    }

    @Override
    public void onDisable() {
        if (refresherRecipe != null) {
            refresherRecipe.unregister();
        }
    }

    /** 重载 config.yml,并重新注册配方。 */
    public void reloadEverything() {
        this.settings.load();
        this.refresherRecipe.register();
    }

    /** 给命令发送者发一条带前缀的可配置消息,额外参数成对传入占位符 key/value。 */
    public void message(CommandSender sender, String key, Object... pairs) {
        String message = this.settings.message(key, pairs);
        if (!message.isEmpty()) {
            sender.sendMessage(message);
        }
    }

    public Settings settings() {
        return settings;
    }

    public RefresherItem refresherItem() {
        return refresherItem;
    }

    public RefresherRecipe refresherRecipe() {
        return refresherRecipe;
    }
}
