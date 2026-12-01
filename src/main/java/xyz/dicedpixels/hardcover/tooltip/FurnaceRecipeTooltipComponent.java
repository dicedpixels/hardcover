package xyz.dicedpixels.hardcover.tooltip;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import xyz.dicedpixels.hardcover.gui.Sprites;

final class FurnaceRecipeTooltipComponent implements ClientTooltipComponent {
    private static final int GRID_HEIGHT = 56;
    private static final int HEIGHT = 58;
    private static final int WIDTH = 20;
    private final List<ItemStack> fuel;
    private final int index;
    private final List<ItemStack> ingredient;

    private FurnaceRecipeTooltipComponent(List<ItemStack> ingredient, List<ItemStack> fuel, int index) {
        this.ingredient = ingredient;
        this.fuel = fuel;
        this.index = index;
    }

    static List<ClientTooltipComponent> create(FurnaceRecipeDisplay display, SlotSelectTime time, ContextMap context) {
        var ingredient = display.ingredient().resolveForStacks(context);
        var result = List.<ClientTooltipComponent>of();
        if (!ingredient.isEmpty()) {
            result = List.of(new FurnaceRecipeTooltipComponent(ingredient, display.fuel().resolveForStacks(context),
                time.currentIndex()));
        }
        return result;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, Sprites.FURNACE_GRID, x, y, WIDTH, GRID_HEIGHT);
        graphics.item(select(ingredient), x + 2, y + 2);
        graphics.item(select(fuel), x + 2, y + 38);
    }

    @Override
    public int getHeight(Font font) {
        return HEIGHT;
    }

    @Override
    public int getWidth(Font font) {
        return WIDTH;
    }

    private ItemStack select(List<ItemStack> stacks) {
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get(index % stacks.size());
    }
}
