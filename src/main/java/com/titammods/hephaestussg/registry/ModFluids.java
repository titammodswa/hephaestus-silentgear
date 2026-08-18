package com.titammods.hephaestussg.registry;

import com.titammods.hephaestussg.HephaestusSilentGear;
import com.titammods.registry.fluids.MoltenFluidType; // reuse Hephaestus' molten fluid type (tint-aware)
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, HephaestusSilentGear.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, HephaestusSilentGear.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HephaestusSilentGear.MODID);

    public enum Metal {
        CRIMSON_IRON("crimson_iron", 0xFFF0466E, 1500),
        CRIMSON_STEEL("crimson_steel", 0xFFD9143B, 1600),
        BLAZE_GOLD("blaze_gold", 0xFFD94708, 1200),
        AZURE_SILVER("azure_silver", 0xFFCFA0F3, 1000),
        AZURE_ELECTRUM("azure_electrum", 0xFF0C21DD, 1100),
        TYRIAN_STEEL("tyrian_steel", 0xFFAE107E, 1700),
        URU_METAL("uru_metal", 0xFF0B2037, 2000);

        public final String name;
        public final int color;
        public final int temperature;

        Metal(String name, int color, int temperature) {
            this.name = name;
            this.color = color;
            this.temperature = temperature;
        }
    }

    public static final Map<Metal, MoltenFluidSet> SETS = new LinkedHashMap<>();

    public static void register() {
        for (Metal metal : Metal.values()) {
            SETS.put(metal, new MoltenFluidSet(metal.name, metal.color, metal.temperature));
        }
    }

    public static Fluid source(Metal metal) {
        return SETS.get(metal).source.get();
    }

    public static class MoltenFluidSet {
        public final int tintColor;
        public DeferredHolder<FluidType, MoltenFluidType> fluidType;
        public DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        public DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;
        public DeferredBlock<LiquidBlock> block;
        public DeferredItem<BucketItem> bucket;

        public MoltenFluidSet(String materialName, int color, int temperature) {
            this.tintColor = color;

            this.fluidType = FLUID_TYPES.register("molten_" + materialName, () ->
                    new MoltenFluidType(FluidType.Properties.create()
                            .descriptionId("fluid." + HephaestusSilentGear.MODID + ".molten_" + materialName)
                            .canExtinguish(false)
                            .canConvertToSource(false)
                            .supportsBoating(false)
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                            .temperature(temperature)
                            .density(2000)
                            .viscosity(10000)
                            .lightLevel(10), color));

            BaseFlowingFluid.Properties props = new BaseFlowingFluid.Properties(
                    this.fluidType,
                    () -> this.source.get(),
                    () -> this.flowing.get()
            ).bucket(() -> this.bucket.get()).block(() -> this.block.get());

            this.source = FLUIDS.register("molten_" + materialName, () -> new BaseFlowingFluid.Source(props));
            this.flowing = FLUIDS.register("flowing_molten_" + materialName, () -> new BaseFlowingFluid.Flowing(props));

            this.block = BLOCKS.register("molten_" + materialName + "_block", () ->
                    new LiquidBlock(this.source.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA).lightLevel(s -> 15).noLootTable().liquid()));

            this.bucket = ModItems.ITEMS.register("molten_" + materialName + "_bucket", () ->
                    new BucketItem(this.source.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        }
    }
}