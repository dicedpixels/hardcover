package xyz.dicedpixels.hardcover.mixin.creativetabs;

import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ItemTabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.LinearLayout.Orientation;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.CreativeTabs;
import xyz.dicedpixels.hardcover.feature.CreativeTabs.CreativeTabCategory;
import xyz.dicedpixels.hardcover.feature.UngroupedRecipes;
import xyz.dicedpixels.hardcover.feature.contract.PageNavigator;
import xyz.dicedpixels.hardcover.gui.Sprites;

@Mixin(RecipeBookComponent.class)
abstract class RecipeBookComponentMixin implements PageNavigator {
    @Unique
    private static final int hardcover$COMPACT_TAB_HEIGHT = 22;

    @Unique
    private static final int hardcover$COMPACT_TAB_SPACING = 1;

    @Unique
    private static final int hardcover$COMPACT_TAB_WIDTH = 27;

    @Unique
    private static final Component hardcover$NEXT_TAB_PAGE =
        Component.translatable("hardcover.gui.recipe_book.next_tab_page");

    @Unique
    private static final Component hardcover$PREVIOUS_TAB_PAGE =
        Component.translatable("hardcover.gui.recipe_book.previous_tab_page");

    @Shadow
    @Final
    private static int TAB_HEIGHT;

    @Shadow
    @Final
    private static int TAB_ICON_SPACING;

    @Shadow
    @Final
    private static WidgetSprites TAB_SPRITES;

    @Shadow
    @Final
    private static int TAB_TWO_ICONS_X_OFFSET;

    @Shadow
    @Final
    private static int TAB_WIDTH;

    @Shadow
    @Final
    private static int TAB_X_OFFSET_WHEN_SELECTED;

    @Shadow
    @Final
    private List<AbstractWidget> children;

    @Unique
    private boolean hardcover$creative;

    @Unique
    private @Nullable ImageButton hardcover$downButton;

    @Unique
    private int hardcover$tabPageIndex;

    @Unique
    private List<List<TabInfo>> hardcover$tabPages = List.of();

    @Unique
    private @Nullable ImageButton hardcover$upButton;

    @Shadow
    private @Nullable TabNavigationBar tabBar;

    @Shadow
    @Final
    private List<TabInfo> tabInfos;

    @Shadow
    @Final
    private TabManager tabManager;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void hardcover$captureMenu(RecipeBookMenu menu, List<TabInfo> tabInfos, CallbackInfo callback) {
        hardcover$creative =
            menu instanceof AbstractCraftingMenu && ConfigHolder.clientConfig.creativeTabs && CreativeTabs.hasTabs();
    }

