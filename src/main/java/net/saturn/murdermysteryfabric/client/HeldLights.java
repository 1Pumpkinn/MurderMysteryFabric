package net.saturn.murdermysteryfabric.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Client-side light around players holding a light source. Nothing is placed in
 * the world. Chunk meshing threads read {@code lights}, so it is only ever
 * replaced, never mutated.
 */
public final class HeldLights {

    private static final double FALLOFF_PER_BLOCK = 1.7;
    private static final int RADIUS = 9;

    private record Light(double x, double y, double z, int level) {}

    private static volatile Light[] lights = new Light[0];
    private static Map<UUID, Light> previous = new HashMap<>();
    private static ClientWorld lastWorld;

    private HeldLights() {}

    public static void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            previous = new HashMap<>();
            lights = new Light[0];
        }
        if (client.world == null) return;

        Map<UUID, Light> current = new HashMap<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player.isSpectator()) continue;
            int level = Math.max(luminance(player.getMainHandStack()), luminance(player.getOffHandStack()));
            if (level <= 0 || player.isSubmergedInWater()) continue;

            Light old = previous.get(player.getUuid());
            double x = player.getX(), y = player.getEyeY(), z = player.getZ();
            // Keep the old position for tiny movements to avoid constant chunk rebuilds
            if (old != null && old.level == level && square(x - old.x) + square(y - old.y) + square(z - old.z) < 0.25) {
                current.put(player.getUuid(), old);
            } else {
                current.put(player.getUuid(), new Light(x, y, z, level));
            }
        }

        if (current.equals(previous)) return;
        Map<UUID, Light> old = previous;
        previous = current;
        lights = current.values().toArray(new Light[0]);

        old.forEach((id, light) -> { if (!light.equals(current.get(id))) rebuild(client, light); });
        current.forEach((id, light) -> { if (!light.equals(old.get(id))) rebuild(client, light); });
    }

    /** Raises the block light half of a packed lightmap coordinate. */
    public static int apply(BlockPos pos, int packed) {
        Light[] snapshot = lights;
        if (snapshot.length == 0) return packed;

        double best = 0.0;
        for (Light light : snapshot) {
            double distanceSq = square(pos.getX() + 0.5 - light.x)
                    + square(pos.getY() + 0.5 - light.y)
                    + square(pos.getZ() + 0.5 - light.z);
            if (distanceSq >= RADIUS * RADIUS) continue;
            best = Math.max(best, light.level - Math.sqrt(distanceSq) * FALLOFF_PER_BLOCK);
        }
        int dynamic = (int) (best * 16.0);
        if (dynamic <= (packed & 0xFFFF)) return packed;
        return (packed & 0xFFFF0000) | dynamic;
    }

    private static int luminance(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item) {
            return item.getBlock().getDefaultState().getLuminance();
        }
        return 0;
    }

    private static void rebuild(MinecraftClient client, Light light) {
        int x = (int) Math.floor(light.x), y = (int) Math.floor(light.y), z = (int) Math.floor(light.z);
        client.worldRenderer.scheduleBlockRenders(
                x - RADIUS, y - RADIUS, z - RADIUS, x + RADIUS, y + RADIUS, z + RADIUS);
    }

    private static double square(double value) {
        return value * value;
    }
}
