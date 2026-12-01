package xyz.dicedpixels.hardcover.mixin.alternativerecipebutton;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent.OverlayRecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.contract.RecipeCollectionSetter;

@Mixin(OverlayRecipeComponent.class)
abstract class OverlayRecipeComponentMixin {
    @Shadow
    private RecipeCollection collection;

    @Shadow
    @Final
    private List<OverlayRecipeButton> recipeButtons;

    @Inject(method = "init", at = @At("TAIL"))
    private void hardcover$setRecipeCollections(CallbackInfo callback) {
        for (var button : recipeButtons) {
            ((RecipeCollectionSetter) button).hardcover$setRecipeCollection(collection);
        }
    }
}
