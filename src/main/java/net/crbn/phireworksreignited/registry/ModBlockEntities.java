package net.crbn.phireworksreignited.registry;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.crbn.phireworksreignited.blockentity.LauncherBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PhireworksReignited.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LauncherBlockEntity>> FIREWORK_LAUNCHER =
            BLOCK_ENTITY_TYPES.register("firework_launcher", () -> BlockEntityType.Builder.of(
                    LauncherBlockEntity::new,
                    ModBlocks.FIREWORK_LAUNCHER.get()
            ).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
