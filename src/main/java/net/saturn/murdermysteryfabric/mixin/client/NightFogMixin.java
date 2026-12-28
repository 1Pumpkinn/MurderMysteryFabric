package net.saturn.murdermysteryfabric.mixin.client;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.saturn.murdermysteryfabric.client.NightDarkness;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Without this the horizon stays lighter than the sky above it. */
@Mixin(FogRenderer.class)
public class NightFogMixin {

    @Inject(method = "getFogColor", at = @At("RETURN"))
    private void murdermysteryfabric$darkenFog(Camera camera, float tickProgress, ClientWorld world,
                                               int viewDistance, float skyDarkness,
                                               CallbackInfoReturnable<Vector4f> cir) {
        float scale = MathHelper.lerp(NightDarkness.factor(world), 1.0F, NightDarkness.SKY_COLOR_AT_MIDNIGHT);
        cir.getReturnValue().mul(scale, scale, scale, 1.0F);
    }
}
