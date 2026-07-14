package net.crbn.phireworksreignited.launcher;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class LauncherConfiguration {
    private static final int DATA_VERSION = 2;
    public static final int MINIMUM_HEIGHT = 4;
    public static final int MAXIMUM_HEIGHT = 128;
    public static final int MINIMUM_INTERVAL = 20;
    public static final int MAXIMUM_INTERVAL = 160;
    public static final int DEFAULT_INTERVAL = 40;
    public static final int DEFAULT_MIN_HEIGHT = 16;
    public static final int DEFAULT_MAX_HEIGHT = 32;

    private LaunchMode launchMode = LaunchMode.PULSE;
    private HeightMode heightMode = HeightMode.RANDOM_RANGE;
    private int intervalTicks = DEFAULT_INTERVAL;
    private int minimumHeight = DEFAULT_MIN_HEIGHT;
    private int maximumHeight = DEFAULT_MAX_HEIGHT;
    private ShapeSelection shape = ShapeSelection.RANDOM;
    private ToggleMode trail = ToggleMode.RANDOM;
    private ToggleMode twinkle = ToggleMode.RANDOM;
    private TemplateMode templateMode = TemplateMode.IGNORE;
    private boolean randomFade = true;

    public LaunchMode launchMode() {
        return this.launchMode;
    }

    public HeightMode heightMode() {
        return this.heightMode;
    }

    public int intervalTicks() {
        return this.intervalTicks;
    }

    public int minimumHeight() {
        return this.minimumHeight;
    }

    public int maximumHeight() {
        return this.maximumHeight;
    }

    public ShapeSelection shape() {
        return this.shape;
    }

    public ToggleMode trail() {
        return this.trail;
    }

    public ToggleMode twinkle() {
        return this.twinkle;
    }

    public TemplateMode templateMode() {
        return this.templateMode;
    }

    public boolean randomFade() {
        return this.randomFade;
    }

    public void setLaunchMode(LaunchMode launchMode) {
        this.launchMode = launchMode;
    }

    public void setHeightMode(HeightMode heightMode) {
        this.heightMode = heightMode;
    }

    public void setIntervalTicks(int intervalTicks) {
        this.intervalTicks = Mth.clamp(intervalTicks, MINIMUM_INTERVAL, MAXIMUM_INTERVAL);
    }

    public void setHeightRange(int minimumHeight, int maximumHeight) {
        this.minimumHeight = Mth.clamp(minimumHeight, MINIMUM_HEIGHT, MAXIMUM_HEIGHT);
        this.maximumHeight = Mth.clamp(maximumHeight, this.minimumHeight, MAXIMUM_HEIGHT);
    }

    public void setShape(ShapeSelection shape) {
        this.shape = shape;
    }

    public void setTrail(ToggleMode trail) {
        this.trail = trail;
    }

    public void setTwinkle(ToggleMode twinkle) {
        this.twinkle = twinkle;
    }

    public void setTemplateMode(TemplateMode templateMode) {
        this.templateMode = templateMode;
    }

    public void setRandomFade(boolean randomFade) {
        this.randomFade = randomFade;
    }

    public void reset() {
        this.launchMode = LaunchMode.PULSE;
        this.heightMode = HeightMode.RANDOM_RANGE;
        this.intervalTicks = DEFAULT_INTERVAL;
        this.minimumHeight = DEFAULT_MIN_HEIGHT;
        this.maximumHeight = DEFAULT_MAX_HEIGHT;
        this.shape = ShapeSelection.RANDOM;
        this.trail = ToggleMode.RANDOM;
        this.twinkle = ToggleMode.RANDOM;
        this.templateMode = TemplateMode.IGNORE;
        this.randomFade = true;
    }

    public int resolveHeight(RandomSource random, int signalStrength) {
        return switch (this.heightMode) {
            case FIXED -> this.minimumHeight;
            case RANDOM_RANGE -> Mth.nextInt(random, this.minimumHeight, this.maximumHeight);
            case REDSTONE -> Mth.lerpInt((Mth.clamp(signalStrength, 1, 15) - 1) / 14.0F, this.minimumHeight, this.maximumHeight);
        };
    }

    public void save(CompoundTag tag) {
        tag.putInt("DataVersion", DATA_VERSION);
        tag.putString("LaunchMode", this.launchMode.name());
        tag.putString("HeightMode", this.heightMode.name());
        tag.putInt("IntervalTicks", this.intervalTicks);
        tag.putInt("MinimumHeight", this.minimumHeight);
        tag.putInt("MaximumHeight", this.maximumHeight);
        tag.putString("Shape", this.shape.name());
        tag.putString("Trail", this.trail.name());
        tag.putString("Twinkle", this.twinkle.name());
        tag.putString("TemplateMode", this.templateMode.name());
        tag.putBoolean("RandomFade", this.randomFade);
    }

    public void load(CompoundTag tag) {
        this.launchMode = readEnum(tag, "LaunchMode", LaunchMode.class, LaunchMode.PULSE);
        this.heightMode = readEnum(tag, "HeightMode", HeightMode.class, HeightMode.RANDOM_RANGE);
        this.intervalTicks = tag.contains("IntervalTicks")
                ? Mth.clamp(tag.getInt("IntervalTicks"), MINIMUM_INTERVAL, MAXIMUM_INTERVAL)
                : DEFAULT_INTERVAL;
        this.minimumHeight = tag.contains("MinimumHeight")
                ? Mth.clamp(tag.getInt("MinimumHeight"), MINIMUM_HEIGHT, MAXIMUM_HEIGHT)
                : DEFAULT_MIN_HEIGHT;
        this.maximumHeight = tag.contains("MaximumHeight")
                ? Mth.clamp(tag.getInt("MaximumHeight"), this.minimumHeight, MAXIMUM_HEIGHT)
                : DEFAULT_MAX_HEIGHT;
        this.shape = readEnum(tag, "Shape", ShapeSelection.class, ShapeSelection.RANDOM);
        this.trail = readEnum(tag, "Trail", ToggleMode.class, ToggleMode.RANDOM);
        this.twinkle = readEnum(tag, "Twinkle", ToggleMode.class, ToggleMode.RANDOM);
        this.templateMode = readEnum(tag, "TemplateMode", TemplateMode.class, TemplateMode.IGNORE);
        this.randomFade = tag.contains("RandomFade") ? tag.getBoolean("RandomFade") : true;
    }

    private static <E extends Enum<E>> E readEnum(CompoundTag tag, String key, Class<E> type, E fallback) {
        if (!tag.contains(key)) {
            return fallback;
        }

        try {
            return Enum.valueOf(type, tag.getString(key));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
