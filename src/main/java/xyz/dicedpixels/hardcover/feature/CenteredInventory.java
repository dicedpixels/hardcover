package xyz.dicedpixels.hardcover.feature;

import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface CenteredInventory {
    static boolean isEnabled() {
        return ConfigHolder.clientConfig.centeredInventory;
    }
}
