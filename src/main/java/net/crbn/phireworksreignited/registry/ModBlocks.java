package net.crbn.phireworksreignited.registry;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.crbn.phireworksreignited.launcher.LauncherBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PhireworksReignited.MOD_ID);

    public static final DeferredBlock<LauncherBlock> FIREWORK_LAUNCHER = BLOCKS.registerBlock(
            "firework_launcher",
            LauncherBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(3.5F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)
    );

    private ModBlocks() {
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
