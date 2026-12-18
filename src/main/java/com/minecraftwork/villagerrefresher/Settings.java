package com.minecraftwork.villagerrefresher;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** config.yml 的读取与缓存。所有文本在这里一次性翻译成传统颜色码。 */
public final class Settings {

    private final VillagerRefresherPlugin plugin;

    private boolean consumeItem;
    private int cooldownSeconds;
    private boolean playSounds;

    private String itemName;
    private List<String> itemLore;

    private String prefix;
    private final Map<String, String> messages = new HashMap<>();

    public Settings(VillagerRefresherPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.consumeItem = config.getBoolean("settings.consume-item", false);
        this.cooldownSeconds = Math.max(0, config.getInt("settings.cooldown-seconds", 0));
        this.playSounds = config.getBoolean("settings.play-sounds", true);

        this.itemName = Text.color(config.getString("item.name", "&a村民刷新器"));
        List<String> lore = Text.color(config.getStringList("item.lore"));
        if (lore.isEmpty()) {
            lore = Text.color(defaultLore());
        }
        this.itemLore = lore;

        this.prefix = Text.color(config.getString("messages.prefix", "&8[&a刷新&8] &r"));
        this.messages.clear();
        if (config.isConfigurationSection("messages")) {
            for (String key : config.getConfigurationSection("messages").getKeys(false)) {
                if ("prefix".equalsIgnoreCase(key)) {
                    continue;
                }
                this.messages.put(key.toLowerCase(Locale.ROOT),
                        Text.color(config.getString("messages." + key, "")));
            }
        }
    }

    private static List<String> defaultLore() {
        List<String> lore = new ArrayList<>();
        lore.add("&7右键未被交易过的村民");
        lore.add("&7即可重新生成它的交易");
        lore.add("&8效果等同挖掉并放回职业方块");
        return lore;
    }

    /** 返回最终消息(前缀 + 正文 + 占位符替换),未知 key 返回空串。 */
    public String message(String key, Object... pairs) {
        String body = this.messages.get(key.toLowerCase(Locale.ROOT));
        if (body == null) {
            return "";
        }
        return this.prefix + Text.replace(body, pairs);
    }

    public boolean consumeItem() {
        return consumeItem;
    }

    public int cooldownSeconds() {
        return cooldownSeconds;
    }

    public boolean playSounds() {
        return playSounds;
    }

    public String itemName() {
        return itemName;
    }

    public List<String> itemLore() {
        return itemLore;
    }
}
