package xyz.dicedpixels.hardcover.gui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.hardcover.config.ClientConfig;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.feature.UngroupedRecipes;
import xyz.dicedpixels.tessel.client.gui.ConfigValue;
import xyz.dicedpixels.tessel.config.Configs;

interface ConfigValues {
    private static void accept(Consumer<Boolean> setter, Runnable change, boolean value) {
        setter.accept(value);
        ConfigHolder.save();
        change.run();
    }

    static ConfigValue alternativeRecipeBookLayout() {
        return of("alternative_recipe_book_layout", () -> ConfigHolder.clientConfig.alternativeRecipeBookLayout,
            value -> ConfigHolder.clientConfig.alternativeRecipeBookLayout = value);
    }

    static ConfigValue alternativeRecipeButton() {
        return of("alternative_recipe_button", () -> ConfigHolder.clientConfig.alternativeRecipeButton,
            value -> ConfigHolder.clientConfig.alternativeRecipeButton = value);
    }

    static ConfigValue autoCloseRecipeBook() {
        return of("auto_close_recipe_book", () -> ConfigHolder.clientConfig.autoCloseRecipeBook,
            value -> ConfigHolder.clientConfig.autoCloseRecipeBook = value);
    }

    static ConfigValue bounceAnimation() {
        return of("bounce_animation", () -> ConfigHolder.clientConfig.bounceAnimation,
            value -> ConfigHolder.clientConfig.bounceAnimation = value);
    }

    static ConfigValue centeredInventory() {
        return of("centered_inventory", () -> ConfigHolder.clientConfig.centeredInventory,
            value -> ConfigHolder.clientConfig.centeredInventory = value);
    }

    static ConfigValue compactTabs() {
        return of("compact_tabs", () -> ConfigHolder.clientConfig.compactTabs,
            value -> ConfigHolder.clientConfig.compactTabs = value);
    }

    static ConfigValue creativeTabs(Minecraft minecraft) {
        return of("creative_tabs", () -> ConfigHolder.clientConfig.creativeTabs,
            value -> ConfigHolder.clientConfig.creativeTabs = value,
            () -> ungroup(minecraft, ConfigHolder.clientConfig.creativeTabs));
    }

    static ConfigValue cyclingNavigation() {
        return of("cycling_navigation", () -> ConfigHolder.clientConfig.cyclingNavigation,
            value -> ConfigHolder.clientConfig.cyclingNavigation = value);
    }

    static ConfigValue invertScrollDirection() {
        return of("invert_scroll_direction", () -> ConfigHolder.clientConfig.invertScrollDirection,
            value -> ConfigHolder.clientConfig.invertScrollDirection = value);
    }

    static ConfigValue mouseWheelScrolling() {
        return of("mouse_wheel_scrolling", () -> ConfigHolder.clientConfig.mouseWheelScrolling,
            value -> ConfigHolder.clientConfig.mouseWheelScrolling = value);
    }

    private static ConfigValue of(String key, BooleanSupplier get, Consumer<Boolean> set) {
        return of(key, get, set, () -> {
        });
    }

    private static ConfigValue of(String key, BooleanSupplier get, Consumer<Boolean> set, Runnable change) {
        return new ConfigValue(Hardcover.MOD_ID, key, get.getAsBoolean(), value -> accept(set, change, value));
    }

    static ConfigValue quickCraft() {
        return of("quick_craft", () -> ConfigHolder.clientConfig.quickCraft,
            value -> ConfigHolder.clientConfig.quickCraft = value);
    }

    static ConfigValue recentRecipes() {
        return of("recent_recipes", () -> ConfigHolder.clientConfig.recentRecipes,
            value -> ConfigHolder.clientConfig.recentRecipes = value);
    }

    static ConfigValue recipeBookButton() {
        return of("recipe_book_button", () -> ConfigHolder.clientConfig.recipeBookButton,
            value -> ConfigHolder.clientConfig.recipeBookButton = value);
    }

    static ConfigValue recipePinning() {
        return of("recipe_pinning", () -> ConfigHolder.clientConfig.recipePinning,
            value -> ConfigHolder.clientConfig.recipePinning = value);
    }

    static void reset() {
        var defaults = new ClientConfig();
        var refresh = ConfigHolder.clientConfig.creativeTabs != defaults.creativeTabs
            || ConfigHolder.clientConfig.searchOperators != defaults.searchOperators
            || ConfigHolder.clientConfig.ungroupedRecipes != defaults.ungroupedRecipes;
        Configs.reset(ConfigHolder.clientConfig, defaults);
        ConfigHolder.save();
        if (refresh) {
            UngroupedRecipes.refresh(Minecraft.getInstance());
        }
    }

    static ConfigValue searchOperators(Minecraft minecraft) {
        return of("search_operators", () -> ConfigHolder.clientConfig.searchOperators,
            value -> ConfigHolder.clientConfig.searchOperators = value, () -> UngroupedRecipes.refresh(minecraft));
    }

    private static void ungroup(Minecraft minecraft, boolean active) {
        if (active) {
            PinnedRecipes.removeCollections();
        }
        UngroupedRecipes.refresh(minecraft);
    }

    static ConfigValue ungroupedRecipes(Minecraft minecraft) {
        return of("ungrouped_recipes", () -> ConfigHolder.clientConfig.ungroupedRecipes,
            value -> ConfigHolder.clientConfig.ungroupedRecipes = value,
            () -> ungroup(minecraft, ConfigHolder.clientConfig.ungroupedRecipes));
    }

    static ConfigValue unlockAllRecipes() {
        return of("unlock_all_recipes", () -> ConfigHolder.clientConfig.unlockAllRecipes,
            value -> ConfigHolder.clientConfig.unlockAllRecipes = value);
    }
}
