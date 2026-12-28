package net.saturn.murdermysteryfabric.mixin.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.saturn.murdermysteryfabric.client.NightDarkness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class NightSkyMixin {

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void murdermysteryfabric$darkenSky(ClientWorld world, float tickProgress, Camera camera,
                                               SkyRenderState state, CallbackInfo ci) {
        float night = NightDarkness.factor(world);
        if (night <= 0.0F) return;
        float scale = MathHelper.lerp(night, 1.0F, NightDarkness.SKY_COLOR_AT_MIDNIGHT);
        state.skyColor = NightDarkness.scaleRgb(state.skyColor, scale);
        state.sunriseAndSunsetColor = NightDarkness.scaleRgb(state.sunriseAndSunsetColor, scale);
        state.starBrightness *= MathHelper.lerp(night, 1.0F, 0.6F);
    }
}
