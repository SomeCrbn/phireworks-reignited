package net.crbn.phireworksreignited.blockentity;

import net.crbn.phireworksreignited.block.LauncherBlock;
import net.crbn.phireworksreignited.config.HeightMode;
import net.crbn.phireworksreignited.config.LaunchMode;
import net.crbn.phireworksreignited.config.LauncherConfiguration;
import net.crbn.phireworksreignited.config.ShapeSelection;
import net.crbn.phireworksreignited.config.TemplateMode;
import net.crbn.phireworksreignited.config.ToggleMode;
import net.crbn.phireworksreignited.firework.FireworkLaunchService;
import net.crbn.phireworksreignited.firework.FireworkPropertyResolver;
import net.crbn.phireworksreignited.menu.LauncherMenu;
import net.crbn.phireworksreignited.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LauncherBlockEntity extends BaseContainerBlockEntity {
    public static final int PRIMARY_DYE_START = 0;
    public static final int FADE_DYE_START = 3;
    public static final int TEMPLATE_SLOT = 6;
    public static final int CONTAINER_SIZE = 7;
    public static final int DATA_SIZE = 10;

    private static final String CONFIGURATION_TAG = "Configuration";

    private final LauncherConfiguration configuration = new LauncherConfiguration();
    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private long nextLaunchGameTime = -1L;
    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> configuration.launchMode().ordinal();
                case 1 -> configuration.intervalTicks();
                case 2 -> configuration.heightMode().ordinal();
                case 3 -> configuration.minimumHeight();
                case 4 -> configuration.maximumHeight();
                case 5 -> configuration.shape().ordinal();
                case 6 -> configuration.trail().ordinal();
                case 7 -> configuration.twinkle().ordinal();
                case 8 -> configuration.templateMode().ordinal();
                case 9 -> configuration.randomFade() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> configuration.setLaunchMode(byOrdinal(LaunchMode.values(), value, LaunchMode.PULSE));
                case 1 -> configuration.setIntervalTicks(value);
                case 2 -> configuration.setHeightMode(byOrdinal(HeightMode.values(), value, HeightMode.RANDOM_RANGE));
                case 3 -> configuration.setHeightRange(value, configuration.maximumHeight());
                case 4 -> configuration.setHeightRange(configuration.minimumHeight(), value);
                case 5 -> configuration.setShape(byOrdinal(ShapeSelection.values(), value, ShapeSelection.RANDOM));
                case 6 -> configuration.setTrail(byOrdinal(ToggleMode.values(), value, ToggleMode.RANDOM));
                case 7 -> configuration.setTwinkle(byOrdinal(ToggleMode.values(), value, ToggleMode.RANDOM));
                case 8 -> configuration.setTemplateMode(byOrdinal(TemplateMode.values(), value, TemplateMode.IGNORE));
                case 9 -> configuration.setRandomFade(value != 0);
                default -> {
                    return;
                }
            }
            setChanged();
        }

        @Override
        public int getCount() {
            return DATA_SIZE;
        }
    };

    public LauncherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIREWORK_LAUNCHER.get(), pos, state);
    }

    public LauncherConfiguration configuration() {
        return this.configuration;
    }

    public ContainerData menuData() {
        return this.menuData;
    }

    public void launch(ServerLevel level, int signalStrength) {
        FireworkLaunchService.launch(level, this.worldPosition,
                FireworkPropertyResolver.resolve(this.configuration, this, level.random, signalStrength));
    }

    public void resetConfiguration() {
        this.configuration.reset();
        this.setChanged();
    }

    public void scheduleNextLaunch(ServerLevel level) {
        this.nextLaunchGameTime = level.getGameTime() + this.configuration.intervalTicks();
        level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), this.configuration.intervalTicks());
    }

    public boolean isLaunchDue(long gameTime) {
        return this.nextLaunchGameTime >= 0L && gameTime >= this.nextLaunchGameTime;
    }

    public void cancelScheduledLaunch() {
        this.nextLaunchGameTime = -1L;
    }

    public void onMenuConfigurationChanged(int buttonId) {
        if (!(this.level instanceof ServerLevel serverLevel) || !this.getBlockState().getValue(LauncherBlock.POWERED)) {
            return;
        }

        if (this.configuration.launchMode() != LaunchMode.CONTINUOUS) {
            this.cancelScheduledLaunch();
        } else if (buttonId == LauncherMenu.BUTTON_LAUNCH_MODE) {
            this.launch(serverLevel, LauncherBlock.getSignalStrength(serverLevel, this.worldPosition));
            this.scheduleNextLaunch(serverLevel);
        } else if (buttonId == LauncherMenu.BUTTON_INTERVAL) {
            this.scheduleNextLaunch(serverLevel);
        }
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot >= PRIMARY_DYE_START && slot < TEMPLATE_SLOT) {
            return stack.getItem() instanceof DyeItem;
        }
        return slot == TEMPLATE_SLOT && (stack.is(Items.FIREWORK_STAR) || stack.is(Items.FIREWORK_ROCKET));
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.phireworks_reignited.firework_launcher");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LauncherMenu(containerId, inventory, this, this.menuData);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag configurationTag = new CompoundTag();
        this.configuration.save(configurationTag);
        tag.put(CONFIGURATION_TAG, configurationTag);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        if (tag.contains(CONFIGURATION_TAG, CompoundTag.TAG_COMPOUND)) {
            this.configuration.load(tag.getCompound(CONFIGURATION_TAG));
        }
    }

    private static <E> E byOrdinal(E[] values, int ordinal, E fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }
}
