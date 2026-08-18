package com.titammods.hephaestussg.datagen;

import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.hephaestussg.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider {

    private static final String H = "hephaestus";
    private static final String SG = "silentgear";
    private static final int UNIT = 90;

    public RecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        exclusiveMetals(output);
        alloys(output);
        uruCrafting(output);
        new GearRecipeProvider().generate(output);
    }

    private void exclusiveMetals(RecipeOutput output) {
        var sgOut = output.withConditions(new ModLoadedCondition("silentgear"));
        exclusiveMetal(sgOut, "crimson_iron", 1500, ingotOf(SG, "crimson_iron"), null);
        exclusiveMetal(sgOut, "crimson_steel", 1600, ingotOf(SG, "crimson_steel"), null);
        exclusiveMetal(sgOut, "blaze_gold", 1200, ingotOf(SG, "blaze_gold"), null);
        exclusiveMetal(sgOut, "azure_silver", 1000, ingotOf(SG, "azure_silver"), null);
        exclusiveMetal(sgOut, "azure_electrum", 1100, ingotOf(SG, "azure_electrum"), null);
        exclusiveMetal(sgOut, "tyrian_steel", 1700, ingotOf(SG, "tyrian_steel"), null);
        exclusiveMetal(output, "uru_metal", 2000,
                ModItems.URU_METAL_INGOT.get(), ModItems.URU_METAL_BLOCK_ITEM.get());
    }

    private void exclusiveMetal(RecipeOutput output, String name, int temp, Item ingot, Item block) {
        Fluid molten = fluid(HephaestusSilentGear.MODID + ":molten_" + name);
        if (molten == Fluids.EMPTY) return;

        melting(output, cTag("ingots/" + name), molten, UNIT, temp, 200, "melting/ingots/" + name);
        melting(output, cTag("nuggets/" + name), molten, 10, temp, 100, "melting/nuggets/" + name);
        melting(output, cTag("storage_blocks/" + name), molten, 810, temp, 30000, "melting/storage_blocks/" + name);

        Item ingotCast = item(H + ":ingot_cast");
        if (ingot != null && ingotCast != null) {
            castingTable(output, molten, UNIT, ingotCast, false, ingot, 60, "casting/ingots/" + name);
        }
        if (block != null) {
            castingBasin(output, molten, 810, block, 120, "casting/storage_blocks/" + name);
        }
    }

    private void alloys(RecipeOutput output) {
        var sgOut = output.withConditions(new ModLoadedCondition("silentgear"));
        alloy(sgOut, "crimson_steel", 1600, new FluidStack(self("crimson_iron"), 810),
                new FluidStack(heph("blaze"), 200), new FluidStack(heph("magma_cream"), 100));
        alloy(sgOut, "blaze_gold", 1200, new FluidStack(heph("gold"), UNIT),
                new FluidStack(heph("blaze"), 200));
        alloy(sgOut, "azure_electrum", 1100, new FluidStack(self("azure_silver"), 360),
                new FluidStack(heph("gold"), 180), new FluidStack(heph("ender"), 100));
        alloy(sgOut, "tyrian_steel", 1700, new FluidStack(self("crimson_steel"), UNIT),
                new FluidStack(self("azure_electrum"), UNIT), new FluidStack(heph("shulker_shell"), 100),
                new FluidStack(heph("ancient_debris"), 100));
        alloy(output, "uru_metal", 2000, new FluidStack(self("tyrian_steel"), UNIT),
                new FluidStack(heph("netherite"), UNIT), new FluidStack(heph("ancient_debris"), UNIT));
    }

    private void alloy(RecipeOutput output, String resultName, int temp, FluidStack... inputs) {
        Fluid out = fluid(HephaestusSilentGear.MODID + ":molten_" + resultName);
        if (out == Fluids.EMPTY) return;
        List<FluidStack> in = new ArrayList<>();
        for (FluidStack s : inputs) if (!s.isEmpty()) in.add(s);
        if (in.size() < 2) return;
        com.titammods.recipe.AlloyRecipe recipe =
                new com.titammods.recipe.AlloyRecipe(in, new FluidStack(out, UNIT), temp);
        output.accept(id("alloying/" + resultName), recipe, null);
    }

    private void uruCrafting(RecipeOutput output) {
        Item ingot = ModItems.URU_METAL_INGOT.get();
        Item nugget = ModItems.URU_METAL_NUGGET.get();
        Item block = ModItems.URU_METAL_BLOCK_ITEM.get();

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nugget, 9).requires(ingot)
                .unlockedBy("has_ingot", has(ingot)).save(output, id("crafting/uru_metal_nugget_from_ingot"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ingot).pattern("NNN").pattern("NNN").pattern("NNN")
                .define('N', nugget).unlockedBy("has_nugget", has(nugget))
                .save(output, id("crafting/uru_metal_ingot_from_nuggets"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, block).pattern("III").pattern("III").pattern("III")
                .define('I', ingot).unlockedBy("has_ingot", has(ingot))
                .save(output, id("crafting/uru_metal_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9).requires(block)
                .unlockedBy("has_block", has(block)).save(output, id("crafting/uru_metal_ingot_from_block"));
    }

    private void melting(RecipeOutput output, Ingredient in, Fluid fluid, int amount, int temp, int time, String path) {
        com.titammods.setup.ModRecipes.MeltingRecipe recipe = new com.titammods.setup.ModRecipes.MeltingRecipe(
                in, new FluidStack(fluid, amount), fuelForTemp(temp), temp, time);
        output.accept(id(path), recipe, null);
    }

    private void castingTable(RecipeOutput output, Fluid fluid, int amount, Item cast, boolean consume, Item result, int time, String path) {
        com.titammods.setup.ModRecipes.CastingTableRecipe recipe = new com.titammods.setup.ModRecipes.CastingTableRecipe(
                Ingredient.of(cast), consume, new FluidStack(fluid, amount), new ItemStack(result), time);
        output.accept(id(path), recipe, null);
    }

    private void castingBasin(RecipeOutput output, Fluid fluid, int amount, Item result, int time, String path) {
        com.titammods.setup.ModRecipes.CastingBasinRecipe recipe = new com.titammods.setup.ModRecipes.CastingBasinRecipe(
                new FluidStack(fluid, amount), new ItemStack(result), time);
        output.accept(id(path), recipe, null);
    }

    private FluidStack fuelForTemp(int temp) {
        if (temp <= 1000) return new FluidStack(Fluids.LAVA, 50);
        Fluid blaze = fluid(H + ":molten_blaze");
        return blaze == Fluids.EMPTY ? new FluidStack(Fluids.LAVA, 50) : new FluidStack(blaze, 50);
    }

    private static Fluid heph(String name) { return fluid(H + ":molten_" + name); }
    private static Fluid self(String name) { return fluid(HephaestusSilentGear.MODID + ":molten_" + name); }

    private static Fluid fluid(String id) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.parse(id));
    }

    private static Item item(String id) {
        Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return i == Items.AIR ? null : i;
    }

    private static Item ingotOf(String ns, String name) {
        return item(ns + ":" + name + "_ingot");
    }

    private static Ingredient cTag(String path) {
        return Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path)));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HephaestusSilentGear.MODID, path);
    }
}