package xyz.dicedpixels.hardcover.mixin.cyclingnavigation;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.contract.PageNavigator;

@Mixin(RecipeBookPage.class)
abstract class RecipeBookPageMixin implements PageNavigator {
    @Shadow
    private int currentPage;

    @Shadow
    private int totalPages;

    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage$TurnPageButton;<init>(Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;IILnet/minecraft/client/gui/components/WidgetSprites;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/network/chat/Component;)V", ordinal = 0), index = 4)
    private Button.OnPress hardcover$decrementPage(Button.OnPress original) {
        return button -> {
            if (ConfigHolder.clientConfig.cyclingNavigation) {
                hardcover$decrementIndex();
            } else {
                original.onPress(button);
            }
        };
    }

    @Override
    public int hardcover$getCount() {
        return totalPages;
    }

    @Override
    public int hardcover$getIndex() {
        return currentPage;
    }

    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage$TurnPageButton;<init>(Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;IILnet/minecraft/client/gui/components/WidgetSprites;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/network/chat/Component;)V", ordinal = 1), index = 4)
    private Button.OnPress hardcover$incrementPage(Button.OnPress original) {
        return button -> {
            if (ConfigHolder.clientConfig.cyclingNavigation) {
                hardcover$incrementIndex();
            } else {
                original.onPress(button);
            }
        };
    }

    @Override
    public void hardcover$setIndex(int index) {
        currentPage = index;
        updateButtonsForPage();
    }

    // keep both arrows visible at the ends so cycling stays clickable
    @Definition(id = "currentPage", field = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;currentPage:I")
    @Expression("this.currentPage > 0")
    @ModifyExpressionValue(method = "updateArrowButtons", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean hardcover$showBackButton(boolean original) {
        return original || ConfigHolder.clientConfig.cyclingNavigation && hardcover$getCount() > 1;
    }

    @Definition(id = "currentPage", field = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;currentPage:I")
    @Definition(id = "totalPages", field = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;totalPages:I")
    @Expression("this.currentPage < this.totalPages - 1")
    @ModifyExpressionValue(method = "updateArrowButtons", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean hardcover$showForwardButton(boolean original) {
        return original || ConfigHolder.clientConfig.cyclingNavigation && hardcover$getCount() > 1;
    }

    @Shadow
    private void updateButtonsForPage() {
    }
}
