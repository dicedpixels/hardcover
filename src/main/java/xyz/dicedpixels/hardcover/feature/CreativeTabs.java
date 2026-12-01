package xyz.dicedpixels.hardcover.feature;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.hardcover.config.ConfigHolder;

public final class CreativeTabs {
    private static final CreativeTabCategory ALL_UNLOCKED = CreativeTabCategory.of(0, Items.COMPASS, "all_unlocked");
    private static final Comparator<CreativeTabCategory> COMPARATOR =
        Comparator.comparingInt(CreativeTabCategory::index).thenComparing(category -> category.name().getString());
    private static final Set<RecipeBookCategory> CRAFTING =
        Set.of(RecipeBookCategories.CRAFTING_BUILDING_BLOCKS, RecipeBookCategories.CRAFTING_EQUIPMENT,
            RecipeBookCategories.CRAFTING_MISC, RecipeBookCategories.CRAFTING_REDSTONE);
    private static final List<CreativeTabCategory> categories = new ArrayList<>();
    private static final Map<RecipeDisplayId, RecipeCollection> entryToCollection = new HashMap<>();
    private static final Map<Item, Set<Identifier>> itemToTab = new HashMap<>();
    private static final List<TabInfo> tabInfo = new ArrayList<>();
    private static final Map<Identifier, CreativeTabCategory> tabToCategory = new HashMap<>();
    private static final Map<CreativeTabCategory, Set<RecipeCollection>> tabToCollections = new HashMap<>();
    private static boolean dirty = true;

    private CreativeTabs() {
    }

    private static void categorize(ClientLevel level, List<RecipeCollection> collections) {
        categories.clear();
        itemToTab.clear();
        tabInfo.clear();
        tabToCategory.clear();
        tabToCollections.clear();
        entryToCollection.clear();
        // force fresh display items so the item-to-tab mapping matches the current state
        if (CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, level.registryAccess())) {
            // this is normally done by CreativeModeInventoryScreen, which skips it if we rebuilt first
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                var items = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
                connection.searchTrees().updateCreativeTooltips(level.registryAccess(), items);
                connection.searchTrees().updateCreativeTags(items);
            }
        }
        for (var key : BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet()) {
            if (!key.equals(CreativeModeTabs.OP_BLOCKS)) {
                var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(key);
                if (tab.getType() == CreativeModeTab.Type.CATEGORY) {
                    tabToCategory.put(key.identifier(),
                        CreativeTabCategory.of(tab.getIconItem(), tab.getDisplayName()));
                    for (var stack : tab.getDisplayItems()) {
                        itemToTab.computeIfAbsent(stack.getItem(), _ -> new HashSet<>()).add(key.identifier());
                    }
                }
            }
        }
        // synthetic first tab holding every unlocked crafting recipe
        tabToCategory.put(Hardcover.createId("all_unlocked"), ALL_UNLOCKED);
        var context = SlotDisplayContext.fromLevel(level);
        var unlocked = new TreeSet<>(RecipeCollections.ORDER);
        for (var collection : collections) {
            for (var entry : collection.getRecipes()) {
                if (!CRAFTING.contains(entry.category())) {
                    continue;
                }
                // wrap each recipe alone so it shows up as its own entry
                var single = new RecipeCollection(List.of(entry));
                entryToCollection.put(entry.id(), single);
                for (var stack : entry.resultItems(context)) {
                    var ids = itemToTab.get(stack.getItem());
                    if (ids != null) {
                        for (var id : ids) {
                            var tab = tabToCategory.get(id);
                            if (tab != null) {
                                unlocked.add(single);
                                tabToCollections.computeIfAbsent(tab, _ -> new TreeSet<>(RecipeCollections.ORDER))
                                    .add(single);
                            }
                        }
                    }
                }
            }
        }
        tabToCollections.put(ALL_UNLOCKED, unlocked);
        categories.addAll(tabToCategory.values());
        categories.sort(COMPARATOR);
        for (var category : categories) {
            tabInfo.add(new TabInfo(category.icon(), Optional.empty(), category, category.name()));
        }
    }

    public static Optional<List<RecipeCollection>> collections(ExtendedRecipeBookCategory category) {
        return ConfigHolder.clientConfig.creativeTabs && category instanceof CreativeTabCategory tab ? Optional.of(
            collections(tab)) : Optional.empty();
    }

    public static List<RecipeCollection> collections(CreativeTabCategory category) {
        return new ArrayList<>(tabToCollections.getOrDefault(category, Set.of()));
    }

    public static List<RecipeCollection> expandSearch(List<RecipeCollection> collections) {
        var expanded = new ArrayList<>(collections);
        for (var collection : collections) {
            for (var entry : collection.getRecipes()) {
                var single = entryToCollection.get(entry.id());
                if (single != null) {
                    expanded.add(single);
                }
            }
        }
        return expanded;
    }

    public static boolean hasTabs() {
        rebuild();
        return !tabInfo.isEmpty();
    }

    public static void invalidate() {
        dirty = true;
    }

    public static boolean isCompact() {
        return ConfigHolder.clientConfig.compactTabs;
    }

    public static boolean isEmpty(CreativeTabCategory category) {
        return tabToCollections.getOrDefault(category, Set.of()).stream().noneMatch(RecipeCollection::hasAnySelected);
    }

    // categorize() is expensive, so only rerun after invalidate()
    private static void rebuild() {
        if (dirty) {
            var minecraft = Minecraft.getInstance();
            var level = minecraft.level;
            var player = minecraft.player;
            if (level != null && player != null) {
                dirty = false;
                categorize(level, player.getRecipeBook().getCollections());
            }
        }
    }

    public static List<TabInfo> tabInfo() {
        return tabInfo;
    }

    public record CreativeTabCategory(int index, ItemStack icon, Component name) implements ExtendedRecipeBookCategory {
        public static CreativeTabCategory of(ItemStack icon, Component name) {
            return new CreativeTabCategory(1, icon, name);
        }

        public static CreativeTabCategory of(int index, Item item, String key) {
            return new CreativeTabCategory(index, item.getDefaultInstance(),
                Component.translatable("hardcover.creative_tabs." + key));
        }
    }
}
