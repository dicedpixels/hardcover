package xyz.dicedpixels.hardcover.feature;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.mixin._accessor.RecipeBookPageAccessor;

public final class SearchOperators {
    private static @Nullable ScreenRectangle area;
    private static @Nullable ScreenRectangle bounds;
    private static boolean expanded;
    private static int fullWidth;
    private static volatile List<Entry> index = List.of();

    private SearchOperators() {
    }

    private static void arrowVisibility(RecipeBookPage page, boolean visible) {
        if (AlternativeRecipeBookLayout.isEnabled()) {
            var buttons = (RecipeBookPageAccessor) page;
            if (visible) {
                buttons.hardcover$updateArrows();
            } else {
                hide(buttons.hardcover$backButton());
                hide(buttons.hardcover$forwardButton());
            }
        }
    }

    public static void click(EditBox box, CycleButton<?> filter, RecipeBookPage page, MouseButtonEvent event) {
        var bounds = SearchOperators.bounds;
        var area = SearchOperators.area;
        if (isEnabled() && bounds != null && area != null) {
            var x = (int) Math.floor(event.x());
            var y = (int) Math.floor(event.y());
            if (expanded && !area.containsPoint(x, y)) {
                collapse(box, filter, page, bounds);
            } else if (!expanded && bounds.containsPoint(x, y)) {
                expand(box, filter, page);
            }
        }
    }

    private static void collapse(EditBox box, CycleButton<?> filter, RecipeBookPage page, ScreenRectangle bounds) {
        box.setWidth(bounds.width());
        filter.setVisible(true);
        expanded = false;
        arrowVisibility(page, true);
    }

    private static List<Entry> create(List<RecipeCollection> collections, ContextMap context, Registry<Item> items) {
        var entries = new ArrayList<Entry>(collections.size());
        var cache = new HashMap<String, Set<String>>();
        for (var collection : collections) {
            var mods = new HashSet<String>();
            var tags = new HashSet<String>();
            var ingredients = new HashSet<String>();
            for (var recipe : collection.getRecipes()) {
                for (var stack : recipe.resultItems(context)) {
                    items.getResourceKey(stack.getItem())
                        .ifPresent(key -> mods.addAll(mods(key.identifier().getNamespace(), cache)));
                    stack.tags().map(TagKey::location).forEach(tag -> tags.add(tag.toString()));
                }
                Stream<SlotDisplay> slots;
                var requirements = recipe.craftingRequirements();
                if (requirements.isPresent()) {
                    slots = requirements.get().stream().map(Ingredient::display);
                } else {
                    slots = inputs(recipe.display());
                }
                slots.forEach(slot -> slot.resolveForStacks(context).forEach(
                    stack -> items.getResourceKey(stack.getItem()).map(ResourceKey::identifier).map(Object::toString)
                        .ifPresent(ingredients::add)));
            }
            entries.add(new Entry(collection, mods, tags, ingredients));
        }
        return entries;
    }

    private static @Nullable Predicate<Entry> createFilter(char operator, String term) {
        return switch (operator) {
            case '@' -> entry -> entry.mods().stream().anyMatch(mod -> mod.contains(term));
            case '$' -> entry -> entry.tags().stream().anyMatch(tag -> tag.contains(term));
            case '%' -> entry -> entry.ingredients().stream().anyMatch(item -> item.contains(term));
            default -> null;
        };
    }

    private static void expand(EditBox box, CycleButton<?> filter, RecipeBookPage page) {
        box.setWidth(fullWidth);
        filter.setVisible(false);
        arrowVisibility(page, false);
        expanded = true;
    }

    private static void hide(@Nullable ImageButton button) {
        if (button != null) {
            button.setVisible(false);
        }
    }

    public static void hideArrows(RecipeBookPage page) {
        if (isEnabled() && expanded) {
            arrowVisibility(page, false);
        }
    }

    private static Stream<SlotDisplay> inputs(RecipeDisplay display) {
        return switch (display) {
            case ShapedCraftingRecipeDisplay shaped -> shaped.ingredients().stream();
            case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients().stream();
            case FurnaceRecipeDisplay furnace -> Stream.of(furnace.ingredient());
            case StonecutterRecipeDisplay stonecutter -> Stream.of(stonecutter.input());
            case SmithingRecipeDisplay smithing -> Stream.of(smithing.template(), smithing.base(), smithing.addition());
            default -> Stream.of();
        };
    }

    public static boolean isEnabled() {
        return ConfigHolder.clientConfig.searchOperators;
    }

    public static void measure(EditBox box, CycleButton<?> filter, RecipeBookPage page,
        @Nullable ScreenRectangle magnifier) {
        var right = filter.getRight();
        if (AlternativeRecipeBookLayout.isEnabled()) {
            var buttons = (RecipeBookPageAccessor) page;
            var back = buttons.hardcover$backButton();
            var forward = buttons.hardcover$forwardButton();
            if (back != null) {
                right = Math.max(right, back.getRight());
            }
            if (forward != null) {
                right = Math.max(right, forward.getRight());
            }
        }
        var left = box.getX();
        if (magnifier != null && magnifier.width() > 0) {
            left = magnifier.left();
        }
        bounds = new ScreenRectangle(box.getX(), box.getY(), box.getWidth(), box.getHeight());
        area = new ScreenRectangle(left, box.getY(), right - left, box.getHeight());
        fullWidth = right - box.getX();
        expanded = false;
    }

    private static Set<String> mods(String namespace, Map<String, Set<String>> cache) {
        return cache.computeIfAbsent(namespace, key -> {
            var names = new HashSet<String>();
            names.add(key);
            FabricLoader.getInstance().getModContainer(key)
                .ifPresent(mod -> names.add(mod.getMetadata().getName().toLowerCase(Locale.ROOT)));
            return names;
        });
    }

    public static void rebuild(ClientRecipeBook book, Level level) {
        if (isEnabled()) {
            var collections = List.copyOf(book.getCollections());
            var context = SlotDisplayContext.fromLevel(level);
            var items = level.registryAccess().lookupOrThrow(Registries.ITEM);
            CompletableFuture.runAsync(() -> index = create(collections, context, items), Util.backgroundExecutor());
        }
    }

    private static List<RecipeCollection> search(SearchTree<RecipeCollection> tree, String text) {
        var filters = new ArrayList<Predicate<Entry>>();
        var plain = new StringJoiner(" ");
        for (var token : text.split(" ")) {
            if (!token.isEmpty()) {
                var filter = token.length() > 1 ? createFilter(token.charAt(0), token.substring(1)) : null;
                if (filter != null) {
                    filters.add(filter);
                } else {
                    plain.add(token);
                }
            }
        }
        List<RecipeCollection> result;
        if (filters.isEmpty()) {
            result = tree.search(text);
        } else {
            var query = plain.toString();
            var base = query.isEmpty() ? Set.<RecipeCollection>of() : new HashSet<>(tree.search(query));
            var entries = new ArrayList<RecipeCollection>();
            for (var entry : index) {
                if ((query.isEmpty() || base.contains(entry.collection())) && filters.stream()
                    .allMatch(filter -> filter.test(entry))) {
                    entries.add(entry.collection());
                }
            }
            result = entries;
        }
        return result;
    }

    public static SearchTree<RecipeCollection> wrap(SearchTree<RecipeCollection> tree) {
        var result = tree;
        if (isEnabled()) {
            result = text -> search(tree, text);
        }
        return result;
    }

    private record Entry(RecipeCollection collection, Set<String> mods, Set<String> tags, Set<String> ingredients) {}
}
