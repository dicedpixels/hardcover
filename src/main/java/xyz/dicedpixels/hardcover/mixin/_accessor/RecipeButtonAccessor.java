package xyz.dicedpixels.hardcover.mixin._accessor;

import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeButton.class)
public interface RecipeButtonAccessor {
    @Accessor("slotSelectTime")
    SlotSelectTime hardcover$getSlotSelectTime();
}
