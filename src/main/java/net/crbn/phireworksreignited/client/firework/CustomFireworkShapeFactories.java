package net.crbn.phireworksreignited.client.firework;

import it.unimi.dsi.fastutil.ints.IntList;
import net.crbn.phireworksreignited.firework.ModFireworkShapes;
import net.minecraft.client.particle.FireworkParticles;
import net.neoforged.neoforge.client.FireworkShapeFactoryRegistry;

public final class CustomFireworkShapeFactories {
    private static final double[][] RING = {
            {0.0, 1.0},
            {1.0, 0.0},
            {0.0, -1.0},
            {-1.0, 0.0},
            {0.0, 1.0}
    };
    private static final double[][] HEART = {
            {0.0, -1.0},
            {-0.9, -0.1},
            {-0.65, 0.75},
            {0.0, 0.35},
            {0.65, 0.75},
            {0.9, -0.1},
            {0.0, -1.0}
    };
    private static final double[][] SPIRAL = {
            {0.0, 0.0},
            {0.25, 0.15},
            {-0.35, 0.35},
            {-0.45, -0.35},
            {0.55, -0.65},
            {0.9, 0.15},
            {0.25, 1.0}
    };

    private CustomFireworkShapeFactories() {
    }

    public static void register() {
        FireworkShapeFactoryRegistry.register(ModFireworkShapes.RING,
                (starter, trail, twinkle, colors, fades) -> createShape(starter, RING, 0.42, trail, twinkle, colors, fades));
        FireworkShapeFactoryRegistry.register(ModFireworkShapes.HEART,
                (starter, trail, twinkle, colors, fades) -> createShape(starter, HEART, 0.46, trail, twinkle, colors, fades));
        FireworkShapeFactoryRegistry.register(ModFireworkShapes.SPIRAL,
                (starter, trail, twinkle, colors, fades) -> createShape(starter, SPIRAL, 0.48, trail, twinkle, colors, fades));
    }

    private static void createShape(FireworkParticles.Starter starter, double[][] points, double speed,
                                    boolean trail, boolean twinkle, int[] colors, int[] fades) {
        starter.createParticleShape(speed, points, IntList.of(colors), IntList.of(fades), trail, twinkle, false);
    }
}
