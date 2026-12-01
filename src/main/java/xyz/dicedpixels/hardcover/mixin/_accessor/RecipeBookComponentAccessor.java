package xyz.dicedpixels.hardcover.mixin._accessor;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    @Accessor("overlay")
    OverlayRecipeComponent hardcover$getOverlay();

    @Accessor("children")
    List<AbstractWidget> hardcover$getChildren();

    @Accessor("recipeBookPage")
    RecipeBookPage hardcover$getRecipeBookPage();
}
