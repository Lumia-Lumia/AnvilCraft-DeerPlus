package dev.anvilcraft.deerplus.recipe;

import com.mojang.serialization.MapCodec;
import dev.anvilcraft.deerplus.init.AddonComponents;
import dev.anvilcraft.deerplus.item.RingedAutumniumBroadswordItem;
import dev.anvilcraft.deerplus.item.property.component.AffixHelper;
import dev.anvilcraft.deerplus.item.property.component.BladeAffixes;
import dev.anvilcraft.deerplus.recipe.data.RingComponentUpgradeData;
import dev.anvilcraft.lib.v2.recipe.outcome.IRecipeOutcome;
import dev.anvilcraft.lib.v2.recipe.util.IRecipeResultOffsetBlock;
import dev.anvilcraft.lib.v2.recipe.util.InWorldRecipeContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 升级配方的词条合并结果。
 *
 * <p>词条升级只与被配方消耗的金属粒相关。1.6 的处理台输入不再以实体形式存在，
 * 因此消耗量由配方在 {@code assemble} 阶段从输入谓词的消耗凭据中捕获，
 * 升级后的刀在此读取该快照。</p>
 */
public class AutumniumAffixMergeOutcome implements IRecipeOutcome<AutumniumAffixMergeOutcome> {
    private final Vec3 outputOffset;
    private final Item target;

    public AutumniumAffixMergeOutcome(Vec3 outputOffset, Item target) {
        this.outputOffset = outputOffset;
        this.target = target;
    }

    @Override
    public void accept(InWorldRecipeContext context) {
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

        ServerLevel level = context.getLevel();
        Vec3 outputPos = context.getPos().add(this.outputOffset);
        BlockPos outputBlockPos = BlockPos.containing(outputPos);
        BlockState outputState = level.getBlockState(outputBlockPos);
        if (outputState.getBlock() instanceof IRecipeResultOffsetBlock offsetBlock) {
            outputPos = outputPos.add(offsetBlock.getOffset(level, outputBlockPos, outputState));
        }

        // 产物在全部资源提交后再生成，避免配方失败/回滚时提前刷出物品。
        Vec3 spawnPos = outputPos;
        ItemStack output = result;
        context.afterCommit(() -> {
            ItemEntity entity = new ItemEntity(
                level, spawnPos.x, spawnPos.y, spawnPos.z, output.copy(), 0, 0, 0
            );
            entity.setPickUpDelay(10);
            level.addFreshEntity(entity);
        });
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
