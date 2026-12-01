package xyz.dicedpixels.hardcover.mixin.quickcraft;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import xyz.dicedpixels.hardcover.feature.contract.QuickCraftState;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin implements QuickCraftState {
    @Unique
    private boolean hardcover$craftPending;

    @Override
    public boolean hardcover$isCraftPending() {
        return hardcover$craftPending;
    }

    @Override
    public void hardcover$setCraftPending(boolean pending) {
        hardcover$craftPending = pending;
    }
}
