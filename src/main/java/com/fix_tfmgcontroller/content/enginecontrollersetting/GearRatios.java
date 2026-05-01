package com.fix_tfmgcontroller.content.enginecontrollersetting;

import com.drmangotea.tfmg.content.engines.upgrades.TransmissionUpgrade;
import net.minecraft.nbt.CompoundTag;

public record GearRatios(float reverse, float first, float second, float third, float fourth, float fifth, float sixth) {
    public static final GearRatios DEFAULT = new GearRatios(-0.3F, 0.2F, 0.4F, 0.6F, 0.8F, 1.0F, 1.2F);

    public static GearRatios fromItemTag(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return DEFAULT;
        }

        return new GearRatios(
                tag.getInt("R") / 100.0F,
                tag.getInt("1") / 100.0F,
                tag.getInt("2") / 100.0F,
                tag.getInt("3") / 100.0F,
                tag.getInt("4") / 100.0F,
                tag.getInt("5") / 100.0F,
                tag.getInt("6") / 100.0F
        );
    }

    public static GearRatios fromBlockEntityTag(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return DEFAULT;
        }

        return new GearRatios(
                tag.getFloat("R"),
                tag.getFloat("1"),
                tag.getFloat("2"),
                tag.getFloat("3"),
                tag.getFloat("4"),
                tag.getFloat("5"),
                tag.getFloat("6")
        );
    }

    public CompoundTag toItemTag() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("R", Math.round(reverse * 100.0F));
        tag.putInt("1", Math.round(first * 100.0F));
        tag.putInt("2", Math.round(second * 100.0F));
        tag.putInt("3", Math.round(third * 100.0F));
        tag.putInt("4", Math.round(fourth * 100.0F));
        tag.putInt("5", Math.round(fifth * 100.0F));
        tag.putInt("6", Math.round(sixth * 100.0F));
        return tag;
    }

    public CompoundTag toBlockEntityTag() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("R", reverse);
        tag.putFloat("1", first);
        tag.putFloat("2", second);
        tag.putFloat("3", third);
        tag.putFloat("4", fourth);
        tag.putFloat("5", fifth);
        tag.putFloat("6", sixth);
        return tag;
    }

    public float getRatio(TransmissionUpgrade.TransmissionState shift) {
        return switch (shift) {
            case REVERSE -> reverse;
            case SHIFT_1 -> first;
            case SHIFT_2 -> second;
            case SHIFT_3 -> third;
            case SHIFT_4 -> fourth;
            case SHIFT_5 -> fifth;
            case SHIFT_6 -> sixth;
            case NEUTRAL -> 0.0F;
        };
    }

    public boolean approximatelyEquals(GearRatios other) {
        return Math.abs(reverse - other.reverse) < 0.001F
                && Math.abs(first - other.first) < 0.001F
                && Math.abs(second - other.second) < 0.001F
                && Math.abs(third - other.third) < 0.001F
                && Math.abs(fourth - other.fourth) < 0.001F
                && Math.abs(fifth - other.fifth) < 0.001F
                && Math.abs(sixth - other.sixth) < 0.001F;
    }
}
