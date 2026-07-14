package net.crbn.phireworksreignited.firework;

import net.minecraft.world.item.component.FireworkExplosion;

public final class ModFireworkShapes {
    public static final FireworkExplosion.Shape RING = shape("PHIREWORKS_REIGNITED_RING");
    public static final FireworkExplosion.Shape HEART = shape("PHIREWORKS_REIGNITED_HEART");
    public static final FireworkExplosion.Shape SPIRAL = shape("PHIREWORKS_REIGNITED_SPIRAL");

    private ModFireworkShapes() {
    }

    public static void bootstrap() {
        // Loading this class verifies that NeoForge created every enum extension.
    }

    private static FireworkExplosion.Shape shape(String name) {
        return FireworkExplosion.Shape.valueOf(name);
    }
}
