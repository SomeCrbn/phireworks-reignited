package net.crbn.phireworksreignited.firework;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;

import java.util.List;

public final class FireworkLaunchService {
    private FireworkLaunchService() {
    }

    public static void launch(ServerLevel level, BlockPos launcherPos, FireworkLaunchSpec specification) {
        ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
        rocket.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(specification.explosion())));

        double launchY = launcherPos.getY() + 1.0;
        double targetY = Math.max(launchY, Math.min(launchY + specification.targetHeight(), level.getMaxBuildHeight()));
        level.addFreshEntity(new LauncherFireworkEntity(
                level,
                launcherPos.getX() + 0.5,
                launchY,
                launcherPos.getZ() + 0.5,
                rocket,
                targetY
        ));
    }
}
