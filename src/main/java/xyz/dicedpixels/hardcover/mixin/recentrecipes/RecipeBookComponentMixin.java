package xyz.dicedpixels.hardcover.mixin.recentrecipes;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.RecentRecipes;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @Inject(method = "tryPlaceRecipe", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePlaceRecipe(ILnet/minecraft/world/item/crafting/display/RecipeDisplayId;Z)V"))
    private void hardcover$recordRecent(RecipeCollection collection, RecipeDisplayId recipe, boolean useMaxItems,
        CallbackInfo callback) {
        if (RecentRecipes.isEnabled()) {
            RecentRecipes.add(collection, recipe);
            updateCollections(false, isFiltering());
        }
    }

    @Shadow
    private boolean isFiltering() {
        return false;
    }

    @Shadow
    private void updateCollections(boolean resetPage, boolean isFiltering) {
    }
}
