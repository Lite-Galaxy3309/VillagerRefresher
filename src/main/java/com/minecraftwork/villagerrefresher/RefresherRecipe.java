package com.minecraftwork.villagerrefresher;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.List;

/**
 * 合成配方:
 * <pre>
 *   A A A
 *   A S A     A = 任意职业方块(可重复、任意排列),S = 木棍
 *   A A A
 * </pre>
 */
public final class RefresherRecipe {

    /** 外圈允许使用的职业方块。1.20.1 全部存在,含钟与蜂巢这类"工作站"方块。 */
    public static final List<Material> PROFESSION_BLOCKS = List.of(
            Material.COMPOSTER,
            Material.BLAST_FURNACE,
            Material.SMOKER,
            Material.CARTOGRAPHY_TABLE,
            Material.FLETCHING_TABLE,
            Material.LECTERN,
            Material.SMITHING_TABLE,
            Material.STONECUTTER,
            Material.GRINDSTONE,
            Material.BREWING_STAND,
            Material.BARREL,
            Material.CAULDRON,
            Material.LOOM,
            Material.BELL,
            Material.BEEHIVE
    );

    private final VillagerRefresherPlugin plugin;
    private final NamespacedKey key;

    public RefresherRecipe(VillagerRefresherPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "refresher_recipe");
    }

    public NamespacedKey key() {
        return key;
    }

    /** 注册(或重新注册)配方。重复调用是安全的。 */
    public void register() {
        unregister();
        ItemStack result = plugin.refresherItem().create();

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("AAA", "ASA", "AAA");
        recipe.setIngredient('A', new RecipeChoice.MaterialChoice(PROFESSION_BLOCKS));
        recipe.setIngredient('S', Material.STICK);

        try {
            Bukkit.addRecipe(recipe);
        } catch (Throwable throwable) {
            plugin.getLogger().warning("注册村民刷新器配方失败: " + throwable);
        }
    }

    /** 注销配方。没注册过也不会报错。 */
    public void unregister() {
        try {
            Bukkit.removeRecipe(key);
        } catch (Throwable ignored) {
            // 没注册过就无所谓
        }
    }
}
