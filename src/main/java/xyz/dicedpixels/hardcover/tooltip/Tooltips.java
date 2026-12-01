package xyz.dicedpixels.hardcover.tooltip;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import xyz.dicedpixels.hardcover.mixin._invoker.GuiGraphicsExtractorInvoker;

public interface Tooltips {
    static void show(Minecraft minecraft, GuiGraphicsExtractor graphics, AbstractWidget widget,
        List<ClientTooltipComponent> components) {
        // match WidgetTooltipHolder and anchor keyboard tooltips to the focused widget
        var positioner = !widget.isHovered() && widget.isFocused() && minecraft.getLastInputType().isKeyboard()
            ? new BelowOrAboveWidgetTooltipPositioner(widget.getRectangle()) : DefaultTooltipPositioner.INSTANCE;
        ((GuiGraphicsExtractorInvoker) graphics).hardcover$setTooltip(minecraft.font, components, graphics.mouseX(),
            graphics.mouseY(), positioner, null, true);
    }
}
