package net.saturn.murdermysteryfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.saturn.murdermysteryfabric.client.NightDarkness;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Adjusts the values sent to the lightmap shader. The floats are written in the
 * order of the LightmapInfo block in lightmap.fsh:
 * 0 ambient, 1 sky, 2 block, 3 night vision, 4 darkness, 5 darken world, 6 gamma.
 */
@Environment(EnvType.CLIENT)
@Mixin(LightmapTextureManager.class)
public class CustomLightmapMixin {

    @ModifyArg(method = "update", index = 0, at = @At(value = "INVOKE", ordinal = 1, remap = false,
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
    private float murdermysteryfabric$skyFactor(float value) {
        float night = NightDarkness.factor(MinecraftClient.getInstance().world);
        return value * MathHelper.lerp(night, 1.0F, NightDarkness.SKY_LIGHT_AT_MIDNIGHT);
    }

    @ModifyArg(method = "update", index = 0, at = @At(value = "INVOKE", ordinal = 2, remap = false,
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
    private float murdermysteryfabric$blockFactor(float value) {
        float night = NightDarkness.factor(MinecraftClient.getInstance().world);
        return value * MathHelper.lerp(night, 1.0F, NightDarkness.TORCH_BOOST);
    }

    @ModifyArg(method = "update", index = 0, at = @At(value = "INVOKE", ordinal = 4, remap = false,
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
    private float murdermysteryfabric$darkness(float value) {
        float night = NightDarkness.factor(MinecraftClient.getInstance().world);
        return murdermysteryfabric$hasNightVision() ? value : value + night * NightDarkness.BLACK_CRUSH;
    }

    @ModifyArg(method = "update", index = 0, at = @At(value = "INVOKE", ordinal = 6, remap = false,
            target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"))
    private float murdermysteryfabric$gamma(float value) {
        float night = NightDarkness.factor(MinecraftClient.getInstance().world);
        return murdermysteryfabric$hasNightVision() ? value : value * (1.0F - night);
    }

    @Unique
    private static boolean murdermysteryfabric$hasNightVision() {
        var player = MinecraftClient.getInstance().player;
        return player != null && player.hasStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
