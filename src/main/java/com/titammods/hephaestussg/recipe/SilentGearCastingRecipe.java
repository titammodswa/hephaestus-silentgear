package com.titammods.hephaestussg.recipe;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestussg.registry.ModRecipes;
import com.titammods.hephaestussg.util.FluidMaterialHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.silentchaos512.gear.crafting.ingredient.PartMaterialIngredient;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.item.CompoundPartItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SilentGearCastingRecipe implements DynamicCastingRecipe {
    public static final int DEFAULT_COOLING = 100;

    public final Ingredient cast;
    public final PartMaterialIngredient material;
    public final int materialCount;
    public final ItemStack result;
    public final boolean consumeCast;
    public final int coolingTime;

    public SilentGearCastingRecipe(Ingredient cast, PartMaterialIngredient material, int materialCount, ItemStack result, boolean consumeCast, int coolingTime) {
        this.cast = cast;
        this.material = material;
        this.materialCount = materialCount;
        this.result = result;
        this.consumeCast = consumeCast;
        this.coolingTime = coolingTime;
    }

    @Override
    public Ingredient cast() {
        return cast;
    }

    @Override
    public boolean consumeCast() {
        return consumeCast;
    }

    @Override
    public int coolingTime() {
        return coolingTime;
    }

    @Override
    public boolean matches(ItemStack cast, FluidStack fluid, Level level) {
        if (!this.cast.test(cast)) return false;
        var allowedFluids = FluidMaterialHelper.materialsToFluids(level, material.getItems().toList(), materialCount);
        for (Fluid entry : allowedFluids.keySet()) {
            if (fluid.is(entry)) return true;
        }
        return false;
    }

    @Override
    public int getFluidAmount(Level level, FluidStack containedFluid) {
        var allowedFluids = FluidMaterialHelper.materialsToFluids(level, material.getItems().toList(), materialCount);
        if (allowedFluids.containsKey(containedFluid.getFluid())) {
            return allowedFluids.get(containedFluid.getFluid()).getSecond();
        }
        return containedFluid.getAmount();
    }

    @Override
    public ItemStack assemble(Level level, FluidStack containedFluid) {
        List<MaterialInstance> mats = new ArrayList<>();
        var allowedFluids = FluidMaterialHelper.materialsToFluids(level, material.getItems().toList(), materialCount);
        for (Map.Entry<Fluid, Pair<ItemStack, Integer>> entry : allowedFluids.entrySet()) {
            if (containedFluid.is(entry.getKey())) {
                var materialStack = entry.getValue().getFirst();
                for (int i = 0; i < materialCount; i++) {
                    mats.add(MaterialInstance.from(materialStack));
                }
            }
        }
        if (this.result.getItem() instanceof CompoundPartItem partItem && !mats.isEmpty()) {
            return partItem.create(mats);
        }
        return ItemStack.EMPTY;
    }

    @Override public boolean matches(SingleRecipeInput input, Level level) { return false; }
    @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.SG_GEAR_CASTING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return ModRecipes.SG_GEAR_CASTING_TYPE.get(); }

    public static class Serializer implements RecipeSerializer<SilentGearCastingRecipe> {
        private static final MapCodec<SilentGearCastingRecipe> CODEC = RecordCodecBuilder.mapCodec(
                builder -> builder.group(
                        Ingredient.CODEC.fieldOf("cast").orElse(Ingredient.EMPTY).forGetter(r -> r.cast),
                        PartMaterialIngredient.CODEC.fieldOf("material").forGetter(r -> r.material),
                        Codec.INT.fieldOf("material_count").orElse(1).forGetter(r -> r.materialCount),
                        ItemStack.CODEC.fieldOf("result").forGetter(r -> r.result),
                        Codec.BOOL.fieldOf("consume_cast").orElse(false).forGetter(r -> r.consumeCast),
                        Codec.INT.fieldOf("cooling_time").orElse(DEFAULT_COOLING).forGetter(r -> r.coolingTime)
                ).apply(builder, SilentGearCastingRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, SilentGearCastingRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override public MapCodec<SilentGearCastingRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, SilentGearCastingRecipe> streamCodec() { return STREAM_CODEC; }

        public static SilentGearCastingRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            Ingredient cast = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
            PartMaterialIngredient material = PartMaterialIngredient.STREAM_CODEC.decode(buffer);
            int materialCount = buffer.readInt();
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            boolean consumeCast = buffer.readBoolean();
            int coolingTime = buffer.readInt();
            return new SilentGearCastingRecipe(cast, material, materialCount, result, consumeCast, coolingTime);
        }

        public static void toNetwork(RegistryFriendlyByteBuf buffer, SilentGearCastingRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.cast);
            PartMaterialIngredient.STREAM_CODEC.encode(buffer, recipe.material);
            buffer.writeInt(recipe.materialCount);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeBoolean(recipe.consumeCast);
            buffer.writeInt(recipe.coolingTime);
        }
    }
}