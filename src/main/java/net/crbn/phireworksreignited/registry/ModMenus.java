package net.crbn.phireworksreignited.registry;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.crbn.phireworksreignited.launcher.menu.LauncherMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, PhireworksReignited.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<LauncherMenu>> FIREWORK_LAUNCHER =
            MENUS.register("firework_launcher", () -> IMenuTypeExtension.create(LauncherMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
