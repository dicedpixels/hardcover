package xyz.dicedpixels.hardcover.mixin._common;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// vanilla search box is 2px shorter than the craftable button
@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @ModifyArgs(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;<init>(Lnet/minecraft/client/gui/Font;IIIILnet/minecraft/network/chat/Component;)V"))
    private void hardcover$matchSearchHeight(Args args) {
        args.set(2, (int) args.get(2) - 1);
        args.set(4, 16);
    }
}
