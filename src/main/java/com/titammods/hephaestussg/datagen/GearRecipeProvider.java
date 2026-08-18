package com.titammods.hephaestussg.datagen;

import com.mojang.datafixers.util.Pair;
import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.hephaestussg.recipe.SilentGearCastingRecipe;
import com.titammods.hephaestussg.recipe.SilentGearCastingRecipeBuilder;
import com.titammods.hephaestussg.registry.ModItems;
import com.titammods.hephaestussg.util.CastingMaterialCategories;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.fluids.FluidStack;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.crafting.ingredient.BlueprintIngredient;
import net.silentchaos512.gear.crafting.ingredient.GearPartIngredient;
import net.silentchaos512.gear.crafting.ingredient.PartMaterialIngredient;
import net.silentchaos512.gear.crafting.recipe.ShapedGearRecipe;
import net.silentchaos512.gear.crafting.recipe.ShapelessCompoundPartRecipe;
import net.silentchaos512.gear.crafting.recipe.ShapelessGearRecipe;
import net.silentchaos512.gear.gear.material.MaterialCategories;
import net.silentchaos512.gear.item.GearItemSet;
import net.silentchaos512.gear.item.gear.GearArmorItem;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.SgTags;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.lib.data.recipe.ExtendedShapedRecipeBuilder;
import net.silentchaos512.lib.data.recipe.ExtendedShapelessRecipeBuilder;
import net.silentchaos512.lib.util.NameUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GearRecipeProvider {

    private static final String H = "hephaestus";
    private static final int UNIT = 90;
    private static final int MOLD_FLUID = 90;

    public void generate(RecipeOutput output) {
        gearCasting(output);
        gearCrafting(output);
    }

    private static Map<String, Pair<PartMaterialIngredient, Integer>> materialCost() {
        Map<String, Pair<PartMaterialIngredient, Integer>> m = new HashMap<>();

        for (Object[] t : new Object[][]{
                {"sword", 2}, {"katana", 3}, {"machete", 3}, {"spear", 1}, {"trident", 3}, {"mace", 3},
                {"knife", 1}, {"dagger", 1}, {"pickaxe", 3}, {"shovel", 1}, {"axe", 3}, {"paxel", 5},
                {"hammer", 6}, {"excavator", 5}, {"hoe", 2}, {"mattock", 4}, {"prospector_hammer", 2},
                {"saw", 5}, {"sickle", 3}, {"shears", 2}, {"fishing_rod", 2}, {"bow", 3}, {"crossbow", 3},
                {"slingshot", 2}}) {
            m.put((String) t[0], Pair.of(
                    PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get(), CastingMaterialCategories.CASTING)
                            .not(CastingMaterialCategories.INFUSING), (Integer) t[1]));
        }
        m.put("arrow", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.PROJECTILE.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 1));
        m.put("ring", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CURIO.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 2));
        m.put("bracelet", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CURIO.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 3));
        m.put("necklace", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CURIO.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 3));
        m.put("helmet", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.HELMET.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 5));
        m.put("chestplate", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CHESTPLATE.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 8));
        m.put("leggings", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.LEGGINGS.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 7));
        m.put("boots", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.BOOTS.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 4));
        m.put("shield", Pair.of(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.ARMOR.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 2));
        return m;
    }

    private void gearCasting(RecipeOutput output) {
        RecipeOutput sgOut = output.withConditions(new ModLoadedCondition("silentgear"));
        Map<String, Pair<PartMaterialIngredient, Integer>> cost = materialCost();
        Fluid moltenSteel = fluid(H + ":molten_steel");

        GearItemSets.getIterator().forEachRemaining(set -> {
            String name = set.name();
            var castHolder = ModItems.CASTS.get(name);
            Pair<PartMaterialIngredient, Integer> amount = cost.get(name);
            if (amount == null) return;

            if (castHolder != null && !set.partName().equals("mace_core") && !set.partName().equals("elytra_wings") && moltenSteel != Fluids.EMPTY) {
                Item sgPart = item("silentgear:" + set.partName());
                if (sgPart != null) {
                    castingTable(sgOut, Ingredient.of(sgPart), true, moltenSteel, MOLD_FLUID,
                            new ItemStack(castHolder.get()), "casts/" + name);
                }
            }

            ItemStack mainPart = set.mainPart().getDefaultInstance();
            if (set.partName().equals("mace_core")) {
                SilentGearCastingRecipeBuilder.of(new ItemStack(Items.HEAVY_CORE), amount.getFirst(), amount.getSecond(), mainPart, true)
                        .save(sgOut, id("casting/silentgear/" + set.partName()));
            } else if (!set.partName().equals("elytra_wings") && castHolder != null) {
                SilentGearCastingRecipeBuilder.of(new ItemStack(castHolder.get()), amount.getFirst(), amount.getSecond(), mainPart, false)
                        .save(sgOut, id("casting/silentgear/" + set.partName()));
            }

            Item gateCast = set.partName().equals("mace_core")
                    ? Items.HEAVY_CORE
                    : (castHolder != null ? castHolder.get() : null);
            if (gateCast != null) {
                gates(sgOut, gateCast, amount.getSecond());
            }
        });

        castUniversal(sgOut, "tool_rod", SgItems.ROD.get(), moltenSteel,
                PartMaterialIngredient.of(PartTypes.ROD.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING));
        castUniversal(sgOut, "tip", SgItems.TIP.get(), moltenSteel,
                PartMaterialIngredient.of(PartTypes.TIP.get(), CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING));
    }

    private void castUniversal(RecipeOutput sgOut, String castName, Item resultPart, Fluid moltenSteel, PartMaterialIngredient mat) {
        var castHolder = ModItems.CASTS.get(castName);
        if (castHolder == null) return;
        Item cast = castHolder.get();
        if (moltenSteel != Fluids.EMPTY) {
            castingTable(sgOut, Ingredient.of(resultPart), true, moltenSteel, MOLD_FLUID, new ItemStack(cast), "casts/" + castName);
        }
        SilentGearCastingRecipeBuilder.of(new ItemStack(cast), mat, 2, new ItemStack(resultPart), false)
                .save(sgOut, id("casting/silentgear/" + castName));
        gates(sgOut, cast, 2);
    }

    private void gates(RecipeOutput output, Item cast, int count) {
        for (String fluidId : castableFluidIds()) {
            Fluid fluid = fluid(fluidId);
            if (fluid == Fluids.EMPTY) continue;
            String fluidName = ResourceLocation.parse(fluidId).getPath().replace("molten_", "");
            String castName = BuiltInRegistries.ITEM.getKey(cast).getPath();
            com.titammods.setup.ModRecipes.CastingTableRecipe gate =
                    new com.titammods.setup.ModRecipes.CastingTableRecipe(
                            Ingredient.of(cast), false, new FluidStack(fluid, count * UNIT),
                            ItemStack.EMPTY, SilentGearCastingRecipe.DEFAULT_COOLING);
            output.accept(id("casting_gate/" + castName + "/" + fluidName), gate, null);
        }
    }

    private static List<String> castableFluidIds() {
        List<String> ids = new java.util.ArrayList<>();
        for (String m : new String[]{
                "iron", "gold", "copper", "netherite", "steel", "bronze", "brass", "invar", "electrum",
                "constantan", "tin", "lead", "silver", "nickel", "aluminum", "zinc", "uranium",
                "osmium", "platinum", "enderium", "lumium", "signalum", "refined_glowstone", "refined_obsidian"}) {
            ids.add(H + ":molten_" + m);
        }
        for (String m : new String[]{
                "crimson_iron", "crimson_steel", "blaze_gold", "azure_silver", "azure_electrum", "tyrian_steel", "uru_metal"}) {
            ids.add(HephaestusSilentGear.MODID + ":molten_" + m);
        }
        return ids;
    }

    private void castingTable(RecipeOutput output, Ingredient cast, boolean consume, Fluid fluid, int amount, ItemStack result, String path) {
        com.titammods.setup.ModRecipes.CastingTableRecipe recipe = new com.titammods.setup.ModRecipes.CastingTableRecipe(
                cast, consume, new FluidStack(fluid, amount), result, 60);
        output.accept(id("casting/" + path), recipe, null);
    }

    private void gearCrafting(RecipeOutput output) {
        RecipeOutput sgOut = output.withConditions(new ModLoadedCondition("silentgear"));
        registerCompoundParts(sgOut);

        toolRecipes(sgOut, "sword", 2, GearItemSets.SWORD);
        toolRecipes(sgOut, "katana", 3, GearItemSets.KATANA);
        toolRecipes(sgOut, "machete", 3, GearItemSets.MACHETE);
        toolRecipes(sgOut, "spear", 1, GearItemSets.SPEAR);
        toolRecipes(sgOut, "trident", 3, GearItemSets.TRIDENT);
        maceRecipes(sgOut);
        toolRecipes(sgOut, "knife", 1, GearItemSets.KNIFE);
        toolRecipes(sgOut, "dagger", 1, GearItemSets.DAGGER);
        toolRecipes(sgOut, "pickaxe", 3, GearItemSets.PICKAXE);
        toolRecipes(sgOut, "shovel", 1, GearItemSets.SHOVEL);
        toolRecipes(sgOut, "axe", 3, GearItemSets.AXE);
        toolRecipes(sgOut, "paxel", 5, GearItemSets.PAXEL);
        toolRecipes(sgOut, "hammer", 6, GearItemSets.HAMMER);
        toolRecipes(sgOut, "excavator", 5, GearItemSets.EXCAVATOR);
        toolRecipes(sgOut, "hoe", 2, GearItemSets.HOE);
        toolRecipes(sgOut, "mattock", 4, GearItemSets.MATTOCK);
        toolRecipes(sgOut, "prospector_hammer", 2, GearItemSets.PROSPECTOR_HAMMER);
        toolRecipes(sgOut, "saw", 5, GearItemSets.SAW);
        toolRecipes(sgOut, "sickle", 3, GearItemSets.SICKLE);
        toolRecipes(sgOut, "shears", 2, GearItemSets.SHEARS);
        bowRecipes(sgOut, "fishing_rod", 2, GearItemSets.FISHING_ROD);
        bowRecipes(sgOut, "bow", 3, GearItemSets.BOW);
        bowRecipes(sgOut, "crossbow", 3, GearItemSets.CROSSBOW);
        bowRecipes(sgOut, "slingshot", 2, GearItemSets.SLINGSHOT);
        arrowRecipes(sgOut, "arrow", GearItemSets.ARROW);
        curioRecipes(sgOut, "ring", 2, GearItemSets.RING);
        curioRecipes(sgOut, "bracelet", 3, GearItemSets.BRACELET);
        curioRecipes(sgOut, "necklace", 3, GearItemSets.NECKLACE);
        armorRecipes(sgOut, 5, GearItemSets.HELMET);
        armorRecipes(sgOut, 8, GearItemSets.CHESTPLATE);
        armorRecipes(sgOut, 7, GearItemSets.LEGGINGS);
        armorRecipes(sgOut, 4, GearItemSets.BOOTS);

        shapelessPart(RecipeCategory.COMBAT, GearItemSets.SHIELD.mainPart())
                .requires(BlueprintIngredient.of(GearItemSets.SHIELD))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.SHIELD.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 2)
                .save(sgOut, SilentGear.getId("gear/shield_plate"));
        shapelessGear(RecipeCategory.COMBAT, GearItemSets.SHIELD.gearItem())
                .requires(BlueprintIngredient.of(GearItemSets.SHIELD))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.SHIELD.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 2)
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .save(sgOut, SilentGear.getId("gear/shield_quick"));
        shapelessGear(RecipeCategory.TOOLS, GearItemSets.SHIELD.gearItem())
                .requires(BlueprintIngredient.of(GearItemSets.SHIELD))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), 2)
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .save(sgOut, id("gear/alloy_shield"));

        roughRecipes(sgOut);
    }

    @SuppressWarnings("removal")
    private void roughRecipes(RecipeOutput sgOut) {
        shapedGear(RecipeCategory.COMBAT, GearItemSets.SWORD.gearItem())
                .pattern("#").pattern("#").pattern("/")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/sword"));
        shapedGear(RecipeCategory.COMBAT, GearItemSets.DAGGER.gearItem())
                .pattern("#").pattern("/")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/dagger"));
        shapedGear(RecipeCategory.COMBAT, GearItemSets.KNIFE.gearItem())
                .pattern(" #").pattern("/ ")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/knife"));
        shapedGear(RecipeCategory.TOOLS, GearItemSets.PICKAXE.gearItem())
                .pattern("###").pattern(" / ").pattern(" / ")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/pickaxe"));
        shapedGear(RecipeCategory.TOOLS, GearItemSets.SHOVEL.gearItem())
                .pattern("#").pattern("/").pattern("/")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/shovel"));
        shapedGear(RecipeCategory.TOOLS, GearItemSets.AXE.gearItem())
                .pattern("##").pattern("#/").pattern(" /")
                .define('#', PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .define('/', SgTags.Items.RODS_ROUGH)
                .save(sgOut, SilentGear.getId("gear/rough/axe"));
    }

    private void registerCompoundParts(RecipeOutput consumer) {
        compoundPart(SgItems.ROD, 4)
                .requires(BlueprintIngredient.of(SgItems.ROD_BLUEPRINT.get()))
                .requires(PartMaterialIngredient.of(PartTypes.ROD.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 2)
                .save(consumer, SilentGear.getId("part/rod"));
        compoundPart(SgItems.TIP, 1)
                .requires(BlueprintIngredient.of(SgItems.TIP_BLUEPRINT.get()))
                .requires(PartMaterialIngredient.of(PartTypes.TIP.get()).not(CastingMaterialCategories.CASTING))
                .save(consumer, SilentGear.getId("part/tip"));
        shapelessPart(RecipeCategory.TOOLS, SgItems.ROD)
                .requires(BlueprintIngredient.of(SgItems.ROD_BLUEPRINT.get()))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), 2)
                .save(consumer, id("part/rod"));
        shapelessPart(RecipeCategory.TOOLS, SgItems.TIP)
                .requires(BlueprintIngredient.of(SgItems.TIP_BLUEPRINT.get()))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM))
                .save(consumer, id("part/tip"));
    }

    private void toolRecipes(RecipeOutput consumer, String name, int mainCount, GearItemSet<?> itemSet) {
        var ingredient = PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING);
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(ingredient, mainCount)
                .save(consumer, SilentGear.getId("gear/" + name + "_head"));
        shapelessGear(RecipeCategory.TOOLS, itemSet.gearItem())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(ingredient, mainCount)
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .save(consumer, SilentGear.getId("gear/" + name + "_quick"));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), mainCount)
                .save(consumer, id("gear/" + name + "_head"));
    }

    private void maceRecipes(RecipeOutput output) {
        var itemSet = GearItemSets.MACE;
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Items.HEAVY_CORE)
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 3)
                .save(output, SilentGear.getId("gear/mace_core"));
        shapelessGear(RecipeCategory.TOOLS, itemSet.gearItem())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Items.HEAVY_CORE)
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), 3)
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .save(output, SilentGear.getId("gear/mace_quick"));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Items.HEAVY_CORE)
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), 3)
                .save(output, id("gear/mace_core"));
    }

    private void bowRecipes(RecipeOutput consumer, String name, int mainCount, GearItemSet<?> itemSet) {
        shapelessPart(RecipeCategory.COMBAT, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), mainCount)
                .save(consumer, SilentGear.getId("gear/" + name + "_main"));
        shapelessGear(RecipeCategory.COMBAT, itemSet.gearItem())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), mainCount)
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .requires(GearPartIngredient.of(PartTypes.CORD.get()))
                .save(consumer, SilentGear.getId("gear/" + name + "_quick"));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), mainCount)
                .save(consumer, id("gear/" + name + "_main"));
    }

    private void arrowRecipes(RecipeOutput consumer, String name, GearItemSet<?> itemSet) {
        shapelessPart(RecipeCategory.COMBAT, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.PROJECTILE.get()).not(CastingMaterialCategories.CASTING))
                .save(consumer, SilentGear.getId("gear/" + name + "_head"));
        shapelessGear(RecipeCategory.COMBAT, itemSet.gearItem())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.TOOL.get()).not(CastingMaterialCategories.CASTING))
                .requires(GearPartIngredient.of(PartTypes.ROD.get()))
                .requires(GearPartIngredient.of(PartTypes.FLETCHING.get()))
                .save(consumer, SilentGear.getId("gear/" + name + "_quick"));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM))
                .save(consumer, id("gear/" + name + "_head"));
    }

    private void armorRecipes(RecipeOutput consumer, int mainCount, GearItemSet<? extends GearArmorItem> itemSet) {
        shapelessPart(RecipeCategory.COMBAT, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), itemSet.gearItem().getGearType()).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), mainCount)
                .save(consumer, SilentGear.getId("gear/" + NameUtils.fromItem(itemSet.mainPart()).getPath()));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), mainCount)
                .save(consumer, id("gear/" + NameUtils.fromItem(itemSet.mainPart()).getPath() + "_head"));
    }

    private void curioRecipes(RecipeOutput consumer, String name, int mainCount, GearItemSet<?> itemSet) {
        shapelessPart(RecipeCategory.MISC, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CURIO.get(), MaterialCategories.METAL, CastingMaterialCategories.CRUDE).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), mainCount)
                .save(consumer, SilentGear.getId("gear/" + name + "_main_only"));
        shapelessGear(RecipeCategory.MISC, itemSet.gearItem())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(PartMaterialIngredient.of(PartTypes.MAIN.get(), GearTypes.CURIO.get(), MaterialCategories.METAL, CastingMaterialCategories.CRUDE).not(CastingMaterialCategories.CASTING).not(CastingMaterialCategories.INFUSING), mainCount)
                .requires(GearPartIngredient.of(PartTypes.SETTING.get()))
                .save(consumer, SilentGear.getId("gear/" + name + "_quick"));
        shapelessPart(RecipeCategory.TOOLS, itemSet.mainPart())
                .requires(BlueprintIngredient.of(itemSet))
                .requires(Ingredient.of(SgItems.ALLOY_INGOT, SgItems.CRUDE_ALLOY, SgItems.SUPER_ALLOY, SgItems.HYBRID_GEM), mainCount)
                .save(consumer, id("gear/" + name + "_main_only"));
    }

    private static ExtendedShapedRecipeBuilder.Basic<ShapedGearRecipe> shapedGear(RecipeCategory category, ItemLike item) {
        return new ExtendedShapedRecipeBuilder.Basic<>(category, new ItemStack(item), ShapedGearRecipe::new);
    }

    private static ExtendedShapelessRecipeBuilder.Basic<ShapelessCompoundPartRecipe> shapelessPart(RecipeCategory category, ItemLike item) {
        return new ExtendedShapelessRecipeBuilder.Basic<>(category, new ItemStack(item), ShapelessCompoundPartRecipe::new);
    }

    private static ExtendedShapelessRecipeBuilder.Basic<ShapelessGearRecipe> shapelessGear(RecipeCategory category, ItemLike item) {
        return new ExtendedShapelessRecipeBuilder.Basic<>(category, new ItemStack(item), ShapelessGearRecipe::new);
    }

    private static ExtendedShapelessRecipeBuilder.Basic<ShapelessCompoundPartRecipe> compoundPart(net.neoforged.neoforge.registries.DeferredItem<?> item, int count) {
        return new ExtendedShapelessRecipeBuilder.Basic<>(RecipeCategory.MISC, item.toStack(count), ShapelessCompoundPartRecipe::new);
    }

    private static Fluid fluid(String id) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.parse(id));
    }

    private static Item item(String id) {
        Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return i == Items.AIR ? null : i;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HephaestusSilentGear.MODID, path);
    }
}