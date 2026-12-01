package xyz.dicedpixels.hardcover.gui;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigList;
import xyz.dicedpixels.tessel.client.gui.ConfigValue;

public class ConfigList extends AbstractConfigList {
    private static final int ITEM_HEIGHT = 24;

    ConfigList(Minecraft minecraft, int width, int height, int y) {
        super(Hardcover.MOD_ID, minecraft, width, height, y, ITEM_HEIGHT);
    }

    void addRow(ConfigValue... values) {
        var widgets = Arrays.stream(values).map(value -> value.create(COLUMN_WIDTH)).toArray(AbstractWidget[]::new);
        addRow(widgets);
    }
}
