package xyz.dicedpixels.hardcover.feature;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.mixin._accessor.AbstractRecipeBookScreenAccessor;

public interface RecipeBookButton {
    private static void closeBook(Minecraft minecraft, Screen screen) {
        if (screen instanceof AbstractRecipeBookScreen<?> bookScreen) {
            var player = minecraft.player;
            if ((ConfigHolder.clientConfig.autoCloseRecipeBook || !ConfigHolder.clientConfig.recipeBookButton)
                && player != null) {
                var book = player.getRecipeBook();
                var type = bookScreen.getMenu().getRecipeBookType();
                if (book.isOpen(type)) {
                    ((AbstractRecipeBookScreenAccessor) bookScreen).hardcover$getRecipeBookComponent().closeOverlay();
                    book.setOpen(type, false);
                    var connection = minecraft.getConnection();
                    if (connection != null) {
                        connection.send(new ServerboundRecipeBookChangeSettingsPacket(type, false, book.isFiltering(type)));
                    }
                }
            }
        }
    }

    static void init() {
        // close before vanilla assigns initial focus to the recipe book
        ScreenEvents.BEFORE_INIT.register((minecraft, screen, _, _) -> closeBook(minecraft, screen));
    }
}
