package xyz.dicedpixels.hardcover.feature.contract;

import xyz.dicedpixels.hardcover.config.ConfigHolder;

public interface PageNavigator {
    default boolean hardcover$decrementIndex() {
        var index = hardcover$getPreviousIndex();
        var moved = index != hardcover$getIndex();
        if (moved) {
            hardcover$setIndex(index);
        }
        return moved;
    }

    int hardcover$getCount();

    int hardcover$getIndex();

    default int hardcover$getNextIndex() {
        var index = hardcover$getIndex();
        var count = hardcover$getCount();
        var next = index;
        if (index < count - 1) {
            next = index + 1;
        } else if (ConfigHolder.clientConfig.cyclingNavigation && count > 1) {
            next = 0;
        }
        return next;
    }

    default int hardcover$getPreviousIndex() {
        var index = hardcover$getIndex();
        var count = hardcover$getCount();
        var previous = index;
        if (index > 0) {
            previous = index - 1;
        } else if (ConfigHolder.clientConfig.cyclingNavigation && count > 1) {
            previous = count - 1;
        }
        return previous;
    }

    default boolean hardcover$incrementIndex() {
        var index = hardcover$getNextIndex();
        var moved = index != hardcover$getIndex();
        if (moved) {
            hardcover$setIndex(index);
        }
        return moved;
    }

    void hardcover$setIndex(int index);
}
