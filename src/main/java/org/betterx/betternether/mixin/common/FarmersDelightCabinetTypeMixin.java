package org.betterx.betternether.mixin.common;

import org.betterx.betternether.config.FarmersDelightConfig;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityType.class)
public abstract class FarmersDelightCabinetTypeMixin {
    @Inject(method = "isValid", at = @At("RETURN"), cancellable = true)
    private void newDawn$allowWoodenCabinet(BlockState state, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() || !FarmersDelightConfig.isEnabled()) return;
        var block = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!"betternether".equals(block.getNamespace()) || !block.getPath().endsWith("_cabinet")) return;
        var type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey((BlockEntityType<?>) (Object) this);
        if (new ResourceLocation("farmersdelight", "cabinet").equals(type)) result.setReturnValue(true);
    }
}
