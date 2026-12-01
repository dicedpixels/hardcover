package xyz.dicedpixels.hardcover.mixin.searchoperators;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.SearchOperators;

@Mixin(SessionSearchTrees.class)
abstract class SessionSearchTreesMixin {
    @Inject(method = "updateRecipes", at = @At("TAIL"))
    private void hardcover$rebuild(ClientRecipeBook recipeBook, Level level, CallbackInfo callback) {
        SearchOperators.rebuild(recipeBook, level);
    }

    @ModifyReturnValue(method = "recipes", at = @At("RETURN"))
    private SearchTree<RecipeCollection> hardcover$wrap(SearchTree<RecipeCollection> original) {
        return SearchOperators.wrap(original);
    }
}
