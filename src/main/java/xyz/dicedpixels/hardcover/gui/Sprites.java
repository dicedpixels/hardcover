package xyz.dicedpixels.hardcover.gui;

import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.resources.Identifier;
import xyz.dicedpixels.hardcover.Hardcover;

public interface Sprites {
    WidgetSprites CRAFTING_FILTER = createFourState("crafting/filter");
    Identifier CRAFTING_GRID = create("crafting/grid");
    WidgetSprites CRAFTING_OVERLAY = createTwoState("crafting/overlay");
    WidgetSprites CRAFTING_OVERLAY_DISABLED = createTwoState("crafting/overlay_disabled");
    WidgetSprites FURNACE_FILTER = createFourState("furnace/filter");
    Identifier FURNACE_GRID = create("furnace/grid");
    WidgetSprites PAGE_BACKWARD = createTwoState("page/backward");
    WidgetSprites PAGE_FORWARD = createTwoState("page/forward");
    Identifier PIN = create("page/pin");
    Identifier SLOT_CRAFTABLE_MANY_RECENT = create("page/slot_craftable_many_recent");
    Identifier SLOT_CRAFTABLE_RECENT = create("page/slot_craftable_recent");
    Identifier SLOT_UNCRAFTABLE_MANY_RECENT = create("page/slot_uncraftable_many_recent");
    Identifier SLOT_UNCRAFTABLE_RECENT = create("page/slot_uncraftable_recent");
    WidgetSprites TABS_DOWN = createTwoState("tab/down");
    WidgetSprites TABS_DOWN_COMPACT = createTwoState("tab/down_compact");
    WidgetSprites TABS_UP = createTwoState("tab/up");
    WidgetSprites TABS_UP_COMPACT = createTwoState("tab/up_compact");
    WidgetSprites TAB_COMPACT = createTwoState("tab/compact");

    private static Identifier create(String path) {
        return Hardcover.createId("recipe_book/" + path);
    }

    private static WidgetSprites createFourState(String path) {
        return new WidgetSprites(create(path + "_enabled"), create(path), create(path + "_enabled_selected"),
            create(path + "_selected"));
    }

    private static WidgetSprites createTwoState(String path) {
        return new WidgetSprites(create(path), create(path + "_selected"));
    }
}
