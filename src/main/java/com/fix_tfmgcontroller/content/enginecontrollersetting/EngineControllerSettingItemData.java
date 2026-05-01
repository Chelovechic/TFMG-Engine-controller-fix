package com.fix_tfmgcontroller.content.enginecontrollersetting;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class EngineControllerSettingItemData {
    private static final String GEAR_RATIOS_KEY = "GearRatios";
    private static final String FUNCTIONS_DISABLED_KEY = "FunctionsDisabled";

    private EngineControllerSettingItemData() {
    }

    public static boolean hasSettings(ItemStack stack) {
        return getTag(stack).contains(GEAR_RATIOS_KEY);
    }

    public static GearRatios readRatios(ItemStack stack) {
        return GearRatios.fromItemTag(getTag(stack).getCompound(GEAR_RATIOS_KEY));
    }

    public static boolean readFunctionsDisabled(ItemStack stack) {
        return getTag(stack).getBoolean(FUNCTIONS_DISABLED_KEY);
    }

    public static void write(ItemStack stack, GearRatios ratios, boolean functionsDisabled) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.put(GEAR_RATIOS_KEY, ratios.toItemTag());
            tag.putBoolean(FUNCTIONS_DISABLED_KEY, functionsDisabled);
        });
    }

    private static CompoundTag getTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
}
