package com.titammods.hephaestussg.registry;

import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.hephaestussg.recipe.GearComponentIngredient;
import com.titammods.hephaestussg.recipe.SilentGearCastingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, HephaestusSilentGear.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, HephaestusSilentGear.MODID);
    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, HephaestusSilentGear.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SilentGearCastingRecipe>> SG_GEAR_CASTING_TYPE =
            RECIPE_TYPES.register("sg_gear_casting", () -> new RecipeType<>() {
                @Override public String toString() { return HephaestusSilentGear.MODID + ":sg_gear_casting"; }
            });

    public static final DeferredHolder<RecipeSerializer<?>, SilentGearCastingRecipe.Serializer> SG_GEAR_CASTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("sg_gear_casting", SilentGearCastingRecipe.Serializer::new);

    public static final DeferredHolder<IngredientType<?>, IngredientType<GearComponentIngredient>> GEAR_INGREDIENT_TYPE =
            INGREDIENT_TYPES.register("component", () -> new IngredientType<>(GearComponentIngredient.CODEC));
}
