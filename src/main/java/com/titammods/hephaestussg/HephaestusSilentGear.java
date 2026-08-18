package com.titammods.hephaestussg;

import com.mojang.logging.LogUtils;
import com.titammods.hephaestussg.client.ClientEvents;
import com.titammods.hephaestussg.datagen.DataGenerators;
import com.titammods.hephaestussg.registry.ModFluids;
import com.titammods.hephaestussg.registry.ModItems;
import com.titammods.hephaestussg.registry.ModRecipes;
import com.titammods.hephaestussg.registry.ModTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(HephaestusSilentGear.MODID)
public class HephaestusSilentGear {
    public static final String MODID = "hephaestus_sg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HephaestusSilentGear(IEventBus modEventBus, ModContainer modContainer) {
        ModFluids.register();

        ModItems.ITEMS.register(modEventBus);
        ModItems.BLOCKS.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ModFluids.BLOCKS.register(modEventBus);
        ModRecipes.RECIPE_TYPES.register(modEventBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        ModRecipes.INGREDIENT_TYPES.register(modEventBus);
        ModTab.TABS.register(modEventBus);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvents.register(modEventBus);
        }

        DataGenerators.register(modEventBus);
    }
}