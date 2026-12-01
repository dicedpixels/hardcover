package xyz.dicedpixels.hardcover.feature;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.mixin._invoker.ClientPacketListenerInvoker;
import xyz.dicedpixels.hardcover.tooltip.RecipeTooltips;
import xyz.dicedpixels.hardcover.tooltip.Tooltips;

public final class UngroupedRecipes {
    private static final Set<RecipeDisplayId> tooltips = new HashSet<>();

    private UngroupedRecipes() {
    }

    public static boolean isEnabled() {
        return ConfigHolder.clientConfig.ungroupedRecipes;
    }

    public static List<RecipeCollection> populate(List<RecipeCollection> collections) {
        return populate(collections, isEnabled());
    }

    // refills the tooltips set with recipes whose result item has duplicates
    public static List<RecipeCollection> populate(List<RecipeCollection> collections, boolean active) {
        tooltips.clear();
        var level = Minecraft.getInstance().level;
        if (active && level != null) {
            var context = SlotDisplayContext.fromLevel(level);
            var items = new HashMap<Item, List<RecipeDisplayId>>();
            for (var collection : collections) {
                for (var recipe : collection.getRecipes()) {
                    items.computeIfAbsent(recipe.display().result().resolveForFirstStack(context).getItem(),
                        _ -> new ArrayList<>()).add(recipe.id());
                }
            }
            for (var ids : items.values()) {
                if (ids.size() > 1) {
                    tooltips.addAll(ids);
                }
            }
        }
        return collections;
    }

    public static void refresh(Minecraft minecraft) {
        var player = minecraft.player;
        var connection = minecraft.getConnection();
        if (player != null && connection != null) {
            ((ClientPacketListenerInvoker) connection).hardcover$refreshRecipeBook(player.getRecipeBook());
        }
    }

    // extra tooltip only for single-recipe collections flagged by populate()
    public static void showTooltip(Minecraft minecraft, GuiGraphicsExtractor graphics, RecipeButton button,
        List<Component> text, RecipeCollection collection, SlotSelectTime time) {
        var level = minecraft.level;
        if (level != null && collection.getRecipes().size() == 1) {
            var entry = collection.getRecipes().getFirst();
            if (tooltips.contains(entry.id())) {
                var context = SlotDisplayContext.fromLevel(level);
                var extra = RecipeTooltips.create(entry.display(), time, context);
                if (!extra.isEmpty()) {
                    var components = new ArrayList<ClientTooltipComponent>();
                    for (var component : text) {
                        components.add(ClientTooltipComponent.create(component.getVisualOrderText()));
                    }
                    components.addAll(extra);
                    Tooltips.show(minecraft, graphics, button, components);
                }
            }
        }
    }

    public static List<RecipeCollection> sort(List<RecipeCollection> collections) {
        if (isEnabled()) {
            collections.sort(RecipeCollections.ORDER);
        }
        return collections;
    }
}
