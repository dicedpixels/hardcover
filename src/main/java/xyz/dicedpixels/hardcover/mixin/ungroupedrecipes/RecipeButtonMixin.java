package xyz.dicedpixels.hardcover.mixin.ungroupedrecipes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.UngroupedRecipes;

@Mixin(RecipeButton.class)
abstract class RecipeButtonMixin {
    @Shadow
    private RecipeCollection collection;

    @Shadow
    @Final
    private SlotSelectTime slotSelectTime;

    @Inject(method = "extractTooltipForNextRenderPass", at = @At("TAIL"))
    private void hardcover$tooltip(GuiGraphicsExtractor graphics, CallbackInfo callback) {
        var button = (RecipeButton) (Object) this;
        if (button.isHighlighted()) {
            var minecraft = Minecraft.getInstance();
            var stack = button.getDisplayStack();
            if (!stack.isEmpty()) {
                var text = Screen.getTooltipFromItem(minecraft, stack);
                UngroupedRecipes.showTooltip(minecraft, graphics, button, text, collection, slotSelectTime);
            }
        }
    }
}
