package xyz.dicedpixels.hardcover.mixin.bounceanimation;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.BounceAnimation;

@Mixin(RecipeButton.class)
abstract class RecipeButtonMixin {
    @ModifyExpressionValue(method = "update", at = @At(value = "CONSTANT", args = "floatValue="
        + RecipeButton.ANIMATION_TIME))
    private float hardcover$animationTime(float original) {
        return BounceAnimation.isEnabled() ? original : 0;
    }
}
