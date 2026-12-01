package xyz.dicedpixels.hardcover.feature;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerInput;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.contract.QuickCraftState;
import xyz.dicedpixels.tessel.client.input.Keys;

public final class QuickCrafting {
    private static final KeyMapping key = Keys.create(Hardcover.KEY_CATEGORY, "quick_craft", InputConstants.KEY_LALT);

    private QuickCrafting() {
    }

    private static void craft(Minecraft minecraft) {
        if (minecraft.gui.screen() instanceof AbstractContainerScreen<?> container
            && container instanceof QuickCraftState state && state.hardcover$isCraftPending()) {
            if (isEnabled() && Keys.isDown(key) && minecraft.player != null && minecraft.gameMode != null
                && container.getMenu() instanceof AbstractCraftingMenu menu) {
                // wait until the result slot fills, take it, then stop
                if (menu.getResultSlot().hasItem()) {
                    minecraft.gameMode.handleContainerInput(menu.containerId, menu.getResultSlot().index, 0,
                        ContainerInput.QUICK_MOVE, minecraft.player);
                    state.hardcover$setCraftPending(false);
                }
            } else {
                state.hardcover$setCraftPending(false);
            }
        }
    }

    public static void init() {
        Keys.register(key);
        ClientTickEvents.START_CLIENT_TICK.register(QuickCrafting::craft);
    }

    public static boolean isEnabled() {
        return ConfigHolder.clientConfig.quickCraft;
    }

    // turns the click into craft-all, the actual craft runs on the next tick
    public static boolean useMax(boolean original) {
        var minecraft = Minecraft.getInstance();
        var result = original;
        if (isEnabled() && Keys.isDown(key) && minecraft.gui.screen() instanceof AbstractContainerScreen<?> container
            && container.getMenu() instanceof AbstractCraftingMenu && container instanceof QuickCraftState state) {
            state.hardcover$setCraftPending(true);
            result = true;
        }
        return result;
    }
}
