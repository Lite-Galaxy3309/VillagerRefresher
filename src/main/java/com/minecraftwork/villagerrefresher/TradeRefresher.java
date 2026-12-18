package com.minecraftwork.villagerrefresher;

import org.bukkit.entity.Villager;
import org.bukkit.inventory.MerchantRecipe;

import java.util.List;

/**
 * 刷新村民交易的核心逻辑。
 *
 * <p>原理:把职业切到 {@link Villager.Profession#NONE} 再切回原职业,服务端会
 * 把村民的 offers 置空,下一 tick 按当前职业重新生成一批交易 —— 效果等同于
 * 挖掉职业方块再放回去,但村民不会真的失业。</p>
 */
public final class TradeRefresher {

    /** 刷新前检查的结果。 */
    public enum Result {
        /** 可以刷新,职业已经完成一次 NONE -> 原职业 的弹跳。 */
        SUCCESS,
        /** 没有职业,无法刷新。 */
        NO_PROFESSION,
        /** 已经被交易过,交易已锁定。 */
        ALREADY_TRADED
    }

    private TradeRefresher() {
    }

    /**
     * 检查并执行刷新。调用方应在 10 tick 后用 {@link #offerCount(Villager)} 复查。
     */
    public static Result refresh(Villager villager) {
        Villager.Profession profession = villager.getProfession();
        // 1. 必须是能交易的已就业村民:NONE(无业)与 NITWIT(傻子)都没有交易表。
        if (profession == null || profession == Villager.Profession.NONE
                || profession == Villager.Profession.NITWIT) {
            return Result.NO_PROFESSION;
        }
        // 2. 交易过就锁定,不允许刷新。
        if (hasTraded(villager)) {
            return Result.ALREADY_TRADED;
        }
        // 3. 职业弹跳:NONE -> 原职业,让服务端把 offers 清空并在下一 tick 重生成。
        villager.setProfession(Villager.Profession.NONE);
        villager.setProfession(profession);
        return Result.SUCCESS;
    }

    /**
     * 是否被交易过。满足任一条件即视为已交易:
     * <ul>
     *   <li>任意 MerchantRecipe 的 getUses() &gt; 0;</li>
     *   <li>村民经验 &gt; 0(交易会涨经验,即使交易次数被插件重置也能看出来)。</li>
     * </ul>
     * getRecipes() 用 try/catch 包住,读不到时按"未交易"处理,避免误伤新村民。
     */
    public static boolean hasTraded(Villager villager) {
        try {
            if (villager.getVillagerExperience() > 0) {
                return true;
            }
        } catch (Throwable ignored) {
            // 经验读不到就继续看交易表
        }

        try {
            List<MerchantRecipe> recipes = villager.getRecipes();
            if (recipes != null) {
                for (MerchantRecipe recipe : recipes) {
                    if (recipe != null && recipe.getUses() > 0) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
            // 交易表读不到时按未交易处理
        }
        return false;
    }

    /** 当前交易条数;读取失败或为空返回 0。用于 10 tick 后的复查。 */
    public static int offerCount(Villager villager) {
        try {
            List<MerchantRecipe> recipes = villager.getRecipes();
            return recipes == null ? 0 : recipes.size();
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