    @WrapOperation(method = { "hasNewRecipes",
        "hasSelectedRecipes" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ClientRecipeBook;getCollection(Lnet/minecraft/world/item/crafting/ExtendedRecipeBookCategory;)Ljava/util/List;"))
    private List<RecipeCollection> hardcover$categoryCollection(ClientRecipeBook book,
        ExtendedRecipeBookCategory category, Operation<List<RecipeCollection>> original) {
        return CreativeTabs.collections(category).orElseGet(() -> original.call(book, category));
    }

    // return creative-tab collections instead of the vanilla category lookup
    @WrapOperation(method = { "selectMatchingRecipes()V",
        "updateCollections" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ClientRecipeBook;getCollection(Lnet/minecraft/world/item/crafting/ExtendedRecipeBookCategory;)Ljava/util/List;"))
    private List<RecipeCollection> hardcover$collection(ClientRecipeBook book, ExtendedRecipeBookCategory category,
        Operation<List<RecipeCollection>> original) {
        return CreativeTabs.collections(category).map(collections -> UngroupedRecipes.populate(collections, true))
            .orElseGet(() -> original.call(book, category));
    }

    @Unique
    private ImageButton hardcover$createButton(int x, int y, boolean compact, WidgetSprites sprites, Component message,
        Runnable onPress) {
        return new ImageButton(x, y, compact ? 16 : 17, compact ? 7 : 12, sprites, _ -> onPress.run(), message);
    }

    @Unique
    private void hardcover$placeButtons(int x, int y) {
        var compact = CreativeTabs.isCompact();
        var size = hardcover$tabPages.get(hardcover$tabPageIndex).size();
        // page changes rebuild the tab bar, but must not replace a button that is currently being activated
        if (hardcover$upButton == null) {
            hardcover$upButton = hardcover$createButton(x + (compact ? 12 : 7), y - (compact ? 9 : 14), compact,
                compact ? Sprites.TABS_UP_COMPACT : Sprites.TABS_UP, hardcover$PREVIOUS_TAB_PAGE,
                this::hardcover$decrementIndex);
            hardcover$downButton = hardcover$createButton(x + (compact ? 12 : 7),
                y + (compact ? hardcover$COMPACT_TAB_HEIGHT + hardcover$COMPACT_TAB_SPACING : TAB_HEIGHT) * size + 1,
                compact, compact ? Sprites.TABS_DOWN_COMPACT : Sprites.TABS_DOWN, hardcover$NEXT_TAB_PAGE,
                this::hardcover$incrementIndex);
        }
        var up = hardcover$upButton;
        var down = hardcover$downButton;
        up.setPosition(x + (compact ? 12 : 7), y - (compact ? 9 : 14));
        down.setPosition(x + (compact ? 12 : 7),
            y + (compact ? hardcover$COMPACT_TAB_HEIGHT + hardcover$COMPACT_TAB_SPACING : TAB_HEIGHT) * size + 1);
        // insert around the tab bar so tab traversal follows the visual order
        children.remove(up);
        children.remove(down);
        children.add(0, up);
        children.add(2, down);
        hardcover$updateButtons();
    }

    @Unique
    private ItemTabButton hardcover$createTab(TabInfo tabInfo, boolean compact) {
        var builder = ItemTabButton.builder(tabManager, tabInfo, compact ? Sprites.TAB_COMPACT : TAB_SPRITES)
            .size(compact ? hardcover$COMPACT_TAB_WIDTH : TAB_WIDTH,
                compact ? hardcover$COMPACT_TAB_HEIGHT : TAB_HEIGHT).message(tabInfo.name())
            .xOffsetWhenSelected(TAB_X_OFFSET_WHEN_SELECTED);
        tabInfo.secondaryIcon().ifPresentOrElse(
            secondaryIcon -> builder.icons(tabInfo.primaryIcon(), secondaryIcon, TAB_ICON_SPACING)
                .iconXOffset(compact ? -2 : TAB_TWO_ICONS_X_OFFSET), () -> {
                builder.icon(tabInfo.primaryIcon());
                if (compact) {
                    builder.iconXOffset(-1);
                }
            });
        return builder.build();
    }

    @ModifyExpressionValue(method = "updateCollections", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/searchtree/SearchTree;search(Ljava/lang/String;)Ljava/util/List;"))
    private List<RecipeCollection> hardcover$expandSearch(List<RecipeCollection> original) {
        return hardcover$isActive() ? CreativeTabs.expandSearch(original) : original;
    }

    @Override
    public int hardcover$getCount() {
        return hardcover$tabPages.size();
    }

    @Override
    public int hardcover$getIndex() {
        return hardcover$tabPageIndex;
    }

    @ModifyReturnValue(method = "hasClickedOutside", at = @At("RETURN"))
    private boolean hardcover$hasClickedOutside(boolean original, double mouseX, double mouseY, int leftPos, int topPos,
        int imageWidth, int imageHeight) {
        var result = original;
        if (hardcover$isActive()) {
            var up = hardcover$upButton;
            var down = hardcover$downButton;
            result = original && !(up != null && up.isMouseOver(mouseX, mouseY)) && !(down != null && down.isMouseOver(
                mouseX, mouseY));
        }
        return result;
    }

    @Unique
    private boolean hardcover$isActive() {
        return ConfigHolder.clientConfig.creativeTabs && hardcover$creative;
    }

    @Unique
    private void hardcover$paginate() {
        var visible = new ArrayList<TabInfo>();
        for (var tabInfo : tabInfos) {
            if (tabInfo.category() instanceof CreativeTabCategory && hasSelectedRecipes(tabInfo.category())) {
                visible.add(tabInfo);
            }
        }
        hardcover$tabPages = Lists.partition(visible, CreativeTabs.isCompact() ? 7 : 5);
        hardcover$tabPageIndex =
            hardcover$tabPages.isEmpty() ? 0 : Math.clamp(hardcover$tabPageIndex, 0, hardcover$tabPages.size() - 1);
    }

    @Unique
    private void hardcover$rebuildTabs(boolean filtering) {
        var component = (RecipeBookComponent<?>) (Object) this;
        var selectedTab = tabManager.getCurrentTab();
        var oldTabBar = tabBar;
        var tabBarFocused = oldTabBar != null && component.getFocused() == oldTabBar;
        if (oldTabBar != null) {
            children.remove(oldTabBar);
        }
        hardcover$paginate();
        var x = component.getX() - 30;
        var y = component.getY() + 3;
        var compact = CreativeTabs.isCompact();
        if (hardcover$tabPages.isEmpty()) {
            tabBar = TabNavigationBar.builder(tabManager, x, y, TAB_WIDTH, 0, Orientation.VERTICAL).build();
            children.addFirst(tabBar);
            if (tabBarFocused) {
                component.setFocused(null);
            }
            hardcover$updateButtons();
        } else {
            var page = hardcover$tabPages.get(hardcover$tabPageIndex);
            var tabWidth = compact ? hardcover$COMPACT_TAB_WIDTH : TAB_WIDTH;
            var tabHeight = compact ? hardcover$COMPACT_TAB_HEIGHT : TAB_HEIGHT;
            var spacing = compact ? hardcover$COMPACT_TAB_SPACING : 0;
            var builder = TabNavigationBar.builder(tabManager, x + (compact ? 8 : 0), y, tabWidth,
                tabHeight * page.size() + spacing * (page.size() - 1), Orientation.VERTICAL).spacing(spacing);
            for (var tabInfo : page) {
                builder.addTab(hardcover$createTab(tabInfo, compact), tabInfo);
            }
            tabBar = builder.build();
            var selectedIndex = Math.max(tabBar.getTabs().indexOf(selectedTab), 0);
            tabBar.selectTab(selectedIndex, false);
            children.addFirst(tabBar);
            hardcover$placeButtons(x, y);
            if (tabBarFocused) {
                component.setFocused(tabBar);
                tabBar.setFocused(tabBar.children().get(selectedIndex));
            }
            for (var child : tabBar.children()) {
                if (child instanceof ItemTabButton button && button.tab() instanceof TabInfo tabInfo
                    && !(tabInfo.category() instanceof SearchRecipeBookCategory) && hasNewRecipes(tabInfo.category(),
                    filtering)) {
                    button.startAnimation();
                }
            }
        }
    }

    @Unique
    private void hardcover$focusFallback(ImageButton fallback) {
        var component = (RecipeBookComponent<?>) (Object) this;
        var current = tabBar == null ? null : tabBar.currentTabButton();
        if (fallback.isActive()) {
            component.setFocused(fallback);
        } else if (current != null) {
            component.setFocused(tabBar);
            tabBar.setFocused(current);
        } else {
            component.setFocused(null);
        }
    }

    @Inject(method = "initVisuals", at = @At("HEAD"))
    private void hardcover$resetButtons(CallbackInfo callback) {
        hardcover$upButton = null;
        hardcover$downButton = null;
    }

    @Override
    public void hardcover$setIndex(int index) {
        hardcover$tabPageIndex = index;
        updateTabs(isFiltering());
    }

    @Unique
    private void hardcover$updateButtons() {
        var cycle = ConfigHolder.clientConfig.cyclingNavigation;
        var up = hardcover$upButton;
        var down = hardcover$downButton;
        if (up != null && down != null) {
            var multiple = hardcover$tabPages.size() > 1;
            var upVisible = multiple && (cycle || hardcover$tabPageIndex > 0);
            var downVisible = multiple && (cycle || hardcover$tabPageIndex < hardcover$tabPages.size() - 1);
            up.setVisible(upVisible);
            down.setVisible(downVisible);
            // hiding a focused button requires a visible keyboard target
            if (Minecraft.getInstance().getLastInputType().isKeyboard()) {
                if (up.isFocused() && !upVisible) {
                    hardcover$focusFallback(down);
                } else if (down.isFocused() && !downVisible) {
                    hardcover$focusFallback(up);
                }
            }
        }
    }

    // replaces the vanilla tab layout entirely while creative tabs are active
    @Inject(method = "updateTabs", at = @At("HEAD"), cancellable = true)
    private void hardcover$updateTabs(boolean filtering, CallbackInfo callback) {
        if (hardcover$isActive()) {
            hardcover$rebuildTabs(filtering);
            callback.cancel();
        }
    }

    @Shadow
    private boolean hasNewRecipes(ExtendedRecipeBookCategory category, boolean filtering) {
        return false;
    }

    @Shadow
    private boolean hasSelectedRecipes(ExtendedRecipeBookCategory category) {
        return false;
    }

    @Shadow
    private boolean isFiltering() {
        return false;
    }

    @Shadow
    private void updateTabs(boolean filtering) {
    }
}
