package xyz.dicedpixels.hardcover.mixin.alternativerecipebooklayout;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import xyz.dicedpixels.hardcover.feature.AlternativeRecipeBookLayout;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin {
    @Shadow
    @Final
    protected static Identifier RECIPE_BOOK_LOCATION;

    @Shadow
    @Final
    private static int BACKGROUND_TEXTURE_HEIGHT;

    @Shadow
    @Final
    private static int BACKGROUND_TEXTURE_WIDTH;

    // vanilla draws the magnifier at the old search box position, so blit it manually
    @Inject(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V"))
    private void hardcover$extractMagnifier(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            var component = (RecipeBookComponent<?>) (Object) this;
            graphics.blit(GuiPipeline.TEXTURED, RECIPE_BOOK_LOCATION, component.getX() + 10, component.getY() + 24,
                10.0f, 10.0f, 1, 1, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);
        }
    }

    // shift and shrink to fit the narrower search row
    @ModifyArgs(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;create(IIIILnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/AbstractCycleButton$OnValueChange;)Lnet/minecraft/client/gui/components/CycleButton;"))
    private void hardcover$filterButton(Args args) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            args.set(0, (int) args.get(0) - 8);
            args.set(1, (int) args.get(1) - 1);
            args.set(2, 16);
        }
    }

    // no focus rect needed for the custom search row
    @ModifyExpressionValue(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/navigation/ScreenRectangle;of(Lnet/minecraft/client/gui/navigation/ScreenAxis;IIII)Lnet/minecraft/client/gui/navigation/ScreenRectangle;"))
    private ScreenRectangle hardcover$magnifierArea(ScreenRectangle original) {
        return AlternativeRecipeBookLayout.isEnabled() ? ScreenRectangle.empty() : original;
    }

    // move and resize the search box to match the alternative layout
    @ModifyArgs(method = "initVisuals", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;<init>(Lnet/minecraft/client/gui/Font;IIIILnet/minecraft/network/chat/Component;)V"))
    private void hardcover$search(Args args) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            args.set(1, (int) args.get(1) - 14);
            args.set(2, (int) args.get(2) - 1);
            args.set(3, 89);
            args.set(4, 16);
        }
    }
}
