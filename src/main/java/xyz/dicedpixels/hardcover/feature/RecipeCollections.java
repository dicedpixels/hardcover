package xyz.dicedpixels.hardcover.feature;

import java.util.Comparator;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;

interface RecipeCollections {
    Comparator<RecipeCollection> ORDER =
        Comparator.comparingInt(collection -> collection.getRecipes().getFirst().id().index());
}
