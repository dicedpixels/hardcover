package xyz.dicedpixels.hardcover.tooltip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import xyz.dicedpixels.hardcover.gui.Sprites;

final class CraftingRecipeTooltipComponent implements ClientTooltipComponent {
    private static final int GRID_HEIGHT = 56;
    private static final int GRID_SIZE = 3;
    private static final int HEIGHT = 58;
    private static final int WIDTH = 56;
    private final int index;
    private final List<Slot> slots;

    private CraftingRecipeTooltipComponent(List<Slot> slots, int index) {
        this.slots = slots;
        this.index = index;
    }

    static List<ClientTooltipComponent> create(RecipeDisplay display, SlotSelectTime time, ContextMap context) {
        var slots = new ArrayList<Slot>();
        var supported = true;
        switch (display) {
            case ShapedCraftingRecipeDisplay shaped ->
                PlaceRecipeHelper.placeRecipe(GRID_SIZE, GRID_SIZE, shaped.width(), shaped.height(),
                    shaped.ingredients(), (ingredient, _, x, y) -> place(context, slots, ingredient, x, y));
            case ShapelessCraftingRecipeDisplay shapeless -> {
                for (var i = 0; i < shapeless.ingredients().size(); i++) {
                    var stacks = shapeless.ingredients().get(i).resolveForStacks(context);
                    if (!stacks.isEmpty()) {
                        slots.add(new Slot(i % GRID_SIZE, i / GRID_SIZE, stacks));
                    }
                }
            }
            default -> supported = false;
        }
        var result = List.<ClientTooltipComponent>of();
        if (supported) {
            result = List.of(new CraftingRecipeTooltipComponent(slots, time.currentIndex()));
        }
        return result;
    }

    private static void place(ContextMap context, List<Slot> slots, SlotDisplay ingredient, int x, int y) {
        var stacks = ingredient.resolveForStacks(context);
        if (!stacks.isEmpty()) {
            slots.add(new Slot(x, y, stacks));
        }
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, Sprites.CRAFTING_GRID, x, y, WIDTH, GRID_HEIGHT);
        for (var slot : slots) {
            graphics.item(slot.select(index), x + AbstractContainerMenu.SLOT_SIZE * slot.x() + 2,
                y + AbstractContainerMenu.SLOT_SIZE * slot.y() + 2);
        }
    }

    @Override
    public int getHeight(Font font) {
        return HEIGHT;
    }

    @Override
    public int getWidth(Font font) {
        return WIDTH;
    }

    private record Slot(int x, int y, List<ItemStack> stacks) {
        ItemStack select(int index) {
            return stacks.get(index % stacks.size());
        }
    }
}
