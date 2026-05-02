package com.fix_tfmgcontroller.mixin;

import com.drmangotea.tfmg.content.engines.engine_controller.EngineControllerBlockEntity;
import com.drmangotea.tfmg.content.engines.types.AbstractSmallEngineBlockEntity;
import com.fix_tfmgcontroller.api.EngineSettingsAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EngineControllerBlockEntity.class)
public abstract class EngineControllerBlockEntityMixin {

    @Shadow public AbstractSmallEngineBlockEntity engine;
    @Shadow public boolean clutch;
    @Shadow public BlockPos enginePos;
    @Shadow public int accelerationRate;
    @Shadow public com.drmangotea.tfmg.content.engines.upgrades.TransmissionUpgrade.TransmissionState shift;
    @Shadow public abstract void updateShift();
    @Shadow public boolean engineStarted;

    @Inject(method = "read", at = @At("TAIL"))
    private void fix_tfmgcontroller$fixMissingEnginePos(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (!compound.contains("EnginePos")) {
            enginePos = null;
            engine = null;
            return;
        }


        if (enginePos != null && enginePos.asLong() == 0L) {
            EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
            if (self.getLevel() == null || !(self.getLevel().getBlockEntity(enginePos) instanceof AbstractSmallEngineBlockEntity)) {
                enginePos = null;
                engine = null;
            }
        }
    }

    @Inject(method = "updateEngine", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$fixUpdateEngine(CallbackInfo ci) {
        EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
        AbstractSmallEngineBlockEntity resolvedEngine = fix_tfmgcontroller$resolveEngine();
        if (resolvedEngine == null) {
            ci.cancel();
            return;
        }

        AbstractSmallEngineBlockEntity controller = resolvedEngine.getControllerBE();
        controller.engineController = self.getBlockPos();
        controller.highestSignal = accelerationRate / 15.0F;
        controller.updateRotation();
        ci.cancel();
    }

    @Inject(method = "updateShift", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$fixUpdateShift(CallbackInfo ci) {
        EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
        AbstractSmallEngineBlockEntity resolvedEngine = fix_tfmgcontroller$resolveEngine();
        if (resolvedEngine == null) {
            ci.cancel();
            return;
        }

        AbstractSmallEngineBlockEntity controller = resolvedEngine.getControllerBE();
        controller.shift = shift;
        controller.clutchPressed = clutch;
        controller.updateGeneratedRotation();
        if (controller.engineLength() > 1) {
            BlockPos tailPos = BlockPos.of(controller.engines.get(controller.engineLength() - 1));
            if (self.getLevel().getBlockEntity(tailPos) instanceof AbstractSmallEngineBlockEntity tailEngine) {
                tailEngine.updateGeneratedRotation();
            }
        }
        ci.cancel();
    }

    @Inject(method = "disconnectEngine", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$fixDisconnectEngine(CallbackInfo ci) {
        EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
        AbstractSmallEngineBlockEntity resolvedEngine = fix_tfmgcontroller$resolveEngine();
        if (resolvedEngine != null) {
            AbstractSmallEngineBlockEntity controller = resolvedEngine.getControllerBE();
            controller.highestSignal = 0;
            controller.engineController = null;
            controller.updateGeneratedRotation();
        }
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void fix_tfmgcontroller$keepEngineReferenceFresh(CallbackInfo ci) {

        EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
        if (self.getLevel() == null || enginePos == null) {
            return;
        }
        if (engine != null && !engine.isRemoved() && engine.getBlockPos().equals(enginePos)) {
            return;
        }
        if (self.getLevel().getBlockEntity(enginePos) instanceof AbstractSmallEngineBlockEntity resolved) {
            engine = resolved;
        } else {
            engine = null;
        }
    }

    @Inject(method = "shiftForward", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$requireClutchForForwardShift(CallbackInfo ci) {
        if (!fix_tfmgcontroller$functionsDisabled() && !clutch) {
            ci.cancel();
        }
    }

    @Inject(method = "shiftBack", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$requireClutchForBackwardShift(CallbackInfo ci) {
        if (!fix_tfmgcontroller$functionsDisabled() && !clutch) {
            ci.cancel();
        }
    }

    @Inject(method = "handleInput", at = @At("TAIL"))
    private void fix_tfmgcontroller$syncClutchState(java.util.Collection<Integer> currentlyPressed, boolean press, CallbackInfo ci) {
        if (!fix_tfmgcontroller$functionsDisabled()) {
            updateShift();
        }
    }

    @Inject(method = "tickBraking", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$disableBrakeWhenFunctionsDisabled(CallbackInfo ci) {
        if (fix_tfmgcontroller$functionsDisabled()) {
            ci.cancel();
        }
    }

    private boolean fix_tfmgcontroller$functionsDisabled() {
        if (enginePos == null || ((EngineControllerBlockEntity) (Object) this).getLevel() == null) {
            return false;
        }

        if (!(((EngineControllerBlockEntity) (Object) this).getLevel().getBlockEntity(enginePos) instanceof AbstractSmallEngineBlockEntity engine)) {
            return false;
        }

        AbstractSmallEngineBlockEntity controller = engine.getControllerBE();
        return controller instanceof EngineSettingsAccess access && access.fix_tfmgcontroller$isFunctionsDisabled();
    }

    @Unique
    private AbstractSmallEngineBlockEntity fix_tfmgcontroller$resolveEngine() {
        EngineControllerBlockEntity self = (EngineControllerBlockEntity) (Object) this;
        if (engine != null && !engine.isRemoved() && (enginePos == null || engine.getBlockPos().equals(enginePos))) {
            return engine;
        }

        if (self.getLevel() == null) {
            engine = null;
            return null;
        }

        if (enginePos != null && self.getLevel().getBlockEntity(enginePos) instanceof AbstractSmallEngineBlockEntity resolved) {
            engine = resolved;
            return resolved;
        }

        engine = null;
        return null;
    }
}
