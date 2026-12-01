package xyz.dicedpixels.hardcover.feature;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.contract.RecipeKey;

public interface RecentRecipes {
    static void add(RecipeCollection collection, RecipeDisplayId id) {
        var keys = PinnedRecipes.keys(collection.getRecipes().stream().filter(entry -> entry.id().equals(id)).toList());
        if (!keys.isEmpty()) {
            TrackedRecipes.track(ConfigHolder.serverConfig.recentRecipes, keys.getFirst());
            ConfigHolder.saveServer();
        }
    }

    static boolean isEnabled() {
        return ConfigHolder.clientConfig.recentRecipes;
    }

    static boolean isRecent(RecipeCollection collection) {
        return RecipeKey.of(collection).stream().anyMatch(ConfigHolder.serverConfig.recentRecipes::contains);
    }

    static List<RecipeCollection> reorderInPlace(List<RecipeCollection> collections) {
        if (isEnabled() && !ConfigHolder.serverConfig.recentRecipes.isEmpty()) {
            TrackedRecipes.reorderInPlace(collections,
                ConfigHolder.serverConfig.recentRecipes.stream().map(List::of).toList());
        }
        return collections;
    }
}
