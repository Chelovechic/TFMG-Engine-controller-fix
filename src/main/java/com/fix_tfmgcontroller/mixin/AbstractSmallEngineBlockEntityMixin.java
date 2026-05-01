package com.fix_tfmgcontroller.mixin;

import com.drmangotea.tfmg.content.engines.types.AbstractSmallEngineBlockEntity;
import com.drmangotea.tfmg.content.engines.upgrades.EngineUpgrade;
import com.drmangotea.tfmg.content.engines.upgrades.TransmissionUpgrade;
import com.drmangotea.tfmg.content.engines.engine_controller.EngineControllerBlockEntity;
import com.drmangotea.tfmg.registry.TFMGDataComponents;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.fix_tfmgcontroller.FixTFMGController;
import com.fix_tfmgcontroller.api.BoundControllerAccess;
import com.fix_tfmgcontroller.api.EngineSettingsAccess;
import com.fix_tfmgcontroller.content.enginecontrollersetting.GearRatios;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

import static com.simibubi.create.content.kinetics.base.HorizontalKineticBlock.HORIZONTAL_FACING;

@Mixin(AbstractSmallEngineBlockEntity.class)
public abstract class AbstractSmallEngineBlockEntityMixin extends com.drmangotea.tfmg.content.engines.base.AbstractEngineBlockEntity implements EngineSettingsAccess, BoundControllerAccess {

    @Shadow public Optional<? extends EngineUpgrade> upgrade;
    @Shadow public BlockPos controller;
    @Shadow public TransmissionUpgrade.TransmissionState shift;
    @Shadow public boolean clutchPressed;
    @Shadow public abstract AbstractSmallEngineBlockEntity getControllerBE();
    @Shadow public abstract int engineLength();

    @Unique
    private GearRatios fix_tfmgcontroller$customGearRatios = GearRatios.DEFAULT;
    @Unique
    private boolean fix_tfmgcontroller$hasCustomGearRatios;
    @Unique
    private boolean fix_tfmgcontroller$functionsDisabled;
    @Unique
    private float fix_tfmgcontroller$baseSpeedForPower;
    @Unique
    private BlockPos fix_tfmgcontroller$boundControllerPos;
    @Unique
    private Long fix_tfmgcontroller$pendingTransmissionControllerPosLong;

