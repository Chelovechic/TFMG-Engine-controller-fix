package com.fix_tfmgcontroller.content.enginecontrollersetting;

import com.drmangotea.tfmg.content.engines.engine_controller.EngineControllerBlockEntity;
import com.drmangotea.tfmg.content.engines.types.AbstractSmallEngineBlockEntity;
import com.fix_tfmgcontroller.TFMGEngineControllerFixConfig;
import com.fix_tfmgcontroller.FixTFMGController;
import com.fix_tfmgcontroller.api.EngineSettingsAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = FixTFMGController.MOD_ID)
public final class EngineControllerSettingHandler {
    private EngineControllerSettingHandler() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getEntity().getItemInHand(event.getHand());
        if (!stack.is(FixTFMGController.ENGINE_CONTROLLER_SETTING.get())) {
            return;
        }

        Level level = event.getLevel();
        if (!(level.getBlockEntity(event.getPos()) instanceof EngineControllerBlockEntity controller)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (level.isClientSide) {
            return;
        }

        Player player = event.getEntity();
        if (!EngineControllerSettingItemData.hasSettings(stack)) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.settings_not_found"));
            return;
        }

        if (controller.enginePos == null) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.controller_not_connected"));
            return;
        }

        if (!(level.getBlockEntity(controller.enginePos) instanceof AbstractSmallEngineBlockEntity engine)) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.engine_not_found"));
            return;
        }

        AbstractSmallEngineBlockEntity controllerEngine = engine.getControllerBE();
        if (!(controllerEngine instanceof EngineSettingsAccess access)) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.failed_to_get_engine_controller"));
            return;
        }

        if (Math.abs(controllerEngine.getGeneratedSpeed()) > 0.001F) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.engine_running"));
            return;
        }

        GearRatios ratios = EngineControllerSettingItemData.readRatios(stack);
        ratios = clampToConfig(ratios);
        boolean functionsDisabled = TFMGEngineControllerFixConfig.additionalFunctionsEnabled()
                && EngineControllerSettingItemData.readFunctionsDisabled(stack);

        if (access.fix_tfmgcontroller$hasCustomGearRatios()
                && access.fix_tfmgcontroller$getCustomGearRatios().approximatelyEquals(ratios)
                && access.fix_tfmgcontroller$isFunctionsDisabled() == functionsDisabled) {
            player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.no_changes"));
            return;
        }

        access.fix_tfmgcontroller$setCustomGearRatios(ratios);
        access.fix_tfmgcontroller$setFunctionsDisabled(functionsDisabled);

        controller.updateShift();
        controllerEngine.updateGeneratedRotation();
        controllerEngine.sendData();
        controller.sendData();
        controllerEngine.setChanged();

        stack.hurtAndBreak(10, player, LivingEntity.getSlotForHand(event.getHand()));
        player.sendSystemMessage(Component.translatable("message.fix_tfmgcontroller.settings_applied"));
    }

    private static GearRatios clampToConfig(GearRatios source) {
        float max = TFMGEngineControllerFixConfig.maxRationPercent() / 100.0F;
        return new GearRatios(
                clamp(source.reverse(), -max, -0.1F),
                clamp(source.first(), 0.1F, max),
                clamp(source.second(), 0.1F, max),
                clamp(source.third(), 0.1F, max),
                clamp(source.fourth(), 0.1F, max),
                clamp(source.fifth(), 0.1F, max),
                clamp(source.sixth(), 0.1F, max)
        );
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
