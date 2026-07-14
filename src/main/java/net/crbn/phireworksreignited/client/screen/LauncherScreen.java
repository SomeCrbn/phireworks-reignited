package net.crbn.phireworksreignited.client.screen;

import net.crbn.phireworksreignited.launcher.HeightMode;
import net.crbn.phireworksreignited.launcher.LaunchMode;
import net.crbn.phireworksreignited.launcher.ShapeSelection;
import net.crbn.phireworksreignited.launcher.TemplateMode;
import net.crbn.phireworksreignited.launcher.ToggleMode;
import net.crbn.phireworksreignited.launcher.menu.LauncherMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public final class LauncherScreen extends AbstractContainerScreen<LauncherMenu> {
    private Button launchMode;
    private Button interval;
    private Button heightMode;
    private Button minimumDown;
    private Button minimumUp;
    private Button maximumDown;
    private Button maximumUp;
    private Button shape;
    private Button trail;
    private Button twinkle;
    private Button templateMode;
    private Button randomFade;

    public LauncherScreen(LauncherMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 276;
        this.imageHeight = 244;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 57;
        this.inventoryLabelY = 153;
    }

    @Override
    protected void init() {
        super.init();
        this.launchMode = addControl(LauncherMenu.BUTTON_LAUNCH_MODE, 52, 18, 70, "launch_mode");
        this.interval = addControl(LauncherMenu.BUTTON_INTERVAL, 190, 18, 78, "interval");
        this.heightMode = addControl(LauncherMenu.BUTTON_HEIGHT_MODE, 52, 38, 70, "height_mode");
        this.minimumDown = addSmallControl(LauncherMenu.BUTTON_MINIMUM_DOWN, 161, 38, "−", "minimum_height");
        this.minimumUp = addSmallControl(LauncherMenu.BUTTON_MINIMUM_UP, 201, 38, "+", "minimum_height");
        this.shape = addControl(LauncherMenu.BUTTON_SHAPE, 52, 58, 70, "shape");
        this.maximumDown = addSmallControl(LauncherMenu.BUTTON_MAXIMUM_DOWN, 161, 58, "−", "maximum_height");
        this.maximumUp = addSmallControl(LauncherMenu.BUTTON_MAXIMUM_UP, 201, 58, "+", "maximum_height");
        this.trail = addControl(LauncherMenu.BUTTON_TRAIL, 52, 78, 70, "trail");
        this.twinkle = addControl(LauncherMenu.BUTTON_TWINKLE, 190, 78, 78, "twinkle");
        this.templateMode = addControl(LauncherMenu.BUTTON_TEMPLATE_MODE, 52, 98, 70, "template_mode");
        this.randomFade = addControl(LauncherMenu.BUTTON_RANDOM_FADE, 190, 98, 78, "random_fade");
        this.addRenderableWidget(Button.builder(Component.translatable("gui.phireworks_reignited.reset"), button -> press(LauncherMenu.BUTTON_RESET))
                .bounds(this.leftPos + 232, this.topPos + 3, 36, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.phireworks_reignited.reset.tooltip")))
                .build());
        updateControls();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateControls();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.menu.templateColorsActive()) {
            graphics.fill(this.leftPos + 13, this.topPos + 125, this.leftPos + 69, this.topPos + 145, 0x88000000);
            graphics.fill(this.leftPos + 85, this.topPos + 125, this.leftPos + 141, this.topPos + 145, 0x88000000);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, 0xFFC6C6C6);
        graphics.fill(left + 3, top + 3, left + this.imageWidth - 3, top + this.imageHeight - 3, 0xFF8B8B8B);
        graphics.fill(left + 4, top + 4, left + this.imageWidth - 4, top + this.imageHeight - 4, 0xFFC6C6C6);

        for (int slot = 0; slot < 3; slot++) {
            drawSlot(graphics, left + 14 + slot * 18, top + 126);
            drawSlot(graphics, left + 86 + slot * 18, top + 126);
        }
        drawSlot(graphics, left + 158, top + 126);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlot(graphics, left + 57 + column * 18, top + 166 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlot(graphics, left + 57 + column * 18, top + 224);
        }

    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.launch_mode"), 8, 23, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.interval"), 132, 23, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.height_mode"), 8, 43, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.minimum_short"), 128, 43, 0x404040, false);
        graphics.drawCenteredString(this.font, Integer.toString(this.menu.minimumHeight()), 189, 43, 0x404040);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.shape"), 8, 63, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.maximum_short"), 128, 63, 0x404040, false);
        graphics.drawCenteredString(this.font, Integer.toString(this.menu.maximumHeight()), 189, 63, 0x404040);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.trail"), 8, 83, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.twinkle"), 132, 83, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.template"), 8, 103, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.fade"), 132, 103, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.primary_colors"), 14, 115, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.fade_colors"), 86, 115, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.template_item"), 158, 115, 0x404040, false);
        if (this.menu.hasTemplateItem() && !this.menu.hasTemplate()) {
            graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.template_status.invalid"), 184, 132, 0xA00000, false);
        } else if (this.menu.templateColorsActive()) {
            String key = this.menu.fullTemplateActive() ? "full" : "colors";
            graphics.drawString(this.font, Component.translatable("gui.phireworks_reignited.template_status." + key), 184, 132, 0x404040, false);
        }
    }

    private Button addControl(int id, int x, int y, int width, String tooltipKey) {
        return this.addRenderableWidget(Button.builder(Component.empty(), button -> press(id))
                .bounds(this.leftPos + x, this.topPos + y, width, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.phireworks_reignited." + tooltipKey + ".tooltip")))
                .build());
    }

    private Button addSmallControl(int id, int x, int y, String text, String tooltipKey) {
        return this.addRenderableWidget(Button.builder(Component.literal(text), button -> press(id))
                .bounds(this.leftPos + x, this.topPos + y, 16, 16)
                .tooltip(Tooltip.create(Component.translatable("gui.phireworks_reignited." + tooltipKey + ".tooltip")))
                .build());
    }

    private void press(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    private void updateControls() {
        this.launchMode.setMessage(value("launch_mode", this.menu.launchMode()));
        this.interval.setMessage(Component.translatable("gui.phireworks_reignited.interval." + intervalName(this.menu.intervalTicks())));
        this.heightMode.setMessage(value("height_mode", this.menu.heightMode()));
        this.shape.setMessage(value("shape", this.menu.shape()));
        this.trail.setMessage(value("toggle", this.menu.trail()));
        this.twinkle.setMessage(value("toggle", this.menu.twinkle()));
        this.templateMode.setMessage(value("template_mode", this.menu.templateMode()));
        this.randomFade.setMessage(Component.translatable("gui.phireworks_reignited.toggle." + (this.menu.randomFade() ? "on" : "off")));

        this.interval.active = this.menu.launchMode() == LaunchMode.CONTINUOUS;
        boolean range = this.menu.heightMode() != HeightMode.FIXED;
        this.maximumDown.active = range;
        this.maximumUp.active = range;
        boolean fullTemplate = this.menu.fullTemplateActive();
        this.shape.active = !fullTemplate;
        this.trail.active = !fullTemplate;
        this.twinkle.active = !fullTemplate;
        this.randomFade.active = !this.menu.templateColorsActive();
    }

    private static Component value(String group, Enum<?> value) {
        return Component.translatable("gui.phireworks_reignited." + group + "." + value.name().toLowerCase(Locale.ROOT));
    }

    private static String intervalName(int ticks) {
        return switch (ticks) {
            case 20 -> "fast";
            case 80 -> "slow";
            case 160 -> "very_slow";
            default -> "normal";
        };
    }

    private static void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }
}
