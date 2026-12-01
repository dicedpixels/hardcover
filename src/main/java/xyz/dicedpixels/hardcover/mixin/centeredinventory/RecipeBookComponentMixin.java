package xyz.dicedpixels.hardcover.mixin.centeredinventory;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.CenteredInventory;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @Shadow
    private int xOffset;

    @ModifyExpressionValue(method = "initVisuals", at = @At(value = "CONSTANT", args = "intValue="
        + RecipeBookComponent.OFFSET_X_POSITION))
    private int hardcover$bookOffset(int original) {
        return CenteredInventory.isEnabled() ? RecipeBookComponent.IMAGE_WIDTH + 16 : original;
    }

    @ModifyReturnValue(method = "isOffsetNextToMainGUI", at = @At("RETURN"))
    private boolean hardcover$isNextToMainGUI(boolean original) {
        return original || this.xOffset == RecipeBookComponent.IMAGE_WIDTH + 16;
    }
}
