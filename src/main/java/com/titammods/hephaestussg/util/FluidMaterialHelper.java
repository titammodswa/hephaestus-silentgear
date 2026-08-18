package com.titammods.hephaestussg.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FluidMaterialHelper {

    public static Map<Fluid, Pair<ItemStack, Integer>> materialsToFluids(Level level, List<ItemStack> materialItems, int materialCount) {
        Map<Fluid, Pair<ItemStack, Integer>> result = new LinkedHashMap<>();
        if (level == null) return result;

        var meltingType = com.titammods.setup.ModRecipes.MELTING_TYPE.get();

        for (RecipeHolder<com.titammods.setup.ModRecipes.MeltingRecipe> holder : level.getRecipeManager().getAllRecipesFor(meltingType)) {
            com.titammods.setup.ModRecipes.MeltingRecipe recipe = holder.value();
            for (ItemStack stack : materialItems) {
                if (stack.isEmpty()) continue;
                if (recipe.input().test(stack)) {
                    FluidStack out = recipe.output();
                    if (out.isEmpty()) continue;
                    Fluid fluid = out.getFluid();
                    int total = out.getAmount() * materialCount;
                    result.putIfAbsent(fluid, Pair.of(stack.copy(), total));
                }
            }
        }
        return result;
    }
}