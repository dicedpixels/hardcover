package xyz.dicedpixels.hardcover.feature;

import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface AlternativeRecipeButton {
    static boolean isEnabled() {
        return ConfigHolder.clientConfig.alternativeRecipeButton;
    }
}
