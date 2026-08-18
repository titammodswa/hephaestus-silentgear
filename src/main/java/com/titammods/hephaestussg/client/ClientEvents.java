package com.titammods.hephaestussg.client;

import com.titammods.hephaestussg.registry.ModFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public class ClientEvents {

    private static final ResourceLocation STILL = ResourceLocation.fromNamespaceAndPath("hephaestus", "fluid/liquid/molten_metal");
    private static final ResourceLocation FLOW = ResourceLocation.fromNamespaceAndPath("hephaestus", "fluid/liquid/molten_metal_flow");

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientEvents::onClientExtensions);
        modEventBus.addListener(ClientEvents::onClientSetup);
        modEventBus.addListener(ClientEvents::onRegisterItemColors);
    }

    private static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        for (ModFluids.Metal metal : ModFluids.Metal.values()) {
            ModFluids.MoltenFluidSet set = ModFluids.SETS.get(metal);
            final int color = set.tintColor;
            event.register((stack, tintIndex) -> tintIndex == 1 ? color : 0xFFFFFFFF, set.bucket.get());
        }
    }

    private static void onClientExtensions(RegisterClientExtensionsEvent event) {
        for (ModFluids.Metal metal : ModFluids.Metal.values()) {
            ModFluids.MoltenFluidSet set = ModFluids.SETS.get(metal);
            final int color = set.tintColor;
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return STILL; }
                @Override public ResourceLocation getFlowingTexture() { return FLOW; }
                @Override public int getTintColor() { return color; }
                @Override public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) { return color; }
            }, set.fluidType.get());
        }
    }

    @SuppressWarnings("deprecation")
    private static void onClientSetup(FMLClientSetupEvent event) {
        for (ModFluids.Metal metal : ModFluids.Metal.values()) {
            ModFluids.MoltenFluidSet set = ModFluids.SETS.get(metal);
            ItemBlockRenderTypes.setRenderLayer(set.source.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(set.flowing.get(), RenderType.translucent());
        }
    }
}