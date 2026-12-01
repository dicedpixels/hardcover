package xyz.dicedpixels.hardcover.mixin.pinnedrecipes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.gui.Sprites;

@Mixin(RecipeButton.class)
abstract class RecipeButtonMixin extends AbstractButton {
    @Shadow
    private RecipeCollection collection;

    private RecipeButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void hardcover$extractPin(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        if (PinnedRecipes.isEnabled() && PinnedRecipes.isPinned(collection)) {
            graphics.blitSprite(GuiPipeline.TEXTURED, Sprites.PIN, getX() + 3, getY(), 7, 7);
        }
    }

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void hardcover$pin(InputWithModifiers input, CallbackInfo callback) {
        if (PinnedRecipes.activate(collection, input)) {
            callback.cancel();
        }
    }

    @ModifyReturnValue(method = "createNarrationMessage", at = @At("RETURN"))
    private MutableComponent hardcover$narration(MutableComponent original) {
        return PinnedRecipes.narration(original, collection);
    }
}
