package xyz.dicedpixels.hardcover.mixin._invoker;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentInvoker {
    @Invoker("isFiltering")
    boolean hardcover$isFiltering();

    @Invoker("updateCollections")
    void hardcover$updateCollections(boolean resetPage, boolean isFiltering);
}
