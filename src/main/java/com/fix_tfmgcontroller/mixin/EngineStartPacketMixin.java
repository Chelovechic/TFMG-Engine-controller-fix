package com.fix_tfmgcontroller.mixin;

import com.drmangotea.tfmg.content.engines.engine_controller.EngineControllerBlockEntity;
import com.drmangotea.tfmg.content.engines.engine_controller.packets.EngineStartPacket;
import com.drmangotea.tfmg.content.engines.types.AbstractSmallEngineBlockEntity;
import com.fix_tfmgcontroller.FixTFMGController;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EngineStartPacket.class)
public class EngineStartPacketMixin {

    @Inject(method = "handleLectern", at = @At("HEAD"), cancellable = true)
    private void fix_tfmgcontroller$forceResolveOnStart(ServerPlayer player, EngineControllerBlockEntity controller, CallbackInfo ci) {
        Level level = controller.getLevel();
        if (level == null) {
            controller.toggleEngine();
            ci.cancel();
            return;
        }


        if (controller.enginePos == null || !(level.getBlockEntity(controller.enginePos) instanceof AbstractSmallEngineBlockEntity)) {
            FixTFMGController.LOGGER.error("[fix_tfmgcontroller] EngineStartPacket: controller has no linked engine. controllerPos={}, enginePos={}",
                    controller.getBlockPos(), controller.enginePos);
        }

        controller.toggleEngine();
        ci.cancel();
    }


}
