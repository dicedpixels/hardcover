package xyz.dicedpixels.hardcover.mixin._invoker;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorInvoker {
    @Invoker("setTooltipForNextFrameInternal")
    void hardcover$setTooltip(Font font, List<ClientTooltipComponent> lines, int x, int y,
        ClientTooltipPositioner positioner, @Nullable Identifier style, boolean replace);
}
