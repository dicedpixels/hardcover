package xyz.dicedpixels.hardcover.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import xyz.dicedpixels.hardcover.feature.contract.RecipeKey;

interface TrackedRecipes {
    int MAX = 10;

    private static boolean intersects(List<String> batch, RecipeCollection collection) {
        return !Collections.disjoint(batch, RecipeKey.of(collection));
    }

    private static boolean partition(List<List<String>> batches, List<RecipeCollection> matches,
        RecipeCollection collection) {
        var matched = batches.stream().anyMatch(batch -> intersects(batch, collection));
        if (matched) {
            matches.add(collection);
        }
        return matched;
    }

    private static int rank(List<List<String>> batches, RecipeCollection collection) {
        var rank = -1;
        for (var index = 0; index < batches.size(); index++) {
            if (intersects(batches.get(index), collection)) {
                rank = index;
            }
        }
        return rank;
    }

    static void reorderInPlace(List<RecipeCollection> collections, List<List<String>> batches) {
        var matches = new ArrayList<RecipeCollection>();
        // matches are collected while being removed
        collections.removeIf(collection -> partition(batches, matches, collection));
        // negative rank puts the most recently tracked first
        matches.sort(Comparator.comparingInt(collection -> -rank(batches, collection)));
        collections.addAll(0, matches);
    }

    static void track(LinkedHashSet<String> tracked, String key) {
        tracked.remove(key);
        tracked.add(key);
        trim(tracked);
    }

    static void trim(LinkedHashSet<String> tracked) {
        while (tracked.size() > MAX) {
            tracked.removeFirst();
        }
    }
}
