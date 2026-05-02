package com.fix_tfmgcontroller.mixin;

import com.drmangotea.tfmg.content.engines.base.AbstractEngineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractEngineBlockEntity.class)
public abstract class AbstractEngineBlockEntityMixin {

    @Shadow public BlockPos engineController;

    @Inject(method = "read", at = @At("TAIL"))
    private void fix_tfmgcontroller$restoreEngineControllerLink(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (compound.contains("EngineController")) {
            BlockPos restoredPos = BlockPos.of(compound.getLong("EngineController"));
            if (restoredPos.asLong() == 0L) {
                this.engineController = null;
            } else {
                this.engineController = restoredPos;
            }
        } else {
            this.engineController = null;
        }
    }
}
