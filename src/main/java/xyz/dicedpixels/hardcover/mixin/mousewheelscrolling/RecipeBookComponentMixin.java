package xyz.dicedpixels.hardcover.mixin.mousewheelscrolling;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import xyz.dicedpixels.hardcover.feature.contract.ScrollBounds;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin implements ScrollBounds {
    @Unique
    private static final int hardcover$INSET = 7;

    @Override
    public boolean hardcover$withinRecipeBookPage(double mouseX, double mouseY) {
        var x = hardcover$x() + hardcover$INSET;
        var y = hardcover$y() + hardcover$INSET;
        return mouseX >= x && mouseX < x + RecipeBookComponent.IMAGE_WIDTH - hardcover$INSET * 2 && mouseY >= y
            && mouseY < y + RecipeBookComponent.IMAGE_HEIGHT - hardcover$INSET * 2;
    }

    @Override
    public boolean hardcover$withinTabPage(double mouseX, double mouseY) {
        var x = hardcover$x();
        var y = hardcover$y();
        return mouseX >= x - 30 && mouseX < x + 5 && mouseY >= y - 12
            && mouseY < y + RecipeBookComponent.IMAGE_HEIGHT + 6;
    }

    @Unique
    private int hardcover$x() {
        return ((RecipeBookComponent<?>) (Object) this).getX();
    }

    @Unique
    private int hardcover$y() {
        return ((RecipeBookComponent<?>) (Object) this).getY();
    }
}
