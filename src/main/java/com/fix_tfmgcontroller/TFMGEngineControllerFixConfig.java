package com.fix_tfmgcontroller;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TFMGEngineControllerFixConfig {
    private TFMGEngineControllerFixConfig() {
    }

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue MAX_RATION;
    private static final ModConfigSpec.BooleanValue ADDITIONAL_FUNCTIONS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("engine_controller");

        MAX_RATION = builder
                .comment("Maximum gear ratio magnitude for all gears.")
                .defineInRange("max_ration", 4.0D, 0.1D, 64.0D);

        ADDITIONAL_FUNCTIONS = builder
                .comment("Show and enable additional functions button.")
                .define("additional_functions", false);

        builder.pop();
        SPEC = builder.build();
    }

    public static int maxRationPercent() {
        return (int) Math.round(MAX_RATION.get() * 100.0D);
    }

    public static boolean additionalFunctionsEnabled() {
        return ADDITIONAL_FUNCTIONS.get();
    }
}

