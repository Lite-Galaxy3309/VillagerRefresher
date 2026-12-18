package com.minecraftwork.villagerrefresher;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Map;

/**
 * 载体物品:一个带 PDC 标记的木棍。
 *
 * <p>只认 {@code refresher} 这个 BYTE=1 标记,普通木棍即使改成同样的名字也
 * 不会被识别,避免玩家用改名木棍伪造。</p>
 */
public final class RefresherItem {

    private final VillagerRefresherPlugin plugin;
    private final NamespacedKey itemKey;

    public RefresherItem(VillagerRefresherPlugin plugin) {
        this.plugin = plugin;
        this.itemKey = new NamespacedKey(plugin, "refresher");
    }

    public NamespacedKey key() {
        return itemKey;
    }

    /** 新建一个村民刷新器,带隐藏附魔光效与 PDC 标记。 */
    public ItemStack create() {
        List<String> lore = plugin.settings().itemLore();
        ItemStack stack = Text.item(Material.STICK, plugin.settings().itemName(), lore, true);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(itemKey, PersistentDataType.BYTE, (byte) 1);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    /** 按 PDC 判断,普通木棍 / 仅改名的木棍都返回 false。 */
    public boolean isRefresher(ItemStack stack) {
        if (stack == null || stack.getType() != Material.STICK || !stack.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return false;
        }
        Byte flag = meta.getPersistentDataContainer().get(itemKey, PersistentDataType.BYTE);
        return flag != null && flag == (byte) 1;
    }

    /** 给玩家一个(或多个),背包满则掉在脚下。 */
    public void give(Player player, int amount) {
        ItemStack stack = create();
        stack.setAmount(Math.max(1, Math.min(64, amount)));
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack);
        for (ItemStack rest : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }
}
