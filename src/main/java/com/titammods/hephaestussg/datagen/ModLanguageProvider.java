package com.titammods.hephaestussg.datagen;

import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.hephaestussg.registry.ModFluids;
import com.titammods.hephaestussg.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, HephaestusSilentGear.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + HephaestusSilentGear.MODID, "Hephaestus: Silent Gear");

        for (String name : ModItems.CAST_NAMES) {
            add("item." + HephaestusSilentGear.MODID + "." + name + "_cast", titleCase(name) + " Cast");
        }

        add("item." + HephaestusSilentGear.MODID + ".uru_metal_ingot", "Uru Metal Ingot");
        add("item." + HephaestusSilentGear.MODID + ".uru_metal_nugget", "Uru Metal Nugget");
        add("block." + HephaestusSilentGear.MODID + ".uru_metal_block", "Block of Uru Metal");
        add("material." + HephaestusSilentGear.MODID + ".uru_metal", "Uru Metal");

        for (ModFluids.Metal metal : ModFluids.Metal.values()) {
            String pretty = "Molten " + titleCase(metal.name);
            add("fluid." + HephaestusSilentGear.MODID + ".molten_" + metal.name, pretty);
            add("item." + HephaestusSilentGear.MODID + ".molten_" + metal.name + "_bucket", pretty + " Bucket");
            add("block." + HephaestusSilentGear.MODID + ".molten_" + metal.name + "_block", pretty);
        }
    }

    private static String titleCase(String s) {
        String[] parts = s.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(' ');
        }
        return sb.toString().trim();
    }
}
