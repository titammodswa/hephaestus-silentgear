package com.titammods.hephaestussg.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public interface DynamicCastingRecipe extends Recipe<SingleRecipeInput> {

    Ingredient cast();

    boolean consumeCast();

    int coolingTime();

    boolean matches(ItemStack cast, FluidStack fluid, Level level);

    int getFluidAmount(Level level, FluidStack fluid);

    ItemStack assemble(Level level, FluidStack fluid);
}
