package net.crbn.phireworksreignited.firework;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

import java.util.Optional;

public final class FireworkTemplateReader {
    private FireworkTemplateReader() {
    }

    public static Optional<FireworkExplosion> readExplosion(ItemStack stack) {
        FireworkExplosion starExplosion = stack.get(DataComponents.FIREWORK_EXPLOSION);
        if (starExplosion != null) {
            return Optional.of(starExplosion);
        }

        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        if (fireworks == null || fireworks.explosions().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(fireworks.explosions().getFirst());
    }
}