    protected AbstractSmallEngineBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "insertItem", at = @At("HEAD"))
    private void fix_tfmgcontroller$captureTransmissionBindBeforeShrink(ItemStack itemStack, boolean shifting, Player player, InteractionHand hand, CallbackInfoReturnable<Boolean> cir) {
        fix_tfmgcontroller$pendingTransmissionControllerPosLong = null;
        if (itemStack == null) {
            return;
        }
        Long posLong = itemStack.get(TFMGDataComponents.POSITION);
        if (posLong != null && posLong != 0L) {
            fix_tfmgcontroller$pendingTransmissionControllerPosLong = posLong;
        }
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void fix_tfmgcontroller$writeSettings(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (fix_tfmgcontroller$hasCustomGearRatios) {
            tag.put("CustomGearRatios", fix_tfmgcontroller$customGearRatios.toBlockEntityTag());
            tag.putBoolean("HasCustomGearRatios", true);
        }
        tag.putBoolean("FunctionsDisabled", fix_tfmgcontroller$functionsDisabled);
        if (fix_tfmgcontroller$boundControllerPos != null) {
            tag.putLong("FixBoundControllerPos", fix_tfmgcontroller$boundControllerPos.asLong());
        }
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void fix_tfmgcontroller$readSettings(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        fix_tfmgcontroller$hasCustomGearRatios = tag.getBoolean("HasCustomGearRatios");
        if (fix_tfmgcontroller$hasCustomGearRatios) {
            fix_tfmgcontroller$customGearRatios = GearRatios.fromBlockEntityTag(tag.getCompound("CustomGearRatios"));
        } else {
            fix_tfmgcontroller$customGearRatios = GearRatios.DEFAULT;
        }
        fix_tfmgcontroller$functionsDisabled = tag.getBoolean("FunctionsDisabled");
        if (tag.contains("FixBoundControllerPos")) {
            fix_tfmgcontroller$boundControllerPos = BlockPos.of(tag.getLong("FixBoundControllerPos"));
        } else {
            fix_tfmgcontroller$boundControllerPos = null;
        }
    }

    @Inject(method = "getGeneratedSpeed", at = @At("RETURN"), cancellable = true)
    private void fix_tfmgcontroller$applyCustomGearRatios(CallbackInfoReturnable<Float> cir) {
        AbstractSmallEngineBlockEntity controller = getControllerBE();
        if (!(controller instanceof EngineSettingsAccess access) || !controller.hasEngineController()) {
            return;
        }

        if (controller.shift == TransmissionUpgrade.TransmissionState.NEUTRAL) {
            fix_tfmgcontroller$baseSpeedForPower = 0.0F;
            cir.setReturnValue(0.0F);
            return;
        }

        if (controller.clutchPressed && !access.fix_tfmgcontroller$isFunctionsDisabled()) {
            fix_tfmgcontroller$baseSpeedForPower = 0.0F;
            cir.setReturnValue(0.0F);
            return;
        }

        float baseSpeed = rpm / 40.0F;
        if (reverse) {
            baseSpeed *= -1.0F;
        }

        fix_tfmgcontroller$baseSpeedForPower = baseSpeed;

        if (access.fix_tfmgcontroller$isFunctionsDisabled()) {
            cir.setReturnValue(fix_tfmgcontroller$convertToDirection(baseSpeed));
            return;
        }

        if (!access.fix_tfmgcontroller$hasCustomGearRatios()) {
            return;
        }

        float customRatio = access.fix_tfmgcontroller$getCustomGearRatio(controller.shift);
        if (Math.abs(customRatio) < 0.001F) {
            return;
        }

        cir.setReturnValue(fix_tfmgcontroller$convertToDirection(baseSpeed * customRatio));
    }

    @Inject(method = "calculateAddedStressCapacity", at = @At("RETURN"), cancellable = true)
    private void fix_tfmgcontroller$keepTransmissionPowerConstant(CallbackInfoReturnable<Float> cir) {
        AbstractSmallEngineBlockEntity controller = getControllerBE();
        if (!(controller instanceof EngineSettingsAccess access) || !controller.hasEngineController() || !controller.hasTwoShafts()) {
            return;
        }

        float ratio = fix_tfmgcontroller$getEffectiveRatio(controller, access);
        float absRatio = Math.abs(ratio);
        if (absRatio < 0.001F || Math.abs(absRatio - 1.0F) < 0.001F) {
            return;
        }


        cir.setReturnValue(cir.getReturnValue() / absRatio);
    }

    @Inject(method = "insertItem", at = @At("RETURN"))
    private void fix_tfmgcontroller$repairTransmissionLink(ItemStack itemStack, boolean shifting, Player player, InteractionHand hand, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || level == null || itemStack == null) {
            return;
        }

        if (!(upgrade.orElse(null) instanceof TransmissionUpgrade)) {
            return;
        }

        Long controllerPosLong = itemStack.get(TFMGDataComponents.POSITION);
        if ((controllerPosLong == null || controllerPosLong == 0L) && fix_tfmgcontroller$pendingTransmissionControllerPosLong != null) {
            controllerPosLong = fix_tfmgcontroller$pendingTransmissionControllerPosLong;
        }
        if (controllerPosLong == null || controllerPosLong == 0L) {
            FixTFMGController.LOGGER.warn("[fix_tfmgcontroller] Transmission inserted but POSITION is missing/0. enginePos={}, stack={}",
                    ((AbstractSmallEngineBlockEntity) (Object) this).getBlockPos(), itemStack);
            return;
        }

        BlockPos controllerPos = BlockPos.of(controllerPosLong);
        AbstractSmallEngineBlockEntity controllerBe = getControllerBE();
        controllerBe.engineController = controllerPos;
        controllerBe.controller = controllerBe.getBlockPos();
        if (controllerBe instanceof BoundControllerAccess access) {
            access.fix_tfmgcontroller$setBoundControllerPos(controllerPos);
        }

        // Critical: make the Engine Controller persist the link immediately.
        if (level.getBlockEntity(controllerPos) instanceof EngineControllerBlockEntity engineControllerBE) {
            engineControllerBE.enginePos = ((AbstractSmallEngineBlockEntity) (Object) this).getBlockPos();
            engineControllerBE.engine = (AbstractSmallEngineBlockEntity) (Object) this;
            engineControllerBE.updateEngine();
            engineControllerBE.updateShift();
            engineControllerBE.setChanged();
            engineControllerBE.sendData();
            FixTFMGController.LOGGER.info("[fix_tfmgcontroller] Linked engine {} to controller {} via Transmission insertion",
                    engineControllerBE.enginePos, controllerPos);
        } else {
            FixTFMGController.LOGGER.warn("[fix_tfmgcontroller] Transmission insertion: controller BE not found at {} (engine {})",
                    controllerPos, ((AbstractSmallEngineBlockEntity) (Object) this).getBlockPos());
        }
        controllerBe.setChanged();
        controllerBe.sendData();

        fix_tfmgcontroller$pendingTransmissionControllerPosLong = null;
    }

    @Unique
    private float fix_tfmgcontroller$convertToDirection(float speed) {
        int maxSpeed = 256;
        try {
            maxSpeed = AllConfigs.server().kinetics.maxRotationSpeed.get();
        } catch (Exception ignored) {
        }
        return convertToDirection(Math.min((int) speed, maxSpeed), getBlockState().getValue(HORIZONTAL_FACING));
    }

    @Unique
    private float fix_tfmgcontroller$getEffectiveRatio(AbstractSmallEngineBlockEntity controller, EngineSettingsAccess access) {
        if (controller.shift == TransmissionUpgrade.TransmissionState.NEUTRAL) {
            return 0.0F;
        }
        if (controller.clutchPressed && !access.fix_tfmgcontroller$isFunctionsDisabled()) {
            return 0.0F;
        }
        if (access.fix_tfmgcontroller$isFunctionsDisabled()) {
            return 1.0F;
        }
        if (access.fix_tfmgcontroller$hasCustomGearRatios()) {
            return access.fix_tfmgcontroller$getCustomGearRatio(controller.shift);
        }
        return switch (controller.shift) {
            case REVERSE -> -0.3F;
            case NEUTRAL -> 0.0F;
            case SHIFT_1 -> 0.2F;
            case SHIFT_2 -> 0.4F;
            case SHIFT_3 -> 0.6F;
            case SHIFT_4 -> 0.8F;
            case SHIFT_5 -> 1.0F;
            case SHIFT_6 -> 1.2F;
        };
    }

    @Override
    public void fix_tfmgcontroller$setCustomGearRatios(GearRatios ratios) {
        this.fix_tfmgcontroller$customGearRatios = ratios;
        this.fix_tfmgcontroller$hasCustomGearRatios = true;
    }

    @Override
    public GearRatios fix_tfmgcontroller$getCustomGearRatios() {
        return fix_tfmgcontroller$customGearRatios;
    }

    @Override
    public boolean fix_tfmgcontroller$hasCustomGearRatios() {
        return fix_tfmgcontroller$hasCustomGearRatios;
    }

    @Override
    public float fix_tfmgcontroller$getCustomGearRatio(TransmissionUpgrade.TransmissionState shift) {
        return fix_tfmgcontroller$customGearRatios.getRatio(shift);
    }

    @Override
    public void fix_tfmgcontroller$setFunctionsDisabled(boolean disabled) {
        this.fix_tfmgcontroller$functionsDisabled = disabled;
    }

    @Override
    public boolean fix_tfmgcontroller$isFunctionsDisabled() {
        return fix_tfmgcontroller$functionsDisabled;
    }

    @Override
    public void fix_tfmgcontroller$setBoundControllerPos(BlockPos pos) {
        this.fix_tfmgcontroller$boundControllerPos = pos;
    }

    @Override
    public BlockPos fix_tfmgcontroller$getBoundControllerPos() {
        return fix_tfmgcontroller$boundControllerPos;
    }

    // Removed legacy migration tick hook (it caused unnecessary work on busy worlds).
}
