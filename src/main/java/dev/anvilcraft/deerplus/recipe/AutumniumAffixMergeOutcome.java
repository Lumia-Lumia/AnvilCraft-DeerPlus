package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.item.property.component.BladeAffixes;
import dev.anvilcraft.deerplus.recipe.data.RingComponentUpgradeData;
import dev.anvilcraft.lib.v2.recipe.outcome.IPlannedItemOutcome;
import dev.anvilcraft.lib.v2.recipe.outcome.IRecipeOutcome;
import dev.anvilcraft.lib.v2.recipe.outcome.PlannedItem;
import dev.anvilcraft.lib.v2.recipe.util.IRecipeResultOffsetBlock;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 升级配方的词条合并结果。
 *
 * <p>实现 {@link IPlannedItemOutcome}，让产物走 AnvilCraft/AnvilLib 的统一产物规划流程：
 * 冲压台的产物会按 1.6 的默认偏移从台底输出并标记为不可吸附；
 * 鱼缸批处理会直接把位于鱼缸方块内的产物写入其输出槽。</p>
 *
 * <p>词条升级只与被配方消耗的金属粒相关。1.6 的处理台输入不再以实体形式存在，
 * 因此消耗量由配方在匹配/装配阶段从输入谓词的消耗凭据中捕获，升级后的刀在此读取该快照。</p>
 */
public class AutumniumAffixMergeOutcome implements IPlannedItemOutcome<AutumniumAffixMergeOutcome> {
    private final Vec3 outputOffset;
    private final Item target;

    public AutumniumAffixMergeOutcome(Vec3 outputOffset, Item target) {
        this.outputOffset = outputOffset;
        this.target = target;
    }

    @Override
    public List<PlannedItem> plan(InWorldRecipeContext context) {
        RingComponentUpgradeData.Consumed consumed = RingComponentUpgradeData.get(context);
        ItemStack consumedBlade = consumed.blade();

        BladeAffixes base = consumedBlade.getItem() instanceof RingedAutumniumBroadswordItem
            ? AffixHelper.getBladeAffixes(consumedBlade)
            : BladeAffixes.EMPTY;
        ItemEnchantments storedEnchantments = AffixHelper.getTranquilEnchantments(consumedBlade);
        BladeAffixes merged = base.add(
            new BladeAffixes(consumed.iron(), consumed.copper(), consumed.gold())
        );

        // 升级后仍是偏安物品：保留其被吸收的附魔与累加后的词条。
        ItemStack result = new ItemStack(this.target);
        AffixHelper.setBladeAffixes(result, merged);
        if (!storedEnchantments.isEmpty()) {
            result.set(AddonComponents.TRANQUIL_ENCHANTMENTS, storedEnchantments);
        }

        Vec3 outputPos = context.getPos().add(this.outputOffset);
        BlockPos outputBlockPos = BlockPos.containing(outputPos);
        BlockState outputState = context.getLevel().getBlockState(outputBlockPos);
        // 与 anvillib 的 SpawnItem 一致：兼容仍实现该接口的方块输出偏移。
        if (outputState.getBlock() instanceof IRecipeResultOffsetBlock offsetBlock) {
            outputPos = outputPos.add(offsetBlock.getOffset(context.getLevel(), outputBlockPos, outputState));
        }
        return List.of(new PlannedItem(result, outputPos));
    }

    @Override
    public IRecipeOutcome.Type<AutumniumAffixMergeOutcome> getType() {
        return Type.INSTANCE;
    }

    /** 该结果仅由代码构造时注入，不经过 JSON/网络序列化，这里提供一个最小实现。 */
    public static class Type implements IRecipeOutcome.Type<AutumniumAffixMergeOutcome> {
        public static final Type INSTANCE = new Type();

        @Override
        public MapCodec<AutumniumAffixMergeOutcome> codec() {
            return MapCodec.unit(new AutumniumAffixMergeOutcome(Vec3.ZERO, Items.AIR));
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AutumniumAffixMergeOutcome> streamCodec() {
            return StreamCodec.unit(new AutumniumAffixMergeOutcome(Vec3.ZERO, Items.AIR));
        }
    }
}
