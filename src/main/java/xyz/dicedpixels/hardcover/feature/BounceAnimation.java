package xyz.dicedpixels.hardcover.feature;

import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface BounceAnimation {
    static boolean isEnabled() {
        return ConfigHolder.clientConfig.bounceAnimation;
    }
}
