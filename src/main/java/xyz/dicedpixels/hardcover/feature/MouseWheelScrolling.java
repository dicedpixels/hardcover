package xyz.dicedpixels.hardcover.feature;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.contract.PageNavigator;
import xyz.dicedpixels.hardcover.feature.contract.ScrollBounds;
import xyz.dicedpixels.hardcover.mixin._accessor.AbstractRecipeBookScreenAccessor;
import xyz.dicedpixels.hardcover.mixin._accessor.RecipeBookComponentAccessor;

public interface MouseWheelScrolling {
    static void init() {
        ScreenEvents.AFTER_INIT.register((_, screen, _, _) -> ScreenMouseEvents.allowMouseScroll(screen)
            .register((_, mouseX, mouseY, _, verticalAmount) -> !scroll(screen, mouseX, mouseY, verticalAmount)));
    }

    private static boolean scroll(PageNavigator navigator, double amount) {
        var scrolled = false;
        if (amount > 0) {
            scrolled = ConfigHolder.clientConfig.invertScrollDirection ? navigator.hardcover$decrementIndex()
                : navigator.hardcover$incrementIndex();
        } else if (amount < 0) {
            scrolled = ConfigHolder.clientConfig.invertScrollDirection ? navigator.hardcover$incrementIndex()
                : navigator.hardcover$decrementIndex();
        }
        return scrolled;
    }

    private static boolean scroll(Screen screen, double mouseX, double mouseY, double verticalAmount) {
        var scrolled = false;
        if (ConfigHolder.clientConfig.mouseWheelScrolling && screen instanceof AbstractRecipeBookScreen<?> bookScreen) {
            var component = ((AbstractRecipeBookScreenAccessor) bookScreen).hardcover$getRecipeBookComponent();
            if (component.isVisible() && component instanceof ScrollBounds bounds) {
                if (bounds.hardcover$withinRecipeBookPage(mouseX, mouseY)
                    && ((RecipeBookComponentAccessor) component).hardcover$getRecipeBookPage() instanceof PageNavigator navigator) {
                    scrolled = scroll(navigator, verticalAmount);
                } else if (bounds.hardcover$withinTabPage(mouseX, mouseY)
                    && component instanceof PageNavigator navigator && navigator.hardcover$getCount() > 1) {
                    scrolled = scroll(navigator, verticalAmount);
                }
            }
        }
        return scrolled;
    }
}
