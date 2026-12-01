package xyz.dicedpixels.hardcover.mixin.bounceanimation;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.ItemTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.BounceAnimation;

@Mixin(ItemTabButton.class)
abstract class ItemTabButtonMixin {
    @ModifyExpressionValue(method = "startAnimation", at = @At(value = "CONSTANT", args = "floatValue="
        + ItemTabButton.ANIMATION_TIME))
    private float hardcover$animationTime(float original) {
        return BounceAnimation.isEnabled() ? original : 0;
    }
}
