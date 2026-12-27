package dev.anvilcraft.deerplus.init;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.recipe.AutumniumHeatingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 附属自己的配方类型。
 */
public final class AddonRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, AnvilCraftDeerPlus.MOD_ID);

    /**
     * 秋枫高温升级配方。
     *
     * <p>使用独立类型而不是 AnvilCraft 的 {@code SUPER_HEATING_TYPE}：本配方带有自定义词条合并结果，
     * 若混入该类型，按 {@code SuperHeatingRecipe} 读取配方的模组会抛 {@code ClassCastException}，
     * 或在加工时绕过本配方的 outcome。世界内加工由 AnvilLib 按配方实例和触发器索引，不依赖该类型。</p>
     */
    public static final DeferredHolder<RecipeType<?>, RecipeType<AutumniumHeatingRecipe>> AUTUMNIUM_HEATING_TYPE =
        registerType("autumnium_heating");

    private AddonRecipeTypes() {
    }

    private static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> registerType(String name) {
        return RECIPE_TYPES.register(
            name, () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return AnvilCraftDeerPlus.of(name).toString();
                }
            }
        );
    }

    public static void register(IEventBus bus) {
        RECIPE_TYPES.register(bus);
    }
}
