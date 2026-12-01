package xyz.dicedpixels.hardcover.feature.contract;

public interface ScrollBounds {
    boolean hardcover$withinRecipeBookPage(double mouseX, double mouseY);

    boolean hardcover$withinTabPage(double mouseX, double mouseY);
}
