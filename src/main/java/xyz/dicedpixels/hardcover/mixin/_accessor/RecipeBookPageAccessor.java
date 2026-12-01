package xyz.dicedpixels.hardcover.mixin._accessor;

import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {
    @Accessor("backButton")
    @Nullable ImageButton hardcover$backButton();

    @Accessor("forwardButton")
    @Nullable ImageButton hardcover$forwardButton();

    @Invoker("updateArrowButtons")
    void hardcover$updateArrows();
}
