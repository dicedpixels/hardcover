package xyz.dicedpixels.hardcover.mixin._common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.PinnedRecipes;
import xyz.dicedpixels.hardcover.feature.RecentRecipes;
import xyz.dicedpixels.hardcover.mixin._accessor.OverlayRecipeComponentAccessor;
import xyz.dicedpixels.hardcover.mixin._accessor.RecipeBookComponentAccessor;

@Mixin(RecipeBookPage.class)
abstract class RecipeBookPageMixin {
    @Shadow
    @Final
    private RecipeBookComponent<?> parent;

    @Shadow
    @Final
    private List<RecipeButton> buttons;

    @Shadow
    private int currentPage;

    @Shadow
    private List<RecipeCollection> recipeCollections;

    @Shadow
    private @Nullable AbstractWidget recipeGridWidget;

    @Unique
    private @Nullable RecipeButton hardcover$button(RecipeCollection collection) {
        var index = hardcover$indexOf(collection);
        RecipeButton result = null;
        if (index >= 0) {
            // the alternative layout changes the number of buttons per page
            var page = index / buttons.size();
            if (page != currentPage) {
                currentPage = page;
                updateButtonsForPage();
            }
            result = buttons.get(index % buttons.size());
        }
        return result;
    }

    @Unique
    private @Nullable RecipeButton hardcover$focusedButton() {
        RecipeButton result = null;
        if (recipeGridWidget instanceof ContainerEventHandler grid && grid.getFocused() instanceof RecipeButton button) {
            result = button;
        }
        return result;
    }

    @Unique
    private int hardcover$indexOf(RecipeCollection collection) {
        return IntStream.range(0, recipeCollections.size()).filter(index -> recipeCollections.get(index) == collection)
            .findFirst().orElse(-1);
    }

    // reordering must preserve the focused collection rather than only the focused grid position
    @WrapMethod(method = "updateCollections")
    private void hardcover$preserveFocus(List<RecipeCollection> collections, boolean resetPage, boolean isFiltering,
        Operation<Void> original) {
        var preserve = !resetPage && (PinnedRecipes.isEnabled() || RecentRecipes.isEnabled());
        var focused = preserve && Minecraft.getInstance().getLastInputType().isKeyboard() ? hardcover$focusedButton() : null;
        var focusedCollection = focused == null ? null : focused.getCollection();
        var overlay = ((RecipeBookComponentAccessor) parent).hardcover$getOverlay();
        var opener = preserve && overlay.isVisible() ? overlay.getOpener() : null;
        var openerCollection = opener == null ? null : opener.getCollection();
        original.call(collections, resetPage, isFiltering);
        if (focusedCollection != null) {
            var button = hardcover$button(focusedCollection);
            if (button != null && button != focused) {
                var page = (RecipeBookPage) (Object) this;
                parent.setFocused(page);
                page.focusRecipeButton(button);
            }
        }
        // closeOverlay focuses the opener, so keep it attached to the same collection
        if (openerCollection != null) {
            var button = hardcover$button(openerCollection);
            if (button != null && button != opener) {
                ((OverlayRecipeComponentAccessor) overlay).hardcover$setOpener(button);
            }
        }
    }

    @WrapOperation(method = "updateCollections", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookPage;recipeCollections:Ljava/util/List;", opcode = Opcodes.PUTFIELD))
    private void hardcover$reorder(RecipeBookPage page, List<RecipeCollection> collections, Operation<Void> original) {
        original.call(page, PinnedRecipes.reorderInPlace(RecentRecipes.reorderInPlace(collections)));
    }

    @Shadow
    private void updateButtonsForPage() {
    }
}
