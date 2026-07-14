package net.crbn.phireworksreignited.firework;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.crbn.phireworksreignited.launcher.LauncherBlockEntity;
import net.crbn.phireworksreignited.launcher.LauncherConfiguration;
import net.crbn.phireworksreignited.launcher.ShapeSelection;
import net.crbn.phireworksreignited.launcher.TemplateMode;
import net.crbn.phireworksreignited.launcher.ToggleMode;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;

import java.util.Optional;

public final class FireworkPropertyResolver {
    private static final DyeColor[] DYE_COLORS = DyeColor.values();
    private static final FireworkExplosion.Shape[] VANILLA_SHAPES = {
            FireworkExplosion.Shape.SMALL_BALL,
            FireworkExplosion.Shape.LARGE_BALL,
            FireworkExplosion.Shape.STAR,
            FireworkExplosion.Shape.CREEPER,
            FireworkExplosion.Shape.BURST
    };

    private FireworkPropertyResolver() {
    }

    public static FireworkLaunchSpec resolve(LauncherConfiguration configuration, Container inventory,
                                             RandomSource random, int signalStrength) {
        Optional<FireworkExplosion> template = configuration.templateMode() == TemplateMode.IGNORE
                ? Optional.empty()
                : FireworkTemplateReader.readExplosion(inventory.getItem(LauncherBlockEntity.TEMPLATE_SLOT));
        boolean fullTemplate = template.isPresent() && configuration.templateMode() == TemplateMode.FULL;

        FireworkExplosion explosion = new FireworkExplosion(
                fullTemplate ? template.get().shape() : resolveShape(configuration.shape(), random),
                resolvePrimaryColors(template, inventory, random),
                resolveFadeColors(configuration, template, inventory, random),
                fullTemplate ? template.get().hasTrail() : resolveToggle(configuration.trail(), random),
                fullTemplate ? template.get().hasTwinkle() : resolveToggle(configuration.twinkle(), random)
        );
        return new FireworkLaunchSpec(configuration.resolveHeight(random, signalStrength), explosion);
    }

    private static IntList resolvePrimaryColors(Optional<FireworkExplosion> template, Container inventory, RandomSource random) {
        if (template.isPresent() && !template.get().colors().isEmpty()) {
            return new IntArrayList(template.get().colors());
        }

        IntList dyeColors = readDyes(inventory, LauncherBlockEntity.PRIMARY_DYE_START, 3);
        return dyeColors.isEmpty() ? randomColors(random, 1, 3) : dyeColors;
    }

    private static IntList resolveFadeColors(LauncherConfiguration configuration, Optional<FireworkExplosion> template,
                                             Container inventory, RandomSource random) {
        if (template.isPresent()) {
            return new IntArrayList(template.get().fadeColors());
        }

        IntList dyeColors = readDyes(inventory, LauncherBlockEntity.FADE_DYE_START, 3);
        if (!dyeColors.isEmpty()) {
            return dyeColors;
        }
        return configuration.randomFade() && random.nextBoolean() ? randomColors(random, 1, 2) : IntList.of();
    }

    private static IntList readDyes(Container inventory, int startSlot, int count) {
        IntArrayList colors = new IntArrayList(count);
        for (int slot = startSlot; slot < startSlot + count; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof DyeItem dye) {
                int color = dye.getDyeColor().getFireworkColor();
                if (!colors.contains(color)) {
                    colors.add(color);
                }
            }
        }
        return colors;
    }

    private static IntList randomColors(RandomSource random, int minimum, int maximum) {
        int count = Mth.nextInt(random, minimum, maximum);
        IntArrayList colors = new IntArrayList(count);
        while (colors.size() < count) {
            int color = DYE_COLORS[random.nextInt(DYE_COLORS.length)].getFireworkColor();
            if (!colors.contains(color)) {
                colors.add(color);
            }
        }
        return colors;
    }

    private static FireworkExplosion.Shape resolveShape(ShapeSelection selection, RandomSource random) {
        return switch (selection) {
            case RANDOM -> VANILLA_SHAPES[random.nextInt(VANILLA_SHAPES.length)];
            case SMALL_BALL -> FireworkExplosion.Shape.SMALL_BALL;
            case LARGE_BALL -> FireworkExplosion.Shape.LARGE_BALL;
            case STAR -> FireworkExplosion.Shape.STAR;
            case CREEPER -> FireworkExplosion.Shape.CREEPER;
            case BURST -> FireworkExplosion.Shape.BURST;
            case RING -> ModFireworkShapes.RING;
            case HEART -> ModFireworkShapes.HEART;
            case SPIRAL -> ModFireworkShapes.SPIRAL;
        };
    }

    private static boolean resolveToggle(ToggleMode mode, RandomSource random) {
        return switch (mode) {
            case RANDOM -> random.nextBoolean();
            case OFF -> false;
            case ON -> true;
        };
    }
}
