package xyz.dicedpixels.hardcover.mixin.ungroupedrecipes;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xyz.dicedpixels.hardcover.feature.UngroupedRecipes;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @ModifyArg(method = "updateCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;updateCollections(Ljava/util/List;ZZ)V"), index = 0)
    private List<RecipeCollection> hardcover$sort(List<RecipeCollection> collection) {
        return UngroupedRecipes.sort(collection);
    }
}
