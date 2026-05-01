package com.fix_tfmgcontroller;

import com.fix_tfmgcontroller.content.enginecontrollersetting.EngineControllerSettingItem;
import com.fix_tfmgcontroller.network.UpdateGearRatiosPayload;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(FixTFMGController.MOD_ID)
public class FixTFMGController {
    public static final String MOD_ID = "fix_tfmgcontroller";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<Item> ENGINE_CONTROLLER_SETTING = ITEMS.register(
            "engine_controller_setting",
            () -> new EngineControllerSettingItem(new Item.Properties().stacksTo(1).durability(200))
    );

    public FixTFMGController(IEventBus modEventBus, ModContainer modContainer) {
        ITEMS.register(modEventBus);
        FixTFMGControllerCreativeTabs.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
        modContainer.registerConfig(ModConfig.Type.COMMON, TFMGEngineControllerFixConfig.SPEC, "TFMG_engine_controllerfix.toml");
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        UpdateGearRatiosPayload.register(registrar);
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
