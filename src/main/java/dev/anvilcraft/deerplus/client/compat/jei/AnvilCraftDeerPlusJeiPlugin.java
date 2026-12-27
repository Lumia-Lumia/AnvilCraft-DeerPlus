package dev.anvilcraft.deerplus.client.compat.jei;

import dev.anvilcraft.deerplus.AnvilCraftDeerPlus;
import dev.anvilcraft.deerplus.init.AddonRecipeTypes;
import dev.anvilcraft.deerplus.recipe.AutumniumHeatingRecipe;
import dev.dubhe.anvilcraft.integration.jei.AnvilCraftJeiPlugin;
import dev.dubhe.anvilcraft.integration.jei.util.JeiRecipeUtil;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.SuperHeatingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/**
 * 秋枫配方在 JEI 中的展示适配。
 *
 * <p>秋枫高温升级配方使用独立配方类型，避免被按 {@code SuperHeatingRecipe} 读取的模组误处理；
 * 这里仅为 JEI 创建展示用的 {@link SuperHeatingRecipe} 副本并挂到 AnvilCraft 的超级加热分类，
 * 不向服务端配方管理器注册这些副本。</p>
 */
@JeiPlugin
public final class AnvilCraftDeerPlusJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return AnvilCraftDeerPlus.of("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<RecipeHolder<AutumniumHeatingRecipe>> recipes = JeiRecipeUtil.getRecipeHoldersFromType(
            AddonRecipeTypes.AUTUMNIUM_HEATING_TYPE.get()
        );
        List<RecipeHolder<SuperHeatingRecipe>> displayRecipes = recipes.stream()
            .map(holder -> {
                AutumniumHeatingRecipe recipe = holder.value();
                return new RecipeHolder<>(
                    holder.id(),
                    new SuperHeatingRecipe(
                        recipe.getInputItems(),
                        recipe.getResultItems(),
                        recipe.getHasCauldron()
                    )
                );
            })
            .toList();
        registration.addRecipes(AnvilCraftJeiPlugin.SUPER_HEATING, displayRecipes);
    }
}
