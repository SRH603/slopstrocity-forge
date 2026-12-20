package dev.ploats.slopstrocity.util;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public final class ColorUtil {
    private static final float CHANNEL_MAX = 255.0F;

    private ColorUtil() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static int colorFromFloat(float alpha, float red, float green, float blue) {
        return FastColor.ARGB32.color(as8BitChannel(alpha), as8BitChannel(red), as8BitChannel(green), as8BitChannel(blue));
    }

    public static int as8BitChannel(float value) {
        return Mth.floor(value * CHANNEL_MAX);
    }

    public static float alpha(int packedColor) {
        return FastColor.ARGB32.alpha(packedColor) / CHANNEL_MAX;
    }

    public static float red(int packedColor) {
        return FastColor.ARGB32.red(packedColor) / CHANNEL_MAX;
    }

    public static float green(int packedColor) {
        return FastColor.ARGB32.green(packedColor) / CHANNEL_MAX;
    }

    public static float blue(int packedColor) {
        return FastColor.ARGB32.blue(packedColor) / CHANNEL_MAX;
    }
}
