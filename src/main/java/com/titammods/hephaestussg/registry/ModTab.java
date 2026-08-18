package com.titammods.hephaestussg.registry;

import com.titammods.hephaestussg.HephaestusSilentGear;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTab {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HephaestusSilentGear.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + HephaestusSilentGear.MODID))
                    .icon(() -> new ItemStack(ModItems.CASTS.get("pickaxe").get()))
                    .displayItems((params, output) -> {
                        ModItems.CASTS.values().forEach(i -> output.accept(i.get()));
                        output.accept(ModItems.URU_METAL_INGOT.get());
                        output.accept(ModItems.URU_METAL_NUGGET.get());
                        output.accept(ModItems.URU_METAL_BLOCK_ITEM.get());
                        ModFluids.SETS.values().forEach(set -> output.accept(set.bucket.get()));
                    })
                    .build());
}
