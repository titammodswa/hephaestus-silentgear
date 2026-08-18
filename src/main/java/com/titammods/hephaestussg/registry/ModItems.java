package com.titammods.hephaestussg.registry;

import com.titammods.hephaestussg.HephaestusSilentGear;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HephaestusSilentGear.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HephaestusSilentGear.MODID);

    public static final Map<String, DeferredItem<Item>> CASTS = new LinkedHashMap<>();

    public static final String[] CAST_NAMES = new String[]{
            "sword", "katana", "machete", "spear", "trident", "mace",
            "knife", "dagger", "pickaxe", "shovel", "axe", "paxel", "hammer",
            "excavator", "hoe", "mattock", "prospector_hammer", "saw", "sickle",
            "shears", "fishing_rod", "bow", "crossbow", "slingshot", "arrow",
            "ring", "bracelet", "necklace",
            "helmet", "chestplate", "leggings", "boots", "shield",
            "tool_rod", "tip"
    };

    static {
        for (String name : CAST_NAMES) {
            CASTS.put(name, registerItem(name + "_cast"));
        }
    }

    public static final DeferredBlock<Block> URU_METAL_BLOCK = BLOCKS.register("uru_metal_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)));
    public static final DeferredItem<BlockItem> URU_METAL_BLOCK_ITEM =
            ITEMS.register("uru_metal_block", () -> new BlockItem(URU_METAL_BLOCK.get(), new Item.Properties()));
    public static final DeferredItem<Item> URU_METAL_INGOT = registerItem("uru_metal_ingot");
    public static final DeferredItem<Item> URU_METAL_NUGGET = registerItem("uru_metal_nugget");

    public static DeferredItem<Item> registerItem(String name) {
        return registerItem(name, () -> new Item(new Item.Properties()));
    }

    public static DeferredItem<Item> registerItem(String name, Supplier<Item> supplier) {
        return ITEMS.register(name, supplier);
    }
}
