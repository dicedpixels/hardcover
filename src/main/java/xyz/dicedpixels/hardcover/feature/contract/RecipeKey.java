package xyz.dicedpixels.hardcover.feature.contract;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;

public interface RecipeKey {
    static List<String> of(RecipeCollection collection) {
        return ((RecipeKey) collection).hardcover$getKeys();
    }

    List<String> hardcover$getKeys();
}
