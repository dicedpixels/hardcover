package xyz.dicedpixels.hardcover.config;

import java.util.LinkedHashSet;
import java.util.List;

public final class ServerConfig {
    public LinkedHashSet<List<String>> pinnedRecipes = new LinkedHashSet<>();
    public LinkedHashSet<String> recentRecipes = new LinkedHashSet<>();
}
