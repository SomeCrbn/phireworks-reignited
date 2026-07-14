package net.crbn.phireworksreignited.launcher.menu;

import net.crbn.phireworksreignited.firework.FireworkTemplateReader;
import net.crbn.phireworksreignited.launcher.HeightMode;
import net.crbn.phireworksreignited.launcher.LaunchMode;
import net.crbn.phireworksreignited.launcher.LauncherBlockEntity;
import net.crbn.phireworksreignited.launcher.LauncherConfiguration;
import net.crbn.phireworksreignited.launcher.ShapeSelection;
import net.crbn.phireworksreignited.launcher.TemplateMode;
import net.crbn.phireworksreignited.launcher.ToggleMode;
import net.crbn.phireworksreignited.registry.ModBlocks;
import net.crbn.phireworksreignited.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class LauncherMenu extends AbstractContainerMenu {
    public static final int BUTTON_LAUNCH_MODE = 0;
    public static final int BUTTON_INTERVAL = 1;
    public static final int BUTTON_HEIGHT_MODE = 2;
    public static final int BUTTON_MINIMUM_DOWN = 3;
    public static final int BUTTON_MINIMUM_UP = 4;
    public static final int BUTTON_MAXIMUM_DOWN = 5;
    public static final int BUTTON_MAXIMUM_UP = 6;
    public static final int BUTTON_SHAPE = 7;
    public static final int BUTTON_TRAIL = 8;
    public static final int BUTTON_TWINKLE = 9;
    public static final int BUTTON_TEMPLATE_MODE = 10;
    public static final int BUTTON_RANDOM_FADE = 11;
    public static final int BUTTON_RESET = 12;

    private static final int CONFIGURATION_SLOTS = LauncherBlockEntity.CONTAINER_SIZE;
    private static final int PLAYER_INVENTORY_START = CONFIGURATION_SLOTS;
    private static final int PLAYER_INVENTORY_END = PLAYER_INVENTORY_START + 36;
    private static final int[] INTERVALS = {20, 40, 80, 160};

    private final Container launcherInventory;
    private final ContainerData data;
    private final BlockPos launcherPos;

    public LauncherMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, findLauncher(inventory, buffer.readBlockPos()));
    }

    private LauncherMenu(int containerId, Inventory inventory, LauncherBlockEntity launcher) {
        this(containerId, inventory,
                launcher != null ? launcher : new SimpleContainer(CONFIGURATION_SLOTS),
                launcher != null ? launcher.menuData() : new SimpleContainerData(LauncherBlockEntity.DATA_SIZE),
                launcher != null ? launcher.getBlockPos() : BlockPos.ZERO);
    }

    public LauncherMenu(int containerId, Inventory inventory, LauncherBlockEntity launcher, ContainerData data) {
        this(containerId, inventory, launcher, data, launcher.getBlockPos());
    }

    private LauncherMenu(int containerId, Inventory inventory, Container launcherInventory, ContainerData data, BlockPos launcherPos) {
        super(ModMenus.FIREWORK_LAUNCHER.get(), containerId);
        checkContainerSize(launcherInventory, CONFIGURATION_SLOTS);
        checkContainerDataCount(data, LauncherBlockEntity.DATA_SIZE);
        this.launcherInventory = launcherInventory;
        this.data = data;
        this.launcherPos = launcherPos;

        launcherInventory.startOpen(inventory.player);
        for (int slot = 0; slot < 3; slot++) {
            this.addSlot(new DyeSlot(launcherInventory, slot, 14 + slot * 18, 126));
            this.addSlot(new DyeSlot(launcherInventory, 3 + slot, 86 + slot * 18, 126));
        }
        this.addSlot(new TemplateSlot(launcherInventory, LauncherBlockEntity.TEMPLATE_SLOT, 158, 126));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(inventory, column + row * 9 + 9, 57 + column * 18, 166 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column, 57 + column * 18, 224));
        }

        this.addDataSlots(data);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(this.launcherInventory instanceof LauncherBlockEntity launcher) || !this.stillValid(player)) {
            return false;
        }

        switch (id) {
            case BUTTON_LAUNCH_MODE -> set(0, (get(0) + 1) % LaunchMode.values().length);
            case BUTTON_INTERVAL -> {
                if (launchMode() != LaunchMode.CONTINUOUS) return false;
                int current = get(1);
                int next = INTERVALS[0];
                for (int interval : INTERVALS) {
                    if (interval > current) {
                        next = interval;
                        break;
                    }
                }
                set(1, next);
            }
            case BUTTON_HEIGHT_MODE -> set(2, (get(2) + 1) % HeightMode.values().length);
            case BUTTON_MINIMUM_DOWN -> adjustMinimum(-1);
            case BUTTON_MINIMUM_UP -> adjustMinimum(1);
            case BUTTON_MAXIMUM_DOWN -> {
                if (heightMode() == HeightMode.FIXED) return false;
                set(4, Math.max(get(3), get(4) - 1));
            }
            case BUTTON_MAXIMUM_UP -> {
                if (heightMode() == HeightMode.FIXED) return false;
                set(4, Math.min(LauncherConfiguration.MAXIMUM_HEIGHT, get(4) + 1));
            }
            case BUTTON_SHAPE -> {
                if (fullTemplateActive()) return false;
                set(5, (get(5) + 1) % ShapeSelection.values().length);
            }
            case BUTTON_TRAIL -> {
                if (fullTemplateActive()) return false;
                set(6, (get(6) + 1) % ToggleMode.values().length);
            }
            case BUTTON_TWINKLE -> {
                if (fullTemplateActive()) return false;
                set(7, (get(7) + 1) % ToggleMode.values().length);
            }
            case BUTTON_TEMPLATE_MODE -> set(8, (get(8) + 1) % TemplateMode.values().length);
            case BUTTON_RANDOM_FADE -> {
                if (templateColorsActive()) return false;
                set(9, get(9) == 0 ? 1 : 0);
            }
            case BUTTON_RESET -> launcher.resetConfiguration();
            default -> {
                return false;
            }
        }

        launcher.onMenuConfigurationChanged(id);
        this.broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < CONFIGURATION_SLOTS) {
            if (!this.moveItemStackTo(stack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, true)) return ItemStack.EMPTY;
        } else if (!moveConfigurationItem(stack)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.launcherInventory.stillValid(player)
                && player.level().getBlockState(this.launcherPos).is(ModBlocks.FIREWORK_LAUNCHER.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.launcherInventory.stopOpen(player);
    }

    public LaunchMode launchMode() { return enumValue(LaunchMode.values(), get(0), LaunchMode.PULSE); }
    public int intervalTicks() { return get(1); }
    public HeightMode heightMode() { return enumValue(HeightMode.values(), get(2), HeightMode.RANDOM_RANGE); }
    public int minimumHeight() { return get(3); }
    public int maximumHeight() { return get(4); }
    public ShapeSelection shape() { return enumValue(ShapeSelection.values(), get(5), ShapeSelection.RANDOM); }
    public ToggleMode trail() { return enumValue(ToggleMode.values(), get(6), ToggleMode.RANDOM); }
    public ToggleMode twinkle() { return enumValue(ToggleMode.values(), get(7), ToggleMode.RANDOM); }
    public TemplateMode templateMode() { return enumValue(TemplateMode.values(), get(8), TemplateMode.IGNORE); }
    public boolean randomFade() { return get(9) != 0; }
    public boolean hasTemplateItem() { return !this.launcherInventory.getItem(LauncherBlockEntity.TEMPLATE_SLOT).isEmpty(); }
    public boolean hasTemplate() { return FireworkTemplateReader.readExplosion(this.launcherInventory.getItem(LauncherBlockEntity.TEMPLATE_SLOT)).isPresent(); }
    public boolean fullTemplateActive() { return hasTemplate() && templateMode() == TemplateMode.FULL; }
    public boolean templateColorsActive() { return hasTemplate() && templateMode() != TemplateMode.IGNORE; }

    private int get(int index) { return this.data.get(index); }
    private void set(int index, int value) { this.data.set(index, value); }

    private void adjustMinimum(int amount) {
        int maximum = heightMode() == HeightMode.FIXED ? LauncherConfiguration.MAXIMUM_HEIGHT : get(4);
        int value = Math.clamp(get(3) + amount, LauncherConfiguration.MINIMUM_HEIGHT, maximum);
        set(3, value);
        if (heightMode() == HeightMode.FIXED) set(4, value);
    }

    private boolean moveConfigurationItem(ItemStack stack) {
        if (stack.getItem() instanceof DyeItem) {
            return this.moveItemStackTo(stack, 0, 6, false);
        }
        if (stack.is(Items.FIREWORK_STAR) || stack.is(Items.FIREWORK_ROCKET)) {
            return this.moveItemStackTo(stack, 6, 7, false);
        }
        return false;
    }

    private static LauncherBlockEntity findLauncher(Inventory inventory, BlockPos pos) {
        return inventory.player.level().getBlockEntity(pos) instanceof LauncherBlockEntity launcher ? launcher : null;
    }

    private static <E> E enumValue(E[] values, int ordinal, E fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }

    private static final class DyeSlot extends Slot {
        private DyeSlot(Container container, int slot, int x, int y) { super(container, slot, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof DyeItem; }
        @Override public int getMaxStackSize() { return 1; }
    }

    private static final class TemplateSlot extends Slot {
        private TemplateSlot(Container container, int slot, int x, int y) { super(container, slot, x, y); }
        @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.FIREWORK_STAR) || stack.is(Items.FIREWORK_ROCKET); }
        @Override public int getMaxStackSize() { return 1; }
    }
}
