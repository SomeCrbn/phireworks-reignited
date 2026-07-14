package net.crbn.phireworksreignited;

import com.mojang.logging.LogUtils;
import net.crbn.phireworksreignited.registry.ModBlockEntities;
import net.crbn.phireworksreignited.registry.ModBlocks;
import net.crbn.phireworksreignited.registry.ModItems;
import net.crbn.phireworksreignited.registry.ModMenus;
import net.crbn.phireworksreignited.registry.ModEntities;
import net.crbn.phireworksreignited.firework.ModFireworkShapes;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(PhireworksReignited.MOD_ID)
public final class PhireworksReignited {
    public static final String MOD_ID = "phireworks_reignited";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PhireworksReignited(IEventBus modEventBus) {
        ModFireworkShapes.bootstrap();
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        modEventBus.addListener(PhireworksReignited::addCreativeTabContents);
    }

    private static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModItems.FIREWORK_LAUNCHER.get());
        }
    }
}
