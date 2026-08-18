package com.titammods.hephaestussg.mixin;

import com.titammods.hephaestussg.recipe.DynamicCastingRecipe;
import com.titammods.hephaestussg.util.CastingLogic;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.titammods.block.TableBlockEntity")
public abstract class TableBlockEntityMixin {

    @Shadow(remap = false) public int coolingTime;
    @Shadow(remap = false) public ItemStack renderResult;
    @Shadow(remap = false) public int renderTimer;
    @Shadow(remap = false) public ItemStackHandler inventory;
    @Shadow(remap = false) public FluidTank tank;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void hsg$tick(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) return;
        if (renderTimer > 0) return;
        if (!inventory.getStackInSlot(1).isEmpty()) return;

        FluidStack currentFluid = tank.getFluid();
        if (currentFluid.isEmpty()) return;

        ItemStack mold = inventory.getStackInSlot(0);
        DynamicCastingRecipe recipe = CastingLogic.findTableRecipe(level, mold, currentFluid);
        if (recipe == null) return;

        int required = recipe.getFluidAmount(level, currentFluid);
        if (currentFluid.getAmount() != required) {
            coolingTime = 0;
            ci.cancel();
            return;
        }

        coolingTime++;
        if (coolingTime >= recipe.coolingTime()) {
            coolingTime = 0;
            renderResult = recipe.assemble(level, currentFluid).copy();
            tank.drain(required, IFluidHandler.FluidAction.EXECUTE);
            if (recipe.consumeCast()) {
                inventory.setStackInSlot(0, ItemStack.EMPTY);
            }
            renderTimer = 20;

            level.playSound(null, self.getBlockPos(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS,
                    0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
            self.setChanged();
            level.sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), Block.UPDATE_ALL);
        }
        ci.cancel();
    }
}