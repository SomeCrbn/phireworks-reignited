package net.crbn.phireworksreignited.registry;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PhireworksReignited.MOD_ID);

    public static final DeferredItem<BlockItem> FIREWORK_LAUNCHER = ITEMS.registerSimpleBlockItem(ModBlocks.FIREWORK_LAUNCHER);

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
