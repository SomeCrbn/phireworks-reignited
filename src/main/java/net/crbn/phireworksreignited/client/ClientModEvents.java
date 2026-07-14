package net.crbn.phireworksreignited.client;

import net.crbn.phireworksreignited.PhireworksReignited;
import net.crbn.phireworksreignited.client.screen.LauncherScreen;
import net.crbn.phireworksreignited.client.firework.CustomFireworkShapeFactories;
import net.crbn.phireworksreignited.client.firework.LauncherFireworkRenderer;
import net.crbn.phireworksreignited.registry.ModEntities;
import net.crbn.phireworksreignited.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = PhireworksReignited.MOD_ID, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.FIREWORK_LAUNCHER.get(), LauncherScreen::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(CustomFireworkShapeFactories::register);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LAUNCHER_FIREWORK.get(), LauncherFireworkRenderer::new);
    }
}
