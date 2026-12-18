package com.minecraftwork.villagerrefresher;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 右键村民的刷新入口。
 *
 * <p>村民交互必须监听 {@link PlayerInteractEntityEvent}:该事件没有
 * {@code getAction()},靠 {@code getHand() == HAND} 过滤主手,避免主副手各触发一次;
 * 一旦确认手持刷新器就 {@code setCancelled(true)},阻止打开原版交易界面。</p>
 */
public final class RefresherListener implements Listener {

    private final VillagerRefresherPlugin plugin;
    private final Map<UUID, Long> lastUse = new HashMap<>();

    public RefresherListener(VillagerRefresherPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteractVillager(PlayerInteractEntityEvent event) {
        // 只处理主手:副手也会抛一次同样的事件,不挡会触发两次。
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!(event.getRightClicked() instanceof Villager villager)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!plugin.refresherItem().isRefresher(hand)) {
            return;
        }

        // 手持的是刷新器,这次交互归插件处理,不打开交易界面。
        event.setCancelled(true);

        Settings settings = plugin.settings();
        if (!player.hasPermission("villagerrefresher.use")) {
            plugin.message(player, "no-permission");
            return;
        }
        if (!villager.isValid()) {
            return;
        }

        // 冷却:同一玩家两次刷新之间至少间隔 cooldown-seconds。
        long now = System.currentTimeMillis();
        long cooldownMillis = settings.cooldownSeconds() * 1000L;
        if (cooldownMillis > 0) {
            Long last = lastUse.get(player.getUniqueId());
            if (last != null) {
                long remain = cooldownMillis - (now - last);
                if (remain > 0) {
                    long seconds = (remain + 999L) / 1000L;
                    plugin.message(player, "cooldown", "seconds", seconds);
                    playSound(player, villager, Sound.ENTITY_VILLAGER_NO);
                    return;
                }
            }
        }

        // 依次判断:没职业 -> 交易过 -> 执行职业弹跳。
        TradeRefresher.Result result = TradeRefresher.refresh(villager);
        if (result == TradeRefresher.Result.NO_PROFESSION) {
            plugin.message(player, "no-profession");
            playSound(player, villager, Sound.ENTITY_VILLAGER_NO);
            return;
        }
        if (result == TradeRefresher.Result.ALREADY_TRADED) {
            plugin.message(player, "already-traded");
            playSound(player, villager, Sound.ENTITY_VILLAGER_NO);
            return;
        }

        lastUse.put(player.getUniqueId(), now);
        String villagerName = villager.getName();

        // 职业弹跳后服务端要到下一 tick 才会重生成 offers,等 10 tick 再复查。
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            int count = TradeRefresher.offerCount(villager);
            if (villager.isValid() && count > 0) {
                plugin.message(player, "success", "villager", villagerName, "count", count);
                playSound(player, villager, Sound.ENTITY_VILLAGER_YES);
                if (settings.consumeItem()) {
                    consumeOne(player);
                }
            } else {
                plugin.message(player, "failed");
                playSound(player, villager, Sound.ENTITY_VILLAGER_NO);
            }
        }, 10L);
    }

    /**
     * 保留 PlayerInteractEvent 监听,仅明确"右键空气/方块不做事":
     * 右键村民走的是上面的实体事件,而本事件没有 getRightClicked()。
     * 这里刻意留空,避免和实体交互重复处理。
     */
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        // 右键空气:刷新器没有任何效果。无需处理。
    }

    private void playSound(Player player, Villager villager, Sound sound) {
        if (!plugin.settings().playSounds()) {
            return;
        }
        player.playSound(villager.getLocation(), sound, 1.0f, 1.0f);
    }

    /** 消耗主手一个刷新器;延迟任务执行时先确认手里还是刷新器。 */
    private void consumeOne(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!plugin.refresherItem().isRefresher(hand)) {
            return;
        }
        if (hand.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            hand.setAmount(hand.getAmount() - 1);
            player.getInventory().setItemInMainHand(hand);
        }
    }
}
