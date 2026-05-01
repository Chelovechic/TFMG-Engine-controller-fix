package com.fix_tfmgcontroller.network;

import com.fix_tfmgcontroller.TFMGEngineControllerFixConfig;
import com.fix_tfmgcontroller.FixTFMGController;
import com.fix_tfmgcontroller.content.enginecontrollersetting.GearRatios;
import com.fix_tfmgcontroller.content.enginecontrollersetting.EngineControllerSettingItem;
import com.fix_tfmgcontroller.content.enginecontrollersetting.EngineControllerSettingItemData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public record UpdateGearRatiosPayload(CompoundTag ratios, boolean functionsDisabled, boolean mainHand) implements CustomPacketPayload {
    public static final Type<UpdateGearRatiosPayload> TYPE = new Type<>(FixTFMGController.asResource("update_gear_ratios"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateGearRatiosPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.COMPOUND_TAG, UpdateGearRatiosPayload::ratios,
            ByteBufCodecs.BOOL, UpdateGearRatiosPayload::functionsDisabled,
            ByteBufCodecs.BOOL, UpdateGearRatiosPayload::mainHand,
            UpdateGearRatiosPayload::new
    );

    public static void register(PayloadRegistrar registrar) {
        registrar.playToServer(TYPE, STREAM_CODEC, UpdateGearRatiosPayload::handle);
    }

    private static void handle(UpdateGearRatiosPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            InteractionHand hand = payload.mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof EngineControllerSettingItem)) {
                return;
            }

            GearRatios ratios = clampToConfig(GearRatios.fromItemTag(payload.ratios));
            boolean functionsDisabled = TFMGEngineControllerFixConfig.additionalFunctionsEnabled() && payload.functionsDisabled;
            EngineControllerSettingItemData.write(stack, ratios, functionsDisabled);
            player.setItemInHand(hand, stack);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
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
