package net.crbn.phireworksreignited.registry;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.crbn.phireworksreignited.firework.LauncherFireworkEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, PhireworksReignited.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<LauncherFireworkEntity>> LAUNCHER_FIREWORK =
            ENTITY_TYPES.register("launcher_firework", () -> EntityType.Builder
                    .<LauncherFireworkEntity>of(LauncherFireworkEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("launcher_firework"));

    private ModEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
