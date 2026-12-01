package xyz.dicedpixels.hardcover.mixin.searchoperators;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.dicedpixels.hardcover.feature.SearchOperators;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @Shadow
    protected CycleButton<Boolean> filterButton;

    @Shadow
    private @Nullable ScreenRectangle magnifierIconPlacement;

    @Shadow
    @Final
    private RecipeBookPage recipeBookPage;

    @Shadow
    private @Nullable EditBox searchBox;

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void hardcover$click(MouseButtonEvent event, boolean doubleClick,
        CallbackInfoReturnable<Boolean> callback) {
        var box = searchBox;
        if (box != null) {
            SearchOperators.click(box, filterButton, recipeBookPage, event);
        }
    }

    @Inject(method = "initVisuals", at = @At("TAIL"))
    private void hardcover$measure(CallbackInfo callback) {
        var box = searchBox;
        if (box != null) {
            SearchOperators.measure(box, filterButton, recipeBookPage, magnifierIconPlacement);
        }
    }
}
