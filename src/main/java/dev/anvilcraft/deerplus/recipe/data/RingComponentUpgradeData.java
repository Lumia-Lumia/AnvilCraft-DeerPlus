package dev.anvilcraft.deerplus.recipe.data;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.lib.v2.recipe.cache.ItemCache;
import dev.anvilcraft.lib.v2.recipe.cache.item.ICacheInput;
import dev.anvilcraft.lib.v2.recipe.predicate.IRecipePredicate;
import dev.anvilcraft.lib.v2.recipe.predicate.item.HasItemIngredient;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeData;
import dev.dubhe.anvilcraft.init.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 大环刀升级配方在消耗输入前捕获的输入快照。
 *
 * <p>AnvilCraft 1.6 的处理台会把物品存入方块实体，输入谓词也会通过
 * {@link ICacheInput} 的消耗凭据记录实际消耗的物品。升级结果不能依赖世界中的
 * {@code ItemEntity}，而应在匹配成功或调用父类 {@code assemble} 之前从匹配栈中读取凭据，
 * 再交给 outcome 使用。鱼缸批处理路线不会调用 {@code assemble}，因此匹配阶段也要捕获。</p>
 */
public final class RingComponentUpgradeData {
    private static final Predicate<ItemStack> BLADE_PREDICATE =
        stack -> stack.getItem() instanceof RingedAutumniumBroadswordItem;

    private static final InWorldRecipeData<Consumed> DATA = InWorldRecipeData.of(
        AnvilCraftDeerPlus.of("ring_component_upgrade"),
        (context, key) -> Consumed.EMPTY
    );

    private RingComponentUpgradeData() {
    }

    /**
     * 升级过程中被消耗的输入。
     *
     * @param iron    被消耗的铁粒数量（破竹）
     * @param copper  被消耗的铜粒数量（枭首）
     * @param gold    被消耗的金粒数量（豪夺）
     * @param blade   被消耗的大环刀（无则为空）
     */
    public record Consumed(int iron, int copper, int gold, ItemStack blade) {
        public static final Consumed EMPTY = new Consumed(0, 0, 0, ItemStack.EMPTY);

        public Consumed {
            blade = blade.copy();
        }
    }

    /**
     * 读取当前上下文中的输入快照。
     */
    public static Consumed get(InWorldRecipeContext context) {
        return context.get(DATA);
    }

    /**
     * 在匹配谓词仍保留消耗凭据时记录本次配方的实际消耗。
     * 必须在消耗凭据被认领之前执行（匹配成功后或调用父类 {@code assemble} 前）。
     */
    public static void capture(InWorldRecipeContext context) {
        int iron = 0;
        int copper = 0;
        int gold = 0;
        ItemStack blade = ItemStack.EMPTY;
        List<IRecipePredicate<?>> stack = new ArrayList<>(context.getStack());
        for (IRecipePredicate<?> predicate : stack) {
            if (!(predicate instanceof HasItemIngredient ingredient) || !ingredient.isConsume()) continue;
            for (ItemStack consumedStack : ingredient.getItem(context).getConsumedItems()) {
                if (consumedStack.getItem() instanceof RingedAutumniumBroadswordItem) {
                    if (blade.isEmpty()) blade = consumedStack.copy();
                } else if (consumedStack.is(Items.IRON_NUGGET)) {
                    iron += consumedStack.getCount();
                } else if (consumedStack.is(ModItems.COPPER_NUGGET.get())) {
                    copper += consumedStack.getCount();
                } else if (consumedStack.is(Items.GOLD_NUGGET)) {
                    gold += consumedStack.getCount();
                }
            }
        }
        context.put(DATA, new Consumed(iron, copper, gold, blade));
    }

    /**
     * 输入区域内是否恰好只有一叠大环刀。
     *
     * <p>旧版通过扫描 {@code ItemEntity} 判断；1.6 的处理台输入位于物品处理器中，
     * 因此统一通过物品缓存统计槽位/堆叠。失败时表明不能升级（多于或少于一把）。
     * 单次铁砧砸击只允许一次升级（见配方的 {@code maxEfficiency}）。</p>
     */
    public static boolean hasSingleBladeStack(InWorldRecipeContext context, Vec3 inputOffset, Vec3 inputRange) {
        ItemCache cache = context.computeIfAbsent(ItemCache.ITEM_CACHE);
        Vec3 inputPos = context.getPos().add(inputOffset);
        ICacheInput input = cache.getInput(BLADE_PREDICATE, inputPos, inputRange);
        return input.availableElements()
            .map(elements -> elements.values().stream().filter(count -> count > 0).count() == 1)
            .orElseGet(() -> input.getCount() == 1);
    }
}
