package xyz.dicedpixels.hardcover.mixin._accessor;

import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OverlayRecipeComponent.class)
public interface OverlayRecipeComponentAccessor {
    @Accessor("collection")
    RecipeCollection hardcover$getCollection();

    @Accessor("slotSelectTime")
    SlotSelectTime hardcover$getSlotSelectTime();

    @Accessor("opener")
    void hardcover$setOpener(@Nullable RecipeButton opener);
}
