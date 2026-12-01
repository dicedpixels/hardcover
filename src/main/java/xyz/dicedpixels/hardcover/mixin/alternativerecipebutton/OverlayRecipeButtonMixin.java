package xyz.dicedpixels.hardcover.mixin.alternativerecipebutton;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.feature.AlternativeRecipeButton;
import xyz.dicedpixels.hardcover.feature.contract.RecipeCollectionSetter;
import xyz.dicedpixels.hardcover.gui.Sprites;
import xyz.dicedpixels.hardcover.mixin._accessor.ClientRecipeBookAccessor;
import xyz.dicedpixels.hardcover.tooltip.RecipeTooltips;
import xyz.dicedpixels.hardcover.tooltip.Tooltips;

@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent$OverlayRecipeButton")
abstract class OverlayRecipeButtonMixin extends AbstractButton implements RecipeCollectionSetter {
    @Unique
    private @Nullable Boolean hardcover$duplicate;

    @Unique
    private @Nullable RecipeCollection hardcover$recipeCollection;

    @Shadow
    @Final
    private boolean isCraftable;

    @Shadow
    @Final
    private RecipeDisplayId recipe;

    @Shadow
    @Final
    private SlotSelectTime slotSelectTime;

    private OverlayRecipeButtonMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    // true when another recipe in the collection has the same item, computed once per button
    @Unique
    private boolean hardcover$duplicated(ContextMap context, RecipeDisplayEntry entry) {
        var duplicate = hardcover$duplicate;
        if (duplicate == null && hardcover$recipeCollection != null) {
            var item = entry.display().result().resolveForFirstStack(context).getItem();
            duplicate = hardcover$recipeCollection.getRecipes().stream()
                .filter(other -> hardcover$sameItem(context, item, other)).count() > 1;
            hardcover$duplicate = duplicate;
        }
        return duplicate != null && duplicate;
    }

    // replaces the widget render, falling back to the original when the feature is off or data is missing
    @Inject(method = "extractContents", at = @At("HEAD"), cancellable = true)
    private void hardcover$extract(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = minecraft.level;
        if (AlternativeRecipeButton.isEnabled() && player != null && level != null) {
            var entry = ((ClientRecipeBookAccessor) player.getRecipeBook()).hardcover$getKnown().get(recipe);
            if (entry != null) {
                var context = SlotDisplayContext.fromLevel(level);
                var sprite = isCraftable ? Sprites.CRAFTING_OVERLAY : Sprites.CRAFTING_OVERLAY_DISABLED;
                graphics.blitSprite(GuiPipeline.TEXTURED, sprite.get(isCraftable, isHighlighted()), getX(), getY(), width,
                    height);
                graphics.item(entry.display().result().resolveForFirstStack(context), getX() + 4, getY() + 4);
                if (isHighlighted() && hardcover$duplicated(context, entry)) {
                    var display = entry.display();
                    var components = RecipeTooltips.create(display, slotSelectTime, context);
                    if (!components.isEmpty()) {
                        Tooltips.show(minecraft, graphics, this, components);
                    }
                }
                ci.cancel();
            }
        }
    }

    @Unique
    private boolean hardcover$sameItem(ContextMap context, Item item, RecipeDisplayEntry entry) {
        return entry.display().result().resolveForFirstStack(context).getItem() == item;
    }

    @Override
    public void hardcover$setRecipeCollection(@NonNull RecipeCollection collection) {
        hardcover$recipeCollection = collection;
    }
}
