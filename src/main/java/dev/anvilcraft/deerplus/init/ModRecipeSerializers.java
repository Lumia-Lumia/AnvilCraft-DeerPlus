package dev.anvilcraft.deerplus.init;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.recipe.AutumniumHeatingRecipe;
import dev.anvilcraft.deerplus.recipe.AutumniumStampingRecipe;
import dev.anvilcraft.deerplus.recipe.RingedAutumniumBroadswordCraftingRecipe;
import dev.anvilcraft.deerplus.recipe.RingedAutumniumBroadswordRepairRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 附属的自定义配方序列化器。
 */
public class ModRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> DR = DeferredRegister.create(
        Registries.RECIPE_SERIALIZER, AnvilCraftDeerPlus.MOD_ID
    );

    /** 三环刀工作台合成（按金属粒动态设置词条） */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RingedAutumniumBroadswordCraftingRecipe>>
        AUTUMNIUM_RING_BLADE_CRAFTING =
        DR.register("ringed_autumnium_broadsword_crafting", () -> RingedAutumniumBroadswordCraftingRecipe.SERIALIZER);

    /** 大环刀工作台修复（保留词条） */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RingedAutumniumBroadswordRepairRecipe>>
        AUTUMNIUM_RING_BLADE_REPAIR =
        DR.register("ringed_autumnium_broadsword_repair", () -> RingedAutumniumBroadswordRepairRecipe.SERIALIZER);

    /** 冲压升级（三环→五环） */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AutumniumStampingRecipe>>
        AUTUMNIUM_STAMPING =
        DR.register("autumnium_stamping", () -> AutumniumStampingRecipe.SERIALIZER);

    /** 高温熔炼升级（五环→七环） */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AutumniumHeatingRecipe>>
        AUTUMNIUM_HEATING =
        DR.register("autumnium_heating", () -> AutumniumHeatingRecipe.SERIALIZER);

    public static void register(IEventBus bus) {
        DR.register(bus);
    }
}
