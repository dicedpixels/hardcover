package xyz.dicedpixels.hardcover.feature;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import xyz.dicedpixels.hardcover.Hardcover;
import xyz.dicedpixels.hardcover.config.ConfigHolder;
import xyz.dicedpixels.hardcover.feature.contract.RecipeKey;
import xyz.dicedpixels.hardcover.mixin._accessor.AbstractRecipeBookScreenAccessor;
import xyz.dicedpixels.hardcover.mixin._invoker.RecipeBookComponentInvoker;
import xyz.dicedpixels.tessel.client.input.Keys;

public final class PinnedRecipes {
    private static final KeyMapping key = Keys.create(Hardcover.KEY_CATEGORY, "pin_recipe", InputConstants.KEY_G);

    private PinnedRecipes() {
    }

    public static boolean activate(RecipeCollection collection, InputWithModifiers input) {
        var activated = isEnabled() && isDown() && (input instanceof MouseButtonEvent mouse && mouse.isLeftMouse()
            || input instanceof KeyEvent key && key.isSelection());
        if (activated) {
            pin(collection);
            if (Minecraft.getInstance().gui.screen() instanceof AbstractRecipeBookScreen<?> screen) {
                var component = ((AbstractRecipeBookScreenAccessor) screen).hardcover$getRecipeBookComponent();
                var invoker = (RecipeBookComponentInvoker) component;
                invoker.hardcover$updateCollections(false, invoker.hardcover$isFiltering());
            }
        }
        return activated;
    }

    public static MutableComponent narration(MutableComponent original, RecipeCollection collection) {
        var result = original;
        if (isEnabled() && isPinned(collection)) {
            result = CommonComponents.joinForNarration(original,
                Component.translatable("hardcover.narration.recipe_book.pinned"));
        }
        return result;
    }

    private static String hash(String value) {
        try {
            return HexFormat.of()
                .formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void init() {
        Keys.register(key);
    }

    public static boolean isDown() {
        return Keys.isDown(key);
    }

    public static boolean isEnabled() {
        return ConfigHolder.clientConfig.recipePinning;
    }

    public static boolean isPinned(RecipeCollection collection) {
        var keys = RecipeKey.of(collection);
        return ConfigHolder.serverConfig.pinnedRecipes.stream().anyMatch(batch -> !Collections.disjoint(batch, keys));
    }

    // key = sha-256 of the encoded display, stable across sessions for the same recipe
    public static List<String> keys(List<RecipeDisplayEntry> entries) {
        var connection = Minecraft.getInstance().getConnection();
        var keys = new ArrayList<String>(entries.size());
        var valid = !entries.isEmpty() && connection != null;
        if (valid) {
            var ops = RegistryOps.create(JsonOps.INSTANCE, connection.registryAccess());
            for (var entry : entries) {
                var display = RecipeDisplay.CODEC.encodeStart(ops, entry.display()).result();
                if (display.isPresent()) {
                    keys.add(hash(display.get().toString()));
                } else {
                    valid = false;
                    break;
                }
            }
        }
        return valid ? keys : List.of();
    }

    // one entry per pin holding the whole collection's keys, so grouped collections count once
    public static void pin(RecipeCollection collection) {
        var keys = RecipeKey.of(collection);
        if (!keys.isEmpty()) {
            var pinned = ConfigHolder.serverConfig.pinnedRecipes;
            if (!pinned.removeIf(batch -> !Collections.disjoint(batch, keys))) {
                pinned.add(List.copyOf(keys));
                trim(pinned);
            }
            ConfigHolder.saveServer();
        }
    }

    // grouped pins cannot survive ungrouping, their keys would match every split recipe
    public static void removeCollections() {
        if (ConfigHolder.serverConfig.pinnedRecipes.removeIf(batch -> batch.size() > 1)) {
            ConfigHolder.saveServer();
        }
    }

    public static List<RecipeCollection> reorderInPlace(List<RecipeCollection> collections) {
        if (isEnabled() && !ConfigHolder.serverConfig.pinnedRecipes.isEmpty()) {
            TrackedRecipes.reorderInPlace(collections, List.copyOf(ConfigHolder.serverConfig.pinnedRecipes));
        }
        return collections;
    }

    private static void trim(LinkedHashSet<List<String>> pinned) {
        while (pinned.size() > TrackedRecipes.MAX) {
            pinned.removeFirst();
        }
    }
}
