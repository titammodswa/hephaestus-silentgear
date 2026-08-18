package com.titammods.hephaestussg.util;

import com.titammods.hephaestussg.recipe.DynamicCastingRecipe;
import com.titammods.hephaestussg.recipe.SilentGearCastingRecipe;
import com.titammods.hephaestussg.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class CastingLogic {

    public static DynamicCastingRecipe findTableRecipe(Level level, ItemStack mold, FluidStack fluid) {
        if (level == null || fluid.isEmpty()) return null;
        for (RecipeHolder<SilentGearCastingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.SG_GEAR_CASTING_TYPE.get())) {
            SilentGearCastingRecipe recipe = holder.value();
            if (recipe.matches(mold, fluid, level)) {
                return recipe;
            }
        }
        return null;
    }
}
