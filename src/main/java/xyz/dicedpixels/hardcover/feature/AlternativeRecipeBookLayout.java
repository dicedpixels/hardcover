package xyz.dicedpixels.hardcover.feature;

import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface AlternativeRecipeBookLayout {
    static boolean isEnabled() {
        return ConfigHolder.clientConfig.alternativeRecipeBookLayout;
    }
}
