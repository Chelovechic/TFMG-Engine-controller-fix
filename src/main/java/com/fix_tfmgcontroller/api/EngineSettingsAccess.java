package com.fix_tfmgcontroller.api;

import com.drmangotea.tfmg.content.engines.upgrades.TransmissionUpgrade;
import com.fix_tfmgcontroller.content.enginecontrollersetting.GearRatios;

public interface EngineSettingsAccess {
    void fix_tfmgcontroller$setCustomGearRatios(GearRatios ratios);

    GearRatios fix_tfmgcontroller$getCustomGearRatios();

    boolean fix_tfmgcontroller$hasCustomGearRatios();

    float fix_tfmgcontroller$getCustomGearRatio(TransmissionUpgrade.TransmissionState shift);

    void fix_tfmgcontroller$setFunctionsDisabled(boolean disabled);

    boolean fix_tfmgcontroller$isFunctionsDisabled();
}
