package net.saturn.murdermysteryfabric.mixin.client;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.saturn.murdermysteryfabric.client.HeldLights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lights up players, mobs and the first-person hand near a held light. */
@Mixin(EntityRenderer.class)
public class HeldLightEntityMixin {

    @Inject(method = "getBlockLight", at = @At("RETURN"), cancellable = true)
    private void murdermysteryfabric$heldLight(Entity entity, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int packed = HeldLights.apply(pos, cir.getReturnValueI() << 4);
        cir.setReturnValue((packed & 0xFFFF) >> 4);
    }
}
