package xyz.dicedpixels.hardcover.feature;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import xyz.dicedpixels.hardcover.Hardcover;

public interface ResourcePacks {
    Component DEFAULT_DARK_MODE = Component.literal("Default Dark Mode");

    static void init() {
        FabricLoader.getInstance().getModContainer(Hardcover.MOD_ID).ifPresent(ResourcePacks::register);
    }

    private static void register(ModContainer container) {
        ResourceLoader.registerBuiltinPack(Hardcover.createId("default_dark_mode"), container, DEFAULT_DARK_MODE,
            PackActivationType.NORMAL);
    }
}
