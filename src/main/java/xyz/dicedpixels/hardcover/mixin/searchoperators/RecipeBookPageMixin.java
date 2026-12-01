package xyz.dicedpixels.hardcover.mixin.searchoperators;

import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.SearchOperators;

@Mixin(RecipeBookPage.class)
abstract class RecipeBookPageMixin {
    @Inject(method = "updateArrowButtons", at = @At("TAIL"))
    private void hardcover$hide(CallbackInfo callback) {
        SearchOperators.hideArrows((RecipeBookPage) (Object) this);
    }
}
