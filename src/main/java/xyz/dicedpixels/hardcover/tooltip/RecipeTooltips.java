package xyz.dicedpixels.hardcover.tooltip;

import java.util.List;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

public interface RecipeTooltips {
    static List<ClientTooltipComponent> create(RecipeDisplay display, SlotSelectTime time, ContextMap context) {
        return switch (display) {
            case FurnaceRecipeDisplay furnace -> FurnaceRecipeTooltipComponent.create(furnace, time, context);
            default -> CraftingRecipeTooltipComponent.create(display, time, context);
        };
    }
}
