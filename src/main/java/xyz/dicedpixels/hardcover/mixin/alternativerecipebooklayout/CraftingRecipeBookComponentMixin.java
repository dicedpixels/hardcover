package xyz.dicedpixels.hardcover.mixin.alternativerecipebooklayout;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.dicedpixels.hardcover.feature.AlternativeRecipeBookLayout;
import xyz.dicedpixels.hardcover.gui.Sprites;

@Mixin(CraftingRecipeBookComponent.class)
abstract class CraftingRecipeBookComponentMixin {
    @ModifyReturnValue(method = "getFilterButtonTextures", at = @At("RETURN"))
    private WidgetSprites hardcover$filterSprites(WidgetSprites original) {
        return AlternativeRecipeBookLayout.isEnabled() ? Sprites.CRAFTING_FILTER : original;
    }
}
