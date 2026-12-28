package net.saturn.murdermysteryfabric.mixin.client;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.saturn.murdermysteryfabric.client.HeldLights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldRenderer.class)
public class HeldLightWorldMixin {

    @Inject(method = "getLightmapCoordinates(Lnet/minecraft/client/render/WorldRenderer$BrightnessGetter;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("RETURN"), cancellable = true)
    private static void murdermysteryfabric$heldLight(WorldRenderer.BrightnessGetter getter, BlockRenderView world,
                                                      BlockState state, BlockPos pos,
                                                      CallbackInfoReturnable<Integer> cir) {
        if (!state.isOpaqueFullCube()) {
            cir.setReturnValue(HeldLights.apply(pos, cir.getReturnValueI()));
        }
    }
}
