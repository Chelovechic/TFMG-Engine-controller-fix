package com.fix_tfmgcontroller.mixin;

import com.drmangotea.tfmg.content.engines.engine_controller.EngineControllerBlockEntity;
import com.drmangotea.tfmg.content.engines.engine_controller.packets.EngineStartPacket;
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


        controller.toggleEngine();
        ci.cancel();
    }


}
