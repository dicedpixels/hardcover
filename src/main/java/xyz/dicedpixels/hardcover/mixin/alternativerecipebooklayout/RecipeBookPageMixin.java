package xyz.dicedpixels.hardcover.mixin.alternativerecipebooklayout;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import xyz.dicedpixels.hardcover.feature.AlternativeRecipeBookLayout;
import xyz.dicedpixels.hardcover.gui.Sprites;
import xyz.dicedpixels.hardcover.mixin._accessor.RecipeBookComponentAccessor;

@Mixin(RecipeBookPage.class)
abstract class RecipeBookPageMixin {
    @Shadow
    private @Nullable ImageButton backButton;

    @Shadow
    private @Nullable ImageButton forwardButton;

    @Shadow
    @Final
    private RecipeBookComponent<?> parent;

    @Shadow
    @Final
    private List<AbstractWidget> children;

    @ModifyArgs(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage$TurnPageButton;<init>(Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;IILnet/minecraft/client/gui/components/WidgetSprites;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/network/chat/Component;)V", ordinal = 0))
    private void hardcover$back(Args args) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            args.set(1, parent.getX() + 120);
            args.set(2, parent.getY() + 11);
            args.set(3, Sprites.PAGE_BACKWARD);
        }
    }

    @ModifyArgs(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage$TurnPageButton;<init>(Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;IILnet/minecraft/client/gui/components/WidgetSprites;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/network/chat/Component;)V", ordinal = 1))
    private void hardcover$forward(Args args) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            args.set(1, parent.getX() + 129);
            args.set(2, parent.getY() + 11);
            args.set(3, Sprites.PAGE_FORWARD);
        }
    }

    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ScrollableLayout;<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/layouts/Layout;ILnet/minecraft/client/gui/components/AbstractScrollArea$ScrollbarSettings;ILnet/minecraft/client/gui/components/ScrollableLayout$ReserveStrategy;Lnet/minecraft/client/gui/narration/GroupNarration;)V"), index = 2)
    private int hardcover$gridHeight(int original) {
        return AlternativeRecipeBookLayout.isEnabled() ? 125 : original;
    }

    @ModifyExpressionValue(method = "extractWidgetRenderState", at = @At(value = "CONSTANT", args = "intValue=1", ordinal = 0))
    private int hardcover$pageCounter(int original) {
        return AlternativeRecipeBookLayout.isEnabled() ? 1000 : original;
    }

    @ModifyExpressionValue(method = "updateCollections", at = @At(value = "CONSTANT", args = "doubleValue="
        + (double) RecipeBookPage.ITEMS_PER_PAGE))
    private double hardcover$pageSize(double original) {
        return AlternativeRecipeBookLayout.isEnabled() ? 25 : original;
    }

    @ModifyExpressionValue(method = { "<init>", "updateButtonsForPage" }, at = @At(value = "CONSTANT", args =
        "intValue=" + RecipeBookPage.ITEMS_PER_PAGE))
    private int hardcover$pageSize(int original) {
        return AlternativeRecipeBookLayout.isEnabled() ? 25 : original;
    }

    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;setPosition(II)V"), index = 1)
    private int hardcover$pageY(int original) {
        return AlternativeRecipeBookLayout.isEnabled() ? original - 1 : original;
    }

    // the search-row arrows must be siblings of the search and filter widgets
    @Inject(method = "init", at = @At("TAIL"))
    private void hardcover$configureButtons(CallbackInfo callback) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            if (backButton != null) {
                backButton.setSize(7, 16);
                hardcover$moveArrow(backButton);
            }
            if (forwardButton != null) {
                forwardButton.setSize(7, 16);
                hardcover$moveArrow(forwardButton);
            }
        }
    }

    // vanilla's visibility fallback must target the arrows' new parent
    @WrapOperation(method = "updateArrowButtons", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;setFocused(Lnet/minecraft/client/gui/components/events/GuiEventListener;)V"))
    private void hardcover$focusArrow(RecipeBookPage page, GuiEventListener focused, Operation<Void> original) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            parent.setFocused(focused);
        } else {
            original.call(page, focused);
        }
    }

    @Unique
    private void hardcover$moveArrow(ImageButton button) {
        children.remove(button);
        var siblings = ((RecipeBookComponentAccessor) parent).hardcover$getChildren();
        siblings.remove(button);
        siblings.add(button);
    }
}
