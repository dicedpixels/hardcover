package xyz.dicedpixels.hardcover.feature.contract;

public interface QuickCraftState {
    boolean hardcover$isCraftPending();

    void hardcover$setCraftPending(boolean pending);
}
