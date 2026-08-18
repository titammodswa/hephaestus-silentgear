package com.titammods.hephaestussg.datagen;

import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.hephaestussg.registry.ModFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(net.minecraft.data.PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, HephaestusSilentGear.MODID, existingFileHelper);
    }

    private static final Map<String, String> CAST_TEXTURES = new LinkedHashMap<>() {{
        put("sword", "sword_blade_cast");
        put("katana", "katana_blade_cast");
        put("machete", "machete_blade_cast");
        put("spear", "spear_tip_cast");
        put("trident", "trident_prongs_cast");
        put("mace", "mace_core_cast");
        put("knife", "knife_blade_cast");
        put("dagger", "dagger_blade_cast");
        put("pickaxe", "pickaxe_head_cast");
        put("shovel", "shovel_head_cast");
        put("axe", "axe_head_cast");
        put("paxel", "paxel_head_cast");
        put("hammer", "hammer_head_cast");
        put("excavator", "excavator_head_cast");
        put("hoe", "hoe_head_cast");
        put("mattock", "mattock_head_cast");
        put("prospector_hammer", "prospector_hammer_head_cast");
        put("saw", "saw_blade_cast");
        put("sickle", "sickle_blade_cast");
        put("shears", "shear_blades_cast");
        put("fishing_rod", "fishing_reel_and_hook_cast");
        put("bow", "bow_limbs_cast");
        put("crossbow", "crossbow_limbs_cast");
        put("slingshot", "slingshot_limbs_cast");
        put("arrow", "arrow_heads_cast");
        put("ring", "ring_shank_cast");
        put("bracelet", "bracelet_band_cast");
        put("necklace", "necklace_chain_cast");
        put("helmet", "helmet_plates_cast");
        put("chestplate", "chestplate_plates_cast");
        put("leggings", "leggings_plates_cast");
        put("boots", "boot_plates_cast");
        put("shield", "shield_plate_cast");
        put("tool_rod", "tool_rod_cast");
        put("tip", "tip_cast");
    }};

    @Override
    protected void registerModels() {
        ResourceLocation generated = ResourceLocation.parse("item/generated");
        for (Map.Entry<String, String> e : CAST_TEXTURES.entrySet()) {
            singleTexture(e.getKey() + "_cast", generated, "layer0", modLoc("item/silentgear/" + e.getValue()));
        }
        singleTexture("uru_metal_ingot", generated, "layer0", modLoc("item/uru_metal_ingot"));
        singleTexture("uru_metal_nugget", generated, "layer0", modLoc("item/uru_metal_nugget"));
        withExistingParent("uru_metal_block", modLoc("block/uru_metal_block"));

        for (ModFluids.Metal metal : ModFluids.Metal.values()) {
            withExistingParent("molten_" + metal.name + "_bucket",
                    ResourceLocation.fromNamespaceAndPath("neoforge", "item/bucket"))
                    .customLoader(DynamicFluidContainerModelBuilder::begin)
                    .fluid(ModFluids.SETS.get(metal).source.get());
        }
    }
}