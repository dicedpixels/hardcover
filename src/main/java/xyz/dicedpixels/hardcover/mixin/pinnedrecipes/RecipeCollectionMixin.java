package xyz.dicedpixels.hardcover.mixin.pinnedrecipes;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.feature.contract.RecipeKey;

@Mixin(RecipeCollection.class)
abstract class RecipeCollectionMixin implements RecipeKey {
    @Shadow
    @Final
    private List<RecipeDisplayEntry> entries;

    @Unique
    private @Nullable List<String> hardcover$keys;

    @Override
    public @NonNull List<String> hardcover$getKeys() {
        if (hardcover$keys == null) {
            hardcover$keys = PinnedRecipes.keys(entries);
        }
        return hardcover$keys;
    }
}
