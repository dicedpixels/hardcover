package xyz.dicedpixels.hardcover;

import net.fabricmc.api.ModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.MouseWheelScrolling;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.feature.QuickCrafting;
import xyz.dicedpixels.hardcover.feature.RecipeBookButton;
import xyz.dicedpixels.hardcover.feature.RecipeUnlocker;
import xyz.dicedpixels.hardcover.feature.ResourcePacks;

public class Hardcover implements ModInitializer {
    public static final String MOD_ID = "hardcover";
    public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(createId("keys"));

    public static Identifier createId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ConfigHolder.register();
        MouseWheelScrolling.init();
        PinnedRecipes.init();
        QuickCrafting.init();
        RecipeBookButton.init();
        RecipeUnlocker.init();
        ResourcePacks.init();
    }
}

