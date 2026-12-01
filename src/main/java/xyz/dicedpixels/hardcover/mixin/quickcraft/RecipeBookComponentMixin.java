package xyz.dicedpixels.hardcover.mixin.quickcraft;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xyz.dicedpixels.hardcover.feature.QuickCrafting;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    // index 2 is the useMax flag passed to handlePlaceRecipe
    @ModifyArg(method = "tryPlaceRecipe", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handlePlaceRecipe(ILnet/minecraft/world/item/crafting/display/RecipeDisplayId;Z)V"), index = 2)
    private boolean hardcover$useMax(boolean original) {
        return QuickCrafting.useMax(original);
    }
}
