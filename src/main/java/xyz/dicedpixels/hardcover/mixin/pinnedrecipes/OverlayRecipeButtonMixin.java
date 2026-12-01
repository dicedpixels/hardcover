package xyz.dicedpixels.hardcover.mixin.pinnedrecipes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.mixin._accessor.OverlayRecipeComponentAccessor;

@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
abstract class OverlayRecipeButtonMixin {
    @Shadow(aliases = "this$0")
    @Final
    OverlayRecipeComponent parent;

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void hardcover$pin(InputWithModifiers input, CallbackInfo callback) {
        var collection = ((OverlayRecipeComponentAccessor) parent).hardcover$getCollection();
        if (PinnedRecipes.activate(collection, input)) {
            callback.cancel();
        }
    }

    @ModifyReturnValue(method = "createNarrationMessage", at = @At("RETURN"))
    private MutableComponent hardcover$narration(MutableComponent original) {
        return PinnedRecipes.narration(original, ((OverlayRecipeComponentAccessor) parent).hardcover$getCollection());
    }
}
