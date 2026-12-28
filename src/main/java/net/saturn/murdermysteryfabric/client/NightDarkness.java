package net.saturn.murdermysteryfabric.client;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** How dark the night is, plus all the tuning values in one place. */
public final class NightDarkness {

    public static final float SKY_LIGHT_AT_MIDNIGHT = 0.10F; // fraction of vanilla moonlight
    public static final float TORCH_BOOST = 1.12F;           // block light multiplier
    public static final float BLACK_CRUSH = 0.04F;           // removes the grey floor in unlit areas
    public static final float SKY_COLOR_AT_MIDNIGHT = 0.08F; // fraction of vanilla sky and fog

    private NightDarkness() {}

    /** 0 during the day, fading to 1 around midnight. Overworld only. */
    public static float factor(ClientWorld world) {
        if (world == null || world.getRegistryKey() != World.OVERWORLD) return 0.0F;
        float time = Math.floorMod(world.getTimeOfDay(), 24000L);
        float fadeIn = MathHelper.clamp((time - 12500.0F) / 3500.0F, 0.0F, 1.0F);   // 12500 -> 16000
        float fadeOut = MathHelper.clamp((23500.0F - time) / 3500.0F, 0.0F, 1.0F);  // 20000 -> 23500
        return Math.min(fadeIn, fadeOut);
    }

    public static int scaleRgb(int argb, float scale) {
        int r = (int) (((argb >> 16) & 0xFF) * scale);
        int g = (int) (((argb >> 8) & 0xFF) * scale);
        int b = (int) ((argb & 0xFF) * scale);
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
