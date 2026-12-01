package xyz.dicedpixels.hardcover.gui;

import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigScreen;
import xyz.dicedpixels.tessel.client.gui.Buttons;

public class ConfigScreen extends AbstractConfigScreen<ConfigList> {
    public ConfigScreen(Screen parent) {
        super(parent, Hardcover.MOD_ID, Component.literal("Hardcover"));
    }

    @Override
    protected void addButtons(RowHelper adder, ConfigList list) {
        adder.addChild(Buttons.createDone(this::onClose));
        adder.addChild(Buttons.createReset(this::reset));
    }

    @Override
    protected ConfigList createList(int width, int height) {
        var list = new ConfigList(minecraft, width, height, 10);
        list.addCategory("recipe_book");
        list.addRow(ConfigValues.recipeBookButton(), ConfigValues.autoCloseRecipeBook());
        list.addRow(ConfigValues.creativeTabs(minecraft), ConfigValues.bounceAnimation());
        list.addRow(ConfigValues.searchOperators(minecraft));
        list.addCategory("layout");
        list.addRow(ConfigValues.alternativeRecipeBookLayout(), ConfigValues.alternativeRecipeButton());
        list.addRow(ConfigValues.centeredInventory(), ConfigValues.compactTabs());
        list.addCategory("navigation");
        list.addRow(ConfigValues.mouseWheelScrolling(), ConfigValues.invertScrollDirection());
        list.addRow(ConfigValues.cyclingNavigation());
        list.addCategory("recipes");
        list.addRow(ConfigValues.quickCraft(), ConfigValues.recentRecipes());
        list.addRow(ConfigValues.recipePinning(), ConfigValues.ungroupedRecipes(minecraft));
        list.addRow(ConfigValues.unlockAllRecipes());
        return list;
    }

    @Override
    public void onClose() {
        ConfigHolder.save();
        super.onClose();
    }

    private void reset() {
        ConfigValues.reset();
        rebuildWidgets();
    }
}
